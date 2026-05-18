package com.petshub.pet.api;

import com.petshub.pet.api.dto.CreatePetRequest;
import com.petshub.pet.api.dto.PetResponse;
import com.petshub.pet.domain.Pet;
import com.petshub.pet.events.PetCreatedEvent;
import com.petshub.pet.events.PetEventProducer;
import com.petshub.pet.repository.PetRepository;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.MediaType;
import io.micronaut.http.annotation.Body;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Delete;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.PathVariable;
import io.micronaut.http.annotation.Post;
import io.micronaut.http.annotation.QueryValue;
import io.micronaut.validation.Validated;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Validated
@Controller(value = "/pets", produces = MediaType.APPLICATION_JSON)
public class PetController {

    private static final Logger LOG = LoggerFactory.getLogger(PetController.class);

    private final PetRepository repository;
    private final PetEventProducer eventProducer;

    public PetController(PetRepository repository, PetEventProducer eventProducer) {
        this.repository = repository;
        this.eventProducer = eventProducer;
    }

    @Post(consumes = MediaType.APPLICATION_JSON)
    public HttpResponse<PetResponse> create(@Body @Valid CreatePetRequest request) {
        Instant now = Instant.now();
        Pet pet = new Pet(
                UUID.randomUUID().toString(),
                request.name(),
                request.species(),
                request.breed(),
                request.birthDate(),
                request.ownerEmail(),
                now,
                now
        );
        repository.save(pet);

        PetCreatedEvent event = new PetCreatedEvent(
                UUID.randomUUID(),
                now,
                pet.getId(),
                pet.getName(),
                pet.getSpecies(),
                pet.getBreed(),
                pet.getBirthDate(),
                pet.getOwnerEmail()
        );
        eventProducer.petCreated(pet.getId(), PetCreatedEvent.SCHEMA, event);
        LOG.info("Pet created id={} species={} -> event published", pet.getId(), pet.getSpecies());

        return HttpResponse.created(PetResponse.from(pet), URI.create("/pets/" + pet.getId()));
    }

    @Get("/{id}")
    public HttpResponse<PetResponse> getOne(@PathVariable String id) {
        return repository.findById(id)
                .map(PetResponse::from)
                .map(HttpResponse::ok)
                .orElseGet(HttpResponse::notFound);
    }

    @Get
    public List<PetResponse> list(
            @QueryValue(defaultValue = "0") int page,
            @QueryValue(defaultValue = "20") int size
    ) {
        return repository.findAll(page, size).stream()
                .map(PetResponse::from)
                .toList();
    }

    @Delete("/{id}")
    public HttpResponse<Void> delete(@PathVariable String id) {
        return repository.deleteById(id)
                ? HttpResponse.noContent()
                : HttpResponse.notFound();
    }
}
