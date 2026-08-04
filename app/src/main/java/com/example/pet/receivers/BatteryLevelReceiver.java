package com.example.pet.receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.BatteryManager;
import android.util.Log;
import com.example.pet.helpers.BatteryThemeManager;

/**
 * BatteryLevelReceiver - Receives battery level changes and updates the app theme.
 */
public class BatteryLevelReceiver extends BroadcastReceiver {
    private static final String TAG = "BatteryLevelReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BATTERY_CHANGED.equals(intent.getAction())) {
            int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
            int batteryLevel = (int) ((level / (float) scale) * 100);

            Log.d(TAG, "Battery level changed: " + batteryLevel + "%");

            // Update theme based on battery level
            BatteryThemeManager.updateTheme(batteryLevel);
        }
    }
}
