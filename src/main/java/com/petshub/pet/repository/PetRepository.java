package com.petshub.pet.repository;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.petshub.pet.domain.Pet;
import io.micronaut.context.annotation.Value;
import jakarta.inject.Singleton;
import org.bson.conversions.Bson;

import java.util.List;
import java.util.Optional;

import static com.mongodb.client.model.Filters.eq;

@Singleton
public class PetRepository {

    private final MongoCollection<Pet> collection;

    public PetRepository(MongoClient mongoClient,
                         @Value("${petshub.mongo.database:petshub}") String database) {
        this.collection = mongoClient
                .getDatabase(database)
                .getCollection("pets", Pet.class);
    }

    public Pet save(Pet pet) {
        collection.insertOne(pet);
        return pet;
    }

    public Optional<Pet> findById(String id) {
        Bson filter = eq("_id", id);
        return Optional.ofNullable(collection.find(filter).first());
    }

    public List<Pet> findAll(int page, int size) {
        return collection.find()
                .skip(page * size)
                .limit(size)
                .into(new java.util.ArrayList<>());
    }

    public boolean deleteById(String id) {
        return collection.deleteOne(eq("_id", id)).getDeletedCount() > 0;
    }

    public long count() {
        return collection.countDocuments();
    }
}
