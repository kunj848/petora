package com.example.pet.database;

import android.util.Log;

import com.example.pet.models.Pet;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * ShelterHelper - Firestore operations for Shelter-specific data
 * 
 * Handles:
 * - Fetching pets created by a specific shelter
 * - Managing shelter pet collections
 * - Shelter-specific queries
 */
public class ShelterHelper {

    private static final String TAG = "ShelterHelper";
    private final FirebaseFirestore db;

    public interface OnPetsLoadedListener {
        void onPetsLoaded(List<Pet> pets);
        void onError(String errorMessage);
    }

    public ShelterHelper() {
        this.db = FirebaseFirestore.getInstance();
    }

    /**
     * Fetch all pets created by a specific shelter
     * 
     * @param shelterId The Firebase UID of the shelter
     * @param listener Callback when pets are loaded
     */
    public void getPetsByShelter(String shelterId, OnPetsLoadedListener listener) {
        if (shelterId == null || shelterId.isEmpty()) {
            if (listener != null) {
                listener.onError("Invalid shelter ID");
            }
            return;
        }

        db.collection("Pets")
                .whereEqualTo("shelterId", shelterId)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<Pet> pets = new ArrayList<>();
                    for (int i = 0; i < querySnapshot.size(); i++) {
                        Pet pet = querySnapshot.getDocuments().get(i).toObject(Pet.class);
                        if (pet != null) {
                            pet.setPetId(querySnapshot.getDocuments().get(i).getId());
                            pets.add(pet);
                        }
                    }
                    Log.d(TAG, "Loaded " + pets.size() + " pets for shelter: " + shelterId);
                    if (listener != null) {
                        listener.onPetsLoaded(pets);
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error loading shelter pets", e);
                    if (listener != null) {
                        listener.onError(e.getMessage());
                    }
                });
    }

    /**
     * Get all pets (for admin or general viewing)
     * 
     * @param listener Callback when pets are loaded
     */
    public void getAllPets(OnPetsLoadedListener listener) {
        db.collection("Pets")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<Pet> pets = new ArrayList<>();
                    for (int i = 0; i < querySnapshot.size(); i++) {
                        Pet pet = querySnapshot.getDocuments().get(i).toObject(Pet.class);
                        if (pet != null) {
                            pet.setPetId(querySnapshot.getDocuments().get(i).getId());
                            pets.add(pet);
                        }
                    }
                    Log.d(TAG, "Loaded " + pets.size() + " total pets");
                    if (listener != null) {
                        listener.onPetsLoaded(pets);
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error loading all pets", e);
                    if (listener != null) {
                        listener.onError(e.getMessage());
                    }
                });
    }

    /**
     * Delete a pet by ID
     * 
     * @param petId The pet document ID
     * @param callback Callback for deletion result
     */
    public void deletePet(String petId, FirestoreHelper.Callback callback) {
        if (petId == null || petId.isEmpty()) {
            if (callback != null) {
                callback.onResponse(false, "Invalid pet ID");
            }
            return;
        }

        db.collection("Pets")
                .document(petId)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Pet deleted: " + petId);
                    if (callback != null) {
                        callback.onResponse(true, "Pet deleted successfully");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error deleting pet", e);
                    if (callback != null) {
                        callback.onResponse(false, e.getMessage());
                    }
                });
    }
}
