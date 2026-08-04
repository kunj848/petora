package com.example.pet.petai.network;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    // ⚠️ REPLACE THIS WITH YOUR LOCAL IP
    // Example: private static String baseUrl = "http://192.168.x.x:5000";
    private static String baseUrl = "http://your-local-ip:5000";

    private static Retrofit retrofit = null;

    public static Retrofit getRetrofit() {
        if (retrofit == null) {
            // Create OkHttpClient with timeouts
            OkHttpClient okHttpClient = new OkHttpClient.Builder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .build();

            // Create Gson instance
            Gson gson = new GsonBuilder()
                    .setLenient()
                    .create();

            // Build Retrofit instance
            retrofit = new Retrofit.Builder()
                    .baseUrl(baseUrl)
                    .client(okHttpClient)
                    .addConverterFactory(GsonConverterFactory.create(gson))
                    .build();
        }
        return retrofit;
    }

    public static ApiService getApiService() {
        return getRetrofit().create(ApiService.class);
    }

    /**
     * Update the base URL at runtime
     * Example: ApiClient.setBaseUrl("http://192.168.1.100:5000");
     */
    public static void setBaseUrl(String newBaseUrl) {
        retrofit = null;
        baseUrl = newBaseUrl;
    }
}


