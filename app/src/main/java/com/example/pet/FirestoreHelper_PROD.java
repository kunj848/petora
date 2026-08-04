package com.example.pet;

import android.content.Context;
import android.util.Log;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.Map;

/**
 * FirestoreHelper_PROD - Production version of Firestore helper
 * 
 * Handles all production Firestore operations for Pet_Details collection:
 * - Adding new pet documents
 * - Retrieving pet data
 * - Updating pet records
 * - Deleting pet documents
 * - Advanced queries
 */
public class FirestoreHelper_PROD {
    private static final String TAG = "FirestoreHelper_PROD";
    private static final String COLLECTION_NAME = "Pet_Details";

    private FirebaseFirestore db;
    private FirebaseConnectionManager connectionManager;

    /**
     * Constructor with context
     */
    public FirestoreHelper_PROD(Context context) {
        this.connectionManager = FirebaseConnectionManager.getInstance(context);
        this.db = connectionManager.getFirestore();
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
     * Get pet by document ID
     * 
     * @param documentId The document ID
     * @param callback Callback with pet data
     */
    public void getPetById(String documentId, OnPetRetrievedListener callback) {
        try {
            Log.d(TAG, "Retrieving pet: " + documentId);
            
            db.collection(COLLECTION_NAME)
                    .document(documentId)
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            Log.d(TAG, "Pet retrieved successfully");
                            callback.onSuccess(documentSnapshot.getData());
                        } else {
                            Log.e(TAG, "Pet not found");
                            callback.onFailure("Pet not found");
                        }
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Error retrieving pet: " + e.getMessage(), e);
                        callback.onFailure(e.getMessage());
                    });
        } catch (Exception e) {
            Log.e(TAG, "Exception in getPetById: " + e.getMessage(), e);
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

    /**
     * Callback interface for pet retrieval operations
     */
    public interface OnPetRetrievedListener {
        void onSuccess(Map<String, Object> petData);
        void onFailure(String errorMessage);
    }
}

