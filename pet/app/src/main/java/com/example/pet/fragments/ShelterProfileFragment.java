package com.example.pet.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.pet.LoginActivity;
import com.example.pet.R;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import de.hdodenhof.circleimageview.CircleImageView;

/**
 * Shelter Profile Fragment
 * 
 * Displays Shelter profile information fetched from Firestore "users" collection.
 * Uses shelterId to query and fetch shelter name.
 */
public class ShelterProfileFragment extends Fragment {

    private static final String TAG = "ShelterProfileFrag";
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private String shelterId;

    // UI Components
    private CircleImageView profileImage;
    private TextView profileName;
    private TextView tvShelterId;
    private MaterialButton btnUpdateProfile, logoutBtn;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_shelter_profile, container, false);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Get shelterId from Bundle
        if (getArguments() != null) {
            shelterId = getArguments().getString("shelterId");
            Log.d(TAG, "Shelter ID from bundle: " + shelterId);
        }

        // Initialize UI components
        initializeViews(view);
        
        // Load shelter profile data from Firestore
        if (shelterId != null && !shelterId.isEmpty()) {
            loadShelterProfile();
        } else {
            showError("Shelter ID not found");
        }

        // Setup button listeners
        btnUpdateProfile.setOnClickListener(v -> saveChanges());
        logoutBtn.setOnClickListener(v -> logout());

        return view;
    }

    private void initializeViews(View view) {
        profileImage = view.findViewById(R.id.profile_image);
        profileName = view.findViewById(R.id.profile_name);
        tvShelterId = view.findViewById(R.id.profile_id);
        btnUpdateProfile = view.findViewById(R.id.btn_update_profile);
        logoutBtn = view.findViewById(R.id.logout_btn);

        // Verify views are not null
        if (profileName == null) {
            Log.e(TAG, "profile_name view not found in layout");
        }
        if (tvShelterId == null) {
            Log.e(TAG, "profile_id view not found in layout");
        }
    }

    private void loadShelterProfile() {
        // Query Firestore "users" collection where shelterId matches
        Log.d(TAG, "Querying Firestore for shelterId: " + shelterId);

        db.collection("users")
                .whereEqualTo("shelterId", shelterId)
                .limit(1)
                .get()
                .addOnSuccessListener(querySnapshots -> {
                    if (!querySnapshots.isEmpty()) {
                        QueryDocumentSnapshot doc = (QueryDocumentSnapshot) querySnapshots.getDocuments().get(0);

                        // Extract data safely
                        String name = doc.getString("name");
                        String imageUrl = doc.getString("imageUrl");

                        Log.d(TAG, "Shelter data fetched - Name: " + name + ", ShelterId: " + shelterId);

                        // Display shelter name
                        if (profileName != null) {
                            profileName.setText(name != null ? name : "Unknown Shelter");
                        }

                        // Display shelter ID
                        if (tvShelterId != null) {
                            tvShelterId.setText(shelterId != null ? shelterId : "SHELTER-XXXX");
                        }

                        // Load profile image if available
                        if (imageUrl != null && !imageUrl.isEmpty() && profileImage != null) {
                            Glide.with(this)
                                    .load(imageUrl)
                                    .placeholder(R.drawable.ic_profile_placeholder)
                                    .error(R.drawable.ic_profile_placeholder)
                                    .into(profileImage);
                        }
                    } else {
                        Log.w(TAG, "No shelter found with shelterId: " + shelterId);
                        showError("Shelter profile not found");

                        // Set default ID display
                        if (tvShelterId != null) {
                            tvShelterId.setText(shelterId);
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error fetching shelter profile: " + e.getMessage(), e);
                    showError("Error loading profile: " + e.getMessage());
                });
    }

    private void saveChanges() {
        // Note: Profile name is read-only from Firestore
        Log.d(TAG, "Save changes requested");
        Toast.makeText(getContext(), "Profile is read-only. Changes synced from Firestore.", Toast.LENGTH_SHORT).show();
    }

    private void showError(String message) {
        if (getContext() != null) {
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        }
        Log.e(TAG, message);
    }

    private void logout() {
        mAuth.signOut();
        Intent intent = new Intent(getActivity(), LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        if (getActivity() != null) {
            getActivity().finish();
        }
    }
}
