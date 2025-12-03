package io.bealdung.jpatraining.infrastructure.messaging.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.bealdung.jpatraining.infrastructure.messaging.model.DebeziumEnvelope;
import io.bealdung.jpatraining.infrastructure.messaging.model.MongoUser;
import io.bealdung.jpatraining.infrastructure.messaging.service.UserSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

/**
 * Kafka consumer that listens to MongoDB CDC events from Debezium.
 * Processes create, update, and delete operations and syncs them to PostgreSQL.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class MongoDbCdcConsumer {

    private final UserSyncService userSyncService;
    private final ObjectMapper objectMapper;

    /**
     * Listens to MongoDB CDC events from Kafka topic.
     * Processes Debezium change events and syncs to PostgreSQL.
     *
     * @param message the raw JSON message from Kafka
     * @param offset the message offset in the Kafka partition
     * @param partition the Kafka partition number
     * @param acknowledgment manual acknowledgment for offset commit
     */
    @KafkaListener(
            topics = "${kafka.topic.mongodb-users:mongo.productionData.users}",
            groupId = "${kafka.consumer.group-id:user-consumer-group}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(
            @Payload String message,
            @Header(KafkaHeaders.OFFSET) Long offset,
            @Header(KafkaHeaders.RECEIVED_PARTITION) Integer partition,
            Acknowledgment acknowledgment
    ) {
        log.info("Consumed message at offset {} from partition {}", offset, partition);

        try {
            // Parse Debezium envelope
            DebeziumEnvelope envelope = objectMapper.readValue(message, DebeziumEnvelope.class);

            if (envelope.getPayload() == null) {
                log.warn("Envelope payload is null, skipping message");
                acknowledgment.acknowledge();
                return;
            }

            String operation = envelope.getPayload().getOp();
            log.debug("Processing operation type: {}", operation);

            // Process based on operation type
            switch (operation) {
                case "c", "r" -> handleCreateOrRead(envelope);
                case "u" -> handleUpdate(envelope);
                case "d" -> handleDelete(envelope);
                default -> log.warn("Unhandled operation type: {}", operation);
            }

            // Manually commit offset after successful processing
            acknowledgment.acknowledge();

        } catch (JsonProcessingException e) {
            log.error("Failed to parse Kafka message: {}", e.getMessage());
            // Don't acknowledge - message will be retried
        } catch (Exception e) {
            log.error("Error processing Kafka message", e);
            // Acknowledge to prevent infinite retry loop
            acknowledgment.acknowledge();
        }
    }

    /**
     * Handles create (c) and read/snapshot (r) operations.
     * Both use the 'after' field for the new document state.
     */
    private void handleCreateOrRead(DebeziumEnvelope envelope) {
        try {
            String afterJson = envelope.getPayload().getAfter();
            if (afterJson == null || afterJson.isBlank()) {
                log.warn("'after' field is null or empty");
                return;
            }

            MongoUser mongoUser = objectMapper.readValue(afterJson, MongoUser.class);

            if (mongoUser != null) {
                userSyncService.upsertUser(mongoUser);
            } else {
                log.warn("MongoUser is null after parsing 'after' field");
            }
        } catch (JsonProcessingException e) {
            log.error("Failed to parse MongoUser from 'after' field", e);
        }
    }

    /**
     * Handles update (u) operations.
     * Uses the 'after' field for the updated document state.
     */
    private void handleUpdate(DebeziumEnvelope envelope) {
        try {
            String afterJson = envelope.getPayload().getAfter();
            if (afterJson == null || afterJson.isBlank()) {
                log.warn("'after' field is null or empty");
                return;
            }

            MongoUser mongoUser = objectMapper.readValue(afterJson, MongoUser.class);

            if (mongoUser != null) {
                userSyncService.upsertUser(mongoUser);
            } else {
                log.warn("MongoUser is null after parsing 'after' field");
            }
        } catch (JsonProcessingException e) {
            log.error("Failed to parse MongoUser from 'after' field", e);
        }
    }

    /**
     * Handles delete (d) operations.
     * Uses the 'before' field for the deleted document state.
     */
    private void handleDelete(DebeziumEnvelope envelope) {
        try {
            String beforeJson = envelope.getPayload().getBefore();
            if (beforeJson == null || beforeJson.isBlank()) {
                log.warn("'before' field is null or empty");
                return;
            }

            MongoUser mongoUser = objectMapper.readValue(beforeJson, MongoUser.class);

            if (mongoUser != null) {
                userSyncService.deleteUser(mongoUser);
            } else {
                log.warn("MongoUser is null after parsing 'before' field");
            }
        } catch (JsonProcessingException e) {
            log.error("Failed to parse MongoUser from 'before' field", e);
        }
    }
}