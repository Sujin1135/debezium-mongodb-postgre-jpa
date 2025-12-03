package io.bealdung.jpatraining.infrastructure.messaging.service;

import io.bealdung.jpatraining.infrastructure.entity.User;
import io.bealdung.jpatraining.infrastructure.messaging.model.MongoUser;
import io.bealdung.jpatraining.infrastructure.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service responsible for syncing MongoDB user changes to PostgreSQL.
 * Handles create, update, and delete operations from Debezium CDC events.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserSyncService {

    private final UserRepository userRepository;

    /**
     * Upserts a user from MongoDB to PostgreSQL.
     * Creates new user if not exists, updates if exists.
     * Uses email as the unique identifier for matching.
     *
     * @param mongoUser the user data from MongoDB
     */
    @Transactional
    public void upsertUser(MongoUser mongoUser) {
        if (mongoUser == null || mongoUser.getEmail() == null) {
            log.warn("Cannot upsert user: mongoUser or email is null");
            return;
        }

        try {
            // Find existing user by email
            User user = userRepository.findAll().stream()
                    .filter(u -> mongoUser.getEmail().equals(u.getEmail()))
                    .findFirst()
                    .orElse(new User());

            // Map MongoDB user to PostgreSQL user
            user.setName(mongoUser.getName() != null ? mongoUser.getName() : "Unknown");
            user.setEmail(mongoUser.getEmail());

            // Set default values for required fields not in MongoDB
            if (user.getPassword() == null) {
                user.setPassword("synced_from_mongodb");
            }
            if (user.getProvider() == null) {
                user.setProvider("mongodb");
            }

            userRepository.save(user);

            log.info("Upserted user: {} (email: {}, mongoId: {})",
                    user.getName(), user.getEmail(), mongoUser.getIdAsString());
        } catch (Exception e) {
            log.error("Failed to upsert user with email: {}", mongoUser.getEmail(), e);
            throw e;
        }
    }

    /**
     * Deletes a user from PostgreSQL based on MongoDB user data.
     * Uses email as the identifier since MongoDB ObjectId doesn't match PostgreSQL ID.
     *
     * @param mongoUser the user data from MongoDB
     */
    @Transactional
    public void deleteUser(MongoUser mongoUser) {
        if (mongoUser == null || mongoUser.getEmail() == null) {
            log.warn("Cannot delete user: mongoUser or email is null");
            return;
        }

        try {
            // Find and delete by email
            userRepository.findAll().stream()
                    .filter(u -> mongoUser.getEmail().equals(u.getEmail()))
                    .findFirst()
                    .ifPresentOrElse(
                            user -> {
                                userRepository.delete(user);
                                log.info("Deleted user: {} (email: {}, mongoId: {})",
                                        user.getName(), user.getEmail(), mongoUser.getIdAsString());
                            },
                            () -> log.warn("User with email {} not found for deletion", mongoUser.getEmail())
                    );
        } catch (Exception e) {
            log.error("Failed to delete user with email: {}", mongoUser.getEmail(), e);
            throw e;
        }
    }
}