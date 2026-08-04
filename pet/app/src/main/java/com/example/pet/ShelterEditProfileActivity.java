package com.example.pet;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class ShelterEditProfileActivity extends AppCompatActivity {

    private static final String TAG = "ShelterEditProfile";

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    private TextInputEditText etName, etMobile, etAddress, etCity, etPincode;
    private MaterialButton btnSave;
    
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.shelter_edit_details);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        initViews();
        loadCurrentData();

        btnSave.setOnClickListener(v -> saveProfile());
    }

    private void initViews() {
        etName = findViewById(R.id.etEditName);
        etMobile = findViewById(R.id.etEditMobile);
        etAddress = findViewById(R.id.etEditAddress);
        etCity = findViewById(R.id.etEditCity);
        etPincode = findViewById(R.id.etEditPincode);
        btnSave = findViewById(R.id.btnSaveProfile);
    }

    private void loadCurrentData() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null && user.getEmail() != null) {
            userEmail = user.getEmail();
            db.collection("users").document(userEmail).get()
                    .addOnSuccessListener(doc -> {
                        if (doc.exists()) {
                            etName.setText(doc.getString("name"));
                            etMobile.setText(doc.getString("mobile"));
                            etAddress.setText(doc.getString("address"));
                            etCity.setText(doc.getString("city"));
                            etPincode.setText(doc.getString("pincode"));
                        }
                    })
                    .addOnFailureListener(e -> Log.e(TAG, "Error fetching profile", e));
        }
    }

    private void saveProfile() {
        String name = etName.getText().toString().trim();
        String mobile = etMobile.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        String city = etCity.getText().toString().trim();
        String pincode = etPincode.getText().toString().trim();

        if (name.isEmpty() || mobile.isEmpty() || address.isEmpty() || city.isEmpty() || pincode.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        btnSave.setEnabled(false);
        btnSave.setText("Updating...");

        Map<String, Object> updates = new HashMap<>();
        updates.put("name", name);
        updates.put("mobile", mobile);
        updates.put("address", address);
        updates.put("city", city);
        updates.put("pincode", pincode);
        updates.put("email", userEmail);

        db.collection("users").document(userEmail)
                .set(updates, SetOptions.merge())
                .addOnSuccessListener(aVoid -> showSuccessDialog())
                .addOnFailureListener(e -> {
                    btnSave.setEnabled(true);
                    btnSave.setText("Save Profile");
                    Toast.makeText(this, "Update failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void showSuccessDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.lottie_success, null);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .setCancelable(false)
                .create();

        dialog.show();

        new android.os.Handler().postDelayed(() -> {
            dialog.dismiss();
            finish();
        }, 2500);
    }
}
