package com.example.pet;

import android.content.Context;
import android.util.Log;

import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

/**
 * FirebaseConnectionManager - Manages Firebase connections and initialization
 * 
 * Handles:
 * - Firebase App initialization
 * - Firestore instance management
 * - Firebase Storage instance management
 * - Connection verification
 */
public class FirebaseConnectionManager {
    private static final String TAG = "FirebaseConnectionManager";
    private static FirebaseConnectionManager instance;
    
    private Context context;
    private FirebaseFirestore firestore;
    private FirebaseStorage storage;
    private StorageReference storageReference;

    private FirebaseConnectionManager(Context context) {
        this.context = context.getApplicationContext();
        initializeFirebase();
    }

    /**
     * Get singleton instance
     */
    public static synchronized FirebaseConnectionManager getInstance(Context context) {
        if (instance == null) {
            instance = new FirebaseConnectionManager(context);
        }
        return instance;
    }

    /**
     * Initialize Firebase
     */
    private void initializeFirebase() {
        try {
            // Initialize Firebase if not already initialized
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context);
                Log.d(TAG, "Firebase initialized");
            } else {
                Log.d(TAG, "Firebase already initialized");
            }

            // Get Firestore instance
            firestore = FirebaseFirestore.getInstance();
            Log.d(TAG, "Firestore instance obtained");

            // Get Storage instance
            storage = FirebaseStorage.getInstance();
            storageReference = storage.getReference();
            Log.d(TAG, "Firebase Storage instance obtained");

        } catch (Exception e) {
            Log.e(TAG, "Error initializing Firebase: " + e.getMessage(), e);
        }
    }

    /**
     * Get Firestore instance
     */
    public FirebaseFirestore getFirestore() {
        if (firestore == null) {
            firestore = FirebaseFirestore.getInstance();
        }
        return firestore;
    }

    /**
     * Get Firebase Storage instance
     */
    public FirebaseStorage getStorage() {
        if (storage == null) {
            storage = FirebaseStorage.getInstance();
        }
        return storage;
    }

    /**
     * Get Storage reference
     */
    public StorageReference getStorageReference() {
        if (storageReference == null) {
            storageReference = storage.getReference();
        }
        return storageReference;
    }

    /**
     * Get pets storage reference
     */
    public StorageReference getPetsStorageReference() {
        return getStorageReference().child("pets");
    }

    /**
     * Verify Firebase connection
     */
    public boolean verifyConnection() {
        try {
            firestore.collection("Pet_Details").limit(1).get()
                    .addOnSuccessListener(snapshot -> {
                        Log.d(TAG, "Firebase connection verified");
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Firebase connection failed: " + e.getMessage(), e);
                    });
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Connection verification error: " + e.getMessage(), e);
            return false;
        }
    }
}

