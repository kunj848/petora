package com.example.pet.models;

import java.io.Serializable;
import java.text.DecimalFormat;
import com.google.firebase.firestore.PropertyName;

public class PetModel implements Serializable {
    private String petId;
    private String name;
    private String breed;
    private String age;
    private String imageBase64;
    private String imageUrl;
    private String color;
    private String type;
    
    // New fields
    private String behaviourWithKids;
    private String contactNumber;
    private String description;
    private String emailAddress;
    
    private String gender;
    private String location;
    private String medicalHistory;
    private String ownerType;
    private String personality;
    private String shelterEmail;
    private String shelterName;
    private String shelterId;
    private String size;
    private String vaccinationStatus;
    
    // Fees field - Primary (stored as String in Firestore)
    private String Fees;
    
    // Price field - For backward compatibility
    private Object price;

    public PetModel() {
        // Required for Firestore
    }

    public String getPetId() { return petId; }
    public void setPetId(String petId) { this.petId = petId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getBreed() { return breed; }
    public void setBreed(String breed) { this.breed = breed; }

    public String getAge() { return age; }
    public void setAge(String age) { this.age = age; }

    public String getImageBase64() { return imageBase64; }
    public void setImageBase64(String imageBase64) { this.imageBase64 = imageBase64; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getBehaviourWithKids() { return behaviourWithKids; }
    public void setBehaviourWithKids(String behaviourWithKids) { this.behaviourWithKids = behaviourWithKids; }

    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getEmailAddress() { return emailAddress; }
    public void setEmailAddress(String emailAddress) { this.emailAddress = emailAddress; }



    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getMedicalHistory() { return medicalHistory; }
    public void setMedicalHistory(String medicalHistory) { this.medicalHistory = medicalHistory; }

    public String getOwnerType() { return ownerType; }
    public void setOwnerType(String ownerType) { this.ownerType = ownerType; }

    public String getPersonality() { return personality; }
    public void setPersonality(String personality) { this.personality = personality; }

    public String getShelterEmail() { return shelterEmail; }
    public void setShelterEmail(String shelterEmail) { this.shelterEmail = shelterEmail; }

    public String getShelterName() { return shelterName; }
    public void setShelterName(String shelterName) { this.shelterName = shelterName; }

    public String getShelterId() { return shelterId; }
    public void setShelterId(String shelterId) { this.shelterId = shelterId; }

    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }

    public String getVaccinationStatus() { return vaccinationStatus; }
    public void setVaccinationStatus(String vaccinationStatus) { this.vaccinationStatus = vaccinationStatus; }

    // Fees field getters and setters
    public String getFees() {
        return Fees;
    }

    public void setFees(String fees) {
        this.Fees = fees;
    }

    /**
     * Get formatted fees string with $ symbol and comma separators
     * Handles null and invalid values safely
     * @return Formatted fees string (e.g., "$100,250" or "$0")
     */
    public String getFormattedFees() {
        if (Fees == null || Fees.trim().isEmpty()) {
            return "$0";
        }

        try {
            // Remove any non-numeric characters except decimal point
            String cleanFees = Fees.replaceAll("[^0-9.]", "");

            if (cleanFees.isEmpty()) {
                return "$0";
            }

            long feesValue = Long.parseLong(cleanFees);

            // Format with comma separator
            DecimalFormat df = new DecimalFormat("#,##0");
            return "$" + df.format(feesValue);
        } catch (Exception e) {
            // If parsing fails, return as-is with $ prefix
            return "$" + Fees;
        }
    }

    /**
     * Parse Fees String field to double for calculations
     * @return Parsed double value, or 0.0 if null/invalid
     */
    public double getParsedFees() {
        if (Fees == null || Fees.trim().isEmpty()) {
            return 0.0;
        }

        try {
            String cleanFees = Fees.replaceAll("[^0-9.]", "");
            if (cleanFees.isEmpty()) return 0.0;
            return Double.parseDouble(cleanFees);
        } catch (Exception e) {
            return 0.0;
        }
    }

    public Object getPrice() { return price; }
    public void setPrice(Object price) { this.price = price; }

    /**
     * Parse price from "price" field (backward compatibility method)
     * For new code, use getParsedFees() instead
     */
    public double getParsedPrice() {

        if (price == null) return 0.0;

        try {
            if (price instanceof Long) {
                return ((Long) price).doubleValue();
            } else if (price instanceof Integer) {
                return ((Integer) price).doubleValue();
            } else if (price instanceof Double) {
                return (Double) price;
            } else if (price instanceof Float) {
                return ((Float) price).doubleValue();
            } else if (price instanceof String) {
                String priceStr = ((String) price).trim();
                if (priceStr.isEmpty()) return 0.0;
                String cleanPrice = priceStr.replaceAll("[^0-9.]", "");
                if (cleanPrice.isEmpty()) return 0.0;
                return Double.parseDouble(cleanPrice);
            } else {
                String priceStr = String.valueOf(price).trim();
                if (priceStr.isEmpty()) return 0.0;
                String cleanPrice = priceStr.replaceAll("[^0-9.]", "");
                if (cleanPrice.isEmpty()) return 0.0;
                return Double.parseDouble(cleanPrice);
            }
        } catch (NumberFormatException | NullPointerException e) {
            return 0.0;
        }
    }

    /**
     * Get formatted price string with proper formatting (e.g., $1,500.00)
     */
    public String getFormattedPrice() {
        double parsedPrice = getParsedPrice();
        if (parsedPrice == 0.0) return "$0";

        DecimalFormat df = new DecimalFormat("$#,##0.00");
        return df.format(parsedPrice);
    }

    /**
     * Get formatted price without decimal places (e.g., $1,500)
     */
    public String getFormattedPriceWholeNumber() {
        double parsedPrice = getParsedPrice();
        if (parsedPrice == 0.0) return "$0";

        DecimalFormat df = new DecimalFormat("$#,##0");
        return df.format(parsedPrice);
    }
}
