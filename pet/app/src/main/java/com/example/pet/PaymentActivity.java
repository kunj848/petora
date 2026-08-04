package com.example.pet;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.pet.helpers.AdoptionDetailsHelper;
import com.example.pet.models.AdoptionDetails;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

/**
 * Payment/Adopter Details Form Activity
 * Allows clients to enter their details (name, phone, address)
 * Saves data to Firestore AdoptionDetails collection
 */
public class PaymentActivity extends AppCompatActivity {
    private static final String TAG = "PaymentActivity";

    private TextInputEditText etName, etEmail, etPhone, etAge, etAddress;
    private MaterialButton btnSubmit, btnCancel;
    private String requestId, petId, userId;
    private AdoptionDetailsHelper adoptionDetailsHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        // Setup toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Enter Your Details");
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        initializeViews();
        adoptionDetailsHelper = new AdoptionDetailsHelper();

        // Get data from intent
        requestId = getIntent().getStringExtra("requestId");
        petId = getIntent().getStringExtra("petId");
        userId = FirebaseAuth.getInstance().getCurrentUser() != null ? 
                FirebaseAuth.getInstance().getCurrentUser().getUid() : null;

        // Pre-fill with existing data if available
        loadExistingDetails();

        // Setup button listeners
        setupButtonListeners();
    }

    private void initializeViews() {
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etAge = findViewById(R.id.etAge);
        etAddress = findViewById(R.id.etAddress);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnCancel = findViewById(R.id.btnCancel);
    }

    private void loadExistingDetails() {
        if (requestId == null) {
            Toast.makeText(this, "Invalid request ID", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check if details already exist
        adoptionDetailsHelper.getAdoptionDetails(requestId, details -> {
            if (details != null) {
                // Pre-fill the form with existing data
                etName.setText(details.getName());
                etEmail.setText(details.getEmail());
                etPhone.setText(details.getPhone());
                etAge.setText(details.getAge());
                etAddress.setText(details.getAddressLine1());
            }
        });
    }

    private void setupButtonListeners() {
        btnSubmit.setOnClickListener(v -> submitForm());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void submitForm() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String age = etAge.getText().toString().trim();
        String address = etAddress.getText().toString().trim();

        // Validation
        if (name.isEmpty()) {
            etName.setError("Name is required");
            return;
        }
        if (email.isEmpty()) {
            etEmail.setError("Email is required");
            return;
        }
        if (!email.contains("@")) {
            etEmail.setError("Valid email required");
            return;
        }
        if (phone.isEmpty()) {
            etPhone.setError("Phone is required");
            return;
        }
        if (!phone.matches("\\d{10}")) {
            etPhone.setError("Phone must be 10 digits");
            return;
        }
        if (age.isEmpty()) {
            etAge.setError("Age is required");
            return;
        }
        if (!age.matches("\\d{1,3}")) {
            etAge.setError("Valid age required (1-999)");
            return;
        }
        if (address.isEmpty()) {
            etAddress.setError("Address is required");
            return;
        }

        if (requestId == null || userId == null) {
            Toast.makeText(this, "Invalid data. Please try again.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show loading state
        btnSubmit.setEnabled(false);
        btnSubmit.setText("Saving...");

        // Create AdoptionDetails object
        AdoptionDetails details = new AdoptionDetails(requestId, userId, petId);
        details.setName(name);
        details.setEmail(email);
        details.setPhone(phone);
        details.setAge(age);
        details.setAddressLine1(address);
        details.setPaymentStatus("COMPLETED");
        details.setPaymentMethod("UPI");

        // Save to Firestore
        adoptionDetailsHelper.saveAdoptionDetails(details, new AdoptionDetailsHelper.OnCompleteListener() {
            @Override
            public void onSuccess() {
                Toast.makeText(PaymentActivity.this, "Details saved successfully!", Toast.LENGTH_SHORT).show();
                btnSubmit.setEnabled(true);
                btnSubmit.setText("Submit");
                // Close the activity
                finish();
            }

            @Override
            public void onFailure(String errorMessage) {
                Toast.makeText(PaymentActivity.this, "Error: " + errorMessage, Toast.LENGTH_SHORT).show();
                btnSubmit.setEnabled(true);
                btnSubmit.setText("Submit");
            }
        });
    }
}

