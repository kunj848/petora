package com.example.pet.data.repository;

import com.example.pet.data.model.AdoptionRequest;
import java.util.List;

/**
 * Repository interface for Adoption Request operations.
 */
public interface AdoptionRepository {
    void submitRequest(AdoptionRequest request, DataCallback<String> callback);
    void getRequestsByUser(String userId, DataCallback<List<AdoptionRequest>> callback);
    void getRequestsByShelter(String shelterId, DataCallback<List<AdoptionRequest>> callback);
    void updateRequestStatus(String requestId, String status, DataCallback<Void> callback);
}
