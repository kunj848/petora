package com.example.pet;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.pet.models.PetModel;
import com.example.pet.helpers.FoodSecurityHelper;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

/**
 * AddFoodActivity - Shelter adds food suggestions for their pets
 * 
 * STRICT RULES:
 * ✅ Shelter can ONLY add food for pets they created
 * ❌ Cannot add food for other shelter's pets
 * ✅ Validate pet ownership via shelterId
 */
public class AddFoodActivity extends AppCompatActivity {

    private static final String TAG = "AddFoodActivity";

    // UI Components
    private EditText foodNameET, descriptionET, feedingTimeET;
    private Spinner foodTypeSpinner, ageGroupSpinner;
    private Button submitBtn, backBtn;
    private ImageView backIcon;

    // Firebase
    private FirebaseFirestore firestore;
    private String currentShelterId;
    private String selectedPetId;
    private PetModel selectedPetModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_food);

        // Initialize Firebase
        firestore = FirebaseFirestore.getInstance();
        // Local reference for auth when needed
        FirebaseAuth auth = FirebaseAuth.getInstance();

        // Get current shelter ID from intent
        Intent intent = getIntent();
        selectedPetId = intent.getStringExtra("petId");
        currentShelterId = intent.getStringExtra("shelterId");

        // Fallback: if shelterId not passed via intent, fetch shelterId (generated id) from Firestore
        if (currentShelterId == null || currentShelterId.isEmpty()) {
            com.example.pet.helpers.RoleDetectionHelper.getShelterIdFromFirestore(new com.example.pet.helpers.RoleDetectionHelper.ShelterIdCallback() {
                @Override
                public void onShelterId(String shelterId) {
                    currentShelterId = shelterId;
                    Log.d(TAG, "🔁 shelterId resolved from Firestore: " + currentShelterId);
                }

                @Override
                public void onError(String errorMessage) {
                    Log.w(TAG, "⚠️ Could not resolve shelterId from Firestore: " + errorMessage);
                    // Keep currentShelterId null; validatePetOwnership will catch it
                }
            });
        }

        // Read optional pet metadata passed via intent to show context
        String petName = intent.getStringExtra("petName");
        String petImage = intent.getStringExtra("petImage");
        if (petName != null && !petName.isEmpty()) {
            setTitle(petName + " - Add Food");
        }

        if (selectedPetId == null || selectedPetId.isEmpty()) {
            Toast.makeText(this, "❌ Pet ID not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize UI
        initializeUI();

        // If we already have currentShelterId, validate now; otherwise validation will be triggered
        // from the ShelterId callback to avoid race conditions
        if (currentShelterId != null && !currentShelterId.isEmpty()) {
            validatePetOwnership();
        } else {
            // If shelter id is not yet known, try to resolve now and validate inside the callback
            com.example.pet.helpers.RoleDetectionHelper.getShelterIdFromFirestore(new com.example.pet.helpers.RoleDetectionHelper.ShelterIdCallback() {
                @Override
                public void onShelterId(String shelterId) {
                    currentShelterId = shelterId;
                    Log.d(TAG, "🔁 shelterId resolved from Firestore (delayed): " + currentShelterId);
                    validatePetOwnership();
                }

                @Override
                public void onError(String errorMessage) {
                    Log.e(TAG, "❌ Could not resolve shelterId before validation: " + errorMessage);
                    Toast.makeText(AddFoodActivity.this, "❌ Could not resolve shelter account", Toast.LENGTH_SHORT).show();
                    finish();
                }
            });
        }
    }

    private void initializeUI() {
        foodNameET = findViewById(R.id.food_name_et);
        descriptionET = findViewById(R.id.description_et);
        feedingTimeET = findViewById(R.id.feeding_time_et);
        foodTypeSpinner = findViewById(R.id.food_type_spinner);
        ageGroupSpinner = findViewById(R.id.age_group_spinner);
        submitBtn = findViewById(R.id.submit_btn);
        backBtn = findViewById(R.id.back_btn);
        backIcon = findViewById(R.id.back_icon);

        // Setup Spinners
        setupSpinners();

        // Submit button click listener
        submitBtn.setOnClickListener(v -> addFood());

        // Disable submit until ownership validated to avoid race conditions
        submitBtn.setEnabled(false);

        // Back button click listeners
        backBtn.setOnClickListener(v -> finish());
        backIcon.setOnClickListener(v -> finish());
    }

    private void setupSpinners() {
        // Food Type Spinner
        String[] foodTypes = {"Dry", "Wet", "Mixed", "Raw"};
        ArrayAdapter<String> foodTypeAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, foodTypes);
        foodTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        foodTypeSpinner.setAdapter(foodTypeAdapter);

        // Age Group Spinner
        String[] ageGroups = {"Puppy", "Adult", "Senior", "All Ages"};
        ArrayAdapter<String> ageGroupAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, ageGroups);
        ageGroupAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        ageGroupSpinner.setAdapter(ageGroupAdapter);
    }

    private void validatePetOwnership() {
        Log.d(TAG, "🔍 Validating pet ownership for petId: " + selectedPetId);

        // Use FoodSecurityHelper for validation
        FoodSecurityHelper.validateShelterPetOwnership(
                selectedPetId,
                currentShelterId,
                new FoodSecurityHelper.ValidationCallback() {
                    @Override
                    public void onValidationSuccess(PetModel pet) {
                        selectedPetModel = pet;
                        Log.d(TAG, "✅ Pet ownership verified!");
                        Log.d(TAG, "   Pet Name: " + pet.getName());
                        Log.d(TAG, "   Shelter ID: " + pet.getShelterId());

                        // Enable submit only after validation
                        if (submitBtn != null) submitBtn.setEnabled(true);
                    }

                    @Override
                    public void onValidationFailed(String errorMessage) {
                        Log.e(TAG, "❌ Validation failed: " + errorMessage);
                        Toast.makeText(AddFoodActivity.this, "❌ " + errorMessage, Toast.LENGTH_LONG).show();
                        finish();
                    }
                }
        );
    }

    private void addFood() {
        String foodName = foodNameET.getText().toString().trim();
        String description = descriptionET.getText().toString().trim();
        String feedingTime = feedingTimeET.getText().toString().trim();
        String foodType = foodTypeSpinner.getSelectedItem().toString();
        String ageGroup = ageGroupSpinner.getSelectedItem().toString();

        // ✅ Use FoodSecurityHelper for data validation
        if (!FoodSecurityHelper.validateFoodData(foodName, foodType, ageGroup, description, feedingTime)) {
            Toast.makeText(this, "⚠️ Please fill all fields correctly", Toast.LENGTH_SHORT).show();
            return;
        }

        // RE-VALIDATE: Fetch pet document to ensure ownership and to attach pet metadata
        firestore.collection("pets").document(selectedPetId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) {
                        Toast.makeText(this, "❌ Pet not found", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String petShelterId = doc.getString("shelterId");
                    if (petShelterId == null || !petShelterId.equals(currentShelterId)) {
                        Toast.makeText(this, "❌ You are not authorized to add food for this pet", Toast.LENGTH_SHORT).show();
                        Log.e(TAG, "❌ Authorization failed: petShelterId=" + petShelterId + " currentShelterId=" + currentShelterId);
                        return;
                    }

                    // Prepare data map including optional pet metadata
                    java.util.Map<String, Object> food = new java.util.HashMap<>();
                    food.put("petId", selectedPetId);
                    food.put("shelterId", currentShelterId);
                    food.put("foodName", foodName);
                    food.put("foodType", foodType);
                    food.put("ageGroup", ageGroup);
                    food.put("description", description);
                    food.put("feedingTime", feedingTime);
                    food.put("createdAt", System.currentTimeMillis());

                    // Optional pet metadata to simplify client display
                    if (doc.contains("name")) food.put("petName", doc.getString("name"));
                    if (doc.contains("imageUrl")) food.put("petImage", doc.getString("imageUrl"));

                    // Add to Firestore
                    submitBtn.setEnabled(false);
                    submitBtn.setText("Adding...");

                    firestore.collection("pet_food")
                            .add(food)
                .addOnSuccessListener(documentReference -> {
                    Log.d(TAG, "✅ Food added successfully!");
                    Log.d(TAG, "   Food ID: " + documentReference.getId());
                    Log.d(TAG, "   Pet ID: " + selectedPetId);
                    
                    Toast.makeText(AddFoodActivity.this, "✅ Food added successfully!", Toast.LENGTH_SHORT).show();
                    
                    // Clear form
                    foodNameET.setText("");
                    descriptionET.setText("");
                    feedingTimeET.setText("");
                    
                    // Go back to pet details
                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("foodAdded", true);
                    setResult(RESULT_OK, resultIntent);
                    finish();
                            })
                            .addOnFailureListener(e -> {
                                Log.e(TAG, "❌ Error adding food", e);
                                Toast.makeText(AddFoodActivity.this,
                                        "❌ Error: " + e.getMessage(),
                                        Toast.LENGTH_SHORT).show();

                                submitBtn.setEnabled(true);
                                submitBtn.setText("Submit");
                            });

                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "❌ Error fetching pet document", e);
                    Toast.makeText(this, "❌ Error validating pet: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}

