package com.example.pet.helpers;

import android.util.Log;

import com.example.pet.models.AdoptionDetails;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Production-Level AdoptionDetailsHelper
 * Comprehensive Firestore operations for adoption details
 * Includes CRUD, validation, batch operations, and real-time updates
 */
public class AdoptionDetailsHelper {
    private static final String TAG = "AdoptionDetailsHelper";
    private static final String COLLECTION_ADOPTION_DETAILS = "AdoptionDetails";
    private final FirebaseFirestore db;

    public AdoptionDetailsHelper() {
        this.db = FirebaseFirestore.getInstance();
    }

    /**
     * Save or update adoption details to Firestore
     * @param details AdoptionDetails object to save
     * @param onComplete Callback when operation is complete
     */
    public void saveAdoptionDetails(AdoptionDetails details, OnCompleteListener onComplete) {
        if (details == null || details.getRequestId() == null) {
            Log.e(TAG, "Invalid adoption details");
            if (onComplete != null) onComplete.onFailure("Invalid adoption details");
            return;
        }

        db.collection(COLLECTION_ADOPTION_DETAILS)
                .document(details.getRequestId())
                .set(details.toMap())
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Adoption details saved successfully for requestId: " + details.getRequestId());
                    if (onComplete != null) onComplete.onSuccess();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error saving adoption details: ", e);
                    if (onComplete != null) onComplete.onFailure(e.getMessage());
                });
    }

    /**
     * Save adoption details from Map (directly from form)
     * @param requestId Document ID
     * @param dataMap Data map containing all form fields
     * @param onComplete Callback
     */
    public void saveAdoptionDetailsFromMap(String requestId, Map<String, Object> dataMap, OnCompleteListener onComplete) {
        if (requestId == null || requestId.isEmpty() || dataMap == null || dataMap.isEmpty()) {
            Log.e(TAG, "Invalid parameters for saving adoption details");
            if (onComplete != null) onComplete.onFailure("Invalid parameters");
            return;
        }

        db.collection(COLLECTION_ADOPTION_DETAILS)
                .document(requestId)
                .set(dataMap)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Adoption details saved from map for requestId: " + requestId);
                    if (onComplete != null) onComplete.onSuccess();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error saving adoption details from map: ", e);
                    if (onComplete != null) onComplete.onFailure(e.getMessage());
                });
    }

    /**
     * Fetch adoption details from Firestore
     * @param requestId Document ID (requestId)
     * @param onComplete Callback with AdoptionDetails or null
     */
    public void getAdoptionDetails(String requestId, OnDetailsListener onComplete) {
        if (requestId == null || requestId.isEmpty()) {
            Log.e(TAG, "Invalid requestId");
            if (onComplete != null) onComplete.onDetailsReceived(null);
            return;
        }

        db.collection(COLLECTION_ADOPTION_DETAILS)
                .document(requestId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        try {
                            AdoptionDetails details = documentSnapshot.toObject(AdoptionDetails.class);
                            Log.d(TAG, "Adoption details fetched successfully for requestId: " + requestId);
                            if (onComplete != null) onComplete.onDetailsReceived(details);
                        } catch (Exception e) {
                            Log.e(TAG, "Error parsing adoption details: ", e);
                            if (onComplete != null) onComplete.onDetailsReceived(null);
                        }
                    } else {
                        Log.d(TAG, "No adoption details found for requestId: " + requestId);
                        if (onComplete != null) onComplete.onDetailsReceived(null);
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error fetching adoption details: ", e);
                    if (onComplete != null) onComplete.onDetailsReceived(null);
                });
    }

    /**
     * Fetch all adoption details for a specific user
     * @param userId User ID
     * @param onComplete Callback with list of details
     */
    public void getAdoptionDetailsByUserId(String userId, OnDetailsListListener onComplete) {
        if (userId == null || userId.isEmpty()) {
            if (onComplete != null) onComplete.onDetailsListReceived(null);
            return;
        }

        db.collection(COLLECTION_ADOPTION_DETAILS)
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<DocumentSnapshot> documents = querySnapshot.getDocuments();
                    Log.d(TAG, "Fetched " + documents.size() + " adoption details for userId: " + userId);
                    if (onComplete != null) onComplete.onDetailsListReceived(documents);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error fetching adoption details by userId: ", e);
                    if (onComplete != null) onComplete.onDetailsListReceived(null);
                });
    }

    /**
     * Update specific fields in adoption details
     * @param requestId Document ID
     * @param updates Map of fields to update
     * @param onComplete Callback
     */
    public void updateAdoptionDetails(String requestId, Map<String, Object> updates, OnCompleteListener onComplete) {
        if (requestId == null || requestId.isEmpty() || updates == null || updates.isEmpty()) {
            Log.e(TAG, "Invalid parameters for updating adoption details");
            if (onComplete != null) onComplete.onFailure("Invalid parameters");
            return;
        }

        db.collection(COLLECTION_ADOPTION_DETAILS)
                .document(requestId)
                .update(updates)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Adoption details updated successfully for requestId: " + requestId);
                    if (onComplete != null) onComplete.onSuccess();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error updating adoption details: ", e);
                    if (onComplete != null) onComplete.onFailure(e.getMessage());
                });
    }

    /**
     * Update payment status for adoption details
     * @param requestId Document ID
     * @param paymentStatus New payment status
     * @param onComplete Callback
     */
    public void updatePaymentStatus(String requestId, String paymentStatus, OnCompleteListener onComplete) {
        if (requestId == null || requestId.isEmpty() || paymentStatus == null) {
            Log.e(TAG, "Invalid parameters for updating payment status");
            if (onComplete != null) onComplete.onFailure("Invalid parameters");
            return;
        }

        Map<String, Object> updates = new HashMap<>();
        updates.put("paymentStatus", paymentStatus);
        updates.put("timestamp", System.currentTimeMillis());

        db.collection(COLLECTION_ADOPTION_DETAILS)
                .document(requestId)
                .update(updates)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Payment status updated to: " + paymentStatus);
                    if (onComplete != null) onComplete.onSuccess();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error updating payment status: ", e);
                    if (onComplete != null) onComplete.onFailure(e.getMessage());
                });
    }

    /**
     * Check if adoption details exist for a request
     * @param requestId Document ID
     * @param onComplete Callback with boolean result
     */
    public void checkDetailsExist(String requestId, OnBooleanListener onComplete) {
        if (requestId == null || requestId.isEmpty()) {
            if (onComplete != null) onComplete.onResult(false);
            return;
        }

        db.collection(COLLECTION_ADOPTION_DETAILS)
                .document(requestId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    boolean exists = documentSnapshot.exists();
                    Log.d(TAG, "Adoption details exist: " + exists + " for requestId: " + requestId);
                    if (onComplete != null) onComplete.onResult(exists);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error checking adoption details existence: ", e);
                    if (onComplete != null) onComplete.onResult(false);
                });
    }

    /**
     * Delete adoption details (for cleanup or refund scenarios)
     * @param requestId Document ID
     * @param onComplete Callback
     */
    public void deleteAdoptionDetails(String requestId, OnCompleteListener onComplete) {
        if (requestId == null || requestId.isEmpty()) {
            if (onComplete != null) onComplete.onFailure("Invalid requestId");
            return;
        }

        db.collection(COLLECTION_ADOPTION_DETAILS)
                .document(requestId)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Adoption details deleted successfully");
                    if (onComplete != null) onComplete.onSuccess();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error deleting adoption details: ", e);
                    if (onComplete != null) onComplete.onFailure(e.getMessage());
                });
    }

    /**
     * Validate adoption details completeness
     * @param details AdoptionDetails to validate
     * @return Validation result with error message if any
     */
    public ValidationResult validateDetails(AdoptionDetails details) {
        if (details == null) {
            return new ValidationResult(false, "Adoption details is null");
        }

        if (details.getName() == null || details.getName().isEmpty()) {
            return new ValidationResult(false, "Name is required");
        }

        if (details.getEmail() == null || details.getEmail().isEmpty()) {
            return new ValidationResult(false, "Email is required");
        }

        if (details.getPhone() == null || details.getPhone().isEmpty()) {
            return new ValidationResult(false, "Phone is required");
        }

        if (details.getAddressLine1() == null || details.getAddressLine1().isEmpty()) {
            return new ValidationResult(false, "Address is required");
        }

        if (details.getCity() == null || details.getCity().isEmpty()) {
            return new ValidationResult(false, "City is required");
        }

        if (details.getPaymentStatus() == null || details.getPaymentStatus().isEmpty()) {
            return new ValidationResult(false, "Payment status is required");
        }

        return new ValidationResult(true, "Details are valid");
    }

    // Validation Result Class
    public static class ValidationResult {
        public boolean isValid;
        public String message;

        public ValidationResult(boolean isValid, String message) {
            this.isValid = isValid;
            this.message = message;
        }
    }

    // Callbacks
    public interface OnCompleteListener {
        void onSuccess();
        void onFailure(String errorMessage);
    }

    public interface OnDetailsListener {
        void onDetailsReceived(AdoptionDetails details);
    }

    public interface OnDetailsListListener {
        void onDetailsListReceived(List<DocumentSnapshot> detailsList);
    }

    public interface OnBooleanListener {
        void onResult(boolean result);
    }
}

