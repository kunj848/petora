package com.example.pet.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pet.R;
import com.example.pet.models.AdoptionRequest;

import java.util.List;

/**
 * Adapter for displaying Adoption Requests in Shelter Dashboard
 */
public class ShelterAdoptionRequestAdapter extends RecyclerView.Adapter<ShelterAdoptionRequestAdapter.ViewHolder> {

    private Context context;
    private List<AdoptionRequest> requestList;

    public ShelterAdoptionRequestAdapter(Context context, List<AdoptionRequest> requestList) {
        this.context = context;
        this.requestList = requestList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_adoption_request_shelter, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AdoptionRequest request = requestList.get(position);

        // Set client email (using clientEmail instead of userName)
        holder.tvUserName.setText(request.getClientEmail() != null ? request.getClientEmail() : "Unknown User");

        // Set pet name
        holder.tvPetName.setText(request.getPetName() != null ? request.getPetName() : "Unknown Pet");

        // Set status with color
        String status = request.getStatus() != null ? request.getStatus().toUpperCase() : "PENDING";
        holder.tvStatus.setText(status);

        // Set status badge color
        int statusColor = getStatusColor(request.getStatus());
        holder.tvStatus.setBackgroundColor(statusColor);
    }

    @Override
    public int getItemCount() {
        return requestList != null ? requestList.size() : 0;
    }

    /**
     * Get color based on status
     */
    private int getStatusColor(String status) {
        if (status == null) status = "pending";

        switch (status.toLowerCase()) {
            case "approved":
                return context.getColor(R.color.green); // Green for approved
            case "rejected":
                return context.getColor(R.color.red);   // Red for rejected
            case "pending":
            default:
                return context.getColor(R.color.primary_orange); // Orange for pending
        }
    }

    public void updateList(List<AdoptionRequest> newList) {
        this.requestList = newList;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private TextView tvUserName;
        private TextView tvPetName;
        private TextView tvStatus;
        private CardView cardView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvPetName = itemView.findViewById(R.id.tvPetName);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            cardView = itemView.findViewById(R.id.cardView);
        }
    }
}

