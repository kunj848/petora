package com.example.pet;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

/**
 * ShelterProfileActivity - Display and manage shelter profile
 *
 * Fetches shelter data from Firestore using shelterId
 * Displays profile information including name, email, phone, address, city, and ID
 */
public class ShelterProfileActivity extends AppCompatActivity {

    private static final String TAG = "ShelterProfileActivity";

    // UI Components
    private ImageView profileImage;
    private TextInputEditText etName, etEmail;
    private TextView profileRole, profileId, profileIdLabel;
    private MaterialButton btnUpdateProfile, logoutBtn;

    // Firebase
    private FirebaseFirestore db;

    // Data variables
    private String shelterId;
    private String userEmail;
    private String userRole;
    private String documentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.fragment_shelter_profile);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();

        // Initialize UI components
        initializeViews();

        // Get data from Intent
        getIntentData();

        // Setup listeners
        setupListeners();

        // Load profile data
        if (shelterId != null && !shelterId.isEmpty()) {
            loadShelterProfile();
        } else {
            showError("Shelter ID missing");
        }
    }

    /**
     * Initialize all UI components
     */
    private void initializeViews() {
        profileImage = findViewById(R.id.profile_image);
        profileRole = findViewById(R.id.profile_role);
        profileId = findViewById(R.id.profile_id);
        profileIdLabel = findViewById(R.id.profile_id_label);
        btnUpdateProfile = findViewById(R.id.btn_update_profile);
        logoutBtn = findViewById(R.id.logout_btn);
    }

    /**
     * Retrieve data from Intent
     */
    private void getIntentData() {
        Intent intent = getIntent();

        if (intent != null) {
            shelterId = intent.getStringExtra("shelterId");
            userEmail = intent.getStringExtra("userEmail");
            userRole = intent.getStringExtra("userRole");
            documentId = intent.getStringExtra("userDocId");

            Log.d(TAG, "Intent Data - ShelterID: " + shelterId + ", Email: " + userEmail + ", Role: " + userRole);
        } else {
            Log.e(TAG, "Intent is null");
        }
    }

    /**
     * Setup button listeners
     */
    private void setupListeners() {
        // Update profile button
        if (btnUpdateProfile != null) {
            btnUpdateProfile.setOnClickListener(v -> updateProfile());
        }

        // Logout button
        if (logoutBtn != null) {
            logoutBtn.setOnClickListener(v -> logout());
        }
    }

    /**
     * Load shelter profile from Firestore using shelterId
     */
    private void loadShelterProfile() {
        Log.d(TAG, "Loading shelter profile for shelterId: " + shelterId);

        db.collection("users")
                .whereEqualTo("shelterId", shelterId)
                .limit(1)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        // Found shelter document
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            try {
                                displayProfileData(document);
                                Log.d(TAG, "✅ Profile loaded successfully");
                            } catch (Exception e) {
                                Log.e(TAG, "Error displaying profile data", e);
                                showError("Error loading profile: " + e.getMessage());
                            }
                        }
                    } else {
                        Log.e(TAG, "❌ No shelter document found for shelterId: " + shelterId);
                        showError("Profile not found");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "❌ Firestore query failed", e);
                    showError("Failed to load profile: " + e.getMessage());
                });
    }

    /**
     * Display profile data in UI
     */
    private void displayProfileData(QueryDocumentSnapshot document) {
        try {
            // Extract data from Firestore
            String name = document.getString("name");
            String email = document.getString("email");
            String phone = document.getString("phone");
            String address = document.getString("address");
            String city = document.getString("city");
            String role = document.getString("role");
            String shelterIdFromDb = document.getString("shelterId");
            String imageUrl = document.getString("imageUrl");

            // Save document ID for updates
            documentId = document.getId();

            // Display name
            if (name != null && !name.isEmpty()) {
                etName.setText(name);
            }

            // Display email (read-only)
            if (email != null && !email.isEmpty()) {
                etEmail.setText(email);
            }

            // Display role
            if (profileRole != null && role != null) {
                profileRole.setText(role.substring(0, 1).toUpperCase() + role.substring(1));
            }

            // Display Shelter ID
            if (profileId != null && shelterIdFromDb != null) {
                profileId.setText(shelterIdFromDb);
            }

            // Update ID label
            if (profileIdLabel != null) {
                profileIdLabel.setText("Shelter ID");
            }

            // Load profile image using Glide
            if (imageUrl != null && !imageUrl.isEmpty() && profileImage != null) {
                Glide.with(this)
                        .load(imageUrl)
                        .placeholder(R.drawable.ic_profile_placeholder)
                        .into(profileImage);
            }

            Log.d(TAG, "Profile data displayed successfully");

        } catch (Exception e) {
            Log.e(TAG, "Error parsing profile data", e);
            showError("Error parsing profile: " + e.getMessage());
        }
    }

    /**
     * Update shelter profile in Firestore
     */
    private void updateProfile() {
        try {
            String updatedName = etName.getText().toString().trim();

            // Validate name
            if (updatedName.isEmpty()) {
                etName.setError("Name cannot be empty");
                showError("Please enter a name");
                return;
            }

            // Validate document ID
            if (documentId == null || documentId.isEmpty()) {
                showError("Cannot update profile - ID missing");
                Log.e(TAG, "Document ID is null");
                return;
            }

            // Update in Firestore
            db.collection("users").document(documentId)
                    .update("name", updatedName)
                    .addOnSuccessListener(aVoid -> {
                        Log.d(TAG, "✅ Profile updated successfully");
                        Toast.makeText(ShelterProfileActivity.this,
                                "Profile updated successfully",
                                Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "❌ Failed to update profile", e);
                        showError("Failed to update: " + e.getMessage());
                    });

        } catch (Exception e) {
            Log.e(TAG, "Error during update", e);
            showError("Error: " + e.getMessage());
        }
    }

    /**
     * Logout - redirect to LoginActivity
     */
    private void logout() {
        Log.d(TAG, "Logout clicked");

        Toast.makeText(this, "Logging out...", Toast.LENGTH_SHORT).show();

        // Create intent to LoginActivity
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    /**
     * Show error message
     */
    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        Log.e(TAG, message);
    }
}
