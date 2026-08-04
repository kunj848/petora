package com.example.pet.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pet.CategoryAdapter;
import com.example.pet.adapters.ShelterPetAdapter;
import com.example.pet.R;
import com.example.pet.models.Category;
import com.example.pet.models.Pet;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class ShelterHomeFragment extends Fragment {

    private static final String TAG = "ShelterHomeFragment";
    private FirebaseFirestore db;
    private TextView welcomeText;
    private RecyclerView recentRecyclerView, categoryRecyclerView;
    private ShelterPetAdapter petAdapter;
    private CategoryAdapter categoryAdapter;
    private List<Pet> petList;
    private List<Pet> allPets;
    private String userEmail;
    private ListenerRegistration petListener;

    // Filter chips
    private ChipGroup filterChipGroup;
    private String currentFilter = "All";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_shelter_home, container, false);

        db = FirebaseFirestore.getInstance();

        // Get email passed from activity
        if (getActivity() != null && getActivity().getIntent() != null) {
            userEmail = getActivity().getIntent().getStringExtra("userEmail");
        }

        welcomeText = view.findViewById(R.id.shelterWelcomeText);
        recentRecyclerView = view.findViewById(R.id.shelterRecentRecyclerView);
        filterChipGroup = view.findViewById(R.id.filterChipGroup);

        setupPetsRecyclerView();
        setupFilterChips();

        if (userEmail != null) {
            fetchShelterName();
            startRealtimePetListener();
        }

        return view;
    }

    private void setupPetsRecyclerView() {
        petList = new ArrayList<>();
        allPets = new ArrayList<>();
        recentRecyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        recentRecyclerView.setHasFixedSize(true);
        recentRecyclerView.setItemAnimator(new DefaultItemAnimator());
        recentRecyclerView.setNestedScrollingEnabled(false);

        petAdapter = new ShelterPetAdapter(getActivity(), petList);
        recentRecyclerView.setAdapter(petAdapter);
    }

    /**
     * Setup filter chips with click listeners
     */
    private void setupFilterChips() {
        try {
            if (filterChipGroup == null) {
                Log.e(TAG, "ChipGroup is null");
                return;
            }

            // Set up chip click listeners
            filterChipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
                if (checkedIds.isEmpty()) {
                    Log.d(TAG, "No chips selected, reverting to All");
                    updateFilter("All");
                } else {
                    int chipId = checkedIds.get(0);
                    Chip selectedChip = group.findViewById(chipId);
                    if (selectedChip != null) {
                        String filterType = selectedChip.getText().toString();
                        updateFilter(filterType);
                        Log.d(TAG, "Filter changed to: " + filterType);
                    }
                }
            });

            Log.d(TAG, "Filter chips setup complete");
        } catch (Exception e) {
            Log.e(TAG, "Error setting up filter chips: " + e.getMessage(), e);
        }
    }

    /**
     * Update filter and apply to pets list
     */
    private void updateFilter(String filterType) {
        Log.d(TAG, "Updating filter to: " + filterType);
        currentFilter = filterType;
        applyFilter();
    }

    /**
     * Apply current filter to pets list
     */
    private void applyFilter() {
        try {
            if (petList == null) {
                Log.e(TAG, "petList is null");
                return;
            }

            petList.clear();

            if ("All".equals(currentFilter)) {
                // Show all pets
                petList.addAll(allPets);
                Log.d(TAG, "Showing all pets: " + allPets.size());
            } else {
                // Filter by species (case-insensitive)
                for (Pet pet : allPets) {
                    if (pet != null && pet.getSpecies() != null) {
                        if (pet.getSpecies().equalsIgnoreCase(currentFilter)) {
                            petList.add(pet);
                        }
                    }
                }
                Log.d(TAG, "Filtered pets: " + petList.size());
            }

            if (petAdapter != null) {
                petAdapter.notifyDataSetChanged();
            }

        } catch (Exception e) {
            Log.e(TAG, "Error applying filter: " + e.getMessage(), e);
        }
    }

    private void fetchShelterName() {
        db.collection("users")
                .whereEqualTo("email", userEmail)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        String name = queryDocumentSnapshots.getDocuments().get(0).getString("name");
                        if (welcomeText != null && name != null) {
                            welcomeText.setText("Welcome, " + name);
                        }
                    }
                });
    }

    private void startRealtimePetListener() {
        // Query only pets belonging to the logged-in shelter
        Query query = db.collection("Pets")
                .whereEqualTo("shelterEmail", userEmail);

        petListener = query.addSnapshotListener((value, error) -> {
            if (error != null) {
                Log.e(TAG, "Listen failed.", error);
                return;
            }

            if (value != null) {
                allPets.clear();
                for (DocumentSnapshot doc : value.getDocuments()) {
                    Pet pet = doc.toObject(Pet.class);
                    if (pet != null) {
                        pet.setPetId(doc.getId());
                        allPets.add(pet);
                    }
                }

                // Apply current filter to the loaded pets
                applyFilter();
                Log.d(TAG, "Loaded " + allPets.size() + " pets from Firestore");
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (petListener != null) {
            petListener.remove();
        }
    }
}
