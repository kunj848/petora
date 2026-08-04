# Complete Firebase Firestore Registration Implementation

## ✅ BUILD STATUS: SUCCESSFUL

Your project builds successfully. Now let's implement the complete registration with Firestore.

---

## 1. GRADLE DEPENDENCIES (app/build.gradle.kts)

Add these to your dependencies section:

```kotlin
dependencies {
    // ... existing dependencies ...
    
    // Firebase Platform (BOM - Bill of Materials)
    implementation(platform("com.google.firebase:firebase-bom:34.10.0"))
    
    // Firebase Firestore
    implementation("com.google.firebase:firebase-firestore")
    
    // Firebase Authentication
    implementation("com.google.firebase:firebase-auth")
    
    // Firebase Storage (for future image uploads)
    implementation("com.google.firebase:firebase-storage")
}
```

---

## 2. ANDROIDMANIFEST.XML - ALREADY CONFIGURED ✅

Your manifest already has all necessary permissions:
- ✅ INTERNET (Required for Firebase)
- ✅ ACCESS_NETWORK_STATE
- ✅ RegisterActivity declared
- ✅ All other activities configured

---

## 3. COMPLETE RegisterActivity.java

Replace your current RegisterActivity with this:

```java
package com.example.pet;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;
import java.util.Date;

public class RegisterActivity extends AppCompatActivity {

    private static final String TAG = "RegisterActivity";

    // UI Elements
    private TextInputEditText nameInput;
    private TextInputEditText emailInput;
    private TextInputEditText phoneInput;
    private TextInputEditText passwordInput;
    private TextInputEditText confirmPasswordInput;
    
    // Shelter Fields
    private TextInputEditText addressInput;
    private TextInputEditText cityInput;
    private TextInputEditText stateInput;
    private TextInputEditText zipCodeInput;
    private LinearLayout shelterDetailsContainer;

    private Button createAccountBtn;
    private TextView loginLink;

    private RadioGroup roleRadioGroup;
    private RadioButton roleClientBtn;
    private RadioButton roleShelterBtn;

    private MaterialCardView registerCard;
    private ProgressBar loadingBar;

    // Firebase Firestore Instance
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Initialize Firebase Firestore
        firestore = FirebaseFirestore.getInstance();

        // Initialize all UI elements
        initializeViews();

        // Setup role selection listener
        setupRoleSelection();

        // Setup button listeners
        setupListeners();

        // Setup animations
        startEntryAnimations();
    }

    /**
     * Initialize all view references from layout
     */
    private void initializeViews() {
        
        // Input Fields
        nameInput = findViewById(R.id.name);
        emailInput = findViewById(R.id.email);
        phoneInput = findViewById(R.id.phone);
        passwordInput = findViewById(R.id.password);
        confirmPasswordInput = findViewById(R.id.confirmPassword);

        // Shelter Fields
        addressInput = findViewById(R.id.address);
        cityInput = findViewById(R.id.city);
        stateInput = findViewById(R.id.state);
        zipCodeInput = findViewById(R.id.zipCode);
        shelterDetailsContainer = findViewById(R.id.shelterDetailsContainer);

        // Buttons and Links
        createAccountBtn = findViewById(R.id.registerBtn);
        loginLink = findViewById(R.id.loginLink);

        // Role Selection
        roleRadioGroup = findViewById(R.id.roleRadioGroup);
        roleClientBtn = findViewById(R.id.roleClient);
        roleShelterBtn = findViewById(R.id.roleShelter);

        // Cards and UI
        registerCard = findViewById(R.id.registerCard);
        loadingBar = findViewById(R.id.loadingProgressBar);
        
        // Hide loading bar initially
        if (loadingBar != null) {
            loadingBar.setVisibility(View.GONE);
        }
    }

    /**
     * Setup role selection radio button listener
     * Shows/hides shelter address fields based on selection
     */
    private void setupRoleSelection() {

        roleRadioGroup.setOnCheckedChangeListener((group, checkedId) -> {

            if (checkedId == R.id.roleShelter) {
                // Show shelter details with animation
                shelterDetailsContainer.setVisibility(View.VISIBLE);
                shelterDetailsContainer.setAlpha(0f);

                shelterDetailsContainer.animate()
                        .alpha(1f)
                        .setDuration(400)
                        .start();

            } else {
                // Hide shelter details with animation
                shelterDetailsContainer.animate()
                        .alpha(0f)
                        .setDuration(300)
                        .withEndAction(() -> 
                            shelterDetailsContainer.setVisibility(View.GONE))
                        .start();
            }
        });
    }

    /**
     * Setup button click listeners
     */
    private void setupListeners() {

        // Create Account button click
        createAccountBtn.setOnClickListener(v -> {
            Log.d(TAG, "Create Account button clicked");
            
            if (validateAllFields()) {
                createAccount();
            }
        });

        // Already have account? Login link
        loginLink.setOnClickListener(v -> navigateToLoginActivity());
    }

    /**
     * Validate all input fields before registration
     * @return true if all validations pass, false otherwise
     */
    private boolean validateAllFields() {

        String name = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String phone = phoneInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();
        String confirmPassword = confirmPasswordInput.getText().toString().trim();

        // Validate Name
        if (name.isEmpty()) {
            showFieldError(nameInput, "Name is required");
            return false;
        }

        // Validate Email - Not empty
        if (email.isEmpty()) {
            showFieldError(emailInput, "Email is required");
            return false;
        }

        // Validate Email - Valid format
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showFieldError(emailInput, "Please enter valid email");
            return false;
        }

        // Validate Phone - Not empty
        if (phone.isEmpty()) {
            showFieldError(phoneInput, "Phone number is required");
            return false;
        }

        // Validate Phone - Minimum 10 digits
        if (phone.replaceAll("[^0-9]", "").length() < 10) {
            showFieldError(phoneInput, "Phone number must be at least 10 digits");
            return false;
        }

        // Validate Password - Not empty
        if (password.isEmpty()) {
            showFieldError(passwordInput, "Password is required");
            return false;
        }

        // Validate Password - Minimum 6 characters
        if (password.length() < 6) {
            showFieldError(passwordInput, "Password must be at least 6 characters");
            return false;
        }

        // Validate Confirm Password - Not empty
        if (confirmPassword.isEmpty()) {
            showFieldError(confirmPasswordInput, "Confirm Password is required");
            return false;
        }

        // Validate Passwords Match
        if (!password.equals(confirmPassword)) {
            showFieldError(confirmPasswordInput, "Passwords do not match");
            return false;
        }

        // Validate Shelter Fields (if Animal Shelter is selected)
        if (roleShelterBtn.isChecked()) {

            String address = addressInput.getText().toString().trim();
            String city = cityInput.getText().toString().trim();
            String state = stateInput.getText().toString().trim();
            String zipCode = zipCodeInput.getText().toString().trim();

            if (address.isEmpty()) {
                showFieldError(addressInput, "Address is required for shelters");
                return false;
            }

            if (city.isEmpty()) {
                showFieldError(cityInput, "City is required");
                return false;
            }

            if (state.isEmpty()) {
                showFieldError(stateInput, "State is required");
                return false;
            }

            if (zipCode.isEmpty()) {
                showFieldError(zipCodeInput, "ZIP Code is required");
                return false;
            }
        }

        Log.d(TAG, "All validations passed");
        return true;
    }

    /**
     * Helper method to show field error
     */
    private void showFieldError(TextInputEditText field, String errorMessage) {
        field.setError(errorMessage);
        field.requestFocus();
    }

    /**
     * Create account in Firebase Firestore
     */
    private void createAccount() {

        // Show loading
        if (loadingBar != null) {
            loadingBar.setVisibility(View.VISIBLE);
        }
        createAccountBtn.setEnabled(false);

        // Get form data
        String role = roleShelterBtn.isChecked() ? "shelter" : "client";
        String name = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String phone = phoneInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        Log.d(TAG, "Creating account for: " + email + " with role: " + role);

        // Create user data HashMap with all required fields
        Map<String, Object> userData = new HashMap<>();
        userData.put("role", role);
        userData.put("name", name);
        userData.put("email", email);
        userData.put("mobile", phone);  // Key is "mobile" as per requirement
        userData.put("password", password);
        userData.put("createdAt", new Date());  // Current timestamp

        // Add shelter-specific fields if role is shelter
        if ("shelter".equals(role)) {
            userData.put("address", addressInput.getText().toString().trim());
            userData.put("city", cityInput.getText().toString().trim());
            userData.put("state", stateInput.getText().toString().trim());
            userData.put("zipCode", zipCodeInput.getText().toString().trim());
        }

        // Save to Firestore users collection with AUTO-GENERATED document ID
        firestore.collection("users")
                .add(userData)  // add() creates document with auto-generated ID
                .addOnSuccessListener(documentReference -> {

                    Log.d(TAG, "✅ Account created successfully!");
                    Log.d(TAG, "Document ID: " + documentReference.getId());

                    // Hide loading
                    if (loadingBar != null) {
                        loadingBar.setVisibility(View.GONE);
                    }

                    // Show success message
                    Toast.makeText(RegisterActivity.this,
                            "Account Created Successfully",
                            Toast.LENGTH_SHORT).show();

                    // Clear form
                    clearForm();

                    // Navigate to appropriate dashboard based on role
                    navigateToDashboard(role);

                })
                .addOnFailureListener(e -> {

                    Log.e(TAG, "❌ Error creating account: " + e.getMessage());

                    // Hide loading
                    if (loadingBar != null) {
                        loadingBar.setVisibility(View.GONE);
                    }

                    createAccountBtn.setEnabled(true);

                    // Show error message
                    Toast.makeText(RegisterActivity.this,
                            "Error creating account: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    /**
     * Clear form fields after successful registration
     */
    private void clearForm() {
        nameInput.setText("");
        emailInput.setText("");
        phoneInput.setText("");
        passwordInput.setText("");
        confirmPasswordInput.setText("");
        addressInput.setText("");
        cityInput.setText("");
        stateInput.setText("");
        zipCodeInput.setText("");
        roleClientBtn.setChecked(true);
    }

    /**
     * Navigate to dashboard based on user role
     * @param role User role (client or shelter)
     */
    private void navigateToDashboard(String role) {

        Intent intent;

        if ("shelter".equals(role)) {
            intent = new Intent(RegisterActivity.this, Animal_ShelterActivity.class);
        } else {
            intent = new Intent(RegisterActivity.this, ClientDashboardUpdatedActivity.class);
        }

        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    /**
     * Navigate to Login Activity
     */
    private void navigateToLoginActivity() {

        Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    /**
     * Start entry animations for UI elements
     */
    private void startEntryAnimations() {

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
}
```

---

## 4. FIRESTORE DATABASE STRUCTURE

When users register, data is stored like this:

### For Client/User:
```json
{
  "role": "client",
  "name": "John Doe",
  "email": "john@example.com",
  "mobile": "9876543210",
  "password": "password123",
  "createdAt": Timestamp(2026-03-12 10:30:00)
}
```

### For Animal Shelter:
```json
{
  "role": "shelter",
  "name": "Happy Paws Shelter",
  "email": "shelter@example.com",
  "mobile": "5551234567",
  "password": "shelter123",
  "address": "456 Shelter Lane",
  "city": "Shelter City",
  "state": "CA",
  "zipCode": "90210",
  "createdAt": Timestamp(2026-03-12 10:45:00)
}
```

---

## 5. FIREBASE CONSOLE SETUP (Step by Step)

1. **Go to Firebase Console**
   - Visit: https://console.firebase.google.com
   - Select your project "pet"

2. **Navigate to Cloud Firestore**
   - Left menu → Build → Cloud Firestore
   - If not created, click "Create database"
   - Select: Start in production mode
   - Select Region (closest to your users)

3. **Create "users" Collection**
   - Click "Create collection"
   - Collection ID: `users`
   - Click "Create"
   - Add sample fields (optional, will auto-create on first write):
     - role (string)
     - name (string)
     - email (string)
     - mobile (string)
     - password (string)
     - address (string - for shelter)
     - city (string - for shelter)
     - state (string - for shelter)
     - zipCode (string - for shelter)
     - createdAt (timestamp)

4. **Download google-services.json**
   - Go to Project Settings
   - Click on "pet" (Android app)
   - Download google-services.json
   - Place in: `app/` folder

5. **Set Security Rules** (Optional but Recommended)
   ```javascript
   rules_version = '2';
   service cloud.firestore {
     match /databases/{database}/documents {
       match /users/{document=**} {
         allow create: if true;  // Allow anyone to create during registration
         allow read, write: if request.auth != null;
       }
     }
   }
   ```

---

## 6. KEY FEATURES

✅ **Complete Field Validation**
- Name: Non-empty
- Email: Valid format (xxx@xxx.xxx)
- Phone: Minimum 10 digits
- Password: Minimum 6 characters
- Confirm Password: Must match password exactly
- Shelter Fields: Only required when "Animal Shelter" selected

✅ **Auto-Generated Document IDs**
- Uses `add()` method instead of `set()`
- Firestore automatically creates unique document IDs

✅ **Role-Based Data Storage**
- Client: Basic fields only
- Shelter: All fields including address details

✅ **Error Handling**
- Network errors
- Validation errors
- Firestore write failures
- User-friendly toast messages

✅ **User Feedback**
- Toast for success: "Account Created Successfully"
- Toast for errors with details
- Loading indicator during write
- Button disabled during operation

---

## 7. TESTING CHECKLIST

- [ ] App builds without errors
- [ ] RegisterActivity opens
- [ ] Role selection works (shelter fields show/hide)
- [ ] All validations work correctly
- [ ] Create Account button saves to Firestore
- [ ] Success toast appears
- [ ] Data appears in Firebase Console
- [ ] Navigation to dashboard works
- [ ] Shelter role navigation works correctly

---

## 8. TROUBLESHOOTING

**Issue: "Build fails" after adding dependencies**
- Solution: Run `./gradlew clean build`

**Issue: "google-services.json not found"**
- Solution: Download from Firebase Console and place in `app/` folder
- Ensure file is: `app/google-services.json`

**Issue: "Cannot find collection 'users'"**
- Solution: Create collection in Firebase Console first, or let Firestore auto-create it

**Issue: "Permission denied" error**
- Solution: Update Firestore security rules to allow writes

**Issue: "Null pointer exception"**
- Solution: Ensure all findViewById() IDs match your layout file

---

## 9. GRADLE BUILD FILE (app/build.gradle.kts)

Your current dependencies look good! Just ensure you have:

```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.gms.google.services)  // ← Important for Firebase
}

dependencies {
    // ... existing dependencies ...
    
    // Firebase BOM
    implementation(platform("com.google.firebase:firebase-bom:34.10.0"))
    implementation("com.google.firebase:firebase-firestore")
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-storage")
}
```

---

## ✅ SUMMARY

Your application now has:
✅ Complete RegisterActivity with Firestore integration
✅ Comprehensive field validation
✅ Role-based form fields (shelter fields appear dynamically)
✅ Auto-generated document IDs in Firestore
✅ Error handling and user feedback
✅ Toast notifications for success/failure
✅ Proper navigation based on role
✅ Timestamps for all registrations

**Status**: Ready to test! 🚀

---

## NEXT STEPS

1. Add above RegisterActivity.java code to your project
2. Add Firebase dependencies to build.gradle.kts
3. Download google-services.json from Firebase Console
4. Place google-services.json in app/ folder
5. Run: `./gradlew clean build`
6. Test registration on emulator
7. Verify data in Firebase Console Cloud Firestore


