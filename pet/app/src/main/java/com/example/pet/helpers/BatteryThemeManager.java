package com.example.pet.helpers;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.util.Log;
import androidx.appcompat.app.AppCompatDelegate;
import com.example.pet.receivers.BatteryLevelReceiver;

/**
 * BatteryThemeManager - Manages automatic theme switching based on battery level.
 */
public class BatteryThemeManager {
    private static final String TAG = "BatteryThemeManager";
    private static final int LOW_BATTERY_THRESHOLD = 20;
    private static final String PREFS_NAME = "ThemePrefs";
    private static final String KEY_AUTO_MODE = "auto_battery_theme";
    
    private static BatteryLevelReceiver batteryReceiver;

    /**
     * Checks battery level and applies appropriate theme immediately.
     * Should be called in Activity.onCreate() BEFORE super.onCreate() and setContentView().
     */
    public static void applyThemeBasedOnBattery(Context context) {
        if (!isAutoModeEnabled(context)) return;

        int batteryLevel = getBatteryLevel(context);
        updateTheme(batteryLevel);
    }

    /**
     * Updates the app's night mode based on the battery level.
     */
    public static void updateTheme(int batteryLevel) {
        int targetMode = (batteryLevel <= LOW_BATTERY_THRESHOLD) 
                ? AppCompatDelegate.MODE_NIGHT_YES 
                : AppCompatDelegate.MODE_NIGHT_NO;

        if (AppCompatDelegate.getDefaultNightMode() != targetMode) {
            Log.d(TAG, "Switching theme to: " + (targetMode == AppCompatDelegate.MODE_NIGHT_YES ? "DARK" : "LIGHT"));
            AppCompatDelegate.setDefaultNightMode(targetMode);
        }
    }

    /**
     * Registers the battery receiver dynamically. 
     * Note: ACTION_BATTERY_CHANGED cannot be registered in Manifest for API 26+.
     */
    public static void registerReceiver(Context context) {
        if (batteryReceiver == null) {
            batteryReceiver = new BatteryLevelReceiver();
            IntentFilter filter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
            context.registerReceiver(batteryReceiver, filter);
            Log.d(TAG, "BatteryLevelReceiver registered dynamically");
        }
    }

    public static void unregisterReceiver(Context context) {
        if (batteryReceiver != null) {
            try {
                context.unregisterReceiver(batteryReceiver);
                batteryReceiver = null;
                Log.d(TAG, "BatteryLevelReceiver unregistered");
            } catch (Exception e) {
                Log.e(TAG, "Error unregistering receiver", e);
            }
        }
    }

    /**
     * Gets current battery percentage using a sticky broadcast.
     */
    public static int getBatteryLevel(Context context) {
        IntentFilter ifilter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
        Intent batteryStatus = context.registerReceiver(null, ifilter);

        if (batteryStatus != null) {
            int level = batteryStatus.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = batteryStatus.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
            return (int) ((level / (float) scale) * 100);
        }
        return 100; // Default to full if unknown
    }

    public static boolean isAutoModeEnabled(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_AUTO_MODE, true);
    }

    public static void setAutoModeEnabled(Context context, boolean enabled) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_AUTO_MODE, enabled)
                .apply();
        
        // If enabling, apply immediately
        if (enabled) {
            applyThemeBasedOnBattery(context);
        }
    }
}
