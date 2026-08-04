package com.example.pet.adapters;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.pet.R;
import com.example.pet.models.AdoptionModel;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;

import java.util.List;

public class AdoptionAdapter extends RecyclerView.Adapter<AdoptionAdapter.ViewHolder> {

    private Context context;
    private List<AdoptionModel> list;

    public AdoptionAdapter(Context context, List<AdoptionModel> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_adoption_request, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AdoptionModel model = list.get(position);

        holder.tvPetName.setText(model.getPetName());
        holder.tvBreed.setText(model.getBreed());
        holder.tvAgeGender.setText(model.getAge());

        String status = model.getStatus() != null ? model.getStatus().toUpperCase() : "PENDING";
        holder.tvStatus.setText(status);

        if ("PENDING".equals(status)) {
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_pending);
        } else if ("APPROVED".equals(status)) {
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_approved);
        } else if ("REJECTED".equals(status)) {
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_rejected);
        }

        Glide.with(context)
                .load(model.getImageUrl())
                .placeholder(R.drawable.ic_pet_placeholder)
                .into(holder.ivPetImage);

        holder.itemView.setOnLongClickListener(v -> {
            showDecisionDialog(model);
            return true;
        });
    }

    private void showDecisionDialog(AdoptionModel model) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Update Request Status");
        builder.setMessage("Approve or Reject this request?");

        builder.setPositiveButton("Approve", (dialog, which) -> updateStatus(model.getId(), "APPROVED"));
        builder.setNegativeButton("Reject", (dialog, which) -> updateStatus(model.getId(), "REJECTED"));
        builder.setNeutralButton("Cancel", (dialog, id) -> dialog.dismiss());

        builder.create().show();
    }

    private void updateStatus(String docId, String newStatus) {
        if (docId == null) return;
        
        FirebaseFirestore.getInstance().collection("AdoptionRequests")
                .document(docId)
                .update("status", newStatus)
                .addOnSuccessListener(aVoid -> Toast.makeText(context, "Status Updated", Toast.LENGTH_SHORT).show());
    }

    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ShapeableImageView ivPetImage;
        TextView tvPetName, tvBreed, tvAgeGender, tvStatus;
        LinearLayout frontLayout;
        ScrollView backLayout;
        
        TextView tvAdopterName, tvAdopterEmail, tvAdopterPhone;
        ShapeableImageView ivPetImageBack;
        TextView tvPetNameBack, tvPetBreedBack, tvPetAgeBack, tvPetGenderBack, tvPetFeesBack;
        ImageView ivQrCode;
        TextView tvQrValue;
        EditText etAdopterName, etAdopterEmail, etAdopterPhone, etAdopterAge, etAdopterAddress;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPetImage = itemView.findViewById(R.id.ivPetImage);
            tvPetName = itemView.findViewById(R.id.tvPetName);
            tvBreed = itemView.findViewById(R.id.tvBreed);
            tvAgeGender = itemView.findViewById(R.id.tvAgeGender);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            frontLayout = itemView.findViewById(R.id.frontLayout);
            
            backLayout = itemView.findViewById(R.id.backLayout);
            etAdopterName = itemView.findViewById(R.id.etAdopterName);
            etAdopterEmail = itemView.findViewById(R.id.etAdopterEmail);
            etAdopterPhone = itemView.findViewById(R.id.etAdopterPhone);
            etAdopterAge = itemView.findViewById(R.id.etAdopterAge);
            etAdopterAddress = itemView.findViewById(R.id.etAdopterAddress);
            ivPetImageBack = itemView.findViewById(R.id.ivPetImageBack);
            tvPetNameBack = itemView.findViewById(R.id.tvPetNameBack);
            tvPetBreedBack = itemView.findViewById(R.id.tvPetBreedBack);
            tvPetAgeBack = itemView.findViewById(R.id.tvPetAgeBack);
            tvPetGenderBack = itemView.findViewById(R.id.tvPetGenderBack);
            tvPetFeesBack = itemView.findViewById(R.id.tvPetFeesBack);
            ivQrCode = itemView.findViewById(R.id.ivQrCode);
            tvQrValue = itemView.findViewById(R.id.tvQrValue);
        }
    }
}
