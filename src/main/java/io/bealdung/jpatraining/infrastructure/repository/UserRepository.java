package io.bealdung.jpatraining.infrastructure.repository;

import io.bealdung.jpatraining.infrastructure.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {}
