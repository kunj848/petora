package com.example.pet;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.pet.models.Pet;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.UUID;

/**
 * AddPetActivity - Production Ready
 *
 * Handles adding new pets with data linking to the shelter.
 * Automatically fetches and attaches shelterId for proper database integrity.
 */
public class AddPetActivity extends AppCompatActivity {

    private static final String TAG = "AddPetActivity";

    // UI Components
    private TextInputEditText etPetName, etBreed, etAge, etColor, etLocation, etFees, etContact, etEmail, etDescription;
    private TextInputEditText etShelterName, etBehaviour, etMedical, etPersonality, etVaccination;
    private TextInputLayout tilShelterName;
    private AutoCompleteTextView spinnerPetType, spinnerGender, spinnerSize;
    private RadioGroup rgOwnerType;
    private ImageView ivPetPreview;
    private Button btnSelectImage, btnAddPet;
    private ProgressBar progressBar;
    private TextView tvShelterId; // Display fetched shelterId

    private String base64Image = "";
    private FirebaseFirestore db;

    // Class variables for data linking
    private String userEmail = null;
    private String shelterId = null;

    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri imageUri = result.getData().getData();
                    ivPetPreview.setImageURI(imageUri);
                    base64Image = uriToBase64(imageUri);
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_pet);

        db = FirebaseFirestore.getInstance();

        // 1. RECEIVE USER EMAIL
        userEmail = getIntent().getStringExtra("userEmail");

        Log.d(TAG, "AddPetActivity started. User Email: " + userEmail);

        initializeViews();
        setupDropdowns();
        setupListeners();

        // 2. FETCH SHELTER ID FROM FIRESTORE
        if (userEmail != null && !userEmail.isEmpty()) {
            fetchShelterIdFromFirestore(userEmail);
        } else {
            Log.e(TAG, "❌ User email is NULL. Shelter ID fetch skipped.");
            Toast.makeText(this, "Session Error: User email missing", Toast.LENGTH_LONG).show();
            tvShelterId.setText("Shelter ID: Error (Email missing)");
        }
    }

    private void initializeViews() {
        etPetName = findViewById(R.id.etPetName);
        spinnerPetType = findViewById(R.id.spinnerPetType);
        etBreed = findViewById(R.id.etBreed);
        etAge = findViewById(R.id.etAge);
        etColor = findViewById(R.id.etColor);
        spinnerGender = findViewById(R.id.spinnerGender);
        spinnerSize = findViewById(R.id.spinnerSize);
        etLocation = findViewById(R.id.etLocation);
        etFees = findViewById(R.id.etFees);
        rgOwnerType = findViewById(R.id.rgOwnerType);
        tilShelterName = findViewById(R.id.tilShelterName);
        etShelterName = findViewById(R.id.etShelterName);
        etContact = findViewById(R.id.etContact);
        etEmail = findViewById(R.id.etEmail);
        etDescription = findViewById(R.id.etDescription);
        etBehaviour = findViewById(R.id.etBehaviour);
        etMedical = findViewById(R.id.etMedical);
        etPersonality = findViewById(R.id.etPersonality);
        etVaccination = findViewById(R.id.etVaccination);
        ivPetPreview = findViewById(R.id.ivPetPreview);
        btnSelectImage = findViewById(R.id.btnSelectImage);
        btnAddPet = findViewById(R.id.btnAddPet);
        progressBar = findViewById(R.id.progressBar);
        tvShelterId = findViewById(R.id.tvShelterId);

        if (userEmail != null) etEmail.setText(userEmail);
    }

    /**
     * Fetch shelterId from Firestore users collection based on logged-in email.
     * This ID is critical for linking the pet to the correct shelter.
     */
    private void fetchShelterIdFromFirestore(String email) {
        db.collection("users")
                .whereEqualTo("email", email)
                .limit(1)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (!querySnapshot.isEmpty()) {
                        for (QueryDocumentSnapshot document : querySnapshot) {
                            String fetchedId = document.getString("shelterId");
                            if (fetchedId != null && !fetchedId.isEmpty()) {
                                shelterId = fetchedId;
                                Log.d("AddPet", "Shelter ID: " + shelterId);
                                tvShelterId.setText("Shelter ID: " + shelterId);
                            } else {
                                Log.w(TAG, "⚠️ User found but shelterId field is empty.");
                                tvShelterId.setText("Shelter ID: Not Found");
                            }
                        }
                    } else {
                        Log.w(TAG, "⚠️ No user document found for email: " + email);
                        tvShelterId.setText("Shelter ID: User document not found");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "❌ Firestore error while fetching shelterId", e);
                    tvShelterId.setText("Shelter ID: Error loading");
                });
    }

    private void setupDropdowns() {
        String[] types = {"Dog", "Cat", "Fish", "Bird", "Rabbit", "Other"};
        spinnerPetType.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, types));

        String[] genders = {"Male", "Female"};
        spinnerGender.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, genders));

        String[] sizes = {"Small", "Medium", "Large"};
        spinnerSize.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, sizes));
    }

    private void setupListeners() {
        rgOwnerType.setOnCheckedChangeListener((group, checkedId) -> {
            tilShelterName.setVisibility(checkedId == R.id.rbShelter ? View.VISIBLE : View.GONE);
        });

        btnSelectImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            imagePickerLauncher.launch(intent);
        });

        btnAddPet.setOnClickListener(v -> validateAndAddPet());
    }

    private String uriToBase64(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 50, outputStream);
            byte[] byteArray = outputStream.toByteArray();
            return Base64.encodeToString(byteArray, Base64.DEFAULT);
        } catch (Exception e) {
            Log.e(TAG, "Base64 Error", e);
            return "";
        }
    }

    private void validateAndAddPet() {
        String name = etPetName.getText().toString().trim();
        String type = spinnerPetType.getText().toString();
        String breed = etBreed.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String contact = etContact.getText().toString().trim();
        String email = etEmail.getText().toString().trim();

        if (name.isEmpty() || type.isEmpty() || breed.isEmpty() || location.isEmpty() || contact.isEmpty() || email.isEmpty() || base64Image.isEmpty()) {
            Toast.makeText(this, "Please fill required fields and select an image", Toast.LENGTH_SHORT).show();
            return;
        }

        // 3. VALIDATION BEFORE SAVE
        if (shelterId == null || shelterId.isEmpty()) {
            Log.e(TAG, "❌ Execution blocked: shelterId is null.");
            Toast.makeText(this, "Shelter ID not loaded. Please wait...", Toast.LENGTH_LONG).show();
            return;
        }

        savePetToFirestore();
    }

    private void savePetToFirestore() {
        progressBar.setVisibility(View.VISIBLE);
        btnAddPet.setEnabled(false);

        String petId = UUID.randomUUID().toString();
        String ownerType = rgOwnerType.getCheckedRadioButtonId() == R.id.rbShelter ? "Shelter" : "Individual";

        // 4. SAVE PET WITH SHELTER ID
        Pet pet = new Pet();
        pet.setPetId(petId);
        pet.setName(etPetName.getText().toString().trim());
        pet.setType(spinnerPetType.getText().toString());
        pet.setBreed(etBreed.getText().toString().trim());
        pet.setAge(etAge.getText().toString().trim());
        pet.setColor(etColor.getText().toString().trim());
        pet.setGender(spinnerGender.getText().toString());
        pet.setSize(spinnerSize.getText().toString());
        pet.setLocation(etLocation.getText().toString().trim());
        pet.setFees(etFees.getText().toString().trim());
        pet.setOwnerType(ownerType);
        pet.setShelterName(etShelterName.getText().toString().trim());
        pet.setContactNumber(etContact.getText().toString().trim());
        pet.setEmailAddress(etEmail.getText().toString().trim());
        pet.setDescription(etDescription.getText().toString().trim());
        pet.setBehaviourWithKids(etBehaviour.getText().toString().trim());
        pet.setMedicalHistory(etMedical.getText().toString().trim());
        pet.setPersonality(etPersonality.getText().toString().trim());
        pet.setVaccinationStatus(etVaccination.getText().toString().trim());
        pet.setImageBase64(base64Image);
        pet.setCreatedAt(Timestamp.now());

        // Data Linking: Attach Shelter ID and Sync Email
        pet.setShelterId(shelterId);
        pet.setShelterEmail(userEmail != null ? userEmail : etEmail.getText().toString().trim());

        Log.d(TAG, "Saving Pet to Firestore with Shelter ID: " + shelterId);

        db.collection("Pets")
                .add(pet)
                .addOnSuccessListener(documentReference -> {
                    Log.d(TAG, "✅ Pet added successfully. ID: " + documentReference.getId());
                    showSuccessDialog();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "❌ Failed to add pet", e);
                    progressBar.setVisibility(View.GONE);
                    btnAddPet.setEnabled(true);
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void showSuccessDialog() {
        progressBar.setVisibility(View.GONE);
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        dialog.setContentView(R.layout.dialog_success_animation);

        TextView message = dialog.findViewById(R.id.successMessage);
        message.setText("Hurry! Pet Added Successfully");

        dialog.show();

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            dialog.dismiss();
            Intent intent = new Intent(AddPetActivity.this, ShelterDashboardActivity.class);
            intent.putExtra("userEmail", userEmail);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        }, 3000);
    }
}
