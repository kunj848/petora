package com.example.pet;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class AdminLoginActivity extends AppCompatActivity {

    private static final String TAG = "AdminLoginActivity";

    private TextInputEditText emailEditText, passwordEditText;
    private MaterialButton loginBtn, backBtn;
    private FrameLayout progressOverlay;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_login);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Initialize Views
        emailEditText = findViewById(R.id.adminEmail);
        passwordEditText = findViewById(R.id.adminPassword);
        loginBtn = findViewById(R.id.adminLoginBtn);
        backBtn = findViewById(R.id.backToUserLogin);
        progressOverlay = findViewById(R.id.adminProgressOverlay);

        loginBtn.setOnClickListener(v -> loginAdmin());
        backBtn.setOnClickListener(v -> finish());
    }

    private void loginAdmin() {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();

        // Basic Validation
        if (email.isEmpty()) {
            emailEditText.setError("Admin ID required");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailEditText.setError("Invalid ID format");
            return;
        }
        if (password.isEmpty()) {
            passwordEditText.setError("Password required");
            return;
        }

        // Exact Credentials Check for Super Admin
        if (!email.equals("admin10@gmail.com") || !password.equals("Admin@123")) {
            Toast.makeText(this, "Invalid Administrator Credentials", Toast.LENGTH_SHORT).show();
            return;
        }

        showProgress(true);

        // First, try to sign in
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "Admin sign-in successful");
                        checkOrCreateAdminRecord(password);
                    } else {
                        // If sign-in fails, the user might not exist in Firebase Auth yet.
                        // Since this is the specific admin credential, try to create it.
                        Log.d(TAG, "Sign-in failed, attempting to create admin account: " + task.getException().getMessage());
                        
                        mAuth.createUserWithEmailAndPassword(email, password)
                                .addOnCompleteListener(this, createTask -> {
                                    if (createTask.isSuccessful()) {
                                        Log.d(TAG, "Admin account created successfully");
                                        checkOrCreateAdminRecord(password);
                                    } else {
                                        showProgress(false);
                                        Log.e(TAG, "Auth failed even after attempted creation", createTask.getException());
                                        Toast.makeText(AdminLoginActivity.this, "Auth Failed: " + createTask.getException().getMessage(),
                                                Toast.LENGTH_SHORT).show();
                                    }
                                });
                    }
                });
    }

    private void checkOrCreateAdminRecord(String password) {
        FirebaseUser firebaseUser = mAuth.getCurrentUser();
        if (firebaseUser == null) {
            showProgress(false);
            return;
        }

        // Checking/Updating 'admin' table in Firestore
        db.collection("admin").document(firebaseUser.getUid()).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Log.d(TAG, "Admin record exists in Firestore");
                        proceedToAdminDashboard();
                    } else {
                        // Create admin record with email and password as requested
                        Map<String, Object> adminData = new HashMap<>();
                        adminData.put("uid", firebaseUser.getUid());
                        adminData.put("email", firebaseUser.getEmail());
                        adminData.put("password", password);
                        adminData.put("role", "admin");

                        db.collection("admin").document(firebaseUser.getUid())
                                .set(adminData)
                                .addOnSuccessListener(aVoid -> {
                                    Log.d(TAG, "Admin record created in Firestore");
                                    proceedToAdminDashboard();
                                })
                                .addOnFailureListener(e -> {
                                    showProgress(false);
                                    Log.e(TAG, "Error creating Firestore admin record", e);
                                    Toast.makeText(AdminLoginActivity.this, "Error creating admin record", Toast.LENGTH_SHORT).show();
                                });
                    }
                })
                .addOnFailureListener(e -> {
                    showProgress(false);
                    Log.e(TAG, "Firestore error", e);
                    Toast.makeText(AdminLoginActivity.this, "Database Error", Toast.LENGTH_SHORT).show();
                });
    }

    private void proceedToAdminDashboard() {
        showProgress(false);
        Toast.makeText(this, "Welcome, Super Admin", Toast.LENGTH_LONG).show();
        Intent intent = new Intent(AdminLoginActivity.this, AdminDashboardActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void showProgress(boolean show) {
        if (progressOverlay != null) {
            progressOverlay.setVisibility(show ? View.VISIBLE : View.GONE);
        }
        loginBtn.setEnabled(!show);
    }
}
