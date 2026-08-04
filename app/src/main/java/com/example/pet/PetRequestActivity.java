package com.example.pet;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pet.adapters.PetRequestAdapter;
import com.example.pet.models.PetRequest;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * Pet Request Activity
 *
 * Displays pet requests for the logged-in client
 * Filters by clientId from Firestore
 */
public class PetRequestActivity extends AppCompatActivity {

    private static final String TAG = "PetRequestActivity";

    private RecyclerView recyclerView;
    private PetRequestAdapter adapter;
    private List<PetRequest> petRequestList;
    private FirebaseFirestore db;
    private String clientId;
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pet_request);

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Pet Requests");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // Get data from Intent
        clientId = getIntent().getStringExtra("clientId");
        userEmail = getIntent().getStringExtra("userEmail");

        Log.d(TAG, "PetRequestActivity - ClientId: " + clientId + ", Email: " + userEmail);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();

        // Setup RecyclerView
        recyclerView = findViewById(R.id.recyclerViewRequests);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Initialize list and adapter
        petRequestList = new ArrayList<>();
        adapter = new PetRequestAdapter(petRequestList);
        recyclerView.setAdapter(adapter);

        // Load pet requests from Firestore
        loadPetRequests();
    }

    /**
     * Load pet requests filtered by clientId
     */
    private void loadPetRequests() {
        if (clientId == null || clientId.isEmpty()) {
            showError("Client ID not found");
            return;
        }

        db.collection("requests")
                .whereEqualTo("clientId", clientId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    petRequestList.clear();

                    if (!queryDocumentSnapshots.isEmpty()) {
                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            try {
                                PetRequest request = new PetRequest();
                                request.setId(document.getId());
                                request.setClientId(document.getString("clientId"));
                                request.setPetId(document.getString("petId"));
                                request.setPetName(document.getString("petName"));
                                request.setStatus(document.getString("status"));
                                request.setRequestDate(document.getTimestamp("requestDate"));
                                request.setNotes(document.getString("notes"));

                                petRequestList.add(request);
                            } catch (Exception e) {
                                Log.e(TAG, "Error parsing request", e);
                            }
                        }
                        adapter.notifyDataSetChanged();
                        Log.d(TAG, "Loaded " + petRequestList.size() + " requests");
                    } else {
                        showError("No pet requests found");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error loading requests", e);
                    showError("Failed to load requests");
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

