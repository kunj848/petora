package com.example.pet.adapters;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.pet.R;
import com.example.pet.models.Pet;

import java.util.List;

public class ShelterPetAdapter extends RecyclerView.Adapter<ShelterPetAdapter.PetViewHolder> {

    private final Context context;
    private final List<Pet> petList;

    public ShelterPetAdapter(Context context, List<Pet> petList) {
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
        Pet pet = petList.get(position);

        holder.tvPetName.setText(pet.getName());
        holder.tvPetAge.setText("Age : " + pet.getAge());
        holder.tvPetBreed.setText(pet.getBreed());

        String imageData = pet.getImageBase64();
        if (imageData != null && !imageData.isEmpty()) {
            if (imageData.startsWith("http")) {
                // Load from URL using Glide
                Glide.with(context)
                        .load(imageData)
                        .placeholder(R.drawable.ic_pet_placeholder)
                        .error(R.drawable.ic_pet_placeholder)
                        .into(holder.ivPetImage);
            } else {
                // Load from Base64
                try {
                    byte[] decodedString = Base64.decode(imageData, Base64.DEFAULT);
                    Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                    if (decodedByte != null) {
                        holder.ivPetImage.setImageBitmap(decodedByte);
                    } else {
                        holder.ivPetImage.setImageResource(R.drawable.ic_pet_placeholder);
                    }
                } catch (Exception e) {
                    holder.ivPetImage.setImageResource(R.drawable.ic_pet_placeholder);
                }
            }
        } else if (pet.getImageUrl() != null && !pet.getImageUrl().isEmpty()) {
            // Fallback to imageUrl field
            Glide.with(context)
                    .load(pet.getImageUrl())
                    .placeholder(R.drawable.ic_pet_placeholder)
                    .error(R.drawable.ic_pet_placeholder)
                    .into(holder.ivPetImage);
        } else {
            holder.ivPetImage.setImageResource(R.drawable.ic_pet_placeholder);
        }

        holder.itemView.setOnClickListener(v -> {
            Toast.makeText(context, "You clicked this " + pet.getName(), Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public int getItemCount() {
        return petList != null ? petList.size() : 0;
    }

    public static class PetViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPetImage;
        TextView tvPetName, tvPetAge, tvPetBreed;

        public PetViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPetImage = itemView.findViewById(R.id.ivAdminPetImage);
            tvPetName = itemView.findViewById(R.id.petName);
            tvPetAge = itemView.findViewById(R.id.petAge);
            tvPetBreed = itemView.findViewById(R.id.petBreed);
        }
    }
}
