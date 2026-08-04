package com.example.pet.models;

import com.google.firebase.Timestamp;

/**
 * Adoption Model
 */
public class Adoption {
    private String id;
    private String clientId;
    private String petId;
    private String petName;
    private String petImage;
    private Timestamp adoptionDate;
    private String status;
    private String notes;

    public Adoption() {
    }

    public Adoption(String clientId, String petId, String petName, String petImage, Timestamp adoptionDate, String status, String notes) {
        this.clientId = clientId;
        this.petId = petId;
        this.petName = petName;
        this.petImage = petImage;
        this.adoptionDate = adoptionDate;
        this.status = status;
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

    public String getPetImage() {
        return petImage;
    }

    public void setPetImage(String petImage) {
        this.petImage = petImage;
    }

    public Timestamp getAdoptionDate() {
        return adoptionDate;
    }

    public void setAdoptionDate(Timestamp adoptionDate) {
        this.adoptionDate = adoptionDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}

