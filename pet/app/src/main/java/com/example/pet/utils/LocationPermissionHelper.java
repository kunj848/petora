package com.example.pet.utils;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

/**
 * LocationPermissionHelper - Utility class for handling location permissions
 */
public class LocationPermissionHelper {

    public static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;

    private static final String[] LOCATION_PERMISSIONS = {
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
    };

    /**
     * Check if all required location permissions are granted
     */
    public static boolean hasLocationPermission(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED;
        }
        return true;
    }

    /**
     * Request location permissions from user
     */
    public static void requestLocationPermissions(Activity activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!hasLocationPermission(activity)) {
                ActivityCompat.requestPermissions(activity, LOCATION_PERMISSIONS, LOCATION_PERMISSION_REQUEST_CODE);
            }
        }
    }

    /**
     * Check if permission was granted in the result
     */
    public static boolean isLocationPermissionGranted(int[] grantResults) {
        if (grantResults.length > 0) {
            return grantResults[0] == PackageManager.PERMISSION_GRANTED;
        }
        return false;
    }
}

