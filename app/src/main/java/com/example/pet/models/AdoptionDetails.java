package com.example.pet.models;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.ServerTimestamp;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * Production-Level AdoptionDetails Model
 * Collection: AdoptionDetails
 * Document ID: requestId
 * 
 * Stores comprehensive adopter information for adoption requests
 */
public class AdoptionDetails implements Serializable {
    // --- REQUEST REFERENCES ---
    private String requestId;
    private String userId;
    private String petId;
    
    // --- PERSONAL INFORMATION ---
    private String name;
    private String age;
    private String gender;
    private String phone;
    private String email;
    
    // --- ADDRESS DETAILS ---
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String state;
    private String pincode;
    private String country;
    
    // --- OCCUPATION & LIFESTYLE ---
    private String occupation;
    private String workSchedule;
    private String householdType;
    private boolean livesAlone;
    private String familyMembers;
    
    // --- PET EXPERIENCE ---
    private boolean ownedPetBefore;
    private String previousPetType;
    private String experienceLevel;
    private boolean hasCurrentPets;
    
    // --- HOME ENVIRONMENT ---
    private boolean enoughSpace;
    private boolean petFriendlyHome;
    
    // --- PAYMENT INFORMATION ---
    private String paymentStatus;      // PENDING, COMPLETED
    private String paymentMethod;      // UPI (QR only)
    private String upiId;
    private String petFees;
    
    @ServerTimestamp
    private Timestamp timestamp;

    // --- CONSTRUCTORS ---
    public AdoptionDetails() {
        // Required for Firestore deserialization
    }

    public AdoptionDetails(String requestId, String userId, String petId) {
        this.requestId = requestId;
        this.userId = userId;
        this.petId = petId;
        this.paymentStatus = "PENDING";
        this.paymentMethod = "UPI";
        this.country = "India";
    }

    // --- CONVERSION TO MAP FOR FIRESTORE ---
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        
        // Request references
        map.put("requestId", requestId);
        map.put("userId", userId);
        map.put("petId", petId);
        
        // Personal information
        map.put("name", name);
        map.put("age", age);
        map.put("gender", gender);
        map.put("phone", phone);
        map.put("email", email);
        
        // Address details
        map.put("addressLine1", addressLine1);
        map.put("addressLine2", addressLine2);
        map.put("city", city);
        map.put("state", state);
        map.put("pincode", pincode);
        map.put("country", country);
        
        // Occupation & lifestyle
        map.put("occupation", occupation);
        map.put("workSchedule", workSchedule);
        map.put("householdType", householdType);
        map.put("livesAlone", livesAlone);
        map.put("familyMembers", familyMembers);
        
        // Pet experience
        map.put("ownedPetBefore", ownedPetBefore);
        map.put("previousPetType", previousPetType);
        map.put("experienceLevel", experienceLevel);
        map.put("hasCurrentPets", hasCurrentPets);
        
        // Home environment
        map.put("enoughSpace", enoughSpace);
        map.put("petFriendlyHome", petFriendlyHome);
        
        // Payment information
        map.put("paymentStatus", paymentStatus);
        map.put("paymentMethod", paymentMethod);
        map.put("upiId", upiId);
        map.put("petFees", petFees);
        
        return map;
    }

    // --- GETTERS AND SETTERS ---
    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getPetId() { return petId; }
    public void setPetId(String petId) { this.petId = petId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAge() { return age; }
    public void setAge(String age) { this.age = age; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddressLine1() { return addressLine1; }
    public void setAddressLine1(String addressLine1) { this.addressLine1 = addressLine1; }

    public String getAddressLine2() { return addressLine2; }
    public void setAddressLine2(String addressLine2) { this.addressLine2 = addressLine2; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public String getOccupation() { return occupation; }
    public void setOccupation(String occupation) { this.occupation = occupation; }

    public String getWorkSchedule() { return workSchedule; }
    public void setWorkSchedule(String workSchedule) { this.workSchedule = workSchedule; }

    public String getHouseholdType() { return householdType; }
    public void setHouseholdType(String householdType) { this.householdType = householdType; }

    public boolean isLivesAlone() { return livesAlone; }
    public void setLivesAlone(boolean livesAlone) { this.livesAlone = livesAlone; }

    public String getFamilyMembers() { return familyMembers; }
    public void setFamilyMembers(String familyMembers) { this.familyMembers = familyMembers; }

    public boolean isOwnedPetBefore() { return ownedPetBefore; }
    public void setOwnedPetBefore(boolean ownedPetBefore) { this.ownedPetBefore = ownedPetBefore; }

    public String getPreviousPetType() { return previousPetType; }
    public void setPreviousPetType(String previousPetType) { this.previousPetType = previousPetType; }

    public String getExperienceLevel() { return experienceLevel; }
    public void setExperienceLevel(String experienceLevel) { this.experienceLevel = experienceLevel; }

    public boolean isHasCurrentPets() { return hasCurrentPets; }
    public void setHasCurrentPets(boolean hasCurrentPets) { this.hasCurrentPets = hasCurrentPets; }

    public boolean isEnoughSpace() { return enoughSpace; }
    public void setEnoughSpace(boolean enoughSpace) { this.enoughSpace = enoughSpace; }

    public boolean isPetFriendlyHome() { return petFriendlyHome; }
    public void setPetFriendlyHome(boolean petFriendlyHome) { this.petFriendlyHome = petFriendlyHome; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getUpiId() { return upiId; }
    public void setUpiId(String upiId) { this.upiId = upiId; }

    public String getPetFees() { return petFees; }
    public void setPetFees(String petFees) { this.petFees = petFees; }

    public Timestamp getTimestamp() { return timestamp; }
    public void setTimestamp(Timestamp timestamp) { this.timestamp = timestamp; }
}

