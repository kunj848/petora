package com.example.pet;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.pet.models.PetModel;

import java.util.List;

public class PetAdapter extends RecyclerView.Adapter<PetAdapter.PetViewHolder> {

    private static final String TAG = "PetAdapter";
    private Context context;
    private List<PetModel> petList;

    public PetAdapter(Context context, List<PetModel> petList) {
        this.context = context;
        this.petList = petList;
    }

    @NonNull
    @Override
    public PetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_pet_card, parent, false);
        return new PetViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PetViewHolder holder, int position) {
        PetModel pet = petList.get(position);

        // Pet Name
        holder.tvPetName.setText(pet.getName() != null ? pet.getName() : "Unknown");
        
        // Pet Breed
        holder.tvPetBreed.setText(pet.getBreed() != null ? pet.getBreed() : "Unknown Breed");
        
        // Pet Age
        holder.tvPetAge.setText(pet.getAge() != null ? pet.getAge() + " yrs" : "N/A");

        // Fees - Fetch from Firestore String field
        if (pet.getFees() != null && !pet.getFees().isEmpty()) {
            holder.tvPrice.setText(pet.getFormattedFees());
            Log.d(TAG, "Pet: " + pet.getName() + ", Fees: " + pet.getFormattedFees());
        } else {
            holder.tvPrice.setText("$0");
            Log.d(TAG, "Pet: " + pet.getName() + ", Fees: Not available");
        }

        // Handle Image (Base64 or URL)
        String imageData = pet.getImageBase64() != null ? pet.getImageBase64() : pet.getImageUrl();
        
        if (imageData != null && !imageData.isEmpty()) {
            if (imageData.startsWith("http")) {
                // Load URL using Glide
                Glide.with(context)
                        .load(imageData)
                        .placeholder(R.drawable.ic_pet_placeholder)
                        .error(R.drawable.ic_pet_placeholder)
                        .centerCrop()
                        .into(holder.ivPetImage);
            } else {
                // Decode Base64
                try {
                    byte[] decodedString = Base64.decode(imageData, Base64.DEFAULT);
                    Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                    if (decodedByte != null) {
                        holder.ivPetImage.setImageBitmap(decodedByte);
                    } else {
                        holder.ivPetImage.setImageResource(R.drawable.ic_pet_placeholder);
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Error decoding Base64 image: " + e.getMessage());
                    holder.ivPetImage.setImageResource(R.drawable.ic_pet_placeholder);
                }
            }
        } else {
            holder.ivPetImage.setImageResource(R.drawable.ic_pet_placeholder);
        }
    }

    @Override
    public int getItemCount() {
        return petList != null ? petList.size() : 0;
    }

    public static class PetViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPetImage;
        TextView tvPetName, tvPetBreed, tvPetAge, tvPrice;

        public PetViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPetImage = itemView.findViewById(R.id.ivAdminPetImage);
            tvPetName = itemView.findViewById(R.id.petName);
            tvPetBreed = itemView.findViewById(R.id.petBreed);
            tvPetAge = itemView.findViewById(R.id.petAge);
            tvPrice = itemView.findViewById(R.id.tvPrice);
        }
    }
}
