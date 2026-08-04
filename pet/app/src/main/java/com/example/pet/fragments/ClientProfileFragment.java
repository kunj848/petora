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
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import de.hdodenhof.circleimageview.CircleImageView;

/**
 * Client Profile Fragment - Simplified
 *
 * Features:
 * - Profile display with image loading
 * - Role-based data filtering
 * - Edit Profile & Logout actions
 */
public class ClientProfileFragment extends Fragment {

    private static final String TAG = "ClientProfileFragment";
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String userEmail;
    private String clientId;
    private String role;
    private String docId;

    // UI Components
    private CircleImageView profileImage;
    private TextView nameText;
    private TextView emailText;
    private TextView roleText;
    private TextView idText;
    private MaterialButton logoutBtn;
    private MaterialButton editProfileBtn;
    private FloatingActionButton editImageBtn;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_client_profile, container, false);
        
        Log.d(TAG, "✅ ClientProfileFragment created");
        
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        
        // Get user data from Bundle
        if (getArguments() != null) {
            userEmail = getArguments().getString("userEmail");
            clientId = getArguments().getString("clientId");
            docId = getArguments().getString("docId");
            Log.d(TAG, "Data from bundle - Email: " + userEmail + ", ClientId: " + clientId);
        }
        
        // Fallback to Firebase Auth
        if (userEmail == null || userEmail.isEmpty()) {
            if (mAuth.getCurrentUser() != null && mAuth.getCurrentUser().getEmail() != null) {
                userEmail = mAuth.getCurrentUser().getEmail();
            } else {
                showError("User not found");
                return view;
            }
        }
        
        // Initialize views
        initializeViews(view);
        
        // Load profile data
        loadClientProfile();
        
        // Setup button listeners
        logoutBtn.setOnClickListener(v -> logout());
        editProfileBtn.setOnClickListener(v -> showEditProfileDialog());
        editImageBtn.setOnClickListener(v -> showEditImageDialog());

        return view;
    }
    
    /**
     * Initialize all UI components
     */
    private void initializeViews(View view) {
        profileImage = view.findViewById(R.id.profile_image);
        nameText = view.findViewById(R.id.profile_name);
        emailText = view.findViewById(R.id.profile_email);
        roleText = view.findViewById(R.id.profile_role);
        idText = view.findViewById(R.id.profile_id);
        logoutBtn = view.findViewById(R.id.logout_btn);
        editProfileBtn = view.findViewById(R.id.btn_edit_profile);
        editImageBtn = view.findViewById(R.id.btn_edit_image);
    }
    
    /**
     * Load client profile data from Firestore
     */
    private void loadClientProfile() {
        if (userEmail == null || userEmail.isEmpty()) {
            Log.e(TAG, "Cannot load profile: userEmail is null");
            showError("User email is missing");
            return;
        }
        
        db.collection("users")
                .whereEqualTo("email", userEmail)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            try {
                                docId = document.getId();
                                clientId = document.getString("clientId");

                                String name = document.getString("name");
                                String email = document.getString("email");
                                role = document.getString("role");
                                String imageUrl = document.getString("imageUrl");
                                
                                Log.d(TAG, "Profile loaded - Name: " + name + ", ClientId: " + clientId);

                                // Display profile data
                                nameText.setText(name != null && !name.isEmpty() ? name : "User");
                                emailText.setText(email != null && !email.isEmpty() ? email : "N/A");
                                
                                if (role != null && !role.isEmpty()) {
                                    String displayRole = role.substring(0, 1).toUpperCase() + role.substring(1);
                                    roleText.setText(displayRole);
                                } else {
                                    roleText.setText("Unknown");
                                }
                                
                                idText.setText(clientId != null && !clientId.isEmpty() ? clientId : "Not Assigned");
                                loadProfileImage(imageUrl);
                                
                                break;
                            } catch (Exception e) {
                                Log.e(TAG, "Error parsing profile", e);
                                showError("Error loading profile");
                            }
                        }
                    } else {
                        Log.e(TAG, "No document found for email: " + userEmail);
                        showError("Profile not found");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error fetching profile from Firestore", e);
                    showError("Failed to load profile");
                });
    }
    
    /**
     * Load profile image using Glide
     */
    private void loadProfileImage(String imageUrl) {
        if (imageUrl != null && !imageUrl.isEmpty()) {
            Log.d(TAG, "Loading image from URL: " + imageUrl);
            Glide.with(this)
                    .load(imageUrl)
                    .placeholder(R.drawable.ic_profile_placeholder)
                    .error(R.drawable.ic_profile_placeholder)
                    .into(profileImage);
        } else {
            Log.d(TAG, "No image URL, using placeholder");
            profileImage.setImageResource(R.drawable.ic_profile_placeholder);
        }
    }

    /**
     * Show edit profile dialog (placeholder)
     */
    private void showEditProfileDialog() {
        Toast.makeText(getContext(), "Edit profile coming soon", Toast.LENGTH_SHORT).show();
    }
    
    /**
     * Show edit image dialog (placeholder)
     */
    private void showEditImageDialog() {
        Toast.makeText(getContext(), "Edit image coming soon", Toast.LENGTH_SHORT).show();
    }
    
    /**
     * Show error message
     */
    private void showError(String message) {
        Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        Log.e(TAG, message);
    }
    
    /**
     * Logout user and navigate to login
     */
    private void logout() {
        mAuth.signOut();
        Log.d(TAG, "User logged out");
        Toast.makeText(getContext(), "Logged out successfully", Toast.LENGTH_SHORT).show();
        
        Intent intent = new Intent(getActivity(), LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        
        if (getActivity() != null) {
            getActivity().finish();
        }
    }
}
