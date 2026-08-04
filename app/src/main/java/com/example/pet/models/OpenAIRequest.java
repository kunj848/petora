package com.example.pet.models;

import com.google.gson.annotations.SerializedName;

/**
 * OpenAI API Request Model
 */
public class OpenAIRequest {

    @SerializedName("model")
    public String model;

    @SerializedName("messages")
    public Message[] messages;

    @SerializedName("temperature")
    public double temperature = 0.7;

    @SerializedName("max_tokens")
    public int maxTokens = 500;

    public OpenAIRequest(String model, Message[] messages) {
        this.model = model;
        this.messages = messages;
    }

    public static class Message {
        @SerializedName("role")
        public String role;

        @SerializedName("content")
        public String content;

        public Message(String role, String content) {
            this.role = role;
            this.content = content;
        }
    }
}

