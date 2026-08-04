package com.example.pet.adapters;
import android.content.Context;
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
import com.example.pet.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
public class ShelterRequestAdapter extends RecyclerView.Adapter<ShelterRequestAdapter.ViewHolder> {
    private static final String TAG = "ShelterRequestAdapter";
    private final Context context;
    private final List<DocumentSnapshot> list;
    private final Map<String, String> feesCache = new HashMap<>();
    private final Map<String, String> userCache = new HashMap<>();
    public ShelterRequestAdapter(Context context, List<DocumentSnapshot> list) {
        this.context = context;
        this.list = list;
    }
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_shelter_request, parent, false);
        return new ViewHolder(view);
    }
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (position < 0 || position >= list.size()) return;
        DocumentSnapshot doc = list.get(position);
        if (doc == null) return;
        String requestId = doc.getId();
        String petId = doc.getString("petId");
        String userId = doc.getString("userId");
        String status = doc.getString("status");
        if (status == null) status = "pending";
        String petName = doc.getString("petName");
        String breed = doc.getString("breed");
        String age = String.valueOf(doc.get("age") != null ? doc.get("age") : "-");
        String imageUrl = doc.getString("imageUrl");
        holder.tvPetName.setText(petName != null ? petName : "Pet");
        holder.tvBreedAge.setText((breed != null ? breed : "-") + " | " + age);
        holder.tvUserName.setText("Loading user...");
        holder.tvFees.setText("Fees: ₹...");
        applyStatusUI(holder, status);
        loadPetImage(holder.ivPetImage, imageUrl);
        fetchPetFees(petId, holder, position);
        fetchUserName(userId, holder, position);
        boolean isActionable = "pending".equalsIgnoreCase(status);
        holder.btnApprove.setEnabled(isActionable);
        holder.btnReject.setEnabled(isActionable);
        holder.btnApprove.setAlpha(isActionable ? 1.0f : 0.5f);
        holder.btnReject.setAlpha(isActionable ? 1.0f : 0.5f);
        holder.btnApprove.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION && pos < list.size()) {
                DocumentSnapshot doc2 = list.get(pos);
                if (doc2 != null) {
                    updateStatus(doc2.getId(), "approved");
                }
            }
        });
        holder.btnReject.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION && pos < list.size()) {
                DocumentSnapshot doc2 = list.get(pos);
                if (doc2 != null) {
                    updateStatus(doc2.getId(), "rejected");
                }
            }
        });
    }
    private void loadPetImage(ImageView imageView, String imageUrl) {
        if (imageUrl == null || imageUrl.isEmpty()) {
            imageView.setImageResource(R.drawable.ic_pet_placeholder);
            return;
        }
        if (imageUrl.startsWith("http")) {
            Glide.with(context).load(imageUrl).placeholder(R.drawable.ic_pet_placeholder).into(imageView);
        } else {
            try {
                byte[] decodedString = Base64.decode(imageUrl, Base64.DEFAULT);
                Glide.with(context).load(decodedString).placeholder(R.drawable.ic_pet_placeholder).into(imageView);
            } catch (Exception e) {
                imageView.setImageResource(R.drawable.ic_pet_placeholder);
            }
        }
    }
    private void fetchPetFees(String petId, ViewHolder holder, int position) {
        if (petId == null) return;
        if (feesCache.containsKey(petId)) {
            holder.tvFees.setText("Fees: ₹" + feesCache.get(petId));
            return;
        }
        FirebaseFirestore.getInstance().collection("Pets").document(petId).get()
                .addOnSuccessListener(petDoc -> {
                    if (petDoc.exists() && holder.getAdapterPosition() == position) {
                        Object feesObj = petDoc.get("Fees");
                        if (feesObj == null) feesObj = petDoc.get("fees");
                        String fees = String.valueOf(feesObj != null ? feesObj : "0");
                        feesCache.put(petId, fees);
                        holder.tvFees.setText("Fees: ₹" + fees);
                    }
                });
    }
    private void fetchUserName(String userId, ViewHolder holder, int position) {
        if (userId == null) {
            holder.tvUserName.setText("By: Unknown");
            return;
        }
        if (userCache.containsKey(userId)) {
            holder.tvUserName.setText("By: " + userCache.get(userId));
            return;
        }
        FirebaseFirestore.getInstance().collection("Users").document(userId).get()
                .addOnSuccessListener(userDoc -> {
                    if (userDoc.exists() && holder.getAdapterPosition() == position) {
                        String name = userDoc.getString("name");
                        String displayName = name != null ? name : "Unknown";
                        userCache.put(userId, displayName);
                        holder.tvUserName.setText("By: " + displayName);
                    }
                });
    }
    private void updateStatus(String requestId, String status) {
        // ✅ Validate inputs
        if (requestId == null || requestId.isEmpty()) {
            Toast.makeText(context, "❌ Error: Request ID is null", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "Cannot update: requestId is null or empty");
            return;
        }
        
        if (status == null || status.isEmpty()) {
            Toast.makeText(context, "❌ Error: Status is null", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "Cannot update: status is null or empty");
            return;
        }
        
        // ✅ Log the operation details
        Log.d(TAG, "Attempting to update request: " + requestId + " to status: " + status);
        
        Map<String, Object> updateData = new HashMap<>();
        updateData.put("status", status);
        
        FirebaseFirestore.getInstance()
                .collection("AdoptionRequests")
                .document(requestId)
                .update(updateData)
                .addOnSuccessListener(aVoid -> {
                    String message = "approved".equals(status) ? "✅ Approved" : "❌ Rejected";
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
                    Log.d(TAG, "✅ SUCCESS: Updated request " + requestId + " to " + status);
                })
                .addOnFailureListener(e -> {
                    String errorMsg = e.getMessage() != null ? e.getMessage() : "Unknown error";
                    Toast.makeText(context, "❌ Error: " + errorMsg, Toast.LENGTH_LONG).show();
                    Log.e(TAG, "❌ FAILED: Could not update request " + requestId, e);
                    Log.e(TAG, "Error details: " + errorMsg);
                    Log.e(TAG, "Collection: AdoptionRequests, DocumentId: " + requestId);
                });
    }
    private void applyStatusUI(ViewHolder holder, String status) {
        holder.tvStatus.setText(status.substring(0, 1).toUpperCase() + status.substring(1).toLowerCase());
        if ("approved".equalsIgnoreCase(status)) {
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_approved);
        } else if ("rejected".equalsIgnoreCase(status)) {
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_rejected);
        } else {
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_pending);
        }
    }
    @Override
    public int getItemCount() {
        return list.size();
    }
    public static class ViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardView;
        ImageView ivPetImage;
        TextView tvPetName, tvBreedAge, tvUserName, tvFees, tvStatus;
        MaterialButton btnApprove, btnReject;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = (MaterialCardView) itemView;
            ivPetImage = itemView.findViewById(R.id.ivPetImage);
            tvPetName = itemView.findViewById(R.id.tvPetName);
            tvBreedAge = itemView.findViewById(R.id.tvBreedAge);
            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvFees = itemView.findViewById(R.id.tvFees);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnApprove = itemView.findViewById(R.id.btnApprove);
            btnReject = itemView.findViewById(R.id.btnReject);
        }
    }
}