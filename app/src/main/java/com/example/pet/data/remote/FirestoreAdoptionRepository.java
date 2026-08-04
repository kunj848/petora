package com.example.pet.data.remote;

import com.example.pet.data.model.AdoptionRequest;
import com.example.pet.data.repository.AdoptionRepository;
import com.example.pet.data.repository.DataCallback;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * Firestore implementation of AdoptionRepository
 */
public class FirestoreAdoptionRepository implements AdoptionRepository {
    private final FirebaseFirestore db;
    private final CollectionReference requestsCollection;

    public FirestoreAdoptionRepository() {
        this.db = FirebaseFirestore.getInstance();
        this.requestsCollection = db.collection("AdoptionRequests");
    }

    @Override
    public void submitRequest(AdoptionRequest request, DataCallback<String> callback) {
        requestsCollection.add(request)
                .addOnSuccessListener(documentReference -> callback.onSuccess(documentReference.getId()))
                .addOnFailureListener(callback::onFailure);
    }

    @Override
    public void getRequestsByUser(String userId, DataCallback<List<AdoptionRequest>> callback) {
        requestsCollection.whereEqualTo("clientId", userId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<AdoptionRequest> requests = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        AdoptionRequest request = doc.toObject(AdoptionRequest.class);
                        request.setRequestId(doc.getId());
                        requests.add(request);
                    }
                    callback.onSuccess(requests);
                })
                .addOnFailureListener(callback::onFailure);
    }

    @Override
    public void getRequestsByShelter(String shelterId, DataCallback<List<AdoptionRequest>> callback) {
        requestsCollection.whereEqualTo("shelterId", shelterId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<AdoptionRequest> requests = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        AdoptionRequest request = doc.toObject(AdoptionRequest.class);
                        request.setRequestId(doc.getId());
                        requests.add(request);
                    }
                    callback.onSuccess(requests);
                })
                .addOnFailureListener(callback::onFailure);
    }

    @Override
    public void updateRequestStatus(String requestId, String status, DataCallback<Void> callback) {
        requestsCollection.document(requestId)
                .update("status", status)
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }
}
