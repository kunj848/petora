package com.example.pet.data.model;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.IgnoreExtraProperties;
import com.google.firebase.firestore.PropertyName;
import com.google.firebase.firestore.ServerTimestamp;
import java.io.Serializable;

/**
 * Pet Data Model - Optimized for Firestore
 */
@IgnoreExtraProperties
public class Pet implements Serializable {
    private String petId;
    private String name;
    private String petName;
    private String type;
    private String breed;
    private String age;
    private String size;
    private String gender;
    private String imageUrl;
    private String shelterId;
    private String status;
    private String fees;
    private Object price;

    @ServerTimestamp
    private Timestamp createdAt;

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

    public String getBreed() { return breed; }
    public void setBreed(String breed) { this.breed = breed; }

    public String getAge() { return age; }
    public void setAge(String age) { this.age = age; }

    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getShelterId() { return shelterId; }
    public void setShelterId(String shelterId) { this.shelterId = shelterId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getFees() { return fees; }
    public void setFees(String fees) { this.fees = fees; }

    public Object getPrice() { return price; }
    public void setPrice(Object price) { this.price = price; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
