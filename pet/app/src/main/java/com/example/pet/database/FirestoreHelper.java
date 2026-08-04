package com.example.pet.database;

import android.util.Log;
import com.example.pet.models.Pet;
import com.example.pet.models.User;
import com.google.firebase.firestore.FirebaseFirestore;

/**
 * FirestoreHelper - Production Ready
 * Centralized Firestore operations with improved error handling
 */
public class FirestoreHelper {

    private static final String TAG = "FirestoreHelper";
    private final FirebaseFirestore db;

    public FirestoreHelper() {
        this.db = FirebaseFirestore.getInstance();
        Log.d(TAG, "✅ FirestoreHelper initialized");
    }

    /**
     * Interface for Firestore operation result callback.
     */
    public interface Callback {
        void onResponse(boolean success, String message);
    }

    /**
     * Interface for user save operations.
     */
    public interface OnSaveCompleteListener {
        void onSaveComplete(boolean success, String message);
    }

    /**
     * Interface for user retrieval with detailed error handling.
     */
    public interface OnUserFoundListener {
        void onUserFound(User user);
        void onUserNotFound();
        void onError(String message);
    }

    /**
     * Adds a new pet to the "Pets" collection
     */
    public void addPet(Pet pet, Callback callback) {
        if (pet == null) {
            Log.e(TAG, "❌ Pet object is null");
            if (callback != null) callback.onResponse(false, "Pet object is null");
            return;
        }

        db.collection("Pets")
                .add(pet)
                .addOnSuccessListener(documentReference -> {
                    Log.d(TAG, "✅ Pet added with ID: " + documentReference.getId());
                    if (callback != null) callback.onResponse(true, "Pet stored successfully");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "❌ Error adding pet: " + e.getMessage(), e);
                    if (callback != null) {
                        String errorMsg = e.getMessage() != null ? e.getMessage() : "Unknown error";
                        callback.onResponse(false, errorMsg);
                    }
                });
    }

    /**
     * Saves a pet with specific ID
     */
    public void savePetWithId(String petId, Pet pet, Callback callback) {
        if (pet == null || petId == null) {
            Log.e(TAG, "❌ Invalid pet data or ID");
            if (callback != null) callback.onResponse(false, "Invalid pet data or ID");
            return;
        }

        db.collection("Pets")
                .document(petId)
                .set(pet)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "✅ Pet saved with ID: " + petId);
                    if (callback != null) callback.onResponse(true, "Pet stored successfully");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "❌ Error saving pet: " + e.getMessage(), e);
                    if (callback != null) {
                        String errorMsg = e.getMessage() != null ? e.getMessage() : "Unknown error";
                        callback.onResponse(false, errorMsg);
                    }
                });
    }

    /**
     * Saves a user to the "users" collection
     */
    public void saveUser(User user, OnSaveCompleteListener listener) {
        if (user == null || user.getUid() == null) {
            Log.e(TAG, "❌ Invalid user data");
            if (listener != null) listener.onSaveComplete(false, "Invalid user data");
            return;
        }

        Log.d(TAG, "Saving user: " + user.getUid());
        
        db.collection("users")
                .document(user.getUid())
                .set(user)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "✅ User saved successfully: " + user.getUid());
                    if (listener != null) listener.onSaveComplete(true, "User saved successfully");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "❌ Error saving user: " + e.getMessage(), e);
                    if (listener != null) {
                        String errorMsg = e.getMessage() != null ? e.getMessage() : "Unknown error";
                        listener.onSaveComplete(false, errorMsg);
                    }
                });
    }

    /**
     * Retrieves user by UID with proper error handling
     */
    public void getUserById(String uid, OnUserFoundListener listener) {
        if (uid == null || uid.isEmpty()) {
            Log.e(TAG, "❌ Invalid UID provided");
            if (listener != null) listener.onError("Invalid user ID");
            return;
        }

        Log.d(TAG, "Fetching user: " + uid);
        
        db.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        try {
                            User user = documentSnapshot.toObject(User.class);
                            Log.d(TAG, "✅ User found: " + uid);
                            if (listener != null) listener.onUserFound(user);
                        } catch (Exception e) {
                            Log.e(TAG, "❌ Error parsing user object: " + e.getMessage(), e);
                            if (listener != null) listener.onError("Error parsing user data: " + e.getMessage());
                        }
                    } else {
                        Log.w(TAG, "⚠️ User not found: " + uid);
                        if (listener != null) listener.onUserNotFound();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "❌ Error fetching user: " + e.getMessage(), e);
                    if (listener != null) {
                        String errorMsg = e.getMessage() != null ? e.getMessage() : "Unknown error";
                        listener.onError(errorMsg);
                    }
                });
    }

    /**
     * Update user profile
     */
    public void updateUser(String uid, User user, OnSaveCompleteListener listener) {
        if (uid == null || uid.isEmpty() || user == null) {
            Log.e(TAG, "❌ Invalid user ID or data");
            if (listener != null) listener.onSaveComplete(false, "Invalid user data");
            return;
        }

        db.collection("users")
                .document(uid)
                .update("name", user.getName(),
                        "phone", user.getPhone(),
                        "address", user.getAddress(),
                        "city", user.getCity(),
                        "state", user.getState(),
                        "zipCode", user.getZipCode())
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "✅ User updated: " + uid);
                    if (listener != null) listener.onSaveComplete(true, "User updated successfully");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "❌ Error updating user: " + e.getMessage(), e);
                    if (listener != null) {
                        String errorMsg = e.getMessage() != null ? e.getMessage() : "Unknown error";
                        listener.onSaveComplete(false, errorMsg);
                    }
                });
    }
}
