package com.example.pet.data.repository;

import com.example.pet.data.model.Pet;
import java.util.List;

/**
 * Repository interface for Pet data operations.
 */
public interface PetRepository {
    void addPet(Pet pet, DataCallback<String> callback);
    void getPetById(String petId, DataCallback<Pet> callback);
    void getAllPets(DataCallback<List<Pet>> callback);
    void updatePet(Pet pet, DataCallback<Void> callback);
    void deletePet(String petId, DataCallback<Void> callback);
    void getPetsByShelter(String shelterId, DataCallback<List<Pet>> callback);
}
