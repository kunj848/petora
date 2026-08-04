package com.example.pet.helpers;

import android.app.Activity;
import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;

import com.example.pet.ClientDashboardActivity;
import com.example.pet.ShelterDashboardActivity;
import com.example.pet.models.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

/**
 * RoleDetectionHelper - Detects user role (Client vs Shelter) from multiple sources
 * 
 * ROLE DETECTION PRIORITY:
 * 1. Firebase Authentication + Firestore user document
 * 2. Parent Activity class name (fallback)
 * 3. Default to "client"
 */
public class RoleDetectionHelper {

    private static final String TAG = "RoleDetectionHelper";
    private static final FirebaseFirestore firestore = FirebaseFirestore.getInstance();
    private static final FirebaseAuth auth = FirebaseAuth.getInstance();

    /**
     * ✅ Detect user role from Firebase Firestore
     * 
     * @param callback Result callback with role
     */
    public static void detectUserRole(@NonNull RoleCallback callback) {
        Log.d(TAG, "🔍 Detecting user role from Firestore...");

        String uid = auth.getUid();
        if (uid == null) {
            Log.e(TAG, "❌ User not authenticated");
            callback.onRoleDetected("client"); // Default
            return;
        }

        firestore.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        User user = documentSnapshot.toObject(User.class);

                        if (user != null && user.getRole() != null) {
                            String role = user.getRole().toLowerCase();
                            Log.d(TAG, "✅ Role detected: " + role);
                            callback.onRoleDetected(role);
                            return;
                        }
                    }

                    Log.w(TAG, "⚠️ User document not found or role is null. Using default: client");
                    callback.onRoleDetected("client");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "❌ Firestore error: " + e.getMessage());
                    callback.onRoleDetected("client"); // Default on error
                });
    }

    /**
     * ✅ Detect user role from Activity class name (FALLBACK)
     * 
     * @param activity Current activity
     * @return "shelter" or "client"
     */
    public static String detectRoleFromActivity(@NonNull Activity activity) {
        String activityName = activity.getClass().getSimpleName();
        Log.d(TAG, "🔍 Detecting role from activity: " + activityName);

        if (activity instanceof ShelterDashboardActivity || activityName.contains("Shelter")) {
            Log.d(TAG, "✅ Role detected: shelter (from activity)");
            return "shelter";
        } else if (activity instanceof ClientDashboardActivity || activityName.contains("Client")) {
            Log.d(TAG, "✅ Role detected: client (from activity)");
            return "client";
        }

        Log.w(TAG, "⚠️ Role not detected from activity. Using default: client");
        return "client";
    }

    /**
     * ✅ Detect user role from Context
     * 
     * @param context Activity context
     * @return "shelter" or "client"
     */
    public static String detectRoleFromContext(@NonNull Context context) {
        if (context instanceof Activity) {
            return detectRoleFromActivity((Activity) context);
        }
        return "client"; // Default
    }

    /**
     * ✅ Get Shelter ID from Firestore
     * 
     * @param callback Result callback with shelter ID
     */
    public static void getShelterIdFromFirestore(@NonNull ShelterIdCallback callback) {
        Log.d(TAG, "🔍 Fetching shelter ID from Firestore...");

        String uid = auth.getUid();
        if (uid == null) {
            Log.e(TAG, "❌ User not authenticated");
            callback.onError("User not authenticated");
            return;
        }

        firestore.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        User user = documentSnapshot.toObject(User.class);

                        if (user != null && user.getShelterId() != null) {
                            String shelterId = user.getShelterId();
                            Log.d(TAG, "✅ Shelter ID found: " + shelterId);
                            callback.onShelterId(shelterId);
                            return;
                        }
                    }

                    Log.e(TAG, "❌ Shelter ID not found");
                    callback.onError("Shelter ID not found");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "❌ Firestore error: " + e.getMessage());
                    callback.onError("Database error");
                });
    }

    /**
     * Callback interface for role detection
     */
    public interface RoleCallback {
        void onRoleDetected(String role); // "client" or "shelter"
    }

    /**
     * Callback interface for shelter ID
     */
    public interface ShelterIdCallback {
        void onShelterId(String shelterId);
        void onError(String errorMessage);
    }
}

