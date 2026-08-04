package com.example.pet;

import android.content.Context;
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
import com.example.pet.models.Pet;

import java.util.List;

public class AdminPetAdapter extends RecyclerView.Adapter<AdminPetAdapter.PetViewHolder> {

    private static final String TAG = "AdminPetAdapter";
    private Context context;
    private List<Pet> petList;

    public AdminPetAdapter(Context context, List<Pet> petList) {
        this.context = context;
        this.petList = petList;
    }

    @NonNull
    @Override
    public PetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_pet_card, parent, false);
        return new PetViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PetViewHolder holder, int position) {
        Pet pet = petList.get(position);
        
        holder.tvPetName.setText(pet.getPetName() != null ? pet.getPetName() : "Unknown");
        holder.tvPetBreed.setText(pet.getBreed() != null ? pet.getBreed() : "Unknown Breed");
        holder.tvPetLocation.setText(pet.getLocation() != null ? pet.getLocation() : "Unknown Location");
        
        // BIND PRICE
        Log.d("PARSED_PRICE", String.valueOf(pet.getParsedPrice()));
        holder.tvPrice.setText(pet.getFormattedPrice());

        // Handle Age
        String age = pet.getAge();
        if (age != null && !age.isEmpty()) {
            holder.tvPetAge.setText(age + (age.toLowerCase().contains("year") || age.toLowerCase().contains("month") ? "" : " Years"));
            holder.tvPetAge.setVisibility(View.VISIBLE);
        } else {
            holder.tvPetAge.setVisibility(View.GONE);
        }

        // Handle Image (Base64 or URL)
        String imageData = pet.getImageBase64();
        if (imageData == null || imageData.isEmpty()) {
            imageData = pet.getImageUrl();
        }

        if (imageData != null && !imageData.isEmpty()) {
            if (imageData.startsWith("http")) {
                // Load URL using Glide
                Glide.with(context)
                        .load(imageData)
                        .placeholder(R.drawable.ic_pet_placeholder)
                        .error(R.drawable.ic_pet_placeholder)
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
        TextView tvPetName, tvPetBreed, tvPetLocation, tvPetAge, tvPrice;

        public PetViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPetImage = itemView.findViewById(R.id.ivAdminPetImage);
            tvPetName = itemView.findViewById(R.id.tvAdminPetName);
            tvPetBreed = itemView.findViewById(R.id.tvAdminPetBreed);
            tvPetLocation = itemView.findViewById(R.id.tvAdminPetLocation);
            tvPetAge = itemView.findViewById(R.id.tvAdminPetAge);
            tvPrice = itemView.findViewById(R.id.tvPrice);
        }
    }
}
