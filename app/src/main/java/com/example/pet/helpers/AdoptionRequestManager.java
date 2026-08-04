package com.example.pet.helpers;

import android.util.Log;

import androidx.annotation.NonNull;

import com.example.pet.models.AdoptionRequest;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.HashMap;
import java.util.Map;

/**
 * AdoptionRequestManager - Production-ready manager for adoption requests
 * Handles all Firestore operations for adoption requests
 */
public class AdoptionRequestManager {

    private static final String TAG = "AdoptionRequestManager";
    private static final String COLLECTION_ADOPTION_REQUESTS = "AdoptionRequests";
    private static final String FIELD_STATUS = "status";
    private static final String FIELD_TIMESTAMP = "timestamp";
    private static final String FIELD_SHELTER_ID = "shelterId";
    private static final String FIELD_PET_ID = "petId";
    private static final String FIELD_CLIENT_ID = "clientId";

    // Status constants
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_APPROVED = "APPROVED";
    public static final String STATUS_REJECTED = "REJECTED";

    private FirebaseFirestore db;

    public AdoptionRequestManager() {
        this.db = FirebaseFirestore.getInstance();
    }

    public AdoptionRequestManager(FirebaseFirestore db) {
        this.db = db;
    }

    /**
     * Check if user has an existing adoption request for a pet
     */
    public void checkExistingRequest(String clientId, String petId, OnCompleteListener<QuerySnapshot> listener) {
        db.collection(COLLECTION_ADOPTION_REQUESTS)
                .whereEqualTo(FIELD_CLIENT_ID, clientId)
                .whereEqualTo(FIELD_PET_ID, petId)
                .limit(1)
                .get()
                .addOnCompleteListener(listener);
    }

    /**
     * Create a new adoption request
     */
    public void createAdoptionRequest(String petId, String petName, String clientId, String clientEmail,
                                     String shelterId, OnCompleteListener<String> listener) {
        if (clientId == null || clientId.isEmpty() || petId == null || petId.isEmpty() ||
                shelterId == null || shelterId.isEmpty()) {
            Log.e(TAG, "Invalid parameters for adoption request");
            return;
        }

        // Generate a new document ID
        String requestId = db.collection(COLLECTION_ADOPTION_REQUESTS).document().getId();

        AdoptionRequest adoptionRequest = new AdoptionRequest(
                requestId,
                petId,
                petName,
                clientId,
                clientEmail,
                shelterId,
                STATUS_PENDING
        );

        db.collection(COLLECTION_ADOPTION_REQUESTS)
                .document(requestId)
                .set(adoptionRequest)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Adoption request created successfully with ID: " + requestId);
                    if (listener != null) {
                        listener.onComplete(Tasks.forResult(requestId));
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error creating adoption request: ", e);
                });
    }

    /**
     * Get adoption request status for client
     */
    public void getClientRequestStatus(String clientId, String petId, OnCompleteListener<AdoptionRequest> listener) {
        db.collection(COLLECTION_ADOPTION_REQUESTS)
                .whereEqualTo(FIELD_CLIENT_ID, clientId)
                .whereEqualTo(FIELD_PET_ID, petId)
                .limit(1)
                .get()
                .addOnSuccessListener(queryDocumentSnapshot -> {
                    if (!queryDocumentSnapshot.isEmpty()) {
                        DocumentSnapshot doc = queryDocumentSnapshot.getDocuments().get(0);
                        AdoptionRequest request = doc.toObject(AdoptionRequest.class);
                        if (request != null) {
                            request.setRequestId(doc.getId());
                        }
                        listener.onComplete(Tasks.forResult(request));
                    } else {
                        listener.onComplete(Tasks.forResult(null));
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error fetching client request status: ", e);
                    listener.onComplete(Tasks.forException(e));
                });
    }

    /**
     * Get all adoption requests for a shelter
     */
    public void getShelterRequests(String shelterId, OnCompleteListener<QuerySnapshot> listener) {
        if (shelterId == null || shelterId.isEmpty()) {
            Log.e(TAG, "Invalid shelterId");
            return;
        }

        db.collection(COLLECTION_ADOPTION_REQUESTS)
                .whereEqualTo(FIELD_SHELTER_ID, shelterId)
                .orderBy(FIELD_TIMESTAMP, Query.Direction.DESCENDING)
                .get()
                .addOnCompleteListener(listener);
    }

    /**
     * Update adoption request status
     */
    public void updateRequestStatus(String requestId, String newStatus, OnCompleteListener<Void> listener) {
        if (requestId == null || requestId.isEmpty() || newStatus == null || newStatus.isEmpty()) {
            Log.e(TAG, "Invalid requestId or status");
            return;
        }

        Map<String, Object> updates = new HashMap<>();
        updates.put(FIELD_STATUS, newStatus);

        db.collection(COLLECTION_ADOPTION_REQUESTS)
                .document(requestId)
                .update(updates)
                .addOnCompleteListener(listener);
    }

    /**
     * Get request details by ID
     */
    public void getRequestById(String requestId, OnCompleteListener<AdoptionRequest> listener) {
        if (requestId == null || requestId.isEmpty()) {
            Log.e(TAG, "Invalid requestId");
            return;
        }

        db.collection(COLLECTION_ADOPTION_REQUESTS)
                .document(requestId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        AdoptionRequest request = documentSnapshot.toObject(AdoptionRequest.class);
                        if (request != null) {
                            request.setRequestId(documentSnapshot.getId());
                        }
                        listener.onComplete(Tasks.forResult(request));
                    } else {
                        listener.onComplete(Tasks.forResult(null));
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error fetching request details: ", e);
                    listener.onComplete(Tasks.forException(e));
                });
    }

    /**
     * Reject and delete adoption request
     */
    public void rejectRequest(String requestId, OnCompleteListener<Void> listener) {
        updateRequestStatus(requestId, STATUS_REJECTED, listener);
    }

    /**
     * Approve adoption request
     */
    public void approveRequest(String requestId, OnCompleteListener<Void> listener) {
        updateRequestStatus(requestId, STATUS_APPROVED, listener);
    }
}
