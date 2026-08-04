package com.example.pet.petai.fragment;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import com.example.pet.R;
import com.example.pet.petai.utils.ImageUtils;

public class ShelterUploadFragment extends Fragment {

    private static final String TAG = "ShelterUploadFragment";

    private ImageView imagePreview;
    private TextView selectedFileInfo;
    private Button selectImageButton;
    private Button analyzeButton;
    private Uri selectedImageUri = null;

    private ActivityResultLauncher<Intent> galleryLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Initialize the gallery launcher
        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == getActivity().RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        if (imageUri != null) {
                            selectedImageUri = imageUri;
                            displayImagePreview();
                        }
                    }
                }
        );
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        Log.d(TAG, "=== onCreateView() called ===");
        Log.d(TAG, "Inflating layout: R.layout.fragment_shelter_upload");

        View view = inflater.inflate(R.layout.fragment_shelter_upload, container, false);

        Log.d(TAG, "✓ Layout inflated successfully");
        Log.d(TAG, "View: " + view);
        Log.d(TAG, "=== onCreateView() finished ===");

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Log.d(TAG, ">>> onViewCreated() called");
        initializeViews(view);
        Log.d(TAG, "✓ Views initialized");
        setupListeners();
        Log.d(TAG, "✓ Listeners set up");
        Log.d(TAG, ">>> onViewCreated() finished");
    }

    private void initializeViews(View view) {
        Log.d(TAG, "Initializing views from fragment layout...");

        imagePreview = view.findViewById(R.id.image_preview);
        Log.d(TAG, (imagePreview != null ? "✓" : "✗") + " image_preview: " + imagePreview);

        selectedFileInfo = view.findViewById(R.id.selected_file_info);
        Log.d(TAG, (selectedFileInfo != null ? "✓" : "✗") + " selected_file_info: " + selectedFileInfo);

        selectImageButton = view.findViewById(R.id.select_image_button);
        Log.d(TAG, (selectImageButton != null ? "✓" : "✗") + " select_image_button: " + selectImageButton);

        analyzeButton = view.findViewById(R.id.analyze_button);
        Log.d(TAG, (analyzeButton != null ? "✓" : "✗") + " analyze_button: " + analyzeButton);

        // Initially disable analyze button
        if (analyzeButton != null) {
            analyzeButton.setEnabled(false);
            analyzeButton.setAlpha(0.5f);
            Log.d(TAG, "✓ Analyze button disabled");
        }

        Log.d(TAG, "View initialization complete");
    }

    private void setupListeners() {
        Log.d(TAG, "Setting up listeners...");

        if (selectImageButton != null) {
            selectImageButton.setOnClickListener(v -> {
                Log.d(TAG, "Select Image button clicked");
                openGallery();
            });
            Log.d(TAG, "✓ Select Image button listener attached");
        } else {
            Log.w(TAG, "⚠ selectImageButton is NULL!");
        }

        if (analyzeButton != null) {
            analyzeButton.setOnClickListener(v -> {
                Log.d(TAG, "Analyze button clicked");
                analyzeImage();
            });
            Log.d(TAG, "✓ Analyze button listener attached");
        } else {
            Log.w(TAG, "⚠ analyzeButton is NULL!");
        }

        Log.d(TAG, "Listeners setup complete");
    }

    private void openGallery() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        galleryLauncher.launch(intent);
    }

    private void displayImagePreview() {
        try {
            imagePreview.setImageURI(selectedImageUri);

            // Get file size info
            String fileInfo = "Image selected: " + selectedImageUri.getLastPathSegment();
            selectedFileInfo.setText(fileInfo);
            selectedFileInfo.setVisibility(View.VISIBLE);

            // Enable analyze button
            analyzeButton.setEnabled(true);
            analyzeButton.setAlpha(1.0f);

            Log.d(TAG, "Image preview set: " + selectedImageUri);
        } catch (Exception e) {
            Log.e(TAG, "Error displaying preview: " + e.getMessage());
            Toast.makeText(getContext(), "Error loading image preview", Toast.LENGTH_SHORT).show();
        }
    }

    private void analyzeImage() {
        if (selectedImageUri == null) {
            Toast.makeText(getContext(), "Please select an image first", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            // Pass image URI to result fragment via Bundle
            ShelterResultFragment resultFragment = new ShelterResultFragment();
            Bundle args = new Bundle();
            args.putString("imageUri", selectedImageUri.toString());

            // Pass any shelter email if available
            if (getArguments() != null) {
                String userEmail = getArguments().getString("userEmail");
                if (userEmail != null) {
                    args.putString("userEmail", userEmail);
                }
            }

            resultFragment.setArguments(args);

            // Replace fragment with smooth transition
            getParentFragmentManager().beginTransaction()
                    .setCustomAnimations(
                            android.R.anim.fade_in,
                            android.R.anim.fade_out,
                            android.R.anim.fade_in,
                            android.R.anim.fade_out
                    )
                    .replace(R.id.fragment_container, resultFragment)
                    .addToBackStack(null)
                    .commit();

            Log.d(TAG, "Navigating to result fragment");
        } catch (Exception e) {
            Log.e(TAG, "Error analyzing image: " + e.getMessage());
            Toast.makeText(getContext(), "Error processing image", Toast.LENGTH_SHORT).show();
        }
    }
}

