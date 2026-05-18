package com.petshub.pet.api.dto;

import com.petshub.pet.domain.Species;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;

import java.time.LocalDate;

@Serdeable
public record CreatePetRequest(
        @NotBlank String name,
        @NotNull Species species,
        @Nullable String breed,
        @Nullable @Past LocalDate birthDate,
        @NotBlank @Email String ownerEmail
) {
}
