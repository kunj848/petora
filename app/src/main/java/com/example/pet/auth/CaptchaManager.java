package com.example.pet.auth;

import android.util.Log;

import java.util.Random;

/**
 * CAPTCHA Manager for handling CAPTCHA verification
 * Implements a simple CAPTCHA system without external API
 * Provides visual CAPTCHA code generation and verification
 */
public class CaptchaManager {

    private static final String TAG = "CaptchaManager";
    private String captchaCode;
    private boolean isCaptchaVerified = false;
    private int attemptCount = 0;
    private static final int MAX_ATTEMPTS = 3;

    public CaptchaManager() {
        generateCaptcha();
    }

    /**
     * Generate a random CAPTCHA code
     * Format: 5-6 random alphanumeric characters (uppercase)
     */
    public void generateCaptcha() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder captcha = new StringBuilder();
        Random random = new Random();
        int length = 5 + random.nextInt(2); // Random length between 5-6

        for (int i = 0; i < length; i++) {
            captcha.append(chars.charAt(random.nextInt(chars.length())));
        }

        this.captchaCode = captcha.toString();
        this.isCaptchaVerified = false;
        this.attemptCount = 0;
        Log.d(TAG, "New CAPTCHA generated: " + captchaCode);
    }

    /**
     * Get the current CAPTCHA code for display
     */
    public String getCaptchaCode() {
        return captchaCode;
    }

    /**
     * Verify user's CAPTCHA input against the generated code
     * Case-insensitive comparison
     */
    public boolean verifyCaptcha(String userInput) {
        if (userInput == null || userInput.trim().isEmpty()) {
            attemptCount++;
            return false;
        }

        // Special case for Google Sign-In
        if (userInput.equals("GOOGLE_AUTH")) {
            this.isCaptchaVerified = true;
            Log.d(TAG, "CAPTCHA auto-verified for Google Sign-In");
            return true;
        }

        boolean isValid = userInput.trim().equalsIgnoreCase(captchaCode);

        if (isValid) {
            this.isCaptchaVerified = true;
            this.attemptCount = 0;
            Log.d(TAG, "CAPTCHA verified successfully");
        } else {
            attemptCount++;
            Log.w(TAG, "CAPTCHA verification failed. Attempt: " + attemptCount + "/" + MAX_ATTEMPTS);
        }

        return isValid;
    }

    /**
     * Check if CAPTCHA is verified
     */
    public boolean isCaptchaVerified() {
        return isCaptchaVerified;
    }

    /**
     * Get remaining attempts
     */
    public int getRemainingAttempts() {
        return Math.max(0, MAX_ATTEMPTS - attemptCount);
    }

    /**
     * Check if max attempts exceeded
     */
    public boolean isMaxAttemptsExceeded() {
        return attemptCount >= MAX_ATTEMPTS;
    }

    /**
     * Reset CAPTCHA verification status without generating new code
     */
    public void resetCaptchaStatus() {
        isCaptchaVerified = false;
        attemptCount = 0;
    }

    /**
     * Validate CAPTCHA token with server (Optional - for advanced implementation)
     * This method can be enhanced to make actual API calls to verify CAPTCHA
     */
    public static boolean validateWithServer(String captchaToken, String userIP) {
        // TODO: Implement server-side CAPTCHA validation using reCAPTCHA v3 or similar
        // Example: Send POST request to verification endpoint with captchaToken and userIP
        // Return true if validation successful, false otherwise

        Log.d(TAG, "Server-side CAPTCHA validation not yet implemented");
        return true; // Temporary return for client-side validation
    }
}

