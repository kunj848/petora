package com.example.pet.fragments;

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

import com.example.pet.AdminPetAdapter;
import com.example.pet.models.Pet;
import com.example.pet.R;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class AdminClientsFragment extends Fragment {

    private static final String TAG = "AdminClientsFragment";
    private RecyclerView recyclerAllPets;
    private AdminPetAdapter petAdapter;
    private List<Pet> petList;
    private FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_clients, container, false);

        db = FirebaseFirestore.getInstance();
        recyclerAllPets = view.findViewById(R.id.recyclerAllPets);

        setupRecyclerView();
        loadAllPets();

        return view;
    }

    private void setupRecyclerView() {
        petList = new ArrayList<>();
        petAdapter = new AdminPetAdapter(getContext(), petList);
        recyclerAllPets.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerAllPets.setAdapter(petAdapter);
    }

    private void loadAllPets() {
        db.collection("Pets")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    petList.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Pet pet = doc.toObject(Pet.class);
                        if (pet != null) {
                            pet.setPetId(doc.getId());
                            petList.add(pet);
                        }
                    }
                    petAdapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error loading pets: ", e);
                    Toast.makeText(getContext(), "Failed to load pets", Toast.LENGTH_SHORT).show();
                });
    }
}
