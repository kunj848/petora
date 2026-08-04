package com.example.pet;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pet.adapters.PaymentAdapter;
import com.example.pet.models.Payment;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * Payment History Activity
 *
 * Displays payment history for the logged-in client
 * Filters by clientId from Firestore
 */
public class PaymentHistoryActivity extends AppCompatActivity {

    private static final String TAG = "PaymentHistoryActivity";

    private RecyclerView recyclerView;
    private PaymentAdapter adapter;
    private List<Payment> paymentList;
    private FirebaseFirestore db;
    private String clientId;
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_history);

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Payment History");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // Get data from Intent
        clientId = getIntent().getStringExtra("clientId");
        userEmail = getIntent().getStringExtra("userEmail");

        Log.d(TAG, "PaymentHistoryActivity - ClientId: " + clientId + ", Email: " + userEmail);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();

        // Setup RecyclerView
        recyclerView = findViewById(R.id.recyclerViewPayments);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Initialize list and adapter
        paymentList = new ArrayList<>();
        adapter = new PaymentAdapter(paymentList);
        recyclerView.setAdapter(adapter);

        // Load payments from Firestore
        loadPayments();
    }

    /**
     * Load payments filtered by clientId
     */
    private void loadPayments() {
        if (clientId == null || clientId.isEmpty()) {
            showError("Client ID not found");
            return;
        }

        db.collection("payments")
                .whereEqualTo("clientId", clientId)
                .orderBy("paymentDate", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    paymentList.clear();

                    if (!queryDocumentSnapshots.isEmpty()) {
                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            try {
                                Payment payment = new Payment();
                                payment.setId(document.getId());
                                payment.setClientId(document.getString("clientId"));
                                payment.setAmount(document.getDouble("amount"));
                                payment.setPaymentMethod(document.getString("paymentMethod"));
                                payment.setStatus(document.getString("status"));
                                payment.setPaymentDate(document.getTimestamp("paymentDate"));
                                payment.setDescription(document.getString("description"));

                                paymentList.add(payment);
                            } catch (Exception e) {
                                Log.e(TAG, "Error parsing payment", e);
                            }
                        }
                        adapter.notifyDataSetChanged();
                        Log.d(TAG, "Loaded " + paymentList.size() + " payments");
                    } else {
                        showError("No payment history found");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error loading payments", e);
                    showError("Failed to load payment history");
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

