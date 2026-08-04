package com.example.pet.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pet.R;
import com.example.pet.models.PetRequest;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

/**
 * Pet Request Adapter for RecyclerView
 */
public class PetRequestAdapter extends RecyclerView.Adapter<PetRequestAdapter.ViewHolder> {

    private final List<PetRequest> petRequests;

    public PetRequestAdapter(List<PetRequest> petRequests) {
        this.petRequests = petRequests;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_pet_request, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PetRequest request = petRequests.get(position);

        if (request != null) {
            // Set pet name
            holder.tvPetName.setText(request.getPetName() != null ? request.getPetName() : "Unknown");

            // Set pet ID
            holder.tvPetId.setText("Pet ID: " + (request.getPetId() != null ? request.getPetId() : "N/A"));

            // Set status
            holder.tvStatus.setText(request.getStatus() != null ? request.getStatus() : "Unknown");

            // Set date
            if (request.getRequestDate() != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.US);
                String dateString = sdf.format(request.getRequestDate().toDate());
                holder.tvRequestDate.setText("Requested: " + dateString);
            } else {
                holder.tvRequestDate.setText("Date: N/A");
            }

            // Set notes
            holder.tvNotes.setText(request.getNotes() != null ? request.getNotes() : "No notes");
        }
    }

    @Override
    public int getItemCount() {
        return petRequests.size();
    }

    /**
     * ViewHolder for Pet Request items
     */
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvPetName;
        TextView tvPetId;
        TextView tvStatus;
        TextView tvRequestDate;
        TextView tvNotes;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPetName = itemView.findViewById(R.id.tvPetName);
            tvPetId = itemView.findViewById(R.id.tvPetId);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvRequestDate = itemView.findViewById(R.id.tvRequestDate);
            tvNotes = itemView.findViewById(R.id.tvNotes);
        }
    }
}

