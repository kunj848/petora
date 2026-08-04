package com.example.pet.petai.model;

import com.google.gson.annotations.SerializedName;

public class PetResponse {

    @SerializedName("classification")
    private Classification classification;

    @SerializedName("diet_protocol")
    private DietProtocol dietProtocol;

    @SerializedName("veterinary_precautions")
    private String veterinaryPrecautions;

    // Nested class for classification
    public static class Classification {
        @SerializedName("top_label")
        private String topLabel;

        @SerializedName("general_category")
        private String generalCategory;

        @SerializedName("confidence")
        private String confidence;

        public Classification() {}

        public String getTopLabel() {
            return topLabel != null ? topLabel : "Unknown";
        }

        public void setTopLabel(String topLabel) {
            this.topLabel = topLabel;
        }

        public String getGeneralCategory() {
            return generalCategory != null ? generalCategory : "Unknown";
        }

        public void setGeneralCategory(String generalCategory) {
            this.generalCategory = generalCategory;
        }

        public String getConfidence() {
            return confidence != null ? confidence : "0%";
        }

        public void setConfidence(String confidence) {
            this.confidence = confidence;
        }
    }

    // Nested class for diet protocol
    public static class DietProtocol {
        @SerializedName("breakfast")
        private String breakfast;

        @SerializedName("lunch")
        private String lunch;

        @SerializedName("dinner")
        private String dinner;

        public DietProtocol() {}

        public String getBreakfast() {
            return breakfast != null ? breakfast : "No data available";
        }

        public void setBreakfast(String breakfast) {
            this.breakfast = breakfast;
        }

        public String getLunch() {
            return lunch != null ? lunch : "No data available";
        }

        public void setLunch(String lunch) {
            this.lunch = lunch;
        }

        public String getDinner() {
            return dinner != null ? dinner : "No data available";
        }

        public void setDinner(String dinner) {
            this.dinner = dinner;
        }
    }

    // Main class getters/setters
    public PetResponse() {}

    public Classification getClassification() {
        return classification != null ? classification : new Classification();
    }

    public void setClassification(Classification classification) {
        this.classification = classification;
    }

    public DietProtocol getDietProtocol() {
        return dietProtocol != null ? dietProtocol : new DietProtocol();
    }

    public void setDietProtocol(DietProtocol dietProtocol) {
        this.dietProtocol = dietProtocol;
    }

    public String getVeterinaryPrecautions() {
        return veterinaryPrecautions != null ? veterinaryPrecautions : "No precautions available";
    }

    public void setVeterinaryPrecautions(String veterinaryPrecautions) {
        this.veterinaryPrecautions = veterinaryPrecautions;
    }
}

