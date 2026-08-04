package com.example.pet.helpers;

import android.graphics.Bitmap;
import android.util.Log;

import com.google.zxing.BarcodeFormat;
import com.journeyapps.barcodescanner.BarcodeEncoder;

/**
 * UPI Payment Helper for QR Code Generation
 * Generates UPI strings and QR codes for payment processing
 * Production-ready with proper error handling
 */
public class UPIPaymentHelper {
    private static final String TAG = "UPIPaymentHelper";
    
    // Default UPI ID - Replace with actual shelter/organization UPI
    private static final String DEFAULT_UPI_ID = "petora@okhdfcbank";
    
    // Constants
    private static final int QR_CODE_SIZE = 350;
    
    /**
     * Generate UPI string for payment
     * Format: upi://pay?pa=<upiId>&pn=<payeeName>&am=<amount>&tr=<transactionRef>&tn=<description>&cu=INR
     * 
     * @param amount Pet adoption fees in rupees
     * @param transactionRef Unique transaction reference (requestId)
     * @return UPI payment string
     */
    public static String generateUPIString(String amount, String transactionRef) {
        return generateUPIString(DEFAULT_UPI_ID, amount, transactionRef);
    }
    
    /**
     * Generate UPI string with custom UPI ID
     * 
     * @param upiId Payee UPI ID
     * @param amount Pet adoption fees in rupees
     * @param transactionRef Unique transaction reference (requestId)
     * @return UPI payment string
     */
    public static String generateUPIString(String upiId, String amount, String transactionRef) {
        try {
            if (upiId == null || upiId.isEmpty()) {
                upiId = DEFAULT_UPI_ID;
            }
            if (amount == null || amount.isEmpty()) {
                amount = "0";
            }
            if (transactionRef == null || transactionRef.isEmpty()) {
                transactionRef = System.currentTimeMillis() + "";
            }
            
            // Build UPI string
            String upiString = String.format(
                "upi://pay?pa=%s&pn=%s&am=%s&tr=%s&tn=%s&cu=INR",
                upiId,
                "PetAdoption",
                amount,
                transactionRef,
                "Pet+Adoption+Fee"
            );
            
            Log.d(TAG, "Generated UPI String: " + upiString);
            return upiString;
        } catch (Exception e) {
            Log.e(TAG, "Error generating UPI string: ", e);
            return null;
        }
    }
    
    /**
     * Generate QR code bitmap from UPI string
     * 
     * @param upiString UPI payment string
     * @return QR code bitmap or null if generation fails
     */
    public static Bitmap generateQRFromUPI(String upiString) {
        return generateQRCode(upiString, QR_CODE_SIZE, QR_CODE_SIZE);
    }
    
    /**
     * Generate QR code bitmap with custom dimensions
     * 
     * @param upiString UPI payment string
     * @param width QR code width in pixels
     * @param height QR code height in pixels
     * @return QR code bitmap or null if generation fails
     */
    public static Bitmap generateQRCode(String upiString, int width, int height) {
        try {
            if (upiString == null || upiString.isEmpty()) {
                Log.e(TAG, "UPI string is empty");
                return null;
            }
            
            BarcodeEncoder encoder = new BarcodeEncoder();
            Bitmap qrBitmap = encoder.encodeBitmap(upiString, BarcodeFormat.QR_CODE, width, height);
            Log.d(TAG, "QR Code generated successfully");
            return qrBitmap;
        } catch (Exception e) {
            Log.e(TAG, "Error generating QR code: ", e);
            return null;
        }
    }
    
    /**
     * Validate UPI ID format
     * UPI ID format: username@bankname
     * 
     * @param upiId UPI ID to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidUPIId(String upiId) {
        if (upiId == null || upiId.isEmpty()) {
            return false;
        }
        return upiId.matches("^[a-zA-Z0-9.\\-_]+@[a-zA-Z]+$");
    }
    
    /**
     * Validate amount
     * 
     * @param amount Amount to validate
     * @return true if valid (numeric and > 0), false otherwise
     */
    public static boolean isValidAmount(String amount) {
        if (amount == null || amount.isEmpty()) {
            return false;
        }
        try {
            double value = Double.parseDouble(amount);
            return value > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    /**
     * Get amount display string with currency
     * 
     * @param amount Amount in rupees
     * @return Formatted string like "₹500"
     */
    public static String getAmountDisplay(String amount) {
        if (amount == null || amount.isEmpty()) {
            return "₹0";
        }
        try {
            double value = Double.parseDouble(amount);
            return String.format("₹%.0f", value);
        } catch (NumberFormatException e) {
            return "₹0";
        }
    }
}

