package com.example.pet.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.pet.FoodDetailsActivity;
import com.example.pet.R;
import com.google.android.material.card.MaterialCardView;

/**
 * ShelterFoodFragment - Displays the food menu for the shelter.
 * Uses a minimal + neon design.
 * Features:
 * - Display food menu (Breakfast, Lunch, Dinner)
 * - Click on any meal to add food details
 * - Opens FoodDetailsActivity to fill food form
 */
public class ShelterFoodFragment extends Fragment {

    private static final String TAG = "ShelterFoodFragment";
    private String userEmail;
    private String shelterId;
    private TextView tvShelterEmail;
    private MaterialCardView cardBreakfast, cardLunch, cardDinner;

    public ShelterFoodFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            userEmail = getArguments().getString("userEmail");
            shelterId = getArguments().getString("shelterId");
            Log.d(TAG, "Received userEmail: " + userEmail + ", shelterId: " + shelterId);
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the neon-themed layout
        return inflater.inflate(R.layout.fragment_shelter_food_clean, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvShelterEmail = view.findViewById(R.id.tv_shelter_email);
        cardBreakfast = view.findViewById(R.id.card_breakfast);
        cardLunch = view.findViewById(R.id.card_lunch);
        cardDinner = view.findViewById(R.id.card_dinner);

        // Display the passed email
        if (userEmail != null && !userEmail.isEmpty()) {
            tvShelterEmail.setText("Shelter: " + userEmail);
        } else {
            tvShelterEmail.setText("Shelter: Unknown");
        }

        // Setup click listeners for food cards
        if (cardBreakfast != null) {
            cardBreakfast.setOnClickListener(v -> openFoodDetailsActivity("Breakfast"));
        }

        if (cardLunch != null) {
            cardLunch.setOnClickListener(v -> openFoodDetailsActivity("Lunch"));
        }

        if (cardDinner != null) {
            cardDinner.setOnClickListener(v -> openFoodDetailsActivity("Dinner"));
        }

        Log.d(TAG, "ShelterFoodFragment UI initialized with click listeners");
    }

    private void openFoodDetailsActivity(String foodType) {
        Log.d(TAG, "Opening FoodDetailsActivity for: " + foodType);

        Intent intent = new Intent(getActivity(), FoodDetailsActivity.class);
        intent.putExtra("userEmail", userEmail);
        intent.putExtra("shelterId", shelterId);
        intent.putExtra("foodType", foodType);
        startActivity(intent);
    }
}
