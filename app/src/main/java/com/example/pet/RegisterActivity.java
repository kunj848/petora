package com.example.pet;

import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

/**
 * RegisterActivity - Using Firestore only (No Firebase Auth)
 */
public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText nameField, emailField, passwordField, confirmPasswordField;
    private RadioGroup roleRadioGroup;
    private RadioButton roleClient, roleShelter;
    private Button registerBtn;
    private ProgressBar progressBar;

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        db = FirebaseFirestore.getInstance();

        // Initialize UI components using existing IDs
        nameField = findViewById(R.id.name);
        emailField = findViewById(R.id.email);
        passwordField = findViewById(R.id.password);
        confirmPasswordField = findViewById(R.id.confirmPassword);
        roleRadioGroup = findViewById(R.id.roleRadioGroup);
        roleClient = findViewById(R.id.roleClient);
        roleShelter = findViewById(R.id.roleShelter);
        registerBtn = findViewById(R.id.registerBtn);
        progressBar = findViewById(R.id.progressBar);

        registerBtn.setOnClickListener(v -> validateAndRegister());
        
        findViewById(R.id.loginLink).setOnClickListener(v -> finish());
        
        if (roleRadioGroup != null) {
            roleRadioGroup.setOnCheckedChangeListener((group, checkedId) -> {
                View container = findViewById(R.id.shelterDetailsContainer);
                if (container != null) {
                    container.setVisibility(checkedId == R.id.roleShelter ? View.VISIBLE : View.GONE);
                }
            });
        }
    }

    private void validateAndRegister() {
        String name = nameField.getText().toString().trim();
        String email = emailField.getText().toString().trim();
        String password = passwordField.getText().toString().trim();
        String confirmPassword = confirmPasswordField.getText().toString().trim();
        String role = roleShelter.isChecked() ? "shelter" : "client";

        if (name.isEmpty()) {
            nameField.setError("Name is required");
            return;
        }
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailField.setError("Valid email is required");
            return;
        }
        if (password.length() < 6) {
            passwordField.setError("Password must be at least 6 characters");
            return;
        }
        if (!password.equals(confirmPassword)) {
            confirmPasswordField.setError("Passwords do not match");
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        registerBtn.setEnabled(false);

        // Check if email already exists
        db.collection("users")
                .whereEqualTo("email", email)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        progressBar.setVisibility(View.GONE);
                        registerBtn.setEnabled(true);
                        Toast.makeText(this, "Email already registered", Toast.LENGTH_SHORT).show();
                    } else {
                        saveUserToFirestore(name, email, password, role);
                    }
                });
    }

    private void saveUserToFirestore(String name, String email, String password, String role) {
        Map<String, Object> user = new HashMap<>();
        user.put("name", name);
        user.put("email", email);
        user.put("password", password);
        user.put("role", role);

        db.collection("users")
                .add(user)
                .addOnSuccessListener(documentReference -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Registration Successful", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    registerBtn.setEnabled(true);
                    Toast.makeText(this, "Registration Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
