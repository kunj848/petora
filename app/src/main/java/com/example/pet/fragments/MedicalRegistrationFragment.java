package com.example.pet.fragments;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.pet.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

/**
 * MedicalRegistrationFragment - Shelter side feature to register doctors.
 * Loads inside the dashboard fragment container.
 */
public class MedicalRegistrationFragment extends Fragment {

    private static final String TAG = "MedicalRegistration";

    private TextInputEditText etDocName, etDocEmail, etDocContact;
    private MaterialButton btnSubmitDoc;

    private FirebaseFirestore db;
    private String userEmail, userRole;

    public MedicalRegistrationFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            userEmail = getArguments().getString("userEmail");
            userRole = getArguments().getString("role");
            Log.d(TAG, "Fragment started with Email: " + userEmail + ", Role: " + userRole);
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_medical_registration, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize Firestore
        db = FirebaseFirestore.getInstance();

        // Initialize Views
        etDocName = view.findViewById(R.id.etDocName);
        etDocEmail = view.findViewById(R.id.etDocEmail);
        etDocContact = view.findViewById(R.id.etDocContact);
        btnSubmitDoc = view.findViewById(R.id.btnSubmitDoc);

        btnSubmitDoc.setOnClickListener(v -> handleRegistration());
    }

    private void handleRegistration() {
        String name = etDocName.getText().toString().trim();
        String email = etDocEmail.getText().toString().trim();
        String contact = etDocContact.getText().toString().trim();

        // 1. Validation Logic
        if (TextUtils.isEmpty(name)) {
            etDocName.setError("Doctor Name is required");
            return;
        }

        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etDocEmail.setError("Valid Email is required");
            return;
        }

        if (TextUtils.isEmpty(contact) || contact.length() != 10) {
            etDocContact.setError("10-digit Contact Number is required");
            return;
        }

        // 2. Data Preparation
        Map<String, Object> medicalData = new HashMap<>();
        medicalData.put("name", name);
        medicalData.put("email", email);
        medicalData.put("contact", contact);
        medicalData.put("createdBy", userEmail); // ✅ Use passed userEmail
        medicalData.put("role", userRole);       // ✅ Use passed role
        medicalData.put("timestamp", FieldValue.serverTimestamp());

        // 3. Firestore Integration
        btnSubmitDoc.setEnabled(false);
        btnSubmitDoc.setText("Saving...");

        db.collection("Medical")
                .add(medicalData)
                .addOnSuccessListener(documentReference -> {
                    Log.d(TAG, "Doctor record created: " + documentReference.getId());
                    Toast.makeText(getContext(), "Doctor Added Successfully", Toast.LENGTH_SHORT).show();
                    clearForm();
                    btnSubmitDoc.setEnabled(true);
                    btnSubmitDoc.setText("Register Doctor");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Firestore error", e);
                    Toast.makeText(getContext(), "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    btnSubmitDoc.setEnabled(true);
                    btnSubmitDoc.setText("Register Doctor");
                });
    }

    private void clearForm() {
        if (etDocName != null) etDocName.setText("");
        if (etDocEmail != null) etDocEmail.setText("");
        if (etDocContact != null) etDocContact.setText("");
        if (etDocName != null) etDocName.requestFocus();
    }
}
