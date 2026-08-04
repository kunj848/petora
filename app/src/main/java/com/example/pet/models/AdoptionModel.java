package com.example.pet.models;

import java.text.NumberFormat;
import java.util.Locale;

public class AdoptionModel {
    private String id;
    private String userId;
    private String petId;
    private String status;
    private String petName;
    private String breed;
    private String age;
    private String imageUrl;
    private long timestamp;
    private Object price; // Handle Long or String from Firestore

    public AdoptionModel() {
        // Required for Firestore
    }

    public AdoptionModel(String id, String userId, String petId, String status, String petName, String breed, String age, String imageUrl, long timestamp) {
        this.id = id;
        this.userId = userId;
        this.petId = petId;
        this.status = status;
        this.petName = petName;
        this.breed = breed;
        this.age = age;
        this.imageUrl = imageUrl;
        this.timestamp = timestamp;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getPetId() { return petId; }
    public void setPetId(String petId) { this.petId = petId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPetName() { return petName; }
    public void setPetName(String petName) { this.petName = petName; }

    public String getBreed() { return breed; }
    public void setBreed(String breed) { this.breed = breed; }

    public String getAge() { return age; }
    public void setAge(String age) { this.age = age; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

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
        if (p == 0 && (price == null || String.valueOf(price).isEmpty())) return "₹--";
        return "₹" + NumberFormat.getNumberInstance(new Locale("en", "IN")).format(p);
    }
}
