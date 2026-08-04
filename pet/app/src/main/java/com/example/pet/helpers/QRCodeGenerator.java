package com.example.pet.helpers;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.util.Log;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

/**
 * QRCodeGenerator - Generates UPI QR codes for payments
 * Creates QR codes dynamically based on payment amount and pet details
 */
public class QRCodeGenerator {
    
    private static final String TAG = "QRCodeGenerator";
    private static final int QR_CODE_SIZE = 512;
    
    /**
     * Generates a UPI QR code bitmap for the given amount and details
     */
    public static Bitmap generateUPIQR(String upiId, String name, 
                                      String amount, String transactionRef) {
        try {
            // Build UPI URL
            String upiUrl = "upi://pay" +
                    "?pa=" + upiId +
                    "&pn=" + encodeValue(name) +
                    "&am=" + amount +
                    "&tr=" + transactionRef +
                    "&tn=" + encodeValue("Pet Adoption Fee");
            
            Log.d(TAG, "Generating QR for: " + upiUrl);
            
            // Create QR code
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix bitMatrix = writer.encode(upiUrl, BarcodeFormat.QR_CODE, 
                    QR_CODE_SIZE, QR_CODE_SIZE);
            
            // Convert BitMatrix to Bitmap
            return bitMatrixToBitmap(bitMatrix);
            
        } catch (WriterException e) {
            Log.e(TAG, "Error generating QR code", e);
            return null;
        }
    }
    
    /**
     * Generates a simple QR code for payment (alternative method)
     */
    public static Bitmap generatePaymentQR(String amount, String petName) {
        return generateUPIQR("business@upi", petName, amount, 
                "PET_ADOPTION_" + System.currentTimeMillis());
    }
    
    /**
     * Converts BitMatrix to Bitmap
     */
    private static Bitmap bitMatrixToBitmap(BitMatrix bitMatrix) {
        int width = bitMatrix.getWidth();
        int height = bitMatrix.getHeight();
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);
        
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                bitmap.setPixel(x, y, bitMatrix.get(x, y) ? Color.BLACK : Color.WHITE);
            }
        }
        
        return bitmap;
    }
    
    /**
     * URL encodes the value for UPI format
     */
    private static String encodeValue(String value) {
        try {
            return java.net.URLEncoder.encode(value, "UTF-8");
        } catch (Exception e) {
            Log.e(TAG, "Error encoding value", e);
            return value;
        }
    }
}

