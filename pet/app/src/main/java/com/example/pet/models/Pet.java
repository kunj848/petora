package com.example.pet.models;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.IgnoreExtraProperties;
import com.google.firebase.firestore.PropertyName;
import com.google.firebase.firestore.ServerTimestamp;
import java.io.Serializable;
import java.text.NumberFormat;
import java.util.Locale;

@IgnoreExtraProperties
public class Pet implements Serializable {
    private String petId;
    private String name;
    private String petName;
    private String type;
    private String species;
    private String breed;
    private String age;
    private String color;
    private String size;
    private String gender;
    private String location;
    private String description;
    private String imageUrl;
    private String imageBase64;
    
    @ServerTimestamp
    private Timestamp createdAt;
    private Timestamp timestamp;

    private String fees;
    private String ownerType;
    private String shelterName;
    private String shelterEmail;
    private String shelterId;
    private String contactNumber;
    private String emailAddress;
    private String behaviourWithKids;
    private String medicalHistory;
    private String personality;
    private String vaccinationStatus;
    private Object price; // Handle Long or String from Firestore

    public Pet() {}

    public String getPetId() { return petId; }
    public void setPetId(String petId) { this.petId = petId; }

    public String getName() { return name != null ? name : petName; }
    public void setName(String name) { this.name = name; }

    @PropertyName("petName")
    public String getPetName() { return petName != null ? petName : name; }
    @PropertyName("petName")
    public void setPetName(String petName) { this.petName = petName; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    
    public String getSpecies() { return species != null ? species : type; }
    public void setSpecies(String species) { this.species = species; }

    public String getBreed() { return breed; }
    public void setBreed(String breed) { this.breed = breed; }

    public String getAge() { return age; }
    public void setAge(String age) { this.age = age; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getImageBase64() { return imageBase64; }
    public void setImageBase64(String imageBase64) { this.imageBase64 = imageBase64; }

    public Timestamp getCreatedAt() { return createdAt != null ? createdAt : timestamp; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getTimestamp() { return timestamp != null ? timestamp : createdAt; }
    public void setTimestamp(Timestamp timestamp) { this.timestamp = timestamp; }

    public String getFees() { return fees; }
    public void setFees(String fees) { this.fees = fees; }

    public String getOwnerType() { return ownerType; }
    public void setOwnerType(String ownerType) { this.ownerType = ownerType; }

    public String getShelterName() { return shelterName; }
    public void setShelterName(String shelterName) { this.shelterName = shelterName; }

    public String getShelterEmail() { return shelterEmail; }
    public void setShelterEmail(String shelterEmail) { this.shelterEmail = shelterEmail; }

    public String getShelterId() { return shelterId; }
    public void setShelterId(String shelterId) { this.shelterId = shelterId; }

    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }

    public String getEmailAddress() { return emailAddress; }
    public void setEmailAddress(String emailAddress) { this.emailAddress = emailAddress; }

    public String getBehaviourWithKids() { return behaviourWithKids; }
    public void setBehaviourWithKids(String behaviourWithKids) { this.behaviourWithKids = behaviourWithKids; }

    public String getMedicalHistory() { return medicalHistory; }
    public void setMedicalHistory(String medicalHistory) { this.medicalHistory = medicalHistory; }

    public String getPersonality() { return personality; }
    public void setPersonality(String personality) { this.personality = personality; }

    public String getVaccinationStatus() { return vaccinationStatus; }
    public void setVaccinationStatus(String vaccinationStatus) { this.vaccinationStatus = vaccinationStatus; }

    public Object getPrice() { return price; }
    public void setPrice(Object price) { this.price = price; }

    // Safe parser for long price
    public long getParsedPrice() {
        if (price == null) return 0;
        try {
            if (price instanceof Long) return (Long) price;
            if (price instanceof Integer) return ((Integer) price).longValue();
            if (price instanceof Double) return ((Double) price).longValue();
            if (price instanceof String) {
                String clean = ((String) price).replaceAll("[^\\d]", "");
                return clean.isEmpty() ? 0 : Long.parseLong(clean);
            }
            return Long.parseLong(String.valueOf(price));
        } catch (Exception e) {
            return 0;
        }
    }

    // Formatted price for UI
    public String getFormattedPrice() {
        long p = getParsedPrice();
        if (p == 0) {
             if (price == null || String.valueOf(price).isEmpty()) return "₹--";
             return "FREE";
        }
        return "₹" + NumberFormat.getNumberInstance(new Locale("en", "IN")).format(p);
    }
}
