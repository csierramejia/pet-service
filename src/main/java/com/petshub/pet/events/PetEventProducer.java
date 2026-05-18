package com.petshub.pet.events;

import io.micronaut.configuration.kafka.annotation.KafkaClient;
import io.micronaut.configuration.kafka.annotation.KafkaKey;
import io.micronaut.configuration.kafka.annotation.Topic;
import io.micronaut.messaging.annotation.MessageHeader;

/**
 * Kafka producer for pet domain events.
 *
 * Topic naming: <bounded-context>.<aggregate>.events
 * Key:          aggregate id (petId) -> guarantees ordering per pet
 * Header:       schema -> consumers can route by schema version
 */
@KafkaClient(id = "pet-event-producer")
public interface PetEventProducer {

    @Topic("pet.events")
    void petCreated(
            @KafkaKey String petId,
            @MessageHeader("schema") String schema,
            PetCreatedEvent event
    );
}
