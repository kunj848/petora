package com.example.pet.fragments;

import android.app.Dialog;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.bumptech.glide.Glide;
import com.example.pet.R;
import com.example.pet.models.PetModel;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class AdminHomeFragment extends Fragment {

    private static final String TAG = "AdminHomeFragment";
    private FirebaseFirestore db;
    private TextView tvPetCount, tvStoreCount, tvUserCount, tvPendingRequests;
    private TextView tvApprovedCount, tvPendingCount, tvRejectedCount;
    private LinearLayout adminPetContainer, adminStoreContainer;
    private TextView tvViewAllPets, tvViewAllShelters;
    private List<ListenerRegistration> registrations = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_home, container, false);

        db = FirebaseFirestore.getInstance();

        // Initialize Views
        tvPetCount = view.findViewById(R.id.tvPetCount);
        tvStoreCount = view.findViewById(R.id.tvStoreCount);
        tvUserCount = view.findViewById(R.id.tvUserCount);
        adminPetContainer = view.findViewById(R.id.adminPetContainer);
        adminStoreContainer = view.findViewById(R.id.adminStoreContainer);
        tvViewAllPets = view.findViewById(R.id.tvViewAllPets);
        tvViewAllShelters = view.findViewById(R.id.tvViewAllShelters);

        setupNavigation();
        startRealTimeUpdates();

        return view;
    }

    private void setupNavigation() {
        if (tvViewAllPets != null) {
            tvViewAllPets.setOnClickListener(v -> navigateToFragment(new AdminClientsFragment()));
        }
        if (tvViewAllShelters != null) {
            tvViewAllShelters.setOnClickListener(v -> navigateToFragment(new AdminSheltersFragment()));
        }
    }

    private void navigateToFragment(Fragment fragment) {
        FragmentTransaction transaction = getParentFragmentManager().beginTransaction();
        transaction.setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out);
        transaction.replace(R.id.admin_fragment_container, fragment);
        transaction.addToBackStack(null);
        transaction.commit();
    }

    private void startRealTimeUpdates() {
        // Real-time listener for recent pets
        registrations.add(db.collection("Pets")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(5)
                .addSnapshotListener((value, error) -> {
                    if (error != null) return;
                    if (value != null && adminPetContainer != null) {
                        adminPetContainer.removeAllViews();
                        for (QueryDocumentSnapshot doc : value) {
                            PetModel pet = doc.toObject(PetModel.class);
                            pet.setPetId(doc.getId());
                            addPetCard(pet);
                        }
                    }
                }));

        // Verified Shelter Display
        registrations.add(db.collection("users")
                .whereEqualTo("role", "shelter")
                .addSnapshotListener((value, error) -> {
                    if (error != null) return;
                    if (value != null && adminStoreContainer != null) {
                        adminStoreContainer.removeAllViews();
                        for (QueryDocumentSnapshot doc : value) {
                            displayShelterOrUser(doc);
                        }
                    }
                }));

        // Stats Listeners
        registrations.add(db.collection("Pets").addSnapshotListener((v, e) -> { if (v != null) tvPetCount.setText(String.valueOf(v.size())); }));
        registrations.add(db.collection("users").whereEqualTo("role", "shelter").addSnapshotListener((v, e) -> { if (v != null) tvStoreCount.setText(String.valueOf(v.size())); }));
        registrations.add(db.collection("users").whereEqualTo("role", "client").addSnapshotListener((v, e) -> { if (v != null) tvUserCount.setText(String.valueOf(v.size())); }));
        
        // Adoption Requests Stat
        registrations.add(db.collection("AdoptionRequests")
                .whereEqualTo("status", "pending")
                .addSnapshotListener((v, e) -> { 
                    if (v != null && tvPendingRequests != null) tvPendingRequests.setText(String.valueOf(v.size())); 
                }));

        // User Status Count Listeners
        registrations.add(db.collection("users").whereEqualTo("status", "approved").addSnapshotListener((v, e) -> { if (v != null && tvApprovedCount != null) tvApprovedCount.setText(String.valueOf(v.size())); }));
        registrations.add(db.collection("users").whereEqualTo("status", "pending").addSnapshotListener((v, e) -> { if (v != null && tvPendingCount != null) tvPendingCount.setText(String.valueOf(v.size())); }));
        registrations.add(db.collection("users").whereEqualTo("status", "rejected").addSnapshotListener((v, e) -> { if (v != null && tvRejectedCount != null) tvRejectedCount.setText(String.valueOf(v.size())); }));
    }

    private void displayShelterOrUser(QueryDocumentSnapshot doc) {
        String role = doc.getString("role");
        String name = doc.getString("name");
        String email = doc.getString("email");
        boolean isVerified = Boolean.TRUE.equals(doc.getBoolean("verified"));

        View cardView = LayoutInflater.from(getContext()).inflate(R.layout.admin_pet_list_out, adminStoreContainer, false);
        ImageView ivIcon = cardView.findViewById(R.id.ivAdminPetImage);
        TextView tvTitle = cardView.findViewById(R.id.tvAdminPetName);
        TextView tvSub1 = cardView.findViewById(R.id.tvAdminPetBreed);
        TextView tvSub2 = cardView.findViewById(R.id.tvAdminPetAge);
        MaterialButton btnAction = cardView.findViewById(R.id.btnAdminViewPet);

        if ("shelter".equals(role)) {
            String city = doc.getString("city");
            String sid = doc.getString("shelterId");
            tvTitle.setText(name + (isVerified ? " ✅" : ""));
            tvSub1.setText("City: " + (city != null ? city : "N/A"));
            tvSub2.setText("ID: " + (sid != null ? sid : "N/A"));
            ivIcon.setImageResource(R.drawable.ic_store);

            if (!isVerified) {
                btnAction.setText("Verify");
                btnAction.setVisibility(View.VISIBLE);
                btnAction.setOnClickListener(v -> verifyShelter(doc.getId()));
            } else {
                btnAction.setVisibility(View.GONE);
            }
        } else {
            tvTitle.setText(name);
            tvSub1.setText(email);
            tvSub2.setText("Role: Client");
            ivIcon.setImageResource(R.drawable.ic_profile);
            btnAction.setVisibility(View.GONE);
        }

        applyFadeAnimation(cardView);
        adminStoreContainer.addView(cardView);
    }

    private void verifyShelter(String docId) {
        db.collection("users").document(docId)
                .update("verified", true)
                .addOnSuccessListener(aVoid -> Toast.makeText(getContext(), "Shelter Verified Successfully", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(getContext(), "Verification Failed", Toast.LENGTH_SHORT).show());
    }

    private void addPetCard(PetModel pet) {
        View cardView = LayoutInflater.from(getContext()).inflate(R.layout.admin_pet_list_out, adminPetContainer, false);

        // Set text fields
        ((TextView)cardView.findViewById(R.id.tvAdminPetName)).setText(pet.getName());
        ((TextView)cardView.findViewById(R.id.tvAdminPetBreed)).setText(pet.getBreed());
        ((TextView)cardView.findViewById(R.id.tvAdminPetAge)).setText(pet.getAge());
        
        // Load pet image with proper error handling
        ImageView ivPetImage = cardView.findViewById(R.id.ivAdminPetImage);
        loadPetImage(ivPetImage, pet.getImageUrl(), pet.getName());

        applyFadeAnimation(cardView);
        adminPetContainer.addView(cardView);
    }

    /**
     * Load pet image from Firebase Storage URL with proper error handling
     * @param imageView Target ImageView to display the image
     * @param imageUrl Firebase Storage URL (from Firestore)
     * @param petName Pet name for logging purposes
     */
    private void loadPetImage(ImageView imageView, String imageUrl, String petName) {
        // Debug logging
        Log.d(TAG, "Loading image for pet: " + petName + " | URL: " + imageUrl);

        // Safety check for null or empty URL
        if (imageUrl == null || imageUrl.trim().isEmpty()) {
            Log.w(TAG, "Image URL is null or empty for pet: " + petName);
            imageView.setImageResource(R.drawable.ic_pet_placeholder);
            return;
        }

        try {
            Glide.with(this)
                    .load(imageUrl)
                    .placeholder(R.drawable.ic_pet_placeholder)  // Show while loading
                    .error(R.drawable.ic_pet_placeholder)         // Show on error
                    .timeout(10000)                               // 10 second timeout
                    .centerCrop()
                    .into(imageView);

            Log.d(TAG, "Image load initiated successfully for: " + petName);
        } catch (Exception e) {
            Log.e(TAG, "Error loading image for pet " + petName + ": " + e.getMessage(), e);
            imageView.setImageResource(R.drawable.ic_pet_placeholder);
        }
    }

    private void applyFadeAnimation(View view) {
        Animation anim = AnimationUtils.loadAnimation(getContext(), android.R.anim.fade_in);
        anim.setDuration(500);
        view.startAnimation(anim);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        for (ListenerRegistration reg : registrations) if (reg != null) reg.remove();
    }
}
