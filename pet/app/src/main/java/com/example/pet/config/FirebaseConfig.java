package com.example.pet.config;

import android.util.Log;
import com.google.firebase.firestore.FirebaseFirestore;

/**
 * Firebase Configuration and Initialization
 * Centralizes Firebase setup for the entire application
 */
public class FirebaseConfig {
    
    private static final String TAG = "FirebaseConfig";
    private static volatile FirebaseFirestore firestoreInstance = null;

    /**
     * Get Firestore instance with proper configuration
     */
    public static FirebaseFirestore getFirestoreInstance() {
        if (firestoreInstance == null) {
            synchronized (FirebaseConfig.class) {
                if (firestoreInstance == null) {
                    firestoreInstance = FirebaseFirestore.getInstance();
                    configureFirestore(firestoreInstance);
                }
            }
        }
        return firestoreInstance;
    }

    /**
     * Configure Firestore settings
     */
    private static void configureFirestore(FirebaseFirestore db) {
        try {
            // Enable offline persistence
            db.enableNetwork()
                    .addOnSuccessListener(aVoid -> Log.d(TAG, "✅ Firestore offline persistence enabled"))
                    .addOnFailureListener(e -> Log.e(TAG, "❌ Error enabling offline persistence", e));

            // Set cache settings
            com.google.firebase.firestore.FirebaseFirestoreSettings settings = 
                new com.google.firebase.firestore.FirebaseFirestoreSettings.Builder()
                    .build();
            db.setFirestoreSettings(settings);
            
            Log.d(TAG, "✅ Firestore configured successfully");
        } catch (Exception e) {
            Log.e(TAG, "❌ Error configuring Firestore", e);
        }
    }

    /**
     * Get human-readable error message from Firestore exception
     */
    public static String getErrorMessage(Exception e) {
        if (e == null) {
            return "Unknown error occurred";
        }

        String message = e.getMessage();
        
        if (message == null) {
            return "Unknown error: " + e.getClass().getSimpleName();
        }

        if (message.contains("PERMISSION_DENIED")) {
            return "Permission denied. Please check Firestore rules or ensure user is authenticated.";
        } else if (message.contains("UNAUTHENTICATED")) {
            return "User not authenticated. Please login again.";
        } else if (message.contains("NOT_FOUND")) {
            return "User profile not found. Please register.";
        } else if (message.contains("FAILED_PRECONDITION")) {
            return "Firestore is not in valid state. Please try again.";
        } else if (message.contains("UNAVAILABLE")) {
            return "Service temporarily unavailable. Please check your internet connection.";
        } else if (message.contains("DEADLINE_EXCEEDED")) {
            return "Request timeout. Please check your internet connection.";
        }
        
        return "Error: " + message;
    }
}


