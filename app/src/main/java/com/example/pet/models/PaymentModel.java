package com.example.pet.models;

import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.ServerTimestamp;

import java.io.Serializable;
import java.util.Date;

/**
 * PaymentModel - Represents a card payment record
 * Features:
 * - Secure storage (masked card number, no CVV storage)
 * - Firestore integration with server timestamps
 * - Production-ready payment tracking
 */
public class PaymentModel implements Serializable {

    private String paymentId;
    private String userEmail;
    private String petId;
    private String requestId;
    private String amount;
    private String maskedCardNumber;  // **** **** **** 1234
    private String expiry;             // MM/YY (stored as-is, can be masked)
    private String paymentMethod;      // "CARD"
    private String status;             // "SUCCESS", "PENDING", "FAILED"
    @ServerTimestamp
    private Date timestamp;
    private long createdAt;            // Backup timestamp

    public PaymentModel() {
        // Required empty constructor for Firestore
    }

    public PaymentModel(String userEmail, String petId, String requestId, String amount,
                       String maskedCardNumber, String expiry) {
        this.userEmail = userEmail;
        this.petId = petId;
        this.requestId = requestId;
        this.amount = amount;
        this.maskedCardNumber = maskedCardNumber;
        this.expiry = expiry;
        this.paymentMethod = "CARD";
        this.status = "SUCCESS";
        this.createdAt = System.currentTimeMillis();
    }

    // Getters and Setters
    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }

    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }

    public String getPetId() { return petId; }
    public void setPetId(String petId) { this.petId = petId; }

    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }

    public String getAmount() { return amount; }
    public void setAmount(String amount) { this.amount = amount; }

    public String getMaskedCardNumber() { return maskedCardNumber; }
    public void setMaskedCardNumber(String maskedCardNumber) { this.maskedCardNumber = maskedCardNumber; }

    public String getExpiry() { return expiry; }
    public void setExpiry(String expiry) { this.expiry = expiry; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Date getTimestamp() { return timestamp; }
    public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}

