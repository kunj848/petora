package com.example.pet.models;

import com.google.firebase.firestore.IgnoreExtraProperties;
import java.io.Serializable;

/**
 * AIFoodSuggestion Model - Stores AI-generated food suggestions
 *
 * Firestore Collection: ai_food_suggestions
 *
 * Structure:
 * {
 *   "suggestionId": "AUTO_ID",
 *   "shelterId": "SHELTER_ID",
 *   "imageUrl": "https://...",
 *   "imageBase64": "base64_encoded_image",
 *   "voiceInput": "My dog is 2 years old Labrador",
 *   "suggestion": "Recommended Food: High Protein Diet (Chicken, Pedigree)",
 *   "breed": "Labrador",
 *   "estimatedAge": "2 years",
 *   "healthNotes": "No specific allergies detected",
 *   "timestamp": 123456789,
 *   "isSaved": true
 * }
 */
@IgnoreExtraProperties
public class AIFoodSuggestion implements Serializable {

    private String suggestionId;
    private String shelterId;
    private String imageUrl;
    private String imageBase64;
    private String voiceInput;
    private String suggestion;
    private String breed;
    private String estimatedAge;
    private String healthNotes;
    private long timestamp;
    private boolean isSaved;

    // Required for Firestore deserialization
    public AIFoodSuggestion() {
        this.timestamp = System.currentTimeMillis();
        this.isSaved = false;
    }

    // Constructor with AI suggestion
    public AIFoodSuggestion(String shelterId, String suggestion) {
        this.shelterId = shelterId;
        this.suggestion = suggestion;
        this.timestamp = System.currentTimeMillis();
        this.isSaved = false;
    }

    // Full constructor
    public AIFoodSuggestion(String shelterId, String imageUrl, String voiceInput,
                           String suggestion, String breed, String estimatedAge,
                           String healthNotes) {
        this.shelterId = shelterId;
        this.imageUrl = imageUrl;
        this.voiceInput = voiceInput;
        this.suggestion = suggestion;
        this.breed = breed;
        this.estimatedAge = estimatedAge;
        this.healthNotes = healthNotes;
        this.timestamp = System.currentTimeMillis();
        this.isSaved = false;
    }

    // ==================== Getters ====================
    public String getSuggestionId() { return suggestionId; }
    public String getShelterId() { return shelterId; }
    public String getImageUrl() { return imageUrl; }
    public String getImageBase64() { return imageBase64; }
    public String getVoiceInput() { return voiceInput; }
    public String getSuggestion() { return suggestion; }
    public String getBreed() { return breed; }
    public String getEstimatedAge() { return estimatedAge; }
    public String getHealthNotes() { return healthNotes; }
    public long getTimestamp() { return timestamp; }
    public boolean isSaved() { return isSaved; }

    // ==================== Setters ====================
    public void setSuggestionId(String suggestionId) { this.suggestionId = suggestionId; }
    public void setShelterId(String shelterId) { this.shelterId = shelterId; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public void setImageBase64(String imageBase64) { this.imageBase64 = imageBase64; }
    public void setVoiceInput(String voiceInput) { this.voiceInput = voiceInput; }
    public void setSuggestion(String suggestion) { this.suggestion = suggestion; }
    public void setBreed(String breed) { this.breed = breed; }
    public void setEstimatedAge(String estimatedAge) { this.estimatedAge = estimatedAge; }
    public void setHealthNotes(String healthNotes) { this.healthNotes = healthNotes; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    public void setSaved(boolean saved) { this.isSaved = saved; }

    @Override
    public String toString() {
        return "AIFoodSuggestion{" +
                "suggestionId='" + suggestionId + '\'' +
                ", shelterId='" + shelterId + '\'' +
                ", suggestion='" + suggestion + '\'' +
                ", breed='" + breed + '\'' +
                ", estimatedAge='" + estimatedAge + '\'' +
                ", timestamp=" + timestamp +
                ", isSaved=" + isSaved +
                '}';
    }
}

