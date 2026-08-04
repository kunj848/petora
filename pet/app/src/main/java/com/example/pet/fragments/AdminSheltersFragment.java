package com.example.pet.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.pet.R;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class AdminSheltersFragment extends Fragment {

    private static final String TAG = "AdminSheltersFragment";
    private FirebaseFirestore db;
    private LinearLayout adminShelterContainer;
    private List<ListenerRegistration> registrations = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_shelters, container, false);

        db = FirebaseFirestore.getInstance();
        adminShelterContainer = view.findViewById(R.id.adminShelterContainer);

        loadVerifiedShelters();

        return view;
    }

    /**
     * Load verified shelters from Firestore
     * Filters: role = "shelter" AND status = "approved"
     */
    private void loadVerifiedShelters() {
        Log.d(TAG, "Loading verified shelters from Firestore...");

        registrations.add(db.collection("users")
                .whereEqualTo("role", "shelter")
                .whereEqualTo("status", "approved")
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Log.e(TAG, "Error loading shelters: " + error.getMessage(), error);
                        Toast.makeText(getContext(), "Error loading shelters", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (value != null) {
                        adminShelterContainer.removeAllViews();

                        if (value.isEmpty()) {
                            Log.w(TAG, "No verified shelters found");
                            showEmptyState();
                            return;
                        }

                        Log.d(TAG, "Found " + value.size() + " verified shelters");

                        for (QueryDocumentSnapshot doc : value) {
                            addShelterCard(doc);
                        }
                    }
                }));
    }

    /**
     * Add a shelter card view to the container
     * @param doc Firestore document containing shelter data
     */
    private void addShelterCard(QueryDocumentSnapshot doc) {
        try {
            // Get shelter data from Firestore document
            String shelterName = doc.getString("name");
            String city = doc.getString("city");
            String shelterId = doc.getString("shelterId");

            // Validate required fields
            if (shelterName == null || shelterName.trim().isEmpty()) {
                Log.w(TAG, "Shelter document missing 'name' field");
                return;
            }

            // Inflate the shelter item layout
            View cardView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_admin_shelter, adminShelterContainer, false);

            // Set shelter name
            TextView tvShelterName = cardView.findViewById(R.id.tvShelterName);
            if (tvShelterName != null) {
                tvShelterName.setText(shelterName);
            }

            // Set city (or show "N/A" if not provided)
            TextView tvShelterCity = cardView.findViewById(R.id.tvShelterCity);
            if (tvShelterCity != null) {
                tvShelterCity.setText("City: " + (city != null && !city.trim().isEmpty() ? city : "N/A"));
            }

            // Set shelter ID (or show "N/A" if not provided)
            TextView tvShelterID = cardView.findViewById(R.id.tvShelterID);
            if (tvShelterID != null) {
                tvShelterID.setText("ID: " + (shelterId != null && !shelterId.trim().isEmpty() ? shelterId : "N/A"));
            }

            Log.d(TAG, "Added shelter card for: " + shelterName);

            // Add to container
            adminShelterContainer.addView(cardView);

        } catch (Exception e) {
            Log.e(TAG, "Error adding shelter card: " + e.getMessage(), e);
        }
    }

    /**
     * Show empty state when no shelters are found
     */
    private void showEmptyState() {
        View emptyView = LayoutInflater.from(getContext())
                .inflate(R.layout.item_admin_shelter, adminShelterContainer, false);

        LinearLayout contentLayout = emptyView.findViewById(android.R.id.content);
        if (contentLayout != null) {
            contentLayout.removeAllViews();
        }

        TextView emptyMessage = new TextView(getContext());
        emptyMessage.setText("No verified shelters found");
        emptyMessage.setTextSize(16);
        emptyMessage.setPadding(16, 16, 16, 16);
        emptyMessage.setTextColor(getResources().getColor(R.color.text_light, null));

        adminShelterContainer.addView(emptyMessage);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Remove all Firestore listeners to prevent memory leaks
        for (ListenerRegistration reg : registrations) {
            if (reg != null) {
                reg.remove();
            }
        }
    }
}
