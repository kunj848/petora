/**
 * CloudinaryManager.java
 * 
 * Location: app/src/main/java/com/example/pet/CloudinaryManager.java
 * 
 * Purpose: Handles all image uploads to Cloudinary
 * 
 * Configuration:
 * - Cloud Name: dcltmwvfl
 * - API Key: 141713565692961
 * - Folder: pet-adoption
 * - Returns secure HTTPS URLs
 */

package com.example.pet;

import android.content.Context;
import android.net.Uri;
import android.util.Log;

import com.cloudinary.android.MediaManager;
import com.cloudinary.android.callback.ErrorCallback;
import com.cloudinary.android.callback.UploadCallback;

import java.util.HashMap;
import java.util.Map;

public class CloudinaryManager {

    private static final String TAG = "CloudinaryManager";
    private static final String CLOUD_NAME = "dcltmwvfl";
    private static final String API_KEY = "141713565692961";

    private static CloudinaryManager instance;
    private Context context;

    /**
     * Private constructor - singleton pattern
     */
    private CloudinaryManager(Context context) {
        this.context = context.getApplicationContext();
        initCloudinary();
    }

    /**
     * Get singleton instance
     */
    public static CloudinaryManager getInstance(Context context) {
        if (instance == null) {
            instance = new CloudinaryManager(context);
        }
        return instance;
    }

    /**
     * Initialize Cloudinary with credentials
     */
    private void initCloudinary() {
        try {
            Map<String, Object> config = new HashMap<>();
            config.put("cloud_name", CLOUD_NAME);
            config.put("api_key", API_KEY);
            MediaManager.init(context, config);
            Log.d(TAG, "Cloudinary initialized successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error initializing Cloudinary: " + e.getMessage());
        }
    }

    /**
     * Upload image to Cloudinary
     * 
     * @param imageUri URI of image to upload
     * @param onSuccess Callback when upload succeeds
     * @param onError Callback when upload fails
     */
    public void uploadImage(Uri imageUri, CloudinaryUploadCallback onSuccess, ErrorCallback onError) {
        if (imageUri == null) {
            Log.e(TAG, "Image URI is null");
            if (onError != null) {
                onError.onError("No image selected");
            }
            return;
        }

        try {
            Log.d(TAG, "Starting image upload: " + imageUri.toString());

            MediaManager.get().upload(imageUri)
                    .option("resource_type", "auto")
                    .option("folder", "pet-adoption")
                    .option("quality", "auto")
                    .callback(new UploadCallback() {
                        @Override
                        public void onStart(String requestId) {
                            Log.d(TAG, "Upload started: " + requestId);
                        }

                        @Override
                        public void onProgress(String requestId, long bytes, long totalBytes) {
                            double progress = (bytes * 100.0) / totalBytes;
                            Log.d(TAG, "Upload progress: " + String.format("%.1f", progress) + "%");
                        }

                        @Override
                        public void onSuccess(String requestId, Map resultData) {
                            try {
                                String publicId = (String) resultData.get("public_id");
                                String cloudName = (String) resultData.get("cloud_name");
                                
                                // Build secure HTTPS URL
                                String secureUrl = "https://res.cloudinary.com/" + cloudName 
                                        + "/image/upload/" + publicId + ".jpg";
                                
                                Log.d(TAG, "Upload successful!");
                                Log.d(TAG, "Public ID: " + publicId);
                                Log.d(TAG, "Secure URL: " + secureUrl);

                                if (onSuccess != null) {
                                    onSuccess.onSuccess(secureUrl, publicId);
                                }
                            } catch (Exception e) {
                                Log.e(TAG, "Error processing upload: " + e.getMessage());
                                if (onError != null) {
                                    onError.onError("Error processing upload: " + e.getMessage());
                                }
                            }
                        }

                        @Override
                        public void onError(String requestId, ErrorCallback.ErrorInfo error) {
                            Log.e(TAG, "Upload failed: " + error.getDescription());
                            if (onError != null) {
                                onError.onError(error.getDescription());
                            }
                        }

                        @Override
                        public void onReschedule(String requestId, ErrorCallback.ErrorInfo error) {
                            Log.w(TAG, "Upload rescheduled: " + error.getDescription());
                        }
                    })
                    .dispatchNow();

        } catch (Exception e) {
            Log.e(TAG, "Exception uploading image: " + e.getMessage());
            if (onError != null) {
                onError.onError("Exception: " + e.getMessage());
            }
        }
    }

    /**
     * Callback interface for successful uploads
     */
    public interface CloudinaryUploadCallback {
        void onSuccess(String secureUrl, String publicId);
    }
}

