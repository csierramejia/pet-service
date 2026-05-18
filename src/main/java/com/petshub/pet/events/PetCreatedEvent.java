package com.petshub.pet.events;

import com.petshub.pet.domain.Species;
import io.micronaut.serde.annotation.Serdeable;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Event published when a new pet is created.
 *
 * Schema: pet.created.v1
 * Topic:  pet.events
 *
 * Stable, additive evolution policy: new fields are added as nullable,
 * breaking changes go to a new versioned event (pet.created.v2).
 */
@Serdeable
public record PetCreatedEvent(
        UUID eventId,
        Instant occurredAt,
        String petId,
        String name,
        Species species,
        String breed,
        LocalDate birthDate,
        String ownerEmail
) {
    public static final String SCHEMA = "pet.created.v1";
}
