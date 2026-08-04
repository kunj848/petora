package com.example.pet;

import android.util.Log;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Map;

/**
 * FirestoreHelper - Utility class for Firestore database operations
 * 
 * Handles all Firestore operations for Pet_Details collection:
 * - Adding new pet documents
 * - Retrieving pet data
 * - Updating pet records
 * - Deleting pet documents
 */
public class FirestoreHelper {
    private static final String TAG = "FirestoreHelper";
    private static final String COLLECTION_NAME = "Pet_Details";

    private FirebaseFirestore db;

    /**
     * Constructor
     */
    public FirestoreHelper() {
        this.db = FirebaseFirestore.getInstance();
    }

    /**
     * Add a new pet to the Pet_Details collection
     * 
     * @param petData Map containing pet information
     * @param callback Callback for success/failure
     */
    public void addPet(Map<String, Object> petData, OnPetAddedListener callback) {
        try {
            Log.d(TAG, "Adding new pet to Firestore");
            
            db.collection(COLLECTION_NAME)
                    .add(petData)
                    .addOnSuccessListener(documentReference -> {
                        String documentId = documentReference.getId();
                        Log.d(TAG, "Pet added successfully! Document ID: " + documentId);
                        callback.onSuccess(documentId);
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Error adding pet: " + e.getMessage(), e);
                        callback.onFailure(e.getMessage());
                    });
        } catch (Exception e) {
            Log.e(TAG, "Exception in addPet: " + e.getMessage(), e);
            callback.onFailure(e.getMessage());
        }
    }

    /**
     * Update an existing pet in Pet_Details collection
     * 
     * @param documentId The document ID to update
     * @param petData Map containing updated pet information
     * @param callback Callback for success/failure
     */
    public void updatePet(String documentId, Map<String, Object> petData, OnPetUpdatedListener callback) {
        try {
            Log.d(TAG, "Updating pet document: " + documentId);
            
            db.collection(COLLECTION_NAME)
                    .document(documentId)
                    .update(petData)
                    .addOnSuccessListener(aVoid -> {
                        Log.d(TAG, "Pet updated successfully!");
                        callback.onSuccess();
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Error updating pet: " + e.getMessage(), e);
                        callback.onFailure(e.getMessage());
                    });
        } catch (Exception e) {
            Log.e(TAG, "Exception in updatePet: " + e.getMessage(), e);
            callback.onFailure(e.getMessage());
        }
    }

    /**
     * Delete a pet from Pet_Details collection
     * 
     * @param documentId The document ID to delete
     * @param callback Callback for success/failure
     */
    public void deletePet(String documentId, OnPetDeletedListener callback) {
        try {
            Log.d(TAG, "Deleting pet document: " + documentId);
            
            db.collection(COLLECTION_NAME)
                    .document(documentId)
                    .delete()
                    .addOnSuccessListener(aVoid -> {
                        Log.d(TAG, "Pet deleted successfully!");
                        callback.onSuccess();
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Error deleting pet: " + e.getMessage(), e);
                        callback.onFailure(e.getMessage());
                    });
        } catch (Exception e) {
            Log.e(TAG, "Exception in deletePet: " + e.getMessage(), e);
            callback.onFailure(e.getMessage());
        }
    }

    /**
     * Get Firestore instance
     */
    public FirebaseFirestore getFirestoreInstance() {
        return db;
    }

    /**
     * Callback interface for pet add operations
     */
    public interface OnPetAddedListener {
        void onSuccess(String documentId);
        void onFailure(String errorMessage);
    }

    /**
     * Callback interface for pet update operations
     */
    public interface OnPetUpdatedListener {
        void onSuccess();
        void onFailure(String errorMessage);
    }

    /**
     * Callback interface for pet delete operations
     */
    public interface OnPetDeletedListener {
        void onSuccess();
        void onFailure(String errorMessage);
    }
}

