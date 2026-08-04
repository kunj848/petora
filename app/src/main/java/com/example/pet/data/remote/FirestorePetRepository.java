package com.example.pet.data.remote;

import com.example.pet.data.model.Pet;
import com.example.pet.data.repository.DataCallback;
import com.example.pet.data.repository.PetRepository;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * Firestore implementation of PetRepository
 */
public class FirestorePetRepository implements PetRepository {
    private final FirebaseFirestore db;
    private final CollectionReference petsCollection;

    public FirestorePetRepository() {
        this.db = FirebaseFirestore.getInstance();
        this.petsCollection = db.collection("Pets");
    }

    @Override
    public void addPet(Pet pet, DataCallback<String> callback) {
        petsCollection.add(pet)
                .addOnSuccessListener(documentReference -> callback.onSuccess(documentReference.getId()))
                .addOnFailureListener(callback::onFailure);
    }

    @Override
    public void getPetById(String petId, DataCallback<Pet> callback) {
        petsCollection.document(petId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Pet pet = documentSnapshot.toObject(Pet.class);
                        if (pet != null) pet.setPetId(documentSnapshot.getId());
                        callback.onSuccess(pet);
                    } else {
                        callback.onFailure(new Exception("Pet not found"));
                    }
                })
                .addOnFailureListener(callback::onFailure);
    }

    @Override
    public void getAllPets(DataCallback<List<Pet>> callback) {
        petsCollection.get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Pet> pets = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Pet pet = doc.toObject(Pet.class);
                        pet.setPetId(doc.getId());
                        pets.add(pet);
                    }
                    callback.onSuccess(pets);
                })
                .addOnFailureListener(callback::onFailure);
    }

    @Override
    public void updatePet(Pet pet, DataCallback<Void> callback) {
        if (pet.getPetId() == null) {
            callback.onFailure(new Exception("Pet ID is required for update"));
            return;
        }
        petsCollection.document(pet.getPetId()).set(pet)
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }

    @Override
    public void deletePet(String petId, DataCallback<Void> callback) {
        petsCollection.document(petId).delete()
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }

    @Override
    public void getPetsByShelter(String shelterId, DataCallback<List<Pet>> callback) {
        petsCollection.whereEqualTo("shelterId", shelterId).get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Pet> pets = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Pet pet = doc.toObject(Pet.class);
                        pet.setPetId(doc.getId());
                        pets.add(pet);
                    }
                    callback.onSuccess(pets);
                })
                .addOnFailureListener(callback::onFailure);
    }
}
