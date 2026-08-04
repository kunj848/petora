package com.example.pet.models;

import com.google.firebase.Timestamp;

/**
 * Pet Request Model
 */
public class PetRequest {
    private String id;
    private String clientId;
    private String petId;
    private String petName;
    private String status;
    private Timestamp requestDate;
    private String notes;

    public PetRequest() {
    }

    public PetRequest(String clientId, String petId, String petName, String status, Timestamp requestDate, String notes) {
        this.clientId = clientId;
        this.petId = petId;
        this.petName = petName;
        this.status = status;
        this.requestDate = requestDate;
        this.notes = notes;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public String getPetId() {
        return petId;
    }

    public void setPetId(String petId) {
        this.petId = petId;
    }

    public String getPetName() {
        return petName;
    }

    public void setPetName(String petName) {
        this.petName = petName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(Timestamp requestDate) {
        this.requestDate = requestDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}

