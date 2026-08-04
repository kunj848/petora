package com.example.pet.petai.fragment;

import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import com.example.pet.R;
import com.example.pet.petai.model.PetResponse;
import com.example.pet.petai.network.ApiClient;
import com.example.pet.petai.utils.ImageUtils;
import com.google.android.material.card.MaterialCardView;

import java.io.File;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ShelterResultFragment extends Fragment {

    private static final String TAG = "ShelterResultFragment";

    private ImageView resultImageView;
    private ProgressBar loadingProgressBar;
    private ScrollView resultScrollView;
    private LinearLayout errorContainer;
    private TextView errorMessage;
    private Button retryButton;
    private Button backButton;

    // Result cards
    private CardView petInfoCard;
    private CardView breakfastCard;
    private CardView lunchCard;
    private CardView dinnerCard;
    private CardView precautionsCard;

    // Result text views
    private TextView petNameText;
    private TextView confidenceText;
    private TextView categoryText;
    private TextView breakfastText;
    private TextView lunchText;
    private TextView dinnerText;
    private TextView precautionsText;

    private Uri selectedImageUri;
    private String userEmail;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_shelter_result, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initializeViews(view);
        extractArguments();
        setupListeners();
        callPetPredictionAPI();
    }

    private void initializeViews(View view) {
        resultImageView = view.findViewById(R.id.result_image_view);
        loadingProgressBar = view.findViewById(R.id.loading_progress_bar);
        resultScrollView = view.findViewById(R.id.result_scroll_view);
        errorContainer = view.findViewById(R.id.error_container);
        errorMessage = view.findViewById(R.id.error_message);
        retryButton = view.findViewById(R.id.retry_button);
        backButton = view.findViewById(R.id.back_button);

        petInfoCard = view.findViewById(R.id.pet_info_card);
        breakfastCard = view.findViewById(R.id.breakfast_card);
        lunchCard = view.findViewById(R.id.lunch_card);
        dinnerCard = view.findViewById(R.id.dinner_card);
        precautionsCard = view.findViewById(R.id.precautions_card);

        petNameText = view.findViewById(R.id.pet_name_text);
        confidenceText = view.findViewById(R.id.confidence_text);
        categoryText = view.findViewById(R.id.category_text);
        breakfastText = view.findViewById(R.id.breakfast_text);
        lunchText = view.findViewById(R.id.lunch_text);
        dinnerText = view.findViewById(R.id.dinner_text);
        precautionsText = view.findViewById(R.id.precautions_text);

        // Initially hide results
        resultScrollView.setVisibility(View.GONE);
        errorContainer.setVisibility(View.GONE);
        loadingProgressBar.setVisibility(View.VISIBLE);
    }

    private void extractArguments() {
        if (getArguments() != null) {
            String imageUriString = getArguments().getString("imageUri");
            if (imageUriString != null) {
                selectedImageUri = Uri.parse(imageUriString);
                resultImageView.setImageURI(selectedImageUri);
            }

            userEmail = getArguments().getString("userEmail");
            Log.d(TAG, "User email: " + userEmail);
        }
    }

    private void setupListeners() {
        retryButton.setOnClickListener(v -> {
            errorContainer.setVisibility(View.GONE);
            loadingProgressBar.setVisibility(View.VISIBLE);
            callPetPredictionAPI();
        });

        backButton.setOnClickListener(v -> {
            getParentFragmentManager().popBackStack();
        });
    }

    private void callPetPredictionAPI() {
        if (selectedImageUri == null) {
            showError("No image selected");
            return;
        }

        try {
            // Compress image before sending
            File compressedImageFile = ImageUtils.compressBitmap(getContext(), selectedImageUri);
            Log.d(TAG, "Image file size: " + ImageUtils.getFileSizeInMB(compressedImageFile));

            // Create multipart request body
            RequestBody imageRequestBody = RequestBody.create(MediaType.parse("image/jpeg"), compressedImageFile);
            MultipartBody.Part imagePart = MultipartBody.Part.createFormData("file", compressedImageFile.getName(), imageRequestBody);

            // Make API call
            ApiClient.getApiService().predictPet(imagePart).enqueue(new Callback<PetResponse>() {
                @Override
                public void onResponse(@NonNull Call<PetResponse> call, @NonNull Response<PetResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        PetResponse petResponse = response.body();
                        Log.d(TAG, "API Response: " + petResponse);
                        displayResults(petResponse);
                    } else {
                        String errorMsg = "API Error: " + response.code();
                        Log.e(TAG, errorMsg);
                        showError(errorMsg);
                    }
                }

                @Override
                public void onFailure(@NonNull Call<PetResponse> call, @NonNull Throwable t) {
                    String errorMsg = "Network Error: " + (t.getMessage() != null ? t.getMessage() : "Unknown error");
                    Log.e(TAG, "API Call Failed: ", t);
                    showError(errorMsg);
                }
            });

        } catch (Exception e) {
            String errorMsg = "Error preparing image: " + e.getMessage();
            Log.e(TAG, errorMsg, e);
            showError(errorMsg);
        }
    }

    private void displayResults(PetResponse petResponse) {
        loadingProgressBar.setVisibility(View.GONE);
        errorContainer.setVisibility(View.GONE);
        resultScrollView.setVisibility(View.VISIBLE);

        try {
            // Extract data from response
            PetResponse.Classification classification = petResponse.getClassification();
            PetResponse.DietProtocol diet = petResponse.getDietProtocol();
            String precautions = petResponse.getVeterinaryPrecautions();

            // Update pet info
            petNameText.setText("Name: " + classification.getTopLabel());
            confidenceText.setText("Confidence: " + classification.getConfidence());
            categoryText.setText("Category: " + classification.getGeneralCategory());

            // Update diet information
            breakfastText.setText("🌅 BREAKFAST\n\n" + diet.getBreakfast());
            lunchText.setText("☀️ LUNCH\n\n" + diet.getLunch());
            dinnerText.setText("🌙 DINNER\n\n" + diet.getDinner());

            // Update precautions
            precautionsText.setText("⚠️ PRECAUTIONS\n\n" + precautions);

            Log.d(TAG, "Results displayed successfully");

        } catch (Exception e) {
            Log.e(TAG, "Error displaying results: " + e.getMessage(), e);
            showError("Error displaying results");
        }
    }

    private void showError(String message) {
        loadingProgressBar.setVisibility(View.GONE);
        resultScrollView.setVisibility(View.GONE);
        errorContainer.setVisibility(View.VISIBLE);
        errorMessage.setText(message);

        Log.e(TAG, "Error shown: " + message);
    }
}

