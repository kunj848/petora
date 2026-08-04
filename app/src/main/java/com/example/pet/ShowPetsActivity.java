package com.example.pet;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pet.adapters.PetAdapter;
import com.example.pet.models.PetModel;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ShowPetsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private PetAdapter adapter;
    private List<PetModel> petList;
    private FirebaseFirestore db;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_show_pets);

        db = FirebaseFirestore.getInstance();
        recyclerView = findViewById(R.id.showPetsRecyclerView);
        progressBar = findViewById(R.id.showPetsProgressBar);

        petList = new ArrayList<>();
        adapter = new PetAdapter(this, petList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        fetchAllPets();
    }

    private void fetchAllPets() {
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);
        db.collection("Pets")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnCompleteListener(task -> {
                    if (progressBar != null) progressBar.setVisibility(View.GONE);
                    if (task.isSuccessful()) {
                        petList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            PetModel pet = document.toObject(PetModel.class);
                            if (pet != null) {
                                pet.setPetId(document.getId());
                                petList.add(pet);
                            }
                        }
                        adapter.notifyDataSetChanged();
                    } else {
                        Log.e("ShowPetsActivity", "Error getting documents: ", task.getException());
                        Toast.makeText(this, "Failed to load pets", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
