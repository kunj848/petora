package com.example.pet.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pet.R;
import com.example.pet.adapters.FoodAdapter;
import com.example.pet.models.FoodModel;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * ClientFoodShowFragment - Displays food data from 'shelter_food' collection for clients
 */
public class ClientFoodShowFragment extends Fragment {

    private static final String TAG = "ClientFoodShowFragment";
    private RecyclerView foodRecyclerView;
    private FoodAdapter foodAdapter;
    private List<FoodModel> foodList;
    private ProgressBar progressBar;
    private LinearLayout emptyStateLayout;
    private FirebaseFirestore db;

    public ClientFoodShowFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_client_food_show, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize UI
        foodRecyclerView = view.findViewById(R.id.foodRecyclerView);
        progressBar = view.findViewById(R.id.progressBar);
        emptyStateLayout = view.findViewById(R.id.emptyStateLayout);

        db = FirebaseFirestore.getInstance();
        foodList = new ArrayList<>();
        foodAdapter = new FoodAdapter(getContext(), foodList);

        foodRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        foodRecyclerView.setAdapter(foodAdapter);

        loadFoodData();
    }

    private void loadFoodData() {
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);
        if (emptyStateLayout != null) emptyStateLayout.setVisibility(View.GONE);

        db.collection("shelter_food")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    foodList.clear();
                    if (progressBar != null) progressBar.setVisibility(View.GONE);

                    if (queryDocumentSnapshots.isEmpty()) {
                        if (emptyStateLayout != null) emptyStateLayout.setVisibility(View.VISIBLE);
                        return;
                    }

                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        FoodModel food = document.toObject(FoodModel.class);
                        // Manually set the document ID as foodId for the Like system
                        food.setFoodId(document.getId());
                        foodList.add(food);
                    }

                    foodAdapter.notifyDataSetChanged();
                    Log.d(TAG, "Successfully loaded " + foodList.size() + " food items with IDs");
                })
                .addOnFailureListener(e -> {
                    if (progressBar != null) progressBar.setVisibility(View.GONE);
                    Log.e(TAG, "Error fetching food data", e);
                    if (emptyStateLayout != null) emptyStateLayout.setVisibility(View.VISIBLE);
                });
    }
}
