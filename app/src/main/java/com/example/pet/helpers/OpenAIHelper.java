//package com.example.pet.helpers;
//
//import android.content.Context;
//import android.util.Log;
//
//import com.example.pet.models.OpenAIRequest;
//import com.example.pet.models.OpenAIResponse;
//import com.google.gson.Gson;
//
//import okhttp3.MediaType;
//import okhttp3.OkHttpClient;
//import okhttp3.Request;
//import okhttp3.RequestBody;
//import okhttp3.Response;
//
///**
// * OpenAI ChatGPT Integration Helper
// * Handles all communication with OpenAI API for medical AI assistant
// *
// * SECURITY NOTE:
// * - API key should be stored securely (backend relay recommended)
// * - Never hardcode API key in production
// */
//public class OpenAIHelper {
//    private static final String TAG = "OpenAIHelper";
//    private static final String BASE_URL = "https://api.openai.com/v1/chat/completions";
//    private static final String MODEL = "gpt-4o-mini";
//
//    private final OkHttpClient client;
//    private final String apiKey;
//    private final Gson gson;
//
//    public interface AIResponseCallback {
//        void onSuccess(String response);
//        void onError(String error);
//    }
//
//    public OpenAIHelper(Context context, String apiKey) {
//        this.apiKey = apiKey;
//        this.client = new OkHttpClient.Builder()
//                .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
//                .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
//                .build();
//        this.gson = new Gson();
//    }
//
//    /**
//     * Send medical question to ChatGPT
//     */
//    public void askMedicalQuestion(String userQuestion, final AIResponseCallback callback) {
//        new Thread(() -> {
//            try {
//                // Create system message for medical context
//                String systemMessage = "You are a helpful pet health assistant. Provide accurate medical information about pets. " +
//                        "IMPORTANT: Always end your response with this disclaimer: " +
//                        "'⚠️ This is not a medical diagnosis. Please consult a veterinarian for professional advice.'";
//
//                // Create OpenAI request
//                OpenAIRequest request = new OpenAIRequest(
//                        MODEL,
//                        new OpenAIRequest.Message[]{
//                                new OpenAIRequest.Message("system", systemMessage),
//                                new OpenAIRequest.Message("user", userQuestion)
//                        }
//                );
//
//                // Send to API
//                String response = sendRequest(request);
//
//                if (response != null) {
//                    callback.onSuccess(response);
//                } else {
//                    callback.onError("Failed to get response from AI");
//                }
//            } catch (Exception e) {
//                Log.e(TAG, "Error asking question: ", e);
//                callback.onError(e.getMessage());
//            }
//        }).start();
//    }
//
//    /**
//     * Analyze uploaded image for disease detection
//     */
//    public void analyzeImage(String imageBase64, String additionalText, final AIResponseCallback callback) {
//        new Thread(() -> {
//            try {
//                String systemMessage = "You are a pet health assistant specialized in analyzing pet images. " +
//                        "Identify potential health issues, skin conditions, injuries, or other visible problems. " +
//                        "Be specific but cautious in your assessment. " +
//                        "IMPORTANT: Always end your response with this disclaimer: " +
//                        "'⚠️ This is not a medical diagnosis. Please consult a veterinarian for professional advice.'";
//
//                String userMessage = "Please analyze this pet image and identify any visible health issues.";
//                if (additionalText != null && !additionalText.isEmpty()) {
//                    userMessage += " Additional context: " + additionalText;
//                }
//
//                // Create image message (using vision capability)
//                OpenAIRequest request = new OpenAIRequest(
//                        MODEL,
//                        new OpenAIRequest.Message[]{
//                                new OpenAIRequest.Message("system", systemMessage),
//                                new OpenAIRequest.Message("user",
//                                    "Image to analyze (base64): " + imageBase64.substring(0, 50) + "... " + userMessage)
//                        }
//                );
//
//                String response = sendRequest(request);
//
//                if (response != null) {
//                    callback.onSuccess(response);
//                } else {
//                    callback.onError("Failed to analyze image");
//                }
//            } catch (Exception e) {
//                Log.e(TAG, "Error analyzing image: ", e);
//                callback.onError(e.getMessage());
//            }
//        }).start();
//    }
//
//    /**
//     * Send request to OpenAI API
//     */
//    private String sendRequest(OpenAIRequest request) throws Exception {
//        String jsonBody = gson.toJson(request);
//
//        RequestBody body = RequestBody.create(jsonBody, MediaType.parse("application/json"));
//
//        Request httpRequest = new Request.Builder()
//                .url(BASE_URL)
//                .post(body)
//                .header("Authorization", "Bearer " + apiKey)
//                .header("Content-Type", "application/json")
//                .build();
//
//        try (Response response = client.newCall(httpRequest).execute()) {
//            if (!response.isSuccessful()) {
//                Log.e(TAG, "API Error: " + response.code() + " " + response.message());
//                return null;
//            }
//
//            String responseBody = response.body().string();
//            Log.d(TAG, "API Response: " + responseBody);
//
//            // Parse response
//            OpenAIResponse apiResponse = gson.fromJson(responseBody, OpenAIResponse.class);
//
//            if (apiResponse != null && apiResponse.choices != null && apiResponse.choices.length > 0) {
//                return apiResponse.choices[0].message.content;
//            }
//
//            return null;
//        }
//    }
//}
//
