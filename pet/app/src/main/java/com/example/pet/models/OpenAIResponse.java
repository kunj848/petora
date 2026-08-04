package com.example.pet.models;

import com.google.gson.annotations.SerializedName;

/**
 * OpenAI API Response Model
 */
public class OpenAIResponse {

    @SerializedName("id")
    public String id;

    @SerializedName("object")
    public String object;

    @SerializedName("created")
    public long created;

    @SerializedName("model")
    public String model;

    @SerializedName("choices")
    public Choice[] choices;

    @SerializedName("usage")
    public Usage usage;

    public static class Choice {
        @SerializedName("index")
        public int index;

        @SerializedName("message")
        public Message message;

        @SerializedName("finish_reason")
        public String finishReason;
    }

    public static class Message {
        @SerializedName("role")
        public String role;

        @SerializedName("content")
        public String content;
    }

    public static class Usage {
        @SerializedName("prompt_tokens")
        public int promptTokens;

        @SerializedName("completion_tokens")
        public int completionTokens;

        @SerializedName("total_tokens")
        public int totalTokens;
    }
}

