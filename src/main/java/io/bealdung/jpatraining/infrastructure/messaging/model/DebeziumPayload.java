package io.bealdung.jpatraining.infrastructure.messaging.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * Represents the payload section of a Debezium CDC event.
 * Contains the operation type and before/after document states.
 * MongoDB connector sends before/after as JSON strings, not objects.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DebeziumPayload {

    /**
     * Operation type:
     * - "c" = create (insert)
     * - "u" = update
     * - "d" = delete
     * - "r" = read (snapshot)
     */
    private String op;

    /**
     * Document state before the change (for updates and deletes).
     * Null for inserts.
     * MongoDB connector sends this as a JSON string.
     */
    private String before;

    /**
     * Document state after the change (for inserts and updates).
     * Null for deletes.
     * MongoDB connector sends this as a JSON string.
     */
    private String after;
}