package com.example.pet.models;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.ServerTimestamp;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * AdoptionPayment Model
 * Collection: AdoptionPayments
 * Stores complete payment and adoption details
 */
public class AdoptionPayment implements Serializable {
    // --- PAYMENT REFERENCE ---
    private String paymentId;          // Auto-generated document ID
    private String requestId;          // Reference to AdoptionRequest
    private String petId;              // Pet ID

    // --- USER INFORMATION ---
    private String userEmail;
    private String userName;

    // --- PET INFORMATION ---
    private String petName;
    private String petImage;           // Image URL or Base64

    // --- PAYMENT DETAILS ---
    private String amount;             // Adoption fees
    private String paymentMethod;      // CARD only
    private String maskedCardNumber;   // **** **** **** 1234
    private String status;             // PAID, PENDING, FAILED

    // --- TIMESTAMPS ---
    @ServerTimestamp
    private Timestamp timestamp;
    private long createdAt;            // System timestamp in milliseconds

    // --- INVOICE INFORMATION ---
    private String invoiceFilePath;    // Local file path to PDF
    private boolean invoiceDownloaded; // Flag to track if invoice was downloaded

    // --- CONSTRUCTORS ---
    public AdoptionPayment() {
        // Required for Firestore deserialization
    }

    public AdoptionPayment(String requestId, String petId, String userEmail, String petName) {
        this.requestId = requestId;
        this.petId = petId;
        this.userEmail = userEmail;
        this.petName = petName;
        this.status = "PENDING";
        this.invoiceDownloaded = false;
    }

    // --- CONVERSION TO MAP FOR FIRESTORE ---
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();

        // References
        map.put("requestId", requestId);
        map.put("petId", petId);

        // User information
        map.put("userEmail", userEmail);
        map.put("userName", userName);

        // Pet information
        map.put("petName", petName);
        map.put("petImage", petImage);

        // Payment details
        map.put("amount", amount);
        map.put("paymentMethod", paymentMethod);
        map.put("maskedCardNumber", maskedCardNumber);
        map.put("status", status);

        // Timestamps
        map.put("createdAt", createdAt);

        // Invoice information
        map.put("invoiceFilePath", invoiceFilePath);
        map.put("invoiceDownloaded", invoiceDownloaded);

        return map;
    }

    // --- GETTERS AND SETTERS ---
    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }

    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }

    public String getPetId() { return petId; }
    public void setPetId(String petId) { this.petId = petId; }

    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getPetName() { return petName; }
    public void setPetName(String petName) { this.petName = petName; }

    public String getPetImage() { return petImage; }
    public void setPetImage(String petImage) { this.petImage = petImage; }

    public String getAmount() { return amount; }
    public void setAmount(String amount) { this.amount = amount; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getMaskedCardNumber() { return maskedCardNumber; }
    public void setMaskedCardNumber(String maskedCardNumber) { this.maskedCardNumber = maskedCardNumber; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Timestamp getTimestamp() { return timestamp; }
    public void setTimestamp(Timestamp timestamp) { this.timestamp = timestamp; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public String getInvoiceFilePath() { return invoiceFilePath; }
    public void setInvoiceFilePath(String invoiceFilePath) { this.invoiceFilePath = invoiceFilePath; }

    public boolean isInvoiceDownloaded() { return invoiceDownloaded; }
    public void setInvoiceDownloaded(boolean invoiceDownloaded) { this.invoiceDownloaded = invoiceDownloaded; }
}

