package com.example.pet;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import com.example.pet.helpers.BatteryThemeManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.messaging.FirebaseMessaging;

/**
 * LoginActivity - Handles User Authentication and New Pet Notifications.
 */
public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";
    private static final int PERMISSION_REQUEST_CODE = 112;
    private static final String CHANNEL_ID = "pet_channel";

    private TextInputEditText emailEditText, passwordEditText;
    private MaterialButton loginBtn, adminLoginBtn, shelterLoginBtn;
    private ProgressBar progressBar;
    private TextView registerLink;
    private RadioGroup roleRadioGroup;

    private FirebaseFirestore db;
    private boolean isInitialLoad = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        BatteryThemeManager.applyThemeBasedOnBattery(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        db = FirebaseFirestore.getInstance();

        // Initialize UI components
        emailEditText = findViewById(R.id.email);
        passwordEditText = findViewById(R.id.password);
        loginBtn = findViewById(R.id.loginBtn);
        adminLoginBtn = findViewById(R.id.adminLoginLink);
        shelterLoginBtn = findViewById(R.id.shelterLoginLink);
        progressBar = findViewById(R.id.googleSignInProgress);
        registerLink = findViewById(R.id.registerLink);
        roleRadioGroup = findViewById(R.id.roleRadioGroup);

        loginBtn.setOnClickListener(v -> loginUser());
        registerLink.setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
        adminLoginBtn.setOnClickListener(v -> startActivity(new Intent(this, AdminLoginActivity.class)));
        shelterLoginBtn.setOnClickListener(v -> openShelterLogin());

        // 1. Request Notification Permission (Android 13+)
        requestNotificationPermission();

        // 2. FCM Topic Subscription for Background Notifications
        FirebaseMessaging.getInstance().subscribeToTopic("all_clients")
                .addOnCompleteListener(task -> Log.d(TAG, "Subscribed to all_clients: " + task.isSuccessful()));

        // 3. Real-time Listener for New Pet Arrivals
        setupPetArrivalListener();
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, PERMISSION_REQUEST_CODE);
            }
        }
    }

    private void setupPetArrivalListener() {
        db.collection("Pets")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(1)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Log.e(TAG, "Listen failed.", error);
                        return;
                    }

                    if (value != null) {
                        // Skip notification for existing data on first app launch
                        if (isInitialLoad) {
                            isInitialLoad = false;
                            return;
                        }

                        for (DocumentChange dc : value.getDocumentChanges()) {
                            if (dc.getType() == DocumentChange.Type.ADDED) {
                                showNotification("New Pet Arrival 🐾");
                            }
                        }
                    }
                });
    }

    private void showNotification(String message) {
        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "Pet Updates", NotificationManager.IMPORTANCE_HIGH);
            manager.createNotificationChannel(channel);
        }

        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_pet)
                .setContentTitle("Petora")
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        manager.notify((int) System.currentTimeMillis(), builder.build());
    }

    private void loginUser() {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();

        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailEditText.setError("Valid email required");
            return;
        }
        if (password.isEmpty()) {
            passwordEditText.setError("Password required");
            return;
        }

        int selectedId = roleRadioGroup.getCheckedRadioButtonId();
        String selectedRole = (selectedId == R.id.shelterRadio) ? "shelter" : "client";

        progressBar.setVisibility(View.VISIBLE);
        loginBtn.setEnabled(false);

        db.collection("users")
                .whereEqualTo("email", email)
                .get()
                .addOnCompleteListener(task -> {
                    progressBar.setVisibility(View.GONE);
                    loginBtn.setEnabled(true);
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        for (QueryDocumentSnapshot doc : task.getResult()) {
                            if (password.equals(doc.getString("password"))) {
                                // Get document ID and role for ID generation
                                String docId = doc.getId();
                                String role = doc.getString("role");

                                // Generate and update ID based on role
                                generateAndUpdateUserId(docId, role);

                                navigateToDashboard(role, email);
                                return;
                            }
                        }
                        Toast.makeText(this, "Invalid credentials", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    /**
     * Generate and update user ID in Firestore based on role
     * Shelter users get SHELTER-XXXXXXXX, Client users get CLIENT-XXXXXXXX
     */
    private void generateAndUpdateUserId(String docId, String role) {
        if (docId == null || role == null) {
            Log.e(TAG, "Cannot generate ID: docId or role is null");
            return;
        }

        try {
            String generatedId;
            String fieldName;

            if ("shelter".equalsIgnoreCase(role)) {
                // Generate Shelter ID: SHELTER-{first 8 chars of docId}
                String idPart = docId.length() >= 8 ?
                        docId.substring(0, 8).toUpperCase() :
                        docId.toUpperCase();
                generatedId = "SHELTER-" + idPart;
                fieldName = "shelterId";
                Log.d(TAG, "Generated Shelter ID: " + generatedId);
            } else {
                // Generate Client ID: CLIENT-{first 8 chars of docId}
                String idPart = docId.length() >= 8 ?
                        docId.substring(0, 8).toUpperCase() :
                        docId.toUpperCase();
                generatedId = "CLIENT-" + idPart;
                fieldName = "clientId";
                Log.d(TAG, "Generated Client ID: " + generatedId);
            }

            // Update Firestore with generated ID
            db.collection("users").document(docId)
                    .update(fieldName, generatedId)
                    .addOnSuccessListener(aVoid -> {
                        Log.d(TAG, "Successfully updated " + fieldName + " in Firestore");
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Failed to update " + fieldName + " in Firestore", e);
                    });

        } catch (Exception e) {
            Log.e(TAG, "Error generating user ID", e);
        }
    }

    private void navigateToDashboard(String role, String email) {
        Intent intent = new Intent(this, "shelter".equalsIgnoreCase(role) ? ShelterDashboardActivity.class : ClientDashboardActivity.class);
        intent.putExtra("userEmail", email);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    /**
     * Open Shelter Login Activity
     */
    private void openShelterLogin() {
        try {
            Toast.makeText(this, "Opening Shelter Login...", Toast.LENGTH_SHORT).show();
            Log.d(TAG, "Opening ShelterLoginActivity");
            Intent intent = new Intent(this, ShelterLoginActivity.class);
            startActivity(intent);
        } catch (Exception e) {
            Log.e(TAG, "Error opening Shelter Login: " + e.getMessage(), e);
            Toast.makeText(this, "Unable to open Shelter Login", Toast.LENGTH_SHORT).show();
        }
    }
}
