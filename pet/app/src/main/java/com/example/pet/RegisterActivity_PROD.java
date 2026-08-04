package com.example.pet;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.airbnb.lottie.LottieAnimationView;
import com.example.pet.database.FirestoreHelper;
import com.example.pet.models.User;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.firestore.FirebaseFirestore;

/**
 * Registration Activity - Production Ready
 * 
 * Handles user registration with:
 * - Firebase Authentication (Email & Password)
 * - Firestore Database storage
 * - Complete error handling
 * - Input validation
 * - Asynchronous task management
 * - Comprehensive logging
 * 
 * Supported Roles: Client, Shelter
 * 
 * @author Your App Team
 * @version 2.0 - Production Ready
 */
public class RegisterActivity_PROD extends AppCompatActivity {

    private static final String TAG = "RegisterActivity";
    private static final long NAVIGATION_DELAY = 1500L;
    private static final int MIN_NAME_LENGTH = 3;
    private static final int MIN_PHONE_LENGTH = 10;
    private static final int MIN_PASSWORD_LENGTH = 6;

    // ==================== UI Components ====================
    
    private TextInputEditText nameField, emailField, phoneField, passwordField, confirmPasswordField;
    private TextInputEditText addressField, cityField, stateField, zipCodeField;
    private TextInputLayout nameLayout, emailLayout, phoneLayout, passwordLayout, confirmPasswordLayout;
    
    private Button registerBtn;
    private TextView loginLink;
    private ProgressBar progressBar;
    private RadioGroup roleRadioGroup;
    private RadioButton roleClient, roleShelter;
    private LinearLayout shelterDetailsContainer;
    private MaterialCardView registerCard;
    private LottieAnimationView registerLottie;

    // ==================== Firebase Components ====================
    
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private FirestoreHelper firestoreHelper;
    private boolean isRegistrationInProgress = false;

    // ==================== Lifecycle Methods ====================

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        Log.d(TAG, "🟢 RegisterActivity onCreate - Initializing registration screen");

        try {
            // Initialize all components
            initializeFirebase();
            initializeUI();
            setupListeners();
            startEntryAnimations();
            
            Log.d(TAG, "✅ RegisterActivity fully initialized and ready");
        } catch (Exception e) {
            Log.e(TAG, "❌ Critical error during initialization", e);
            showToast("Critical Error: " + e.getMessage(), Toast.LENGTH_LONG);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "RegisterActivity onDestroy");
    }

    // ==================== Firebase Initialization ====================

    /**
     * Initialize Firebase Auth and Firestore
     * 
     * This method is CRITICAL for the entire registration system.
     * It initializes both Firebase Authentication and Cloud Firestore.
     * 
     * @throws Exception if Firebase initialization fails
     */
    private void initializeFirebase() {
        Log.d(TAG, "🔧 Initializing Firebase services...");
        
        try {
            // Get Firebase Auth instance
            mAuth = FirebaseAuth.getInstance();
            if (mAuth == null) {
                throw new RuntimeException("FirebaseAuth.getInstance() returned null");
            }
            Log.d(TAG, "✅ FirebaseAuth initialized successfully");

            // Get Firestore instance
            db = FirebaseFirestore.getInstance();
            if (db == null) {
                throw new RuntimeException("FirebaseFirestore.getInstance() returned null");
            }
            Log.d(TAG, "✅ Firestore Database initialized successfully");

            // Initialize FirestoreHelper
            firestoreHelper = new FirestoreHelper();
            if (firestoreHelper == null) {
                throw new RuntimeException("FirestoreHelper initialization failed");
            }
            Log.d(TAG, "✅ FirestoreHelper initialized successfully");

            // Enable Firestore debug logging for development (optional)
            // FirebaseFirestore.getInstance().setLoggingEnabled(true);

            Log.d(TAG, "✅ Firebase Auth and Firestore initialized successfully");
            showToast("Firebase Ready", Toast.LENGTH_SHORT);

        } catch (Exception e) {
            Log.e(TAG, "❌ Firebase initialization FAILED: " + e.getMessage(), e);
            showToast("Firebase Error: " + e.getMessage(), Toast.LENGTH_LONG);
            registerBtn.setEnabled(false);
            throw new RuntimeException("Firebase initialization failed", e);
        }
    }

    // ==================== UI Initialization ====================

    /**
     * Initialize all UI components
     * 
     * This method binds all views from the layout file and ensures
     * they are properly initialized before use.
     */
    private void initializeUI() {
        Log.d(TAG, "🔧 Initializing UI components...");
        
        try {
            // Text input fields with layouts
            nameLayout = findViewById(R.id.nameLayout);
            nameField = findViewById(R.id.name);
            
            emailLayout = findViewById(R.id.emailLayout);
            emailField = findViewById(R.id.email);
            
            phoneLayout = findViewById(R.id.phoneLayout);
            phoneField = findViewById(R.id.phone);
            
            passwordLayout = findViewById(R.id.passwordLayout);
            passwordField = findViewById(R.id.password);
            
            confirmPasswordLayout = findViewById(R.id.confirmPasswordLayout);
            confirmPasswordField = findViewById(R.id.confirmPassword);

            // Address fields (for shelter)
            addressField = findViewById(R.id.address);
            cityField = findViewById(R.id.city);
            stateField = findViewById(R.id.state);
            zipCodeField = findViewById(R.id.zipCode);

            // Buttons and TextViews
            registerBtn = findViewById(R.id.registerBtn);
            loginLink = findViewById(R.id.loginLink);

            // Role selection
            roleRadioGroup = findViewById(R.id.roleRadioGroup);
            roleClient = findViewById(R.id.roleClient);
            roleShelter = findViewById(R.id.roleShelter);

            // Shelter details container
            shelterDetailsContainer = findViewById(R.id.shelterDetailsContainer);

            // Progress and animations
            progressBar = findViewById(R.id.progressBar);
            registerCard = findViewById(R.id.registerCard);
            registerLottie = findViewById(R.id.registerLottie);

            // Verify all views were found
            if (registerBtn == null || passwordField == null || emailField == null) {
                throw new RuntimeException("Critical UI components not found in layout");
            }

            Log.d(TAG, "✅ All UI components initialized successfully");

        } catch (Exception e) {
            Log.e(TAG, "❌ UI initialization FAILED: " + e.getMessage(), e);
            showToast("UI Error: " + e.getMessage(), Toast.LENGTH_LONG);
            throw new RuntimeException("UI initialization failed", e);
        }
    }

    // ==================== Event Listeners ====================

    /**
     * Set up event listeners for all interactive components
     */
    private void setupListeners() {
        Log.d(TAG, "🔧 Setting up event listeners...");

        try {
            // Role selection listener
            if (roleRadioGroup != null) {
                roleRadioGroup.setOnCheckedChangeListener((group, checkedId) -> {
                    handleRoleSelection(checkedId);
                });
            }

            // Register button listener
            if (registerBtn != null) {
                registerBtn.setOnClickListener(v -> handleRegisterButtonClick());
            }

            // Login link listener
            if (loginLink != null) {
                loginLink.setOnClickListener(v -> navigateToLogin());
            }

            Log.d(TAG, "✅ Event listeners setup complete");

        } catch (Exception e) {
            Log.e(TAG, "❌ Error setting up listeners: " + e.getMessage(), e);
        }
    }

    /**
     * Handle role selection changes
     * Shows/hides shelter details container based on selected role
     */
    private void handleRoleSelection(int checkedId) {
        Log.d(TAG, "Role selection changed: " + (checkedId == R.id.roleShelter ? "Shelter" : "Client"));
        
        if (checkedId == R.id.roleShelter) {
            shelterDetailsContainer.setVisibility(View.VISIBLE);
            shelterDetailsContainer.setAlpha(0f);
            shelterDetailsContainer.animate()
                    .alpha(1f)
                    .setDuration(400)
                    .start();
        } else {
            shelterDetailsContainer.animate()
                    .alpha(0f)
                    .setDuration(300)
                    .withEndAction(() -> shelterDetailsContainer.setVisibility(View.GONE))
                    .start();
        }
    }

    /**
     * Handle register button click
     * Prevents multiple simultaneous registrations
     */
    private void handleRegisterButtonClick() {
        Log.d(TAG, "Register button clicked");
        
        if (isRegistrationInProgress) {
            Log.d(TAG, "⚠️ Registration already in progress, ignoring click");
            showToast("Please wait, registration in progress...", Toast.LENGTH_SHORT);
            return;
        }

        if (validateForm()) {
            isRegistrationInProgress = true;
            registerUser();
        }
    }

    // ==================== Form Validation ====================

    /**
     * Validate entire registration form
     * 
     * Validates:
     * - Name (3+ characters)
     * - Email (valid format)
     * - Phone (10+ digits)
     * - Password (6+ characters, matching)
     * - Shelter details (if shelter role selected)
     * 
     * @return true if form is valid, false otherwise
     */
    private boolean validateForm() {
        Log.d(TAG, "📋 Starting form validation...");
        
        // Clear previous errors
        clearAllErrors();

        String name = getEditTextValue(nameField);
        String email = getEditTextValue(emailField);
        String phone = getEditTextValue(phoneField);
        String password = getEditTextValue(passwordField);
        String confirmPassword = getEditTextValue(confirmPasswordField);

        // Validate name
        if (!validateName(name)) {
            return false;
        }

        // Validate email
        if (!validateEmail(email)) {
            return false;
        }

        // Validate phone
        if (!validatePhone(phone)) {
            return false;
        }

        // Validate password
        if (!validatePassword(password, confirmPassword)) {
            return false;
        }

        // Validate shelter details if shelter is selected
        if (roleShelter.isChecked()) {
            if (!validateShelterDetails()) {
                return false;
            }
        }

        Log.d(TAG, "✅ Form validation passed - all fields valid");
        return true;
    }

    private boolean validateName(String name) {
        if (name.isEmpty()) {
            setError(nameLayout, "Name is required");
            Log.d(TAG, "❌ Name validation failed: empty");
            return false;
        }
        if (name.length() < MIN_NAME_LENGTH) {
            setError(nameLayout, "Name must be at least " + MIN_NAME_LENGTH + " characters");
            Log.d(TAG, "❌ Name validation failed: too short");
            return false;
        }
        Log.d(TAG, "✅ Name validation passed");
        return true;
    }

    private boolean validateEmail(String email) {
        if (email.isEmpty()) {
            setError(emailLayout, "Email is required");
            Log.d(TAG, "❌ Email validation failed: empty");
            return false;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            setError(emailLayout, "Invalid email format");
            Log.d(TAG, "❌ Email validation failed: invalid format");
            return false;
        }
        Log.d(TAG, "✅ Email validation passed");
        return true;
    }

    private boolean validatePhone(String phone) {
        if (phone.isEmpty()) {
            setError(phoneLayout, "Phone is required");
            Log.d(TAG, "❌ Phone validation failed: empty");
            return false;
        }
        // Remove non-digit characters for validation
        String digitsOnly = phone.replaceAll("[^0-9]", "");
        if (digitsOnly.length() < MIN_PHONE_LENGTH) {
            setError(phoneLayout, "Phone must be at least " + MIN_PHONE_LENGTH + " digits");
            Log.d(TAG, "❌ Phone validation failed: too short");
            return false;
        }
        Log.d(TAG, "✅ Phone validation passed");
        return true;
    }

    private boolean validatePassword(String password, String confirmPassword) {
        if (password.isEmpty()) {
            setError(passwordLayout, "Password is required");
            Log.d(TAG, "❌ Password validation failed: empty");
            return false;
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            setError(passwordLayout, "Password must be at least " + MIN_PASSWORD_LENGTH + " characters");
            Log.d(TAG, "❌ Password validation failed: too short");
            return false;
        }
        if (!password.equals(confirmPassword)) {
            setError(confirmPasswordLayout, "Passwords do not match");
            Log.d(TAG, "❌ Password validation failed: mismatch");
            return false;
        }
        Log.d(TAG, "✅ Password validation passed");
        return true;
    }

    private boolean validateShelterDetails() {
        String address = getEditTextValue(addressField);
        String city = getEditTextValue(cityField);
        String zipCode = getEditTextValue(zipCodeField);

        if (address.isEmpty()) {
            showToast("Address is required for shelter", Toast.LENGTH_SHORT);
            Log.d(TAG, "❌ Shelter address validation failed: empty");
            return false;
        }
        if (city.isEmpty()) {
            showToast("City is required for shelter", Toast.LENGTH_SHORT);
            Log.d(TAG, "❌ Shelter city validation failed: empty");
            return false;
        }
        if (zipCode.isEmpty()) {
            showToast("Zip code is required for shelter", Toast.LENGTH_SHORT);
            Log.d(TAG, "❌ Shelter zip code validation failed: empty");
            return false;
        }
        Log.d(TAG, "✅ Shelter details validation passed");
        return true;
    }

    // ==================== Registration Process ====================

    /**
     * Register user with Firebase Auth and save to Firestore
     * 
     * Process:
     * 1. Create Firebase Auth account
     * 2. Get UID from auth user
     * 3. Create User object
     * 4. Save to Firestore
     * 5. Navigate to dashboard
     */
    private void registerUser() {
        String name = getEditTextValue(nameField);
        String email = getEditTextValue(emailField);
        String phone = getEditTextValue(phoneField);
        String password = getEditTextValue(passwordField);
        String role = roleShelter.isChecked() ? "shelter" : "client";

        Log.d(TAG, "🚀 Starting registration process");
        Log.d(TAG, "   Email: " + email);
        Log.d(TAG, "   Role: " + role);
        Log.d(TAG, "   Name: " + name);

        registerBtn.setEnabled(false);
        setProgressVisible(true);
        showToast("Creating account...", Toast.LENGTH_SHORT);

        // Create Firebase Auth account
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        handleAuthSuccess(name, email, phone, role);
                    } else {
                        handleAuthFailure(task.getException());
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "❌ Registration failed with network/async error", e);
                    handleRegistrationError(e);
                });
    }

    /**
     * Handle successful Firebase authentication
     */
    private void handleAuthSuccess(String name, String email, String phone, String role) {
        Log.d(TAG, "✅ Firebase Auth successful");
        
        String uid = mAuth.getCurrentUser().getUid();
        Log.d(TAG, "User UID: " + uid);

        // Create user object based on role
        User user = createUserObject(uid, name, email, phone, role);

        if (user == null) {
            Log.e(TAG, "❌ Failed to create user object");
            showToast("Error creating user object", Toast.LENGTH_LONG);
            resetRegistration();
            return;
        }

        // Save to Firestore
        saveUserToFirestore(user);
    }

    /**
     * Create User object based on role
     */
    private User createUserObject(String uid, String name, String email, String phone, String role) {
        Timestamp createdAt = Timestamp.now();
        User user;

        if ("shelter".equalsIgnoreCase(role)) {
            String address = getEditTextValue(addressField);
            String city = getEditTextValue(cityField);
            String state = getEditTextValue(stateField);
            String zipCode = getEditTextValue(zipCodeField);

            Log.d(TAG, "Creating Shelter user: " + name);
            user = new User(uid, name, email, phone, role, address, city, state, zipCode, createdAt);
            
            // Generate Shelter ID safely: SHELTER-XXXXXXXX (first 8 chars of UID)
            String shelterId;
            if (uid != null && uid.length() >= 8) {
                shelterId = "SHELTER-" + uid.substring(0, 8).toUpperCase();
            } else {
                shelterId = "SHELTER-UNKNOWN";
            }
            
            Log.d(TAG, "Generated Shelter ID: " + shelterId);
            
            // Attach Shelter ID
            user.setShelterId(shelterId);
        } else {
            Log.d(TAG, "Creating Client user: " + name);
            user = new User(uid, name, email, phone, role, createdAt);
            
            // Generate Client ID safely: CLIENT-XXXXXXXX (first 8 chars of UID)
            String clientId;
            if (uid != null && uid.length() >= 8) {
                clientId = "CLIENT-" + uid.substring(0, 8).toUpperCase();
            } else {
                clientId = "CLIENT-" + (uid != null ? uid.toUpperCase() : "UNKNOWN");
            }
            
            Log.d(TAG, "Generated Client ID: " + clientId);
            
            // Attach Client ID
            user.setClientId(clientId);
        }
        
        return user;
    }

    /**
     * Save user to Firestore Database
     * 
     * Path: users/{uid}
     * This is a critical operation that stores the user profile
     */
    private void saveUserToFirestore(User user) {
        Log.d(TAG, "📝 Saving user to Firestore at path: users/" + user.getUid());
        
        // Validate user object
        if (user == null || user.getUid() == null || user.getUid().isEmpty()) {
            Log.e(TAG, "❌ Invalid user object - cannot save to Firestore");
            showToast("Error: Invalid user data", Toast.LENGTH_LONG);
            resetRegistration();
            return;
        }

        Log.d(TAG, "   Name: " + user.getName());
        Log.d(TAG, "   Email: " + user.getEmail());
        Log.d(TAG, "   Role: " + user.getRole());
        Log.d(TAG, "   Phone: " + user.getPhone());

        firestoreHelper.saveUser(user, (success, message) -> {
            if (success) {
                handleFirestoreSuccess(user);
            } else {
                handleFirestoreFailure(message);
            }
        });
    }

    /**
     * Handle successful Firestore save
     */
    private void handleFirestoreSuccess(User user) {
        Log.d(TAG, "✅ User saved to Firestore successfully");
        Log.d(TAG, "   Document path: users/" + user.getUid());
        
        setProgressVisible(false);
        registerBtn.setEnabled(true);
        
        showToast("✅ Registration Successful!", Toast.LENGTH_LONG);
        
        // Navigate after delay to show success message
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            proceedToDashboard(user.getRole());
        }, NAVIGATION_DELAY);
    }

    /**
     * Handle Firestore save failure
     */
    private void handleFirestoreFailure(String message) {
        Log.e(TAG, "❌ Firestore save failed: " + message);
        
        setProgressVisible(false);
        registerBtn.setEnabled(true);
        isRegistrationInProgress = false;
        
        showToast("❌ Error: " + message, Toast.LENGTH_LONG);
    }

    /**
     * Handle Firebase authentication failures
     */
    private void handleAuthFailure(Exception exception) {
        Log.e(TAG, "❌ Firebase Auth failed", exception);
        resetRegistration();

        String errorMessage = "Registration failed";
        
        if (exception instanceof FirebaseAuthException) {
            FirebaseAuthException authEx = (FirebaseAuthException) exception;
            String code = authEx.getErrorCode();
            
            switch (code) {
                case "ERROR_EMAIL_ALREADY_IN_USE":
                    errorMessage = "Email already registered";
                    setError(emailLayout, errorMessage);
                    break;
                case "ERROR_INVALID_EMAIL":
                    errorMessage = "Invalid email format";
                    setError(emailLayout, errorMessage);
                    break;
                case "ERROR_WEAK_PASSWORD":
                    errorMessage = "Password is too weak (min 6 characters)";
                    setError(passwordLayout, errorMessage);
                    break;
                case "ERROR_OPERATION_NOT_ALLOWED":
                    errorMessage = "Email/password registration not enabled in Firebase";
                    break;
                default:
                    errorMessage = authEx.getMessage() != null ? authEx.getMessage() : "Unknown auth error";
            }
        } else if (exception != null) {
            errorMessage = exception.getMessage() != null ? exception.getMessage() : "Unknown error";
        }

        Log.e(TAG, "Auth error code: " + errorMessage);
        showToast("❌ " + errorMessage, Toast.LENGTH_LONG);
    }

    /**
     * Handle general registration errors
     */
    private void handleRegistrationError(Exception exception) {
        Log.e(TAG, "❌ Registration error: " + exception.getMessage(), exception);
        resetRegistration();
        
        String message = exception.getMessage() != null ? 
                         exception.getMessage() : "An error occurred during registration";
        showToast("❌ Error: " + message, Toast.LENGTH_LONG);
    }

    /**
     * Reset registration state
     */
    private void resetRegistration() {
        setProgressVisible(false);
        registerBtn.setEnabled(true);
        isRegistrationInProgress = false;
    }

    // ==================== Navigation ====================

    /**
     * Navigate to appropriate dashboard based on role
     */
    private void proceedToDashboard(String role) {
        Log.d(TAG, "🔄 Navigating to dashboard for role: " + role);
        
        Intent intent = new Intent(RegisterActivity_PROD.this, MainActivity.class);
        intent.putExtra("role", role);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    /**
     * Navigate to login activity
     */
    private void navigateToLogin() {
        Log.d(TAG, "Navigating to LoginActivity");
        Intent intent = new Intent(RegisterActivity_PROD.this, LoginActivity.class);
        startActivity(intent);
    }

    // ==================== Animations ====================

    /**
     * Start entry animations for UI elements
     */
    private void startEntryAnimations() {
        Log.d(TAG, "🎬 Starting entry animations");
        
        if (registerLottie != null) {
            registerLottie.setAlpha(0f);
            registerLottie.animate()
                    .alpha(1f)
                    .setDuration(800)
                    .start();
        }

        if (registerCard != null) {
            registerCard.setAlpha(0f);
            registerCard.setTranslationY(200f);
            registerCard.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(1000)
                    .setStartDelay(200)
                    .start();
        }
    }

    // ==================== Helper Methods ====================

    /**
     * Get text value from EditText field safely
     */
    private String getEditTextValue(TextInputEditText field) {
        if (field == null || field.getText() == null) {
            return "";
        }
        return field.getText().toString().trim();
    }

    /**
     * Set error on TextInputLayout
     */
    private void setError(TextInputLayout layout, String error) {
        if (layout != null) {
            layout.setError(error);
        }
    }

    /**
     * Clear all error messages from form fields
     */
    private void clearAllErrors() {
        if (nameLayout != null) nameLayout.setError(null);
        if (emailLayout != null) emailLayout.setError(null);
        if (phoneLayout != null) phoneLayout.setError(null);
        if (passwordLayout != null) passwordLayout.setError(null);
        if (confirmPasswordLayout != null) confirmPasswordLayout.setError(null);
    }

    /**
     * Show or hide progress bar
     */
    private void setProgressVisible(boolean visible) {
        if (progressBar != null) {
            progressBar.setVisibility(visible ? View.VISIBLE : View.GONE);
        }
    }

    /**
     * Show toast message
     */
    private void showToast(String message, int duration) {
        Toast.makeText(this, message, duration).show();
    }
}
