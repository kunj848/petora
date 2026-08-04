package com.example.pet;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.pet.adapters.FoodPetAdapter;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * FoodDetailsActivity - Form to add food details for pets
 * Features:
 * - Pet selection from Firestore
 * - Auto-fill pet data (ID, Name, Image)
 * - Food type selection (Breakfast, Lunch, Dinner)
 * - Save food details to Firestore
 * - Modern neon + minimal UI design
 */
public class FoodDetailsActivity extends AppCompatActivity {

    private static final String TAG = "FoodDetailsActivity";

    // UI Components
    private TextInputLayout tilPetId, tilPetName;
    private ImageView ivPetImage;
    private EditText etFoodDescription;
    private MaterialButton btnSave, btnCancel;
    private RecyclerView rvPets;
    private ProgressBar progressBar;
    private MaterialCardView cardPetImage;
    private TextInputLayout tilFoodType;

    // Data
    private FirebaseFirestore db;
    private String userEmail;
    private String shelterId;
    private String foodType;
    private FoodPetAdapter petAdapter;
    private List<PetModel> petList;
    private PetModel selectedPet;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_food_details);

        // Initialize Firestore
        db = FirebaseFirestore.getInstance();

        // Get data from Intent
        Intent intent = getIntent();
        userEmail = intent.getStringExtra("userEmail");
        shelterId = intent.getStringExtra("shelterId");
        foodType = intent.getStringExtra("foodType");

        Log.d(TAG, "FoodDetailsActivity opened with foodType: " + foodType + ", userEmail: " + userEmail);

        initializeUI();
        fetchPetsFromFirestore();
    }

    private void initializeUI() {
        // Find views
        tilPetId = findViewById(R.id.til_pet_id);
        tilPetName = findViewById(R.id.til_pet_name);
        tilFoodType = findViewById(R.id.til_food_type);
        ivPetImage = findViewById(R.id.iv_pet_image);
        cardPetImage = findViewById(R.id.card_pet_image);
        etFoodDescription = findViewById(R.id.et_food_description);
        btnSave = findViewById(R.id.btn_save);
        btnCancel = findViewById(R.id.btn_cancel);
        rvPets = findViewById(R.id.rv_pets);
        progressBar = findViewById(R.id.progress_bar);

        // Set food type display
        if (tilFoodType != null && tilFoodType.getEditText() != null) {
            tilFoodType.getEditText().setText(foodType != null ? foodType : "Breakfast");
            tilFoodType.getEditText().setEnabled(false);
        }

        // Setup RecyclerView
        petList = new ArrayList<>();
        petAdapter = new FoodPetAdapter(petList, this::onPetSelected);
        rvPets.setLayoutManager(new LinearLayoutManager(this));
        rvPets.setAdapter(petAdapter);

        // Button listeners
        btnSave.setOnClickListener(v -> saveFoodDetails());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void fetchPetsFromFirestore() {
        progressBar.setVisibility(android.view.View.VISIBLE);

        // Query pets uploaded by current shelter
        db.collection("Pets")
                .whereEqualTo("shelterEmail", userEmail)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    petList.clear();
                    if (querySnapshot != null && !querySnapshot.isEmpty()) {
                        for (int i = 0; i < querySnapshot.size(); i++) {
                            PetModel pet = querySnapshot.getDocuments().get(i).toObject(PetModel.class);
                            if (pet != null) {
                                pet.setPetId(querySnapshot.getDocuments().get(i).getId());
                                petList.add(pet);
                                Log.d(TAG, "Pet fetched: " + pet.getPetName());
                            }
                        }
                        petAdapter.notifyDataSetChanged();
                        progressBar.setVisibility(android.view.View.GONE);

                        if (petList.isEmpty()) {
                            Toast.makeText(this, "No pets found for this shelter", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, "No pets found", Toast.LENGTH_SHORT).show();
                        progressBar.setVisibility(android.view.View.GONE);
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error fetching pets: " + e.getMessage());
                    Toast.makeText(this, "Error fetching pets: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    progressBar.setVisibility(android.view.View.GONE);
                });
    }

    private void onPetSelected(PetModel pet) {
        selectedPet = pet;
        Log.d(TAG, "Pet selected: " + pet.getPetName());

        // Auto-fill form
        if (tilPetId != null && tilPetId.getEditText() != null) {
            tilPetId.getEditText().setText(pet.getPetId() != null ? pet.getPetId() : "");
        }

        if (tilPetName != null && tilPetName.getEditText() != null) {
            tilPetName.getEditText().setText(pet.getPetName() != null ? pet.getPetName() : "");
        }

        // Load pet image with Glide
        if (pet.getPetImageUrl() != null && !pet.getPetImageUrl().isEmpty()) {
            Glide.with(this)
                    .load(pet.getPetImageUrl())
                    .placeholder(R.drawable.ic_pet_placeholder)
                    .error(R.drawable.ic_pet_placeholder)
                    .into(ivPetImage);
            cardPetImage.setVisibility(android.view.View.VISIBLE);
        } else {
            cardPetImage.setVisibility(android.view.View.GONE);
            Toast.makeText(this, "No image available for this pet", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveFoodDetails() {
        // Validation
        if (selectedPet == null) {
            Toast.makeText(this, "Please select a pet", Toast.LENGTH_SHORT).show();
            return;
        }

        String description = etFoodDescription.getText().toString().trim();
        if (description.isEmpty()) {
            Toast.makeText(this, "Please enter food description", Toast.LENGTH_SHORT).show();
            etFoodDescription.requestFocus();
            return;
        }

        progressBar.setVisibility(android.view.View.VISIBLE);
        btnSave.setEnabled(false);

        // Create food details document
        Map<String, Object> foodDetails = new HashMap<>();
        foodDetails.put("userEmail", userEmail);
        foodDetails.put("shelterId", shelterId);
        foodDetails.put("petId", selectedPet.getPetId());
        foodDetails.put("petName", selectedPet.getPetName());
        foodDetails.put("petImageUrl", selectedPet.getPetImageUrl());
        foodDetails.put("foodType", foodType);
        foodDetails.put("description", description);
        foodDetails.put("timestamp", new Date());
        foodDetails.put("createdAt", System.currentTimeMillis());

        // Save to Firestore
        db.collection("shelter_food")
                .add(foodDetails)
                .addOnSuccessListener(documentReference -> {
                    Log.d(TAG, "Food details saved: " + documentReference.getId());
                    Toast.makeText(FoodDetailsActivity.this, "Food details saved successfully!", Toast.LENGTH_SHORT).show();
                    progressBar.setVisibility(android.view.View.GONE);
                    btnSave.setEnabled(true);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error saving food details: " + e.getMessage());
                    Toast.makeText(FoodDetailsActivity.this, "Error saving: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    progressBar.setVisibility(android.view.View.GONE);
                    btnSave.setEnabled(true);
                });
    }
}


