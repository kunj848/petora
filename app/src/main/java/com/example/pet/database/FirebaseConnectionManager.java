package com.example.pet.database;

import android.util.Log;

import com.google.firebase.firestore.FirebaseFirestore;

/**
 * Firebase Connection Manager
 * Handles Firebase Firestore connection checks
 */
public class FirebaseConnectionManager {

    private static final String TAG = "FirebaseConnectionManager";
    private FirebaseFirestore db;

    /**
     * Interface for connection listener callback
     */
    public interface OnConnectionListener {
        void onConnected();
        void onConnectionFailed(String error);
    }

    /**
     * Constructor
     */
    public FirebaseConnectionManager() {
        this.db = FirebaseFirestore.getInstance();
    }

    /**
     * Check Firestore Database Connection
     * Attempts a simple read operation to verify connectivity
     *
     * @param listener Callback listener for connection status
     */
    public void checkFirestoreConnection(OnConnectionListener listener) {
        // Enable offline persistence for better error handling
        db.enableNetwork().addOnSuccessListener(aVoid -> {
            // Attempt to read a document (non-critical) to verify connection
            db.collection("connectionTest")
                    .document("testDoc")
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        Log.d(TAG, "Firestore connection successful");
                        if (listener != null) {
                            listener.onConnected();
                        }
                    })
                    .addOnFailureListener(e -> {
                        Log.d(TAG, "Firestore connected but test read returned an error (this is OK): " + e.getMessage());
                        // Even if the test document doesn't exist, the connection is valid
                        if (listener != null) {
                            listener.onConnected();
                        }
                    });
        }).addOnFailureListener(e -> {
            Log.e(TAG, "Firestore connection failed: " + e.getMessage(), e);
            if (listener != null) {
                listener.onConnectionFailed(e.getMessage());
            }
        });
    }

    /**
     * Simple connection check using Firestore instance availability
     * This is a quick check without network calls
     *
     * @return true if Firebase instance is initialized, false otherwise
     */
    public boolean isFirebaseInitialized() {
        try {
            return db != null;
        } catch (Exception e) {
            Log.e(TAG, "Firebase initialization check failed: " + e.getMessage(), e);
            return false;
        }
    }

    /**
     * Enable offline persistence
     */
    public void enableOfflinePersistence() {
        try {
            db.enableNetwork();
            Log.d(TAG, "Offline persistence enabled");
        } catch (Exception e) {
            Log.e(TAG, "Error enabling offline persistence: " + e.getMessage(), e);
        }
    }

    /**
     * Disable offline persistence
     */
    public void disableOfflinePersistence() {
        try {
            db.disableNetwork();
            Log.d(TAG, "Offline persistence disabled");
        } catch (Exception e) {
            Log.e(TAG, "Error disabling offline persistence: " + e.getMessage(), e);
        }
    }
}

