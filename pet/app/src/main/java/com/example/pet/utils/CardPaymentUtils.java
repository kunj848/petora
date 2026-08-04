package com.example.pet.utils;

/**
 * CardPaymentUtils - Utility class for card payment operations
 * Features:
 * - Card number validation
 * - Expiry date validation
 * - CVV validation
 * - Card number masking (security)
 * - Input formatting
 */
public class CardPaymentUtils {

    /**
     * Validate card number (16 digits)
     * @param cardNumber Card number to validate
     * @return true if valid (16 digits), false otherwise
     */
    public static boolean isValidCardNumber(String cardNumber) {
        return cardNumber != null && cardNumber.matches("\\d{16}");
    }

    /**
     * Validate expiry date (MM/YY format)
     * @param expiry Expiry date to validate
     * @return true if valid (MM/YY), false otherwise
     */
    public static boolean isValidExpiry(String expiry) {
        if (expiry == null || !expiry.matches("\\d{2}/\\d{2}")) {
            return false;
        }

        String[] parts = expiry.split("/");
        if (parts.length != 2) return false;

        try {
            int month = Integer.parseInt(parts[0]);
            // Year is assumed to be 20XX (can be enhanced)
            // Just validate month is 01-12
            return month >= 1 && month <= 12;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Validate CVV (3 digits)
     * @param cvv CVV to validate
     * @return true if valid (3 digits), false otherwise
     */
    public static boolean isValidCVV(String cvv) {
        return cvv != null && cvv.matches("\\d{3}");
    }

    /**
     * Mask card number for secure storage
     * Example: 1234567890123456 → **** **** **** 3456
     * @param cardNumber Card number to mask
     * @return Masked card number
     */
    public static String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) {
            return "****";
        }
        String lastFour = cardNumber.substring(cardNumber.length() - 4);
        return "**** **** **** " + lastFour;
    }

    /**
     * Format expiry date as MM/YY
     * @param input Input string (can be MM, MMYY, MM/YY, etc.)
     * @return Formatted expiry as MM/YY or original if invalid
     */
    public static String formatExpiry(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }

        // Remove any non-digit characters except /
        String cleaned = input.replaceAll("[^0-9/]", "");

        // If it's already in MM/YY format, return it
        if (cleaned.matches("\\d{2}/\\d{2}")) {
            return cleaned;
        }

        // If it's 4 digits, format as MM/YY
        if (cleaned.matches("\\d{4}")) {
            return cleaned.substring(0, 2) + "/" + cleaned.substring(2);
        }

        // If it's 2 digits, return as is (user still typing)
        if (cleaned.matches("\\d{2}")) {
            return cleaned;
        }

        return cleaned;
    }

    /**
     * Get validation error message for card
     * @param cardNumber Card number
     * @param expiry Expiry date
     * @param cvv CVV
     * @return Error message or null if valid
     */
    public static String getValidationError(String cardNumber, String expiry, String cvv) {
        if (cardNumber == null || cardNumber.isEmpty()) {
            return "Card number is required";
        }
        if (!isValidCardNumber(cardNumber)) {
            return "Card number must be 16 digits";
        }

        if (expiry == null || expiry.isEmpty()) {
            return "Expiry date is required";
        }
        if (!isValidExpiry(expiry)) {
            return "Expiry must be in MM/YY format";
        }

        if (cvv == null || cvv.isEmpty()) {
            return "CVV is required";
        }
        if (!isValidCVV(cvv)) {
            return "CVV must be 3 digits";
        }

        return null; // All valid
    }
}

