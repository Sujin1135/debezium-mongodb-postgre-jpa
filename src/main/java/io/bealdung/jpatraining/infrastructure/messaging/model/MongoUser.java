package io.bealdung.jpatraining.infrastructure.messaging.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * DTO representing a User document from MongoDB.
 * Maps MongoDB document structure to Java object.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MongoUser {

    /**
     * MongoDB ObjectId wrapper.
     * MongoDB uses a nested structure: { "_id": { "$oid": "..." } }
     */
    @JsonProperty("_id")
    private MongoObjectId id;

    private String name;
    private String email;
    private Integer age;

    /**
     * Represents MongoDB's ObjectId structure.
     */
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class MongoObjectId {
        @JsonProperty("$oid")
        private String oid;
    }

    /**
     * Gets the string representation of MongoDB ObjectId.
     * Returns null if id is not set.
     */
    public String getIdAsString() {
        return id != null ? id.getOid() : null;
    }
}