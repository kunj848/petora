package com.example.pet.models;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.ServerTimestamp;
import java.io.Serializable;

public class AdoptionRequest implements Serializable {
    private String requestId;
    private String petId;
    private String petName;
    private String clientId;
    private String clientEmail;
    private String shelterId;
    private String status; // PENDING, APPROVED, REJECTED
    @ServerTimestamp
    private Timestamp timestamp;

    public AdoptionRequest() {
        // Required for Firestore
    }

    public AdoptionRequest(String requestId, String petId, String petName, String clientId, String clientEmail, String shelterId, String status) {
        this.requestId = requestId;
        this.petId = petId;
        this.petName = petName;
        this.clientId = clientId;
        this.clientEmail = clientEmail;
        this.shelterId = shelterId;
        this.status = status;
    }

    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }

    public String getPetId() { return petId; }
    public void setPetId(String petId) { this.petId = petId; }

    public String getPetName() { return petName; }
    public void setPetName(String petName) { this.petName = petName; }

    public String getClientId() { return clientId; }
    public void setClientId(String clientId) { this.clientId = clientId; }

    public String getClientEmail() { return clientEmail; }
    public void setClientEmail(String clientEmail) { this.clientEmail = clientEmail; }

    public String getShelterId() { return shelterId; }
    public void setShelterId(String shelterId) { this.shelterId = shelterId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Timestamp getTimestamp() { return timestamp; }
    public void setTimestamp(Timestamp timestamp) { this.timestamp = timestamp; }
}
