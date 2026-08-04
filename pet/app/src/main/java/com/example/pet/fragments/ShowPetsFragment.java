package com.example.pet.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pet.R;
import com.example.pet.adapters.PetAdapter;
import com.example.pet.models.PetModel;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * ShowPetsFragment - Modern Pet Browsing
 * OnClick opens PetDetailsActivity directly to trigger AUTOMATED adoption.
 */
public class ShowPetsFragment extends Fragment {

    private static final String TAG = "ShowPetsFragment";
    private RecyclerView rvShowPets;
    private PetAdapter adapter;
    private List<PetModel> petList;
    private FirebaseFirestore db;

    public ShowPetsFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_show_pets, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvShowPets = view.findViewById(R.id.rvShowPets);
        db = FirebaseFirestore.getInstance();
        petList = new ArrayList<>();
        
        // Setup Adapter with Direct Click Flow
        adapter = new PetAdapter(getContext(), petList);

        rvShowPets.setLayoutManager(new LinearLayoutManager(getContext()));
        rvShowPets.setAdapter(adapter);

        fetchPets();
    }

    private void fetchPets() {
        db.collection("Pets")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    petList.clear();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        try {
                            PetModel pet = document.toObject(PetModel.class);
                            if (pet != null) {
                                // 🔥 CRITICAL FIX: Manually set IDs to ensure they are never null
                                pet.setPetId(document.getId());
                                pet.setShelterId(document.getString("shelterId"));

                                petList.add(pet);
                            }
                        } catch (Exception e) {
                            Log.e(TAG, "Parsing error", e);
                        }
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed to load pets", Toast.LENGTH_SHORT).show());
    }
}
