package com.example.pet;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pet.models.PetModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class ShelterHomeActivity extends AppCompatActivity {

    private RecyclerView rvPets;
    private com.example.pet.adapters.PetAdapter adapter;
    private List<PetModel> petList;
    private FirebaseFirestore db;
    private FloatingActionButton fabAddPet;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shelter_home);

        db = FirebaseFirestore.getInstance();
        rvPets = findViewById(R.id.rvPets);
        fabAddPet = findViewById(R.id.fabAddPet);

        petList = new ArrayList<>();
        adapter = new com.example.pet.adapters.PetAdapter(this, petList);

        rvPets.setLayoutManager(new GridLayoutManager(this, 2));
        rvPets.setAdapter(adapter);

        fabAddPet.setOnClickListener(v -> {
            startActivity(new Intent(ShelterHomeActivity.this, AddPetActivity.class));
        });

        fetchPets();
    }

    private void fetchPets() {
        db.collection("Pets")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Error fetching pets", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (value != null) {
                        petList.clear();
                        for (DocumentSnapshot doc : value.getDocuments()) {
                            PetModel pet = doc.toObject(PetModel.class);
                            if (pet != null) {
                                pet.setPetId(doc.getId());
                                petList.add(pet);
                            }
                        }
                        adapter.notifyDataSetChanged();
                    }
                });
    }
}
