package com.example.pet.models;

import java.util.List;

public class AdoptionRequestModel {
    private String requestId;
    private String userId;
    private String petId;
    private String petName;
    private List<String> petIds;
    private String petNames; 
    private String status;
    private long timestamp;
    private String fees;
    private String imageUrl;
    private String shelterId;     // ✅ PET OWNER SHELTER ID
    private String shelterEmail;  // ✅ PET OWNER EMAIL

    public AdoptionRequestModel() {
        // Required for Firestore
    }

    public AdoptionRequestModel(List<String> petIds, String petNames, String status, long timestamp) {
        this.petIds = petIds;
        this.petNames = petNames;
        this.status = status;
        this.timestamp = timestamp;
    }

    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getPetId() { return petId; }
    public void setPetId(String petId) { this.petId = petId; }

    public String getPetName() { return petName; }
    public void setPetName(String petName) { this.petName = petName; }

    public List<String> getPetIds() { return petIds; }
    public void setPetIds(List<String> petIds) { this.petIds = petIds; }

    public String getPetNames() { return petNames; }
    public void setPetNames(String petNames) { this.petNames = petNames; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public String getFees() { return fees; }
    public void setFees(String fees) { this.fees = fees; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getShelterId() { return shelterId; }
    public void setShelterId(String shelterId) { this.shelterId = shelterId; }

    public String getShelterEmail() { return shelterEmail; }
    public void setShelterEmail(String shelterEmail) { this.shelterEmail = shelterEmail; }
}
