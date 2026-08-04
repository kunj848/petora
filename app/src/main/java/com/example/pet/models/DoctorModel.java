package com.example.pet.models;

/**
 * DoctorModel - Represents doctor data from Firestore 'Medical' collection
 */
public class DoctorModel {
    private String name;
    private String email;
    private String contact;

    public DoctorModel() {
        // Required for Firestore
    }

    public DoctorModel(String name, String email, String contact) {
        this.name = name;
        this.email = email;
        this.contact = contact;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
}
