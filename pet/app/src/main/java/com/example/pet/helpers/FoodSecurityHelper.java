package com.example.pet.helpers;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.pet.models.FoodModel;
import com.example.pet.models.PetModel;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

/**
 * FoodSecurityHelper - Validates pet ownership and food operations
 * 
 * SECURITY RULES:
 * ✅ Shelter can ONLY add food for pets they created (shelterId match)
 * ✅ Client can ONLY view food for pets they can see
 * ✅ Food must be linked to valid petId
 * ✅ Cross-shelter access is BLOCKED
 */
public class FoodSecurityHelper {

    private static final String TAG = "FoodSecurityHelper";
    private static final FirebaseFirestore firestore = FirebaseFirestore.getInstance();

    /**
     * ✅ Validate if current shelter owns the pet
     * 
     * @param petId         Pet's unique ID
     * @param currentShelterId Current shelter's ID
     * @param callback      Result callback
     */
    public static void validateShelterPetOwnership(
            @NonNull String petId,
            @NonNull String currentShelterId,
            @NonNull ValidationCallback callback) {

        Log.d(TAG, "🔍 Validating pet ownership...");
        Log.d(TAG, "   Pet ID: " + petId);
        Log.d(TAG, "   Shelter ID: " + currentShelterId);

        firestore.collection("pets")
                .document(petId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (!documentSnapshot.exists()) {
                        Log.e(TAG, "❌ Pet not found!");
                        callback.onValidationFailed("Pet not found");
                        return;
                    }

                    PetModel pet = documentSnapshot.toObject(PetModel.class);

                    if (pet == null) {
                        Log.e(TAG, "❌ Pet data is corrupted!");
                        callback.onValidationFailed("Pet data corrupted");
                        return;
                    }

                    String petShelterId = pet.getShelterId();

                    if (petShelterId == null || petShelterId.isEmpty()) {
                        Log.e(TAG, "❌ Pet has no shelter association!");
                        callback.onValidationFailed("Pet has no shelter");
                        return;
                    }

                    if (!petShelterId.equals(currentShelterId)) {
                        Log.e(TAG, "❌ AUTHORIZATION FAILED!");
                        Log.e(TAG, "   Pet Owner: " + petShelterId);
                        Log.e(TAG, "   Current Shelter: " + currentShelterId);
                        callback.onValidationFailed("You can only manage food for your own pets!");
                        return;
                    }

                    Log.d(TAG, "✅ Validation successful!");
                    Log.d(TAG, "   Pet: " + pet.getName());
                    Log.d(TAG, "   Shelter: " + petShelterId);
                    callback.onValidationSuccess(pet);

                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "❌ Firestore error: " + e.getMessage());
                    callback.onValidationFailed("Database error: " + e.getMessage());
                });
    }

    /**
     * ✅ Validate food data completeness
     */
    public static boolean validateFoodData(
            @Nullable String foodName,
            @Nullable String foodType,
            @Nullable String ageGroup,
            @Nullable String description,
            @Nullable String feedingTime) {

        if (foodName == null || foodName.trim().isEmpty()) {
            Log.e(TAG, "❌ Food name is empty");
            return false;
        }

        if (foodType == null || foodType.trim().isEmpty()) {
            Log.e(TAG, "❌ Food type is empty");
            return false;
        }

        if (ageGroup == null || ageGroup.trim().isEmpty()) {
            Log.e(TAG, "❌ Age group is empty");
            return false;
        }

        if (description == null || description.trim().isEmpty()) {
            Log.e(TAG, "❌ Description is empty");
            return false;
        }

        if (feedingTime == null || feedingTime.trim().isEmpty()) {
            Log.e(TAG, "❌ Feeding time is empty");
            return false;
        }

        Log.d(TAG, "✅ Food data validation successful");
        return true;
    }

    /**
     * ✅ Validate food model completeness
     */
    public static boolean validateFoodModel(@Nullable FoodModel food) {
        if (food == null) {
            Log.e(TAG, "❌ Food model is null");
            return false;
        }

        if (food.getPetId() == null || food.getPetId().isEmpty()) {
            Log.e(TAG, "❌ Food has no pet association");
            return false;
        }

        if (food.getShelterId() == null || food.getShelterId().isEmpty()) {
            Log.e(TAG, "❌ Food has no shelter association");
            return false;
        }

        return validateFoodData(
                food.getFoodName(),
                food.getFoodType(),
                food.getAgeGroup(),
                food.getDescription(),
                food.getFeedingTime()
        );
    }

    /**
     * Callback interface for validation results
     */
    public interface ValidationCallback {
        void onValidationSuccess(PetModel pet);
        void onValidationFailed(String errorMessage);
    }
}

