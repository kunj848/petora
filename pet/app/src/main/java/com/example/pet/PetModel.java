package com.example.pet;

import android.database.Cursor;
import java.io.Serializable;

public class PetModel implements Serializable {
    private String petId;
    private String petName, petAge, petType, breed, color, gender, size, location;
    private String personality, medicalHistory, adoptionFees, ownerType;
    private String contactName, contactInfo, shelterName, shelterEmail, shelterPhone, imageBase64, petImageUrl, shelterId;
    private boolean vaccinated, neutered, goodWithKids, goodWithPets;
    private Object timestamp;

    public PetModel() {} // Required for Firestore

    // Getters and Setters
    public String getPetId() { return petId; }
    public void setPetId(String petId) { this.petId = petId; }
    public String getPetName() { return petName; }
    public void setPetName(String petName) { this.petName = petName; }
    public String getPetAge() { return petAge; }
    public void setPetAge(String petAge) { this.petAge = petAge; }
    public String getPetType() { return petType; }
    public void setPetType(String petType) { this.petType = petType; }
    public String getBreed() { return breed; }
    public void setBreed(String breed) { this.breed = breed; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getPersonality() { return personality; }
    public void setPersonality(String personality) { this.personality = personality; }
    public String getMedicalHistory() { return medicalHistory; }
    public void setMedicalHistory(String medicalHistory) { this.medicalHistory = medicalHistory; }
    public String getAdoptionFees() { return adoptionFees; }
    public void setAdoptionFees(String adoptionFees) { this.adoptionFees = adoptionFees; }
    public String getOwnerType() { return ownerType; }
    public void setOwnerType(String ownerType) { this.ownerType = ownerType; }
    public String getContactName() { return contactName; }
    public void setContactName(String contactName) { this.contactName = contactName; }
    public String getContactInfo() { return contactInfo; }
    public void setContactInfo(String contactInfo) { this.contactInfo = contactInfo; }
    public String getShelterName() { return shelterName; }
    public void setShelterName(String shelterName) { this.shelterName = shelterName; }
    public String getShelterEmail() { return shelterEmail; }
    public void setShelterEmail(String shelterEmail) { this.shelterEmail = shelterEmail; }
    public String getShelterPhone() { return shelterPhone; }
    public void setShelterPhone(String shelterPhone) { this.shelterPhone = shelterPhone; }
    public String getImageBase64() { return imageBase64; }
    public void setImageBase64(String imageBase64) { this.imageBase64 = imageBase64; }
    public String getPetImageUrl() { return petImageUrl; }
    public void setPetImageUrl(String petImageUrl) { this.petImageUrl = petImageUrl; }
    public String getShelterId() { return shelterId; }
    public void setShelterId(String shelterId) { this.shelterId = shelterId; }
    public boolean isVaccinated() { return vaccinated; }
    public void setVaccinated(boolean vaccinated) { this.vaccinated = vaccinated; }
    public boolean isNeutered() { return neutered; }
    public void setNeutered(boolean neutered) { this.neutered = neutered; }
    public boolean isGoodWithKids() { return goodWithKids; }
    public void setGoodWithKids(boolean goodWithKids) { this.goodWithKids = goodWithKids; }
    public boolean isGoodWithPets() { return goodWithPets; }
    public void setGoodWithPets(boolean goodWithPets) { this.goodWithPets = goodWithPets; }
    public Object getTimestamp() { return timestamp; }
    public void setTimestamp(Object timestamp) { this.timestamp = timestamp; }

    public static PetModel fromCursor(Cursor cursor) {
        PetModel pet = new PetModel();
        try {
            int nameIdx = cursor.getColumnIndex("name");
            if (nameIdx != -1) pet.setPetName(cursor.getString(nameIdx));

            int speciesIdx = cursor.getColumnIndex("species");
            if (speciesIdx != -1) pet.setPetType(cursor.getString(speciesIdx));

            int breedIdx = cursor.getColumnIndex("breed");
            if (breedIdx != -1) pet.setBreed(cursor.getString(breedIdx));

            int colorIdx = cursor.getColumnIndex("color");
            if (colorIdx != -1) pet.setColor(cursor.getString(colorIdx));

            int genderIdx = cursor.getColumnIndex("gender");
            if (genderIdx != -1) pet.setGender(cursor.getString(genderIdx));

            int ageYearsIdx = cursor.getColumnIndex("ageYears");
            int ageMonthsIdx = cursor.getColumnIndex("ageMonths");
            StringBuilder age = new StringBuilder();
            if (ageYearsIdx != -1) age.append(cursor.getString(ageYearsIdx)).append("y ");
            if (ageMonthsIdx != -1) age.append(cursor.getString(ageMonthsIdx)).append("m");
            pet.setPetAge(age.toString().trim());

            int sizeIdx = cursor.getColumnIndex("size");
            if (sizeIdx != -1) pet.setSize(cursor.getString(sizeIdx));

            int locationIdx = cursor.getColumnIndex("location");
            if (locationIdx != -1) pet.setLocation(cursor.getString(locationIdx));

            int personalityIdx = cursor.getColumnIndex("personality");
            if (personalityIdx != -1) pet.setPersonality(cursor.getString(personalityIdx));

            int medicalIdx = cursor.getColumnIndex("medicalHistory");
            if (medicalIdx != -1) pet.setMedicalHistory(cursor.getString(medicalIdx));

            int feeIdx = cursor.getColumnIndex("fee");
            if (feeIdx != -1) pet.setAdoptionFees(cursor.getString(feeIdx));

            int ownerTypeIdx = cursor.getColumnIndex("ownerType");
            if (ownerTypeIdx != -1) pet.setOwnerType(cursor.getString(ownerTypeIdx));

            int contactNameIdx = cursor.getColumnIndex("contactName");
            if (contactNameIdx != -1) pet.setContactName(cursor.getString(contactNameIdx));

            int contactInfoIdx = cursor.getColumnIndex("contactInfo");
            if (contactInfoIdx != -1) pet.setContactInfo(cursor.getString(contactInfoIdx));

            int imageUriIdx = cursor.getColumnIndex("imageUri");
            if (imageUriIdx != -1) pet.setPetImageUrl(cursor.getString(imageUriIdx));

            int vaccinatedIdx = cursor.getColumnIndex("vaccinated");
            if (vaccinatedIdx != -1) pet.setVaccinated(cursor.getInt(vaccinatedIdx) == 1);

            int neuteredIdx = cursor.getColumnIndex("neutered");
            if (neuteredIdx != -1) pet.setNeutered(cursor.getInt(neuteredIdx) == 1);

            int goodWithKidsIdx = cursor.getColumnIndex("goodWithKids");
            if (goodWithKidsIdx != -1) pet.setGoodWithKids(cursor.getInt(goodWithKidsIdx) == 1);

            int goodWithPetsIdx = cursor.getColumnIndex("goodWithPets");
            if (goodWithPetsIdx != -1) pet.setGoodWithPets(cursor.getInt(goodWithPetsIdx) == 1);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return pet;
    }
}
