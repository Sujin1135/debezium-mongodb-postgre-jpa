package io.bealdung.jpatraining.infrastructure.messaging.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * Represents the outer envelope of a Debezium CDC event.
 * Debezium wraps all change events in this structure.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DebeziumEnvelope {

    /**
     * The payload contains the actual change data including
     * operation type and before/after states.
     */
    private DebeziumPayload payload;
}