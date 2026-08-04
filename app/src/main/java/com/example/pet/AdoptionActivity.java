package com.example.pet;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pet.adapters.AdoptionAdapter;
import com.example.pet.models.AdoptionModel;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * Adoption Activity
 *
 * Displays adopted pets for the logged-in client
 * Filters by clientId from Firestore
 */
public class AdoptionActivity extends AppCompatActivity {

    private static final String TAG = "AdoptionActivity";

    private RecyclerView recyclerView;
    private AdoptionAdapter adapter;
    private List<AdoptionModel> adoptionList;
    private FirebaseFirestore db;
    private String clientId;
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_adoption);

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("My Adoptions");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // Get data from Intent
        clientId = getIntent().getStringExtra("clientId");
        userEmail = getIntent().getStringExtra("userEmail");

        Log.d(TAG, "AdoptionActivity - ClientId: " + clientId + ", Email: " + userEmail);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();

        // Setup RecyclerView
        recyclerView = findViewById(R.id.recyclerViewAdoptions);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Initialize list and adapter
        adoptionList = new ArrayList<>();
        adapter = new AdoptionAdapter(this, adoptionList);
        recyclerView.setAdapter(adapter);

        // Load adoptions from Firestore
        loadAdoptions();
    }

    /**
     * Load adoptions filtered by clientId
     */
    private void loadAdoptions() {
        if (clientId == null || clientId.isEmpty()) {
            showError("Client ID not found");
            return;
        }

        db.collection("adoptions")
                .whereEqualTo("clientId", clientId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    adoptionList.clear();

                    if (!queryDocumentSnapshots.isEmpty()) {
                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            try {
                                AdoptionModel adoption = new AdoptionModel();
                                adoption.setId(document.getId());
                                adoption.setPetName(document.getString("petName"));
                                adoption.setBreed(document.getString("breed"));
                                adoption.setAge(document.getString("age"));
                                adoption.setStatus(document.getString("status"));
                                adoption.setImageUrl(document.getString("petImage"));
                                adoption.setUserId(clientId);
                                adoption.setPetId(document.getString("petId"));

                                // Set price if available
                                Object priceObj = document.get("fees");
                                if (priceObj != null) {
                                    adoption.setPrice(priceObj);
                                }

                                // Set timestamp if available
                                com.google.firebase.Timestamp ts = document.getTimestamp("adoptionDate");
                                if (ts != null) {
                                    adoption.setTimestamp(ts.getSeconds());
                                }

                                adoptionList.add(adoption);
                            } catch (Exception e) {
                                Log.e(TAG, "Error parsing adoption", e);
                            }
                        }
                        adapter.notifyDataSetChanged();
                        Log.d(TAG, "Loaded " + adoptionList.size() + " adoptions");
                    } else {
                        showError("No adoptions found");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error loading adoptions", e);
                    showError("Failed to load adoptions");
                });
    }

    /**
     * Show error message
     */
    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        Log.e(TAG, message);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}

