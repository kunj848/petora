package com.example.pet.models;

import android.graphics.Bitmap;

/**
 * Chat Message Model for Medical AI Assistant
 */
public class ChatMessage {
    public static final int TYPE_USER = 0;
    public static final int TYPE_AI = 1;
    public static final int TYPE_SYSTEM = 2;

    private String message;
    private int type;
    private Bitmap image;
    private long timestamp;

    public ChatMessage(String message, int type, Bitmap image) {
        this.message = message;
        this.type = type;
        this.image = image;
        this.timestamp = System.currentTimeMillis();
    }

    public String getMessage() {
        return message;
    }

    public int getType() {
        return type;
    }

    public Bitmap getImage() {
        return image;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public boolean isUser() {
        return type == TYPE_USER;
    }

    public boolean isAI() {
        return type == TYPE_AI;
    }

    public boolean isSystem() {
        return type == TYPE_SYSTEM;
    }

    public boolean hasImage() {
        return image != null;
    }
}

