package com.example.pet;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.pet.helpers.BatteryThemeManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

/**
 * ShelterLoginActivity - Dedicated Shelter Authentication Screen
 * Features:
 * - Firestore-based authentication
 * - Role validation (must be "shelter")
 * - Secure password verification
 * - Loading state management
 * - Null safety checks
 * - Production-ready error handling
 */
public class ShelterLoginActivity extends AppCompatActivity {

    private static final String TAG = "ShelterLoginActivity";
    private static final String SHELTER_ROLE = "shelter";
    private static final int LOADER_ID = 1001;

    // UI Components
    private TextInputEditText emailEditText;
    private TextInputEditText passwordEditText;
    private MaterialButton loginBtn;
    private MaterialButton backBtn;
    private ProgressBar progressBar;

    // Firebase
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        BatteryThemeManager.applyThemeBasedOnBattery(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shelter_login);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();

        // Initialize UI Components
        initializeUI();

        // Set Click Listeners
        setupClickListeners();

        Log.d(TAG, "ShelterLoginActivity initialized successfully");
    }

    /**
     * Initialize all UI components with null checks
     */
    private void initializeUI() {
        try {
            emailEditText = findViewById(R.id.shelterEmail);
            passwordEditText = findViewById(R.id.shelterPassword);
            loginBtn = findViewById(R.id.shelterLoginBtn);
            backBtn = findViewById(R.id.shelterBackBtn);
            progressBar = findViewById(R.id.shelterProgressBar);

            // Null safety check
            if (emailEditText == null || passwordEditText == null || loginBtn == null || progressBar == null) {
                Log.e(TAG, "Critical UI components are null - layout inflation failed");
                Toast.makeText(this, "Error initializing UI", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            Log.d(TAG, "All UI components initialized successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error initializing UI components: " + e.getMessage(), e);
            Toast.makeText(this, "UI initialization error", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    /**
     * Setup click listeners for buttons
     */
    private void setupClickListeners() {
        if (loginBtn != null) {
            loginBtn.setOnClickListener(v -> performLogin());
        }

        if (backBtn != null) {
            backBtn.setOnClickListener(v -> finish());
        }
    }

    /**
     * Perform shelter login with validation
     */
    private void performLogin() {
        Log.d(TAG, "Login button clicked");

        // Get input values
        String email = emailEditText != null ? emailEditText.getText().toString().trim() : "";
        String password = passwordEditText != null ? passwordEditText.getText().toString().trim() : "";

        // Validate inputs
        if (!validateInputs(email, password)) {
            return;
        }

        // Start loading
        showLoading(true);

        Log.d(TAG, "Querying Firestore for email: " + email);

        // Query Firestore
        db.collection("users")
                .whereEqualTo("email", email)
                .get()
                .addOnCompleteListener(task -> {
                    showLoading(false);

                    if (task.isSuccessful()) {
                        Log.d(TAG, "Firestore query successful");
                        handleLoginSuccess(task.getResult().getDocuments(), password, email);
                    } else {
                        Log.e(TAG, "Firestore query failed: " + task.getException());
                        Toast.makeText(ShelterLoginActivity.this,
                                "Login failed. Please try again.",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Log.e(TAG, "Firestore connection error: " + e.getMessage(), e);
                    Toast.makeText(ShelterLoginActivity.this,
                            "Network error. Check your connection.",
                            Toast.LENGTH_SHORT).show();
                });
    }

    /**
     * Validate email and password inputs
     *
     * @param email    User email
     * @param password User password
     * @return true if valid, false otherwise
     */
    private boolean validateInputs(String email, String password) {
        // Check email not empty
        if (email.isEmpty()) {
            if (emailEditText != null) {
                emailEditText.setError("Email is required");
            }
            Log.d(TAG, "Email field is empty");
            return false;
        }

        // Check email format
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            if (emailEditText != null) {
                emailEditText.setError("Please enter a valid email");
            }
            Log.d(TAG, "Invalid email format: " + email);
            return false;
        }

        // Check password not empty
        if (password.isEmpty()) {
            if (passwordEditText != null) {
                passwordEditText.setError("Password is required");
            }
            Log.d(TAG, "Password field is empty");
            return false;
        }

        Log.d(TAG, "Input validation passed");
        return true;
    }

    /**
     * Handle successful login verification
     *
     * @param documents Firestore query results
     * @param password  User-entered password
     * @param email     User email
     */
    private void handleLoginSuccess(java.util.List<com.google.firebase.firestore.DocumentSnapshot> documents,
                                     String password, String email) {
        try {
            // Check if results are empty
            if (documents == null || documents.isEmpty()) {
                Log.d(TAG, "No user found with email: " + email);
                Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
                return;
            }

            // Iterate through results (should be 1)
            for (com.google.firebase.firestore.DocumentSnapshot doc : documents) {
                if (doc == null || !doc.exists()) {
                    Log.w(TAG, "Document is null or doesn't exist");
                    continue;
                }

                // Get password from database
                String dbPassword = doc.getString("password");
                String role = doc.getString("role");

                Log.d(TAG, "Retrieved role: " + role);

                // Null checks
                if (dbPassword == null) {
                    Log.e(TAG, "Password field is null in database");
                    Toast.makeText(this, "Account error: Missing password data", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (role == null) {
                    Log.e(TAG, "Role field is null in database");
                    Toast.makeText(this, "Account error: Missing role data", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Verify password
                if (!dbPassword.equals(password)) {
                    Log.d(TAG, "Password mismatch");
                    Toast.makeText(this, "Invalid password", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Verify role is shelter (case-insensitive)
                if (!role.equalsIgnoreCase(SHELTER_ROLE)) {
                    Log.w(TAG, "Role is not shelter: " + role);
                    Toast.makeText(this, "Not a shelter account. Please use client login.", Toast.LENGTH_SHORT).show();
                    return;
                }

                // All checks passed - navigate to dashboard
                Log.d(TAG, "All validations passed. Navigating to ShelterDashboardActivity");
                navigateToShelterDashboard(email);
                return;
            }

            // If we reach here, no valid user was found
            Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Log.e(TAG, "Error handling login success: " + e.getMessage(), e);
            Toast.makeText(this, "An unexpected error occurred", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Navigate to ShelterDashboardActivity with email parameter
     *
     * @param email Shelter email address
     */
    private void navigateToShelterDashboard(String email) {
        try {
            Intent intent = new Intent(this, ShelterDashboardActivity.class);
            intent.putExtra("userEmail", email);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

            Log.d(TAG, "Starting ShelterDashboardActivity with email: " + email);
            startActivity(intent);
            finish();

        } catch (Exception e) {
            Log.e(TAG, "Error navigating to ShelterDashboardActivity: " + e.getMessage(), e);
            Toast.makeText(this, "Navigation error", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Show/hide loading progress bar and disable button
     *
     * @param isLoading true to show loading, false to hide
     */
    private void showLoading(boolean isLoading) {
        try {
            if (progressBar != null) {
                progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            }

            if (loginBtn != null) {
                loginBtn.setEnabled(!isLoading);
            }

            Log.d(TAG, "Loading state: " + isLoading);

        } catch (Exception e) {
            Log.e(TAG, "Error updating loading state: " + e.getMessage(), e);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "ShelterLoginActivity destroyed");
    }
}

