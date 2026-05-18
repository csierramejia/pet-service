package com.petshub.pet.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.apache.kafka.common.errors.SerializationException;
import org.apache.kafka.common.serialization.Serializer;

/**
 * Generic JSON serializer for Kafka producers.
 * Uses Jackson with java.time support so Instant and LocalDate
 * are serialized as ISO-8601 strings instead of numeric timestamps.
 *
 * Referenced from application.yml:
 *   kafka.producers.<id>.value.serializer: com.petshub.pet.kafka.JsonSerializer
 */
public class JsonSerializer implements Serializer<Object> {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    @Override
    public byte[] serialize(String topic, Object data) {
        if (data == null) {
            return null;
        }
        try {
            return MAPPER.writeValueAsBytes(data);
        } catch (Exception e) {
            throw new SerializationException("Failed to serialize value for topic " + topic, e);
        }
    }
}
