package com.example.pet.petai.network;

import com.example.pet.petai.model.PetResponse;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;

public interface ApiService {

    @Multipart
    @POST("/api/predict")
    Call<PetResponse> predictPet(@Part MultipartBody.Part image);
}

