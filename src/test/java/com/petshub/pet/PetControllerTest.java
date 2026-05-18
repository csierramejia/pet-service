package com.petshub.pet;

import com.petshub.pet.api.dto.CreatePetRequest;
import com.petshub.pet.api.dto.PetResponse;
import com.petshub.pet.domain.Species;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Uses Micronaut Test Resources to provision a real MongoDB and Kafka
 * (via Testcontainers) automatically. No manual setup needed — just `./gradlew test`.
 */
@MicronautTest
class PetControllerTest {

    @Inject
    @Client("/")
    HttpClient client;

    @Test
    void createsPetAndReturnsLocation() {
        CreatePetRequest body = new CreatePetRequest(
                "Firulais",
                Species.DOG,
                "Mestizo",
                LocalDate.of(2021, 6, 15),
                "owner@example.com"
        );

        HttpResponse<PetResponse> response = client.toBlocking()
                .exchange(HttpRequest.POST("/pets", body), PetResponse.class);

        assertEquals(HttpStatus.CREATED, response.getStatus());
        PetResponse pet = response.body();
        assertNotNull(pet);
        assertNotNull(pet.id());
        assertEquals("Firulais", pet.name());
        assertEquals(Species.DOG, pet.species());
        assertTrue(response.getHeaders().get("Location").endsWith("/pets/" + pet.id()));
    }

    @Test
    void listsPets() {
        // Create one first to ensure list is non-empty
        client.toBlocking().exchange(HttpRequest.POST("/pets", new CreatePetRequest(
                "Michi", Species.CAT, null, null, "cat@example.com"
        )), PetResponse.class);

        HttpResponse<List> response = client.toBlocking()
                .exchange(HttpRequest.GET("/pets"), List.class);

        assertEquals(HttpStatus.OK, response.getStatus());
        assertNotNull(response.body());
        assertTrue(response.body().size() >= 1);
    }
}
