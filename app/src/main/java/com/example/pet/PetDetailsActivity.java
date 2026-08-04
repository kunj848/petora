package com.example.pet;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.pet.helpers.RoleDetectionHelper;
import com.example.pet.models.Pet;
import com.example.pet.models.PetModel;

public class PetDetailsActivity extends AppCompatActivity {

    private static final String TAG = "PetDetailsActivity";
    private ImageView ivPetImage;
    private TextView tvName, tvInfo, tvFullDetails, tvContactDetails;
    private Button btnAddFood, btnViewFood;
    private String currentRole = "client";
    private String petId;
    private String shelterId;
    private PetModel currentPetModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pet_details);

        initializeViews();
        detectUserRole();
        loadPetData();
    }

    private void initializeViews() {
        ivPetImage = findViewById(R.id.ivPetDetailsImage);
        tvName = findViewById(R.id.tvDetailsPetName);
        tvInfo = findViewById(R.id.tvDetailsPetInfo);
        tvFullDetails = findViewById(R.id.tvFullDetails);
        tvContactDetails = findViewById(R.id.tvContactDetails);
        
        // Initialize food buttons
        btnAddFood = findViewById(R.id.btnAddFood);
        btnViewFood = findViewById(R.id.btnViewFood);
        
        // Setup button listeners
        if (btnAddFood != null) {
            btnAddFood.setOnClickListener(v -> {
                Log.d(TAG, "➕ Add Food button clicked");
                openAddFoodActivity();
            });
        }
        
        if (btnViewFood != null) {
            btnViewFood.setOnClickListener(v -> {
                Log.d(TAG, "🍽️ View Food button clicked");
                openFoodListActivity();
            });
        }
    }

    private void loadPetData() {
        // First try to load from individual extras (as requested for Admin flow)
        String petName = getIntent().getStringExtra("petName");
        String petInfo = getIntent().getStringExtra("petInfo");
        String imageBase64 = getIntent().getStringExtra("imageBase64");
        String fullDetails = getIntent().getStringExtra("fullDetails");
        String contactDetails = getIntent().getStringExtra("contactDetails");

        if (petName != null) {
            tvName.setText(petName);
            tvInfo.setText(petInfo != null ? petInfo : "");
            tvFullDetails.setText(fullDetails != null ? fullDetails : "");
            tvContactDetails.setText(contactDetails != null ? contactDetails : "");

            if (imageBase64 != null && !imageBase64.isEmpty()) {
                decodeAndSetImage(imageBase64);
            } else {
                ivPetImage.setImageResource(R.drawable.ic_pet_placeholder);
            }
        } else {
            // Fallback to serializable object (existing flow compatibility)
            Pet pet = (Pet) getIntent().getSerializableExtra("pet_data");
            if (pet != null) {
                displayFromPetObject(pet);
            } else {
                // Try PetModel from intent
                PetModel petModel = (PetModel) getIntent().getSerializableExtra("petModel");
                if (petModel != null) {
                    displayFromPetModel(petModel);
                }
            }
        }
    }

    private void displayFromPetObject(Pet pet) {
        tvName.setText(pet.getName() != null ? pet.getName() : "Unknown");
        tvInfo.setText(pet.getBreed() + " | " + pet.getAge() + " Years");

        StringBuilder details = new StringBuilder();
        details.append("Color: ").append(pet.getColor()).append("\n");
        details.append("Size: ").append(pet.getSize()).append("\n");
        details.append("Gender: ").append(pet.getGender()).append("\n");
        details.append("Location: ").append(pet.getLocation()).append("\n");
        details.append("Description: ").append(pet.getDescription());
        tvFullDetails.setText(details.toString());

        tvContactDetails.setText("Shelter Email: " + pet.getShelterEmail());

        if (pet.getImageBase64() != null && !pet.getImageBase64().isEmpty()) {
            decodeAndSetImage(pet.getImageBase64());
        } else {
            ivPetImage.setImageResource(R.drawable.ic_pet_placeholder);
        }
    }

    /**
     * ✅ Display pet details from PetModel (supports food management)
     */
    private void displayFromPetModel(PetModel pet) {
        // store current pet model for later use when launching AddFoodActivity
        this.currentPetModel = pet;
        // Capture petId and shelterId
        petId = pet.getPetId();
        shelterId = pet.getShelterId();

        tvName.setText(pet.getName() != null ? pet.getName() : "Unknown");
        
        String breed = pet.getBreed() != null ? pet.getBreed() : "Unknown";
        String age = pet.getAge() != null ? pet.getAge() : "N/A";
        tvInfo.setText(breed + " | " + age + " years");

        StringBuilder details = new StringBuilder();
        details.append("Type: ").append(pet.getType() != null ? pet.getType() : "N/A").append("\n");
        details.append("Color: ").append(pet.getColor() != null ? pet.getColor() : "N/A").append("\n");
        details.append("Size: ").append(pet.getSize() != null ? pet.getSize() : "N/A").append("\n");
        details.append("Gender: ").append(pet.getGender() != null ? pet.getGender() : "N/A").append("\n");
        details.append("Location: ").append(pet.getLocation() != null ? pet.getLocation() : "N/A").append("\n");
        details.append("Personality: ").append(pet.getPersonality() != null ? pet.getPersonality() : "N/A").append("\n");
        details.append("Vaccination: ").append(pet.getVaccinationStatus() != null ? pet.getVaccinationStatus() : "N/A").append("\n");
        details.append("Description: ").append(pet.getDescription() != null ? pet.getDescription() : "N/A");
        tvFullDetails.setText(details.toString());

        tvContactDetails.setText("Shelter: " + (pet.getShelterName() != null ? pet.getShelterName() : "N/A"));

        // Load image
        String imageData = pet.getImageUrl() != null ? pet.getImageUrl() : pet.getImageBase64();
        if (imageData != null && !imageData.isEmpty()) {
            if (imageData.startsWith("http")) {
                Glide.with(this)
                        .load(imageData)
                        .placeholder(R.drawable.ic_pet_placeholder)
                        .error(R.drawable.ic_pet_placeholder)
                        .into(ivPetImage);
            } else {
                decodeAndSetImage(imageData);
            }
        } else {
            ivPetImage.setImageResource(R.drawable.ic_pet_placeholder);
        }
    }

    private void decodeAndSetImage(String base64) {
        try {
            byte[] decodedString = Base64.decode(base64, Base64.DEFAULT);
            Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
            ivPetImage.setImageBitmap(decodedByte);
        } catch (Exception e) {
            Log.e(TAG, "Error decoding image", e);
            ivPetImage.setImageResource(R.drawable.ic_pet_placeholder);
        }
    }

    /**
     * ✅ Detect user role (Client vs Shelter)
     */
    private void detectUserRole() {
        Log.d(TAG, "🔍 Detecting user role...");
        
        RoleDetectionHelper.detectUserRole(role -> {
            currentRole = role;
            Log.d(TAG, "✅ Role detected: " + currentRole);
            setupRoleBasedUI();
        });
    }

    /**
     * ✅ Setup UI elements based on user role
     */
    private void setupRoleBasedUI() {
        if (btnAddFood != null) {
            if ("shelter".equals(currentRole)) {
                // Show "Add Food" button for shelters
                btnAddFood.setVisibility(View.VISIBLE);
                btnAddFood.setText("➕ Add Food");
            } else {
                // Hide for clients
                btnAddFood.setVisibility(View.GONE);
            }
        }

        if (btnViewFood != null) {
            // Both roles can view food
            btnViewFood.setVisibility(View.VISIBLE);
            btnViewFood.setText("🍽️ View Food");
        }
    }

    /**
     * ✅ Open AddFoodActivity (Shelter only)
     */
    private void openAddFoodActivity() {
        if (petId == null || petId.isEmpty()) {
            Log.e(TAG, "❌ Pet ID is empty");
            return;
        }

        Intent intent = new Intent(this, AddFoodActivity.class);
        intent.putExtra("petId", petId);
        intent.putExtra("shelterId", shelterId);
        if (currentPetModel != null) {
            intent.putExtra("petName", currentPetModel.getName());
            // prefer imageUrl, fallback to base64 if available
            String img = currentPetModel.getImageUrl() != null ? currentPetModel.getImageUrl() : currentPetModel.getImageBase64();
            intent.putExtra("petImage", img);
        }
        startActivityForResult(intent, 100);
    }

    /**
     * ✅ Open FoodListActivity (Client/Shelter viewing)
     */
    private void openFoodListActivity() {
        if (petId == null || petId.isEmpty()) {
            Log.e(TAG, "❌ Pet ID is empty");
            return;
        }

//        Intent intent = new Intent(this, FoodListActivity.class);
//        intent.putExtra("petId", petId);
//        intent.putExtra("petName", tvName.getText().toString());
//        startActivity(intent);
    }
}
