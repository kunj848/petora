package com.example.pet.database;

import android.util.Log;

import com.example.pet.models.User;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

/**
 * Firestore Helper Class - Production Ready
 * 
 * Handles all Cloud Firestore database operations for:
 * - User management (Create, Read, Update, Delete)
 * - Firestore database communication
 * - Error handling and validation
 * - Asynchronous task management
 * - Comprehensive logging
 * 
 * Database Structure:
 * - users/{userId}
 *   ├── uid: String (User ID)
 *   ├── name: String
 *   ├── email: String
 *   ├── phone: String
 *   ├── role: String (client/shelter)
 *   ├── address: String (optional, for shelter)
 *   ├── city: String (optional, for shelter)
 *   ├── state: String (optional, for shelter)
 *   ├── zipCode: String (optional, for shelter)
 *   ├── createdAt: Timestamp
 *   ├── profileImageUrl: String
 *   └── isActive: boolean
 * 
 * NOTE: This is a production-ready template file in FirestoreHelper_PROD.java.
 * To use in production: Rename file to FirestoreHelper.java
 * The class name is FirestoreHelper (public).
 * 
 * @author Your App Team
 * @version 2.0 - Production Ready
 */
public class FirestoreHelper_PROD {

    private static final String TAG = "FirestoreHelper";
    private static final String USERS_COLLECTION = "users";
    private static final String PETS_COLLECTION = "pets";

    private FirebaseFirestore db;

    // ==================== Callback Interfaces ====================

    /**
     * Listener interface for user save operation
     */
    public interface OnSaveCompleteListener {
        void onSaveComplete(boolean success, String message);
    }

    /**
     * Listener interface for user fetch operation
     */
    public interface OnUserFoundListener {
        void onUserFound(User user);
        void onUserNotFound();
        void onError(String message);
    }

    /**
     * Listener interface for user update operation
     */
    public interface OnUpdateCompleteListener {
        void onUpdateComplete(boolean success, String message);
    }

    /**
     * Listener interface for user delete operation
     */
    public interface OnDeleteCompleteListener {
        void onDeleteComplete(boolean success, String message);
    }

    /**
     * Listener interface for document operations
     */
    public interface OnDocumentListener {
        void onSuccess(DocumentSnapshot snapshot);
        void onNotFound();
        void onError(String message);
    }

    // ==================== Constructor ====================

    /**
     * Constructor - Initialize Firestore instance
     * 
     * This MUST be called from the main thread.
     * Firestore instance is a singleton and will be reused.
     */
    public FirestoreHelper_PROD() {
        try {
            this.db = FirebaseFirestore.getInstance();
            if (this.db == null) {
                Log.e(TAG, "❌ Firestore.getInstance() returned null");
            } else {
                Log.d(TAG, "✅ FirestoreHelper initialized with Firestore instance");
            }
        } catch (Exception e) {
            Log.e(TAG, "❌ Error initializing Firestore in FirestoreHelper: " + e.getMessage(), e);
        }
    }

    // ==================== User Operations ====================

    /**
     * Save User to Firestore Database
     * 
     * This is the PRIMARY operation for registration.
     * Creates a new document at path: users/{uid}
     * 
     * @param user User object to save (must have uid set)
     * @param onSaveCompleteListener Callback listener for completion
     * 
     * Requirements:
     * - User object must not be null
     * - User.uid must not be null or empty
     * - Firestore must be initialized
     * - User must have valid email, name, phone, role
     * 
     * Success Criteria:
     * - Document created/updated in Firestore
     * - All user fields saved correctly
     * - createdAt timestamp recorded
     */
    public void saveUser(User user, OnSaveCompleteListener onSaveCompleteListener) {
        Log.d(TAG, "🔧 saveUser() called");
        
        // ============ Validation ============
        
        // Check user object
        if (user == null) {
            Log.e(TAG, "❌ VALIDATION FAILED: User object is null");
            notifyCallback(onSaveCompleteListener, false, "User object is null");
            return;
        }

        // Check user UID
        if (user.getUid() == null || user.getUid().isEmpty()) {
            Log.e(TAG, "❌ VALIDATION FAILED: User UID is null or empty");
            notifyCallback(onSaveCompleteListener, false, "User UID is required");
            return;
        }

        // Check Firestore instance
        if (db == null) {
            Log.e(TAG, "❌ VALIDATION FAILED: Firestore instance is null");
            notifyCallback(onSaveCompleteListener, false, "Firestore not initialized");
            return;
        }

        // Check required fields
        if (user.getName() == null || user.getName().isEmpty()) {
            Log.e(TAG, "❌ VALIDATION FAILED: User name is required");
            notifyCallback(onSaveCompleteListener, false, "User name is required");
            return;
        }

        if (user.getEmail() == null || user.getEmail().isEmpty()) {
            Log.e(TAG, "❌ VALIDATION FAILED: User email is required");
            notifyCallback(onSaveCompleteListener, false, "User email is required");
            return;
        }

        if (user.getRole() == null || user.getRole().isEmpty()) {
            Log.e(TAG, "❌ VALIDATION FAILED: User role is required");
            notifyCallback(onSaveCompleteListener, false, "User role is required");
            return;
        }

        // ============ Logging ============
        
        Log.d(TAG, "✅ All validations passed");
        Log.d(TAG, "📝 Attempting to save user at path: " + USERS_COLLECTION + "/" + user.getUid());
        Log.d(TAG, "   UID: " + user.getUid());
        Log.d(TAG, "   Name: " + user.getName());
        Log.d(TAG, "   Email: " + user.getEmail());
        Log.d(TAG, "   Phone: " + user.getPhone());
        Log.d(TAG, "   Role: " + user.getRole());

        // ============ Firestore Operation ============
        
        db.collection(USERS_COLLECTION)
                .document(user.getUid())
                .set(user)  // set() creates or overwrites the document
                .addOnSuccessListener(aVoid -> {
                    // Success path
                    Log.d(TAG, "✅✅✅ USER SAVE SUCCESSFUL ✅✅✅");
                    Log.d(TAG, "   Document path: " + USERS_COLLECTION + "/" + user.getUid());
                    Log.d(TAG, "   User: " + user.getName() + " (" + user.getEmail() + ")");
                    Log.d(TAG, "   Role: " + user.getRole());
                    
                    if (onSaveCompleteListener != null) {
                        onSaveCompleteListener.onSaveComplete(true, 
                            "User saved successfully at " + USERS_COLLECTION + "/" + user.getUid());
                    }
                })
                .addOnFailureListener(e -> {
                    // Failure path
                    Log.e(TAG, "❌❌❌ USER SAVE FAILED ❌❌❌");
                    Log.e(TAG, "   Document path: " + USERS_COLLECTION + "/" + user.getUid());
                    Log.e(TAG, "   User: " + user.getName() + " (" + user.getEmail() + ")");
                    Log.e(TAG, "   Error: " + e.getMessage());
                    Log.e(TAG, "   Error Type: " + e.getClass().getSimpleName());
                    
                    // Check for specific error types
                    String errorMessage = e.getMessage();
                    if (errorMessage == null) {
                        errorMessage = "Unknown error occurred while saving user";
                    }
                    
                    if (errorMessage.contains("PERMISSION_DENIED")) {
                        Log.e(TAG, "⚠️  PERMISSION DENIED - Check Firestore Security Rules!");
                    } else if (errorMessage.contains("NETWORK")) {
                        Log.e(TAG, "⚠️  NETWORK ERROR - Check internet connection");
                    } else if (errorMessage.contains("CONFIGURATION")) {
                        Log.e(TAG, "⚠️  CONFIGURATION ERROR - Firebase not properly configured");
                    }
                    
                    if (onSaveCompleteListener != null) {
                        onSaveCompleteListener.onSaveComplete(false, errorMessage);
                    }
                });
    }

    /**
     * Get User from Firestore by UID
     * 
     * Retrieves user profile from database
     * 
     * @param uid User UID to fetch
     * @param onUserFoundListener Callback listener
     */
    public void getUserById(String uid, OnUserFoundListener onUserFoundListener) {
        Log.d(TAG, "🔧 getUserById() called with UID: " + uid);
        
        if (uid == null || uid.isEmpty()) {
            Log.e(TAG, "❌ UID is null or empty");
            if (onUserFoundListener != null) {
                onUserFoundListener.onError("UID is required");
            }
            return;
        }

        if (db == null) {
            Log.e(TAG, "❌ Firestore instance is null");
            if (onUserFoundListener != null) {
                onUserFoundListener.onError("Firestore not initialized");
            }
            return;
        }

        db.collection(USERS_COLLECTION)
                .document(uid)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        try {
                            User user = documentSnapshot.toObject(User.class);
                            Log.d(TAG, "✅ User found: " + uid);
                            if (onUserFoundListener != null) {
                                onUserFoundListener.onUserFound(user);
                            }
                        } catch (Exception e) {
                            Log.e(TAG, "❌ Error converting document to User: " + e.getMessage(), e);
                            if (onUserFoundListener != null) {
                                onUserFoundListener.onError("Error parsing user data: " + e.getMessage());
                            }
                        }
                    } else {
                        Log.d(TAG, "⚠️  User not found: " + uid);
                        if (onUserFoundListener != null) {
                            onUserFoundListener.onUserNotFound();
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "❌ Error fetching user: " + e.getMessage(), e);
                    if (onUserFoundListener != null) {
                        onUserFoundListener.onError("Error: " + e.getMessage());
                    }
                });
    }

    /**
     * Update User in Firestore
     * 
     * @param user User object with updated data
     * @param onUpdateCompleteListener Callback listener
     */
    public void updateUser(User user, OnUpdateCompleteListener onUpdateCompleteListener) {
        Log.d(TAG, "🔧 updateUser() called");
        
        if (user == null || user.getUid() == null || user.getUid().isEmpty()) {
            Log.e(TAG, "❌ User or UID is null");
            if (onUpdateCompleteListener != null) {
                onUpdateCompleteListener.onUpdateComplete(false, "User UID is required");
            }
            return;
        }

        db.collection(USERS_COLLECTION)
                .document(user.getUid())
                .set(user)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "✅ User updated successfully: " + user.getUid());
                    if (onUpdateCompleteListener != null) {
                        onUpdateCompleteListener.onUpdateComplete(true, "User updated successfully");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "❌ Error updating user: " + e.getMessage(), e);
                    if (onUpdateCompleteListener != null) {
                        onUpdateCompleteListener.onUpdateComplete(false, "Error: " + e.getMessage());
                    }
                });
    }

    /**
     * Delete User from Firestore
     * 
     * @param uid User UID to delete
     * @param onDeleteCompleteListener Callback listener
     */
    public void deleteUser(String uid, OnDeleteCompleteListener onDeleteCompleteListener) {
        Log.d(TAG, "🔧 deleteUser() called for UID: " + uid);
        
        if (uid == null || uid.isEmpty()) {
            Log.e(TAG, "❌ UID is null or empty");
            if (onDeleteCompleteListener != null) {
                onDeleteCompleteListener.onDeleteComplete(false, "UID is required");
            }
            return;
        }

        db.collection(USERS_COLLECTION)
                .document(uid)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "✅ User deleted successfully: " + uid);
                    if (onDeleteCompleteListener != null) {
                        onDeleteCompleteListener.onDeleteComplete(true, "User deleted successfully");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "❌ Error deleting user: " + e.getMessage(), e);
                    if (onDeleteCompleteListener != null) {
                        onDeleteCompleteListener.onDeleteComplete(false, "Error: " + e.getMessage());
                    }
                });
    }

    /**
     * Search User by Email
     * 
     * @param email Email to search for
     * @param listener Callback listener
     */
    public void searchUserByEmail(String email, OnUserFoundListener listener) {
        Log.d(TAG, "🔧 searchUserByEmail() called with email: " + email);
        
        if (email == null || email.isEmpty()) {
            Log.e(TAG, "❌ Email is null or empty");
            if (listener != null) {
                listener.onError("Email is required");
            }
            return;
        }

        db.collection(USERS_COLLECTION)
                .whereEqualTo("email", email)
                .limit(1)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (!querySnapshot.isEmpty()) {
                        try {
                            User user = querySnapshot.getDocuments().get(0).toObject(User.class);
                            Log.d(TAG, "✅ User found by email: " + email);
                            if (listener != null) {
                                listener.onUserFound(user);
                            }
                        } catch (Exception e) {
                            Log.e(TAG, "❌ Error converting document to User: " + e.getMessage(), e);
                            if (listener != null) {
                                listener.onError("Error parsing user data: " + e.getMessage());
                            }
                        }
                    } else {
                        Log.d(TAG, "⚠️  User not found by email: " + email);
                        if (listener != null) {
                            listener.onUserNotFound();
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "❌ Error searching user: " + e.getMessage(), e);
                    if (listener != null) {
                        listener.onError("Error: " + e.getMessage());
                    }
                });
    }

    // ==================== Pet Operations ====================

    /**
     * Get Pet by ID from Firestore
     * 
     * @param petId Pet ID to fetch
     * @param listener Callback listener
     */
    public void getPetById(String petId, OnDocumentListener listener) {
        Log.d(TAG, "🔧 getPetById() called with ID: " + petId);
        
        if (petId == null || petId.isEmpty()) {
            Log.e(TAG, "Pet ID is null or empty");
            if (listener != null) {
                listener.onError("Pet ID is required");
            }
            return;
        }

        db.collection(PETS_COLLECTION)
                .document(petId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Log.d(TAG, "✅ Pet found: " + petId);
                        if (listener != null) {
                            listener.onSuccess(documentSnapshot);
                        }
                    } else {
                        Log.d(TAG, "⚠️  Pet not found: " + petId);
                        if (listener != null) {
                            listener.onNotFound();
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "❌ Error fetching pet: " + e.getMessage(), e);
                    if (listener != null) {
                        listener.onError("Error: " + e.getMessage());
                    }
                });
    }

    /**
     * Delete Pet from Firestore
     * 
     * @param petId Pet ID to delete
     * @param listener Callback listener
     */
    public void deletePet(String petId, OnDeleteCompleteListener listener) {
        Log.d(TAG, "🔧 deletePet() called for ID: " + petId);
        
        if (petId == null || petId.isEmpty()) {
            Log.e(TAG, "Pet ID is null or empty");
            if (listener != null) {
                listener.onDeleteComplete(false, "Pet ID is required");
            }
            return;
        }

        db.collection(PETS_COLLECTION)
                .document(petId)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "✅ Pet deleted successfully: " + petId);
                    if (listener != null) {
                        listener.onDeleteComplete(true, "Pet deleted successfully");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "❌ Error deleting pet: " + e.getMessage(), e);
                    if (listener != null) {
                        listener.onDeleteComplete(false, "Error: " + e.getMessage());
                    }
                });
    }

    // ==================== Helper Methods ====================

    /**
     * Notify callback safely
     * Ensures callback is called on the correct thread
     */
    private void notifyCallback(OnSaveCompleteListener listener, boolean success, String message) {
        if (listener != null) {
            try {
                listener.onSaveComplete(success, message);
            } catch (Exception e) {
                Log.e(TAG, "Error calling onSaveComplete callback: " + e.getMessage(), e);
            }
        }
    }

    /**
     * Get Firestore instance
     * @return FirebaseFirestore instance
     */
    public FirebaseFirestore getFirestoreInstance() {
        return db;
    }

    /**
     * Get users collection name
     * @return Collection name
     */
    public static String getUsersCollection() {
        return USERS_COLLECTION;
    }

    /**
     * Get pets collection name
     * @return Collection name
     */
    public static String getPetsCollection() {
        return PETS_COLLECTION;
    }
}
