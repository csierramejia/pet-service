package com.petshub.pet.api.dto;

import com.petshub.pet.domain.Pet;
import com.petshub.pet.domain.Species;
import io.micronaut.serde.annotation.Serdeable;

import java.time.Instant;
import java.time.LocalDate;

@Serdeable
public record PetResponse(
        String id,
        String name,
        Species species,
        String breed,
        LocalDate birthDate,
        String ownerEmail,
        Instant createdAt,
        Instant updatedAt
) {
    public static PetResponse from(Pet pet) {
        return new PetResponse(
                pet.getId(),
                pet.getName(),
                pet.getSpecies(),
                pet.getBreed(),
                pet.getBirthDate(),
                pet.getOwnerEmail(),
                pet.getCreatedAt(),
                pet.getUpdatedAt()
        );
    }
}
