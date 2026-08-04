package com.example.pet.helpers;

import android.util.Log;

/**
 * AdoptionValidator - Validates adoption request data
 * Ensures all necessary fields are present before creating requests
 */
public class AdoptionValidator {

    private static final String TAG = "AdoptionValidator";

    /**
     * Validate adoption request data
     */
    public static boolean validateRequest(String clientId, String petId, String shelterId,
                                         String petName, String clientEmail) {
        if (clientId == null || clientId.trim().isEmpty()) {
            Log.e(TAG, "Client ID is empty");
            return false;
        }
        
        if (petId == null || petId.trim().isEmpty()) {
            Log.e(TAG, "Pet ID is empty");
            return false;
        }
        
        if (shelterId == null || shelterId.trim().isEmpty()) {
            Log.e(TAG, "Shelter ID is empty");
            return false;
        }
        
        if (petName == null || petName.trim().isEmpty()) {
            Log.e(TAG, "Pet name is empty");
            return false;
        }
        
        if (clientEmail == null || clientEmail.trim().isEmpty()) {
            Log.e(TAG, "Client email is empty");
            return false;
        }

        return true;
    }

    /**
     * Validate adoption form data
     */
    public static boolean validateAdoptionForm(String fullName, String phone, String address,
                                               String city, String state, String zipCode) {
        if (fullName == null || fullName.trim().isEmpty()) {
            Log.e(TAG, "Full name is required");
            return false;
        }

        if (phone == null || phone.trim().isEmpty() || phone.length() < 10) {
            Log.e(TAG, "Valid phone number is required");
            return false;
        }

        if (address == null || address.trim().isEmpty()) {
            Log.e(TAG, "Address is required");
            return false;
        }

        if (city == null || city.trim().isEmpty()) {
            Log.e(TAG, "City is required");
            return false;
        }

        if (state == null || state.trim().isEmpty()) {
            Log.e(TAG, "State is required");
            return false;
        }

        if (zipCode == null || zipCode.trim().isEmpty()) {
            Log.e(TAG, "Zip code is required");
            return false;
        }

        return true;
    }

    /**
     * Validate phone number format
     */
    public static boolean isValidPhone(String phone) {
        return phone != null && phone.replaceAll("[^0-9]", "").length() >= 10;
    }

    /**
     * Validate email format
     */
    public static boolean isValidEmail(String email) {
        return email != null && 
               email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }
}

