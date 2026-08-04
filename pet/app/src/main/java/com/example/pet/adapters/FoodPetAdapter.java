package com.example.pet.adapters;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.pet.PetModel;
import com.example.pet.R;

import java.util.List;

/**
 * FoodPetAdapter - RecyclerView adapter for selecting pets in FoodDetailsActivity
 * Displays pet thumbnail, name, and type
 * Features:
 * - Pet image thumbnail
 * - Pet name and type display
 * - Click listener for pet selection
 * - Neon + minimal design theme
 */
public class FoodPetAdapter extends RecyclerView.Adapter<FoodPetAdapter.PetViewHolder> {

    private static final String TAG = "FoodPetAdapter";

    private List<PetModel> petList;
    private OnPetSelectedListener onPetSelectedListener;
    private int selectedPosition = -1;

    public interface OnPetSelectedListener {
        void onPetSelected(PetModel pet);
    }

    public FoodPetAdapter(List<PetModel> petList, OnPetSelectedListener listener) {
        this.petList = petList;
        this.onPetSelectedListener = listener;
    }

    @NonNull
    @Override
    public PetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_food_pet_selection, parent, false);
        return new PetViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PetViewHolder holder, int position) {
        PetModel pet = petList.get(position);

        // Set pet data
        holder.tvPetName.setText(pet.getPetName() != null ? pet.getPetName() : "Unknown");
        holder.tvPetType.setText(pet.getPetType() != null ? pet.getPetType() : "Unknown");

        // Load pet image with Glide
        if (pet.getPetImageUrl() != null && !pet.getPetImageUrl().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(pet.getPetImageUrl())
                    .placeholder(R.drawable.ic_pet_placeholder)
                    .error(R.drawable.ic_pet_placeholder)
                    .into(holder.ivPetImage);
        } else {
            holder.ivPetImage.setImageResource(R.drawable.ic_pet_placeholder);
        }

        // Highlight selected pet
        if (selectedPosition == position) {
            holder.cardPet.setCardBackgroundColor(holder.itemView.getContext().getResources().getColor(R.color.premium_primary));
            holder.tvPetName.setTextColor(holder.itemView.getContext().getResources().getColor(android.R.color.white));
            holder.tvPetType.setTextColor(holder.itemView.getContext().getResources().getColor(android.R.color.white));
        } else {
            holder.cardPet.setCardBackgroundColor(holder.itemView.getContext().getResources().getColor(android.R.color.white));
            holder.tvPetName.setTextColor(holder.itemView.getContext().getResources().getColor(android.R.color.black));
            holder.tvPetType.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.text_secondary));
        }

        // Item click listener
        holder.cardPet.setOnClickListener(v -> {
            Log.d(TAG, "Pet selected at position: " + position + ", Name: " + pet.getPetName());
            selectedPosition = position;
            notifyDataSetChanged();
            if (onPetSelectedListener != null) {
                onPetSelectedListener.onPetSelected(pet);
            }
        });
    }

    @Override
    public int getItemCount() {
        return petList != null ? petList.size() : 0;
    }

    public static class PetViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPetImage;
        TextView tvPetName, tvPetType;
        CardView cardPet;

        public PetViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPetImage = itemView.findViewById(R.id.iv_pet_image);
            tvPetName = itemView.findViewById(R.id.tv_pet_name);
            tvPetType = itemView.findViewById(R.id.tv_pet_type);
            cardPet = itemView.findViewById(R.id.card_pet);
        }
    }
}


