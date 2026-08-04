package com.example.pet.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.pet.R;
import com.example.pet.ShelterDashboardActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

/**
 * ShelterLoginFragment - Modular Fragment for Shelter Authentication
 * Can be embedded in different activities for flexibility
 * Features:
 * - Same login logic as ShelterLoginActivity
 * - Fragment lifecycle management
 * - Safe context handling
 * - Callback pattern for navigation
 */
public class ShelterLoginFragment extends Fragment {

    private static final String TAG = "ShelterLoginFragment";
    private static final String SHELTER_ROLE = "shelter";

    // UI Components
    private TextInputEditText emailEditText;
    private TextInputEditText passwordEditText;
    private MaterialButton loginBtn;
    private ProgressBar progressBar;

    // Firebase
    private FirebaseFirestore db;

    // Callback for navigation
    private OnShelterLoginListener loginListener;

    public ShelterLoginFragment() {
        // Required empty public constructor
    }

    /**
     * Callback interface for login events
     */
    public interface OnShelterLoginListener {
        void onLoginSuccess(String email);
        void onLoginFailure(String message);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        db = FirebaseFirestore.getInstance();
        Log.d(TAG, "ShelterLoginFragment created");
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_shelter_login, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        try {
            initializeUI(view);
            setupClickListeners();
            Log.d(TAG, "Fragment UI initialized successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error initializing fragment: " + e.getMessage(), e);
            showError("Fragment initialization error");
        }
    }

    /**
     * Initialize UI components with null checks
     */
    private void initializeUI(View view) {
        if (view == null) {
            Log.e(TAG, "View is null");
            return;
        }

        try {
            emailEditText = view.findViewById(R.id.shelterEmail);
            passwordEditText = view.findViewById(R.id.shelterPassword);
            loginBtn = view.findViewById(R.id.shelterLoginBtn);
            progressBar = view.findViewById(R.id.shelterProgressBar);

            if (emailEditText == null || passwordEditText == null || loginBtn == null || progressBar == null) {
                Log.e(TAG, "Critical UI components are null");
                showError("UI initialization failed");
            }

        } catch (Exception e) {
            Log.e(TAG, "Error initializing UI: " + e.getMessage(), e);
            showError("UI error");
        }
    }

    /**
     * Setup click listeners
     */
    private void setupClickListeners() {
        if (loginBtn != null) {
            loginBtn.setOnClickListener(v -> performLogin());
        }
    }

    /**
     * Perform shelter login
     */
    private void performLogin() {
        Log.d(TAG, "Login button clicked");

        String email = emailEditText != null ? emailEditText.getText().toString().trim() : "";
        String password = passwordEditText != null ? passwordEditText.getText().toString().trim() : "";

        if (!validateInputs(email, password)) {
            return;
        }

        showLoading(true);

        Log.d(TAG, "Querying Firestore for email: " + email);

        db.collection("users")
                .whereEqualTo("email", email)
                .get()
                .addOnCompleteListener(task -> {
                    showLoading(false);

                    if (task.isSuccessful()) {
                        Log.d(TAG, "Firestore query successful");
                        handleLoginSuccess(task.getResult().getDocuments(), password, email);
                    } else {
                        Log.e(TAG, "Query failed: " + task.getException());
                        showError("Login failed. Try again.");
                    }
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Log.e(TAG, "Network error: " + e.getMessage(), e);
                    showError("Network error");
                });
    }

    /**
     * Validate inputs
     */
    private boolean validateInputs(String email, String password) {
        if (email.isEmpty()) {
            if (emailEditText != null) {
                emailEditText.setError("Email required");
            }
            return false;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            if (emailEditText != null) {
                emailEditText.setError("Invalid email");
            }
            return false;
        }

        if (password.isEmpty()) {
            if (passwordEditText != null) {
                passwordEditText.setError("Password required");
            }
            return false;
        }

        Log.d(TAG, "Validation passed");
        return true;
    }

    /**
     * Handle login success
     */
    private void handleLoginSuccess(java.util.List<com.google.firebase.firestore.DocumentSnapshot> documents,
                                     String password, String email) {
        try {
            if (documents == null || documents.isEmpty()) {
                Log.d(TAG, "No user found");
                showError("User not found");
                return;
            }

            for (com.google.firebase.firestore.DocumentSnapshot doc : documents) {
                if (doc == null || !doc.exists()) {
                    continue;
                }

                String dbPassword = doc.getString("password");
                String role = doc.getString("role");

                if (dbPassword == null || role == null) {
                    Log.e(TAG, "Missing password or role");
                    showError("Account error");
                    return;
                }

                if (!dbPassword.equals(password)) {
                    Log.d(TAG, "Password mismatch");
                    showError("Invalid password");
                    return;
                }

                if (!role.equalsIgnoreCase(SHELTER_ROLE)) {
                    Log.w(TAG, "Not a shelter role: " + role);
                    showError("Not a shelter account");
                    return;
                }

                Log.d(TAG, "Login successful");
                navigateToDashboard(email);
                return;
            }

            showError("User not found");

        } catch (Exception e) {
            Log.e(TAG, "Error handling success: " + e.getMessage(), e);
            showError("Unexpected error");
        }
    }

    /**
     * Navigate to dashboard
     */
    private void navigateToDashboard(String email) {
        try {
            if (loginListener != null) {
                loginListener.onLoginSuccess(email);
            } else {
                // Fallback navigation
                Intent intent = new Intent(requireContext(), ShelterDashboardActivity.class);
                intent.putExtra("userEmail", email);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }

            Log.d(TAG, "Navigation successful");

        } catch (Exception e) {
            Log.e(TAG, "Navigation error: " + e.getMessage(), e);
            showError("Navigation error");
        }
    }

    /**
     * Show error message
     */
    private void showError(String message) {
        if (getContext() != null) {
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        }

        if (loginListener != null) {
            loginListener.onLoginFailure(message);
        }

        Log.d(TAG, "Error: " + message);
    }

    /**
     * Show/hide loading
     */
    private void showLoading(boolean isLoading) {
        try {
            if (progressBar != null) {
                progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            }

            if (loginBtn != null) {
                loginBtn.setEnabled(!isLoading);
            }

        } catch (Exception e) {
            Log.e(TAG, "Error updating loading: " + e.getMessage(), e);
        }
    }

    /**
     * Set login listener
     */
    public void setLoginListener(OnShelterLoginListener listener) {
        this.loginListener = listener;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "ShelterLoginFragment destroyed");
    }
}

