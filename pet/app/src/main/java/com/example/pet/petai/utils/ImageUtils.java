package com.example.pet.petai.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class ImageUtils {

    private static final String TAG = "ImageUtils";
    private static final int MAX_IMAGE_SIZE = 1024; // Max width/height in pixels
    private static final int COMPRESSION_QUALITY = 80;

    /**
     * Convert URI to File
     */
    public static File uriToFile(Context context, Uri uri) throws IOException {
        InputStream inputStream = context.getContentResolver().openInputStream(uri);
        File file = new File(context.getCacheDir(), "temp_image.jpg");

        try (FileOutputStream outputStream = new FileOutputStream(file)) {
            byte[] buffer = new byte[1024];
            int len;
            if (inputStream != null) {
                while ((len = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, len);
                }
            }
        } catch (IOException e) {
            Log.e(TAG, "Error converting URI to File: " + e.getMessage());
            throw e;
        } finally {
            if (inputStream != null) {
                inputStream.close();
            }
        }

        return file;
    }

    /**
     * Compress bitmap to reduce file size
     */
    public static File compressBitmap(Context context, Uri imageUri) throws IOException {
        Bitmap bitmap = BitmapFactory.decodeStream(context.getContentResolver().openInputStream(imageUri));

        if (bitmap == null) {
            throw new IOException("Failed to decode bitmap from URI");
        }

        // Scale down if necessary
        Bitmap scaledBitmap = scaleBitmap(bitmap);

        // Save compressed bitmap to file
        File compressedFile = new File(context.getCacheDir(), "compressed_image.jpg");
        FileOutputStream fos = new FileOutputStream(compressedFile);
        scaledBitmap.compress(Bitmap.CompressFormat.JPEG, COMPRESSION_QUALITY, fos);
        fos.flush();
        fos.close();

        // Recycle original bitmap if it's different
        if (scaledBitmap != bitmap) {
            bitmap.recycle();
        }

        return compressedFile;
    }

    /**
     * Scale bitmap to max size while maintaining aspect ratio
     */
    private static Bitmap scaleBitmap(Bitmap bitmap) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();

        if (width <= MAX_IMAGE_SIZE && height <= MAX_IMAGE_SIZE) {
            return bitmap;
        }

        float scaleFactor = Math.min((float) MAX_IMAGE_SIZE / width, (float) MAX_IMAGE_SIZE / height);
        int newWidth = Math.round(width * scaleFactor);
        int newHeight = Math.round(height * scaleFactor);

        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true);
    }

    /**
     * Get file size in MB
     */
    public static String getFileSizeInMB(File file) {
        if (!file.exists()) {
            return "0 MB";
        }
        double sizeInMB = file.length() / (1024.0 * 1024.0);
        return String.format("%.2f MB", sizeInMB);
    }
}

