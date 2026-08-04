package com.example.pet;

import android.app.Application;
import android.util.Log;

import androidx.appcompat.app.AppCompatDelegate;

import com.example.pet.helpers.BatteryThemeManager;
import com.google.firebase.FirebaseApp;

/**
 * PetApplication - Custom Application class for Pet Adoption app
 * 
 * Responsibilities:
 * - Initialize Firebase
 * - Initialize Cloudinary (if needed)
 * - Global app configuration
 * - Global error handling
 * - Smart Battery-Based Dark Mode initialization
 */
public class PetApplication extends Application {
    private static final String TAG = "PetApplication";
    private static PetApplication instance;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        
        Log.d(TAG, "PetApplication starting...");
        
        // Initialize Smart Battery Theme
        initBatteryTheme();
        
        try {
            // Initialize Firebase
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this);
                Log.d(TAG, "Firebase initialized successfully");
            } else {
                Log.d(TAG, "Firebase already initialized");
            }
            
            // Initialize Firebase Connection Manager
            FirebaseConnectionManager.getInstance(this);
            Log.d(TAG, "Firebase Connection Manager initialized");
            
            Log.d(TAG, "PetApplication initialized successfully");
            
        } catch (Exception e) {
            Log.e(TAG, "Error initializing PetApplication: " + e.getMessage(), e);
        }
    }

    private void initBatteryTheme() {
        try {
            BatteryThemeManager.applyThemeBasedOnBattery(this);
            Log.d(TAG, "Battery-based theme applied");
        } catch (Exception e) {
            Log.e(TAG, "Failed to apply battery theme", e);
        }
    }

    /**
     * Get application instance (singleton)
     */
    public static PetApplication getInstance() {
        return instance;
    }
}
