package com.example.pet.adapters;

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
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.pet.ClientAdoptionActivity;
import com.example.pet.R;
import com.example.pet.models.PetModel;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * PetAdapter - Client Side
 * Fixed Fees Data Binding
 */
public class PetAdapter extends RecyclerView.Adapter<PetAdapter.PetViewHolder> {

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

        holder.tvPetName.setText(pet.getName() != null ? pet.getName() : "Unknown");
        holder.tvPetBreed.setText(pet.getBreed() != null ? pet.getBreed() : "Mixed");
        holder.tvPetAge.setText(pet.getAge() != null ? pet.getAge() + " Years" : "N/A");

        // ✅ FIXED: Bind Fees from Firestore (String field with formatting)
        if (pet.getFees() != null && !pet.getFees().isEmpty()) {
            holder.tvPrice.setText(pet.getFormattedFees());
            Log.d("FEES_DEBUG", "Fees: " + pet.getFormattedFees() + " (Raw: " + pet.getFees() + ")");
        } else {
            holder.tvPrice.setText("$0");
            Log.d("FEES_DEBUG", "Fees: Not available or empty");
        }

        // Handle Image
        String imageSource = (pet.getImageUrl() != null && !pet.getImageUrl().isEmpty())
                ? pet.getImageUrl() : pet.getImageBase64();

        if (imageSource != null && !imageSource.isEmpty()) {
            if (imageSource.startsWith("http")) {
                Glide.with(context).load(imageSource).placeholder(R.drawable.ic_pet_placeholder).into(holder.ivPetImage);
            } else {
                try {
                    byte[] data = Base64.decode(imageSource, Base64.DEFAULT);
                    Bitmap bmp = BitmapFactory.decodeByteArray(data, 0, data.length);
                    holder.ivPetImage.setImageBitmap(bmp);
                } catch (Exception e) {
                    holder.ivPetImage.setImageResource(R.drawable.ic_pet_placeholder);
                }
            }
        } else {
            holder.ivPetImage.setImageResource(R.drawable.ic_pet_placeholder);
        }

        holder.itemView.setOnClickListener(v -> {
            FirebaseFirestore db = FirebaseFirestore.getInstance();

            String petId = pet.getPetId();
            String petName = pet.getName();
            String shelterId = (pet.getShelterId() != null) ? pet.getShelterId() : "default_shelter";
            String userId = "guest_user";

            Map<String, Object> map = new HashMap<>();
            map.put("petId", petId);
            map.put("petName", petName);
            map.put("userId", userId);
            map.put("shelterId", shelterId);
            map.put("status", "PENDING");
            map.put("timestamp", System.currentTimeMillis());

            // Fields for UI display
            map.put("petImage", imageSource);
            map.put("age", pet.getAge());
            map.put("breed", pet.getBreed());
            map.put("gender", pet.getGender());
            map.put("Fees", pet.getFees()); // Use Fees field here too

            db.collection("AdoptionRequests")
                    .add(map)
                    .addOnSuccessListener(doc -> {
                        Toast.makeText(context.getApplicationContext(),
                                "Request Sent", Toast.LENGTH_SHORT).show();

                        Intent intent = new Intent(context, ClientAdoptionActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        context.startActivity(intent);
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(context.getApplicationContext(),
                                "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        });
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
