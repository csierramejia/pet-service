package com.petshub.pet.domain;

import io.micronaut.serde.annotation.Serdeable;
import org.bson.codecs.pojo.annotations.BsonId;
import org.bson.codecs.pojo.annotations.BsonProperty;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Pet aggregate root.
 *
 * Stored in MongoDB. Uses string IDs (UUIDs) for portability across services
 * and to keep events independent from any DB-generated id.
 */
@Serdeable
public class Pet {

    @BsonId
    private String id;
    private String name;
    private Species species;
    private String breed;
    private LocalDate birthDate;
    private String ownerEmail;

    @BsonProperty("createdAt")
    private Instant createdAt;

    @BsonProperty("updatedAt")
    private Instant updatedAt;

    public Pet() {
    }

    public Pet(String id,
               String name,
               Species species,
               String breed,
               LocalDate birthDate,
               String ownerEmail,
               Instant createdAt,
               Instant updatedAt) {
        this.id = id;
        this.name = name;
        this.species = species;
        this.breed = breed;
        this.birthDate = birthDate;
        this.ownerEmail = ownerEmail;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Species getSpecies() { return species; }
    public void setSpecies(Species species) { this.species = species; }

    public String getBreed() { return breed; }
    public void setBreed(String breed) { this.breed = breed; }

    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }

    public String getOwnerEmail() { return ownerEmail; }
    public void setOwnerEmail(String ownerEmail) { this.ownerEmail = ownerEmail; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
