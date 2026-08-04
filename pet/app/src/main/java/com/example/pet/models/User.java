package com.example.pet.models;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.IgnoreExtraProperties;

/**
 * User Model Class - Production Ready
 * 
 * Represents a user in the Pet Adoption System.
 * Supports two roles: Client and Shelter.
 * 
 * This class is used for:
 * - Firestore serialization/deserialization
 * - User data management
 * - User profile storage
 */
@IgnoreExtraProperties
public class User {

    private static final String TAG = "User";

    // ==================== Required Fields ====================
    private String uid;
    private String name;
    private String email;
    private String phone;
    private String role;

    // ==================== Optional Fields ====================
    private String address;
    private String city;
    private String state;
    private String zipCode;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private String profileImageUrl;
    private boolean isActive;
    
    // ID Fields (Production Feature)
    private String shelterId;
    private String clientId;

    // ==================== Constructors ====================

    /**
     * Default constructor - REQUIRED by Firestore
     */
    public User() {
        this.role = "client";
        this.isActive = true;
        this.address = "";
        this.city = "";
        this.state = "";
        this.zipCode = "";
        this.profileImageUrl = "";
    }

    public User(String uid, String name, String email, String phone, String role) {
        this.uid = uid;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.role = role != null ? role : "client";
        this.isActive = true;
        this.address = "";
        this.city = "";
        this.state = "";
        this.zipCode = "";
        this.profileImageUrl = "";
    }

    public User(String uid, String name, String email, String phone, String role, Timestamp createdAt) {
        this.uid = uid;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.role = role != null ? role : "client";
        this.createdAt = createdAt;
        this.isActive = true;
        this.address = "";
        this.city = "";
        this.state = "";
        this.zipCode = "";
        this.profileImageUrl = "";
    }

    public User(String uid, String name, String email, String phone, String role, 
                String address, String city, String state, String zipCode, Timestamp createdAt) {
        this.uid = uid;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.role = role != null ? role : "shelter";
        this.address = address != null ? address : "";
        this.city = city != null ? city : "";
        this.state = state != null ? state : "";
        this.zipCode = zipCode != null ? zipCode : "";
        this.createdAt = createdAt;
        this.isActive = true;
        this.profileImageUrl = "";
    }

    // ==================== Getters ====================
    public String getUid() { return uid; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getRole() { return role; }
    public String getAddress() { return address; }
    public String getCity() { return city; }
    public String getState() { return state; }
    public String getZipCode() { return zipCode; }
    public Timestamp getCreatedAt() { return createdAt; }
    public Timestamp getUpdatedAt() { return updatedAt; }
    public String getProfileImageUrl() { return profileImageUrl; }
    public boolean isActive() { return isActive; }
    
    // ID Getters (No @Exclude annotation to ensure Firestore visibility)
    public String getShelterId() { return shelterId; }
    public String getClientId() { return clientId; }

    // ==================== Setters ====================
    public void setUid(String uid) { this.uid = uid; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setRole(String role) { this.role = role; }
    public void setAddress(String address) { this.address = address; }
    public void setCity(String city) { this.city = city; }
    public void setState(String state) { this.state = state; }
    public void setZipCode(String zipCode) { this.zipCode = zipCode; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
    public void setProfileImageUrl(String profileImageUrl) { this.profileImageUrl = profileImageUrl; }
    public void setActive(boolean active) { this.isActive = active; }
    
    // ID Setters
    public void setShelterId(String shelterId) { this.shelterId = shelterId; }
    public void setClientId(String clientId) { this.clientId = clientId; }

    // ==================== Utility Methods ====================
    @Exclude
    public boolean isShelter() { return "shelter".equalsIgnoreCase(role); }
    
    @Exclude
    public boolean isClient() { return "client".equalsIgnoreCase(role); }

    @Exclude
    public String getFullAddress() {
        StringBuilder builder = new StringBuilder();
        if (address != null && !address.isEmpty()) builder.append(address);
        if (city != null && !city.isEmpty()) {
            if (builder.length() > 0) builder.append(", ");
            builder.append(city);
        }
        if (state != null && !state.isEmpty()) {
            if (builder.length() > 0) builder.append(", ");
            builder.append(state);
        }
        if (zipCode != null && !zipCode.isEmpty()) {
            if (builder.length() > 0) builder.append(" ");
            builder.append(zipCode);
        }
        return builder.toString();
    }

    @Override
    public String toString() {
        return "User{" +
                "uid='" + uid + '\'' +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", role='" + role + '\'' +
                ", isActive=" + isActive +
                ", shelterId='" + shelterId + '\'' +
                ", clientId='" + clientId + '\'' +
                '}';
    }

    public boolean isValid() {
        return uid != null && !uid.isEmpty() && 
               name != null && !name.isEmpty() && 
               email != null && !email.isEmpty() && 
               role != null && !role.isEmpty();
    }
}
