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
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.pet.models.AdoptionRequestModel;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

/**
 * ✅ PRODUCTION-LEVEL ADAPTER: Shelter Adoption Requests
 * Displays list of adoption requests for shelter staff
 */
public class ShelterAdoptionRequestAdapter extends RecyclerView.Adapter<ShelterAdoptionRequestAdapter.RequestViewHolder> {

    private static final String TAG = "ShelterAdoptionRequestAdapter";
    private Context context;
    private List<AdoptionRequestModel> requestList;
    private FirebaseFirestore db;

    public ShelterAdoptionRequestAdapter(Context context, List<AdoptionRequestModel> requestList) {
        this.context = context;
        this.requestList = requestList;
        this.db = FirebaseFirestore.getInstance();
    }

    @NonNull
    @Override
    public RequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_shelter_adoption_request, parent, false);
        return new RequestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RequestViewHolder holder, int position) {
        try {
            // ✅ CRASH PREVENTION: Validate position
            if (position >= requestList.size() || requestList.get(position) == null) {
                Log.w(TAG, "Invalid position: " + position);
                return;
            }

            AdoptionRequestModel request = requestList.get(position);

            // 🛡️ STEP 1: VERIFY USING PET COLLECTION (MANDATORY)
            // ❌ NEVER trust request data alone
            String petId = request.getPetId();
            String requestShelterId = request.getShelterId();
            String requestShelterEmail = request.getShelterEmail();
            
            if (petId == null || petId.isEmpty()) {
                Log.w(TAG, "Invalid request: no petId");
                holder.itemView.setVisibility(View.GONE);
                return;
            }

            // ✅ Query PET COLLECTION as source of truth
            db.collection("pets")
                    .document(petId)
                    .get()
                    .addOnSuccessListener(petDoc -> {
                        try {
                            if (!petDoc.exists()) {
                                Log.w(TAG, "🔴 PET NOT FOUND: " + petId + " - Request hidden");
                                holder.itemView.setVisibility(View.GONE);
                                return;
                            }

                            // Extract PET ownership details (SOURCE OF TRUTH)
                            String petEmail = petDoc.getString("emailAddress");
                            String petShelterId = petDoc.getString("shelterId");

                            // 🔥 STRICT OWNERSHIP VALIDATION
                            // Request ONLY shown if:
                            // 1. Pet's email matches request's shelter email
                            // 2. Pet's shelterId matches request's shelterId
                            if (petEmail != null && 
                                petEmail.equals(requestShelterEmail) &&
                                petShelterId != null &&
                                petShelterId.equals(requestShelterId)) {
                                
                                // ✅ VALID REQUEST - Display it
                                Log.d(TAG, "✅ PET VALID: " + petId + " | Email: " + petEmail + " | ShelterId: " + petShelterId);
                                holder.itemView.setVisibility(View.VISIBLE);
                                bindRequestData(holder, request);
                                
                            } else {
                                // ❌ INVALID REQUEST - Hide it (cross-shelter access blocked)
                                Log.w(TAG, "🔴 PET OWNERSHIP MISMATCH for request: " + request.getRequestId());
                                Log.w(TAG, "  Expected email: " + requestShelterEmail + " | Pet email: " + petEmail);
                                Log.w(TAG, "  Expected shelterId: " + requestShelterId + " | Pet shelterId: " + petShelterId);
                                holder.itemView.setVisibility(View.GONE);
                            }
                        } catch (Exception e) {
                            Log.e(TAG, "Error validating pet ownership", e);
                            holder.itemView.setVisibility(View.GONE);
                        }
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "🔴 FIRESTORE ERROR fetching pet: " + petId, e);
                        holder.itemView.setVisibility(View.GONE);
                    });

        } catch (Exception e) {
            Log.e(TAG, "Error binding view holder", e);
            holder.itemView.setVisibility(View.GONE);
        }
    }

    /**
     * ✅ Bind request data to views (only called after PET validation passes)
     */
    private void bindRequestData(@NonNull RequestViewHolder holder, AdoptionRequestModel request) {
        try {
            // ✅ Bind pet information
            holder.tvPetName.setText(request.getPetName() != null ? request.getPetName() : "Unknown");
            holder.tvUserId.setText("User: " + (request.getUserId() != null ? request.getUserId().substring(0, Math.min(8, request.getUserId().length())) : "Unknown"));
            
            // ✅ Set status color
            String status = request.getStatus() != null ? request.getStatus() : "Pending";
            holder.tvStatus.setText(status.toUpperCase());
            
            if ("Approved".equalsIgnoreCase(status)) {
                holder.tvStatus.setBackgroundResource(R.drawable.status_approved_bg);
                holder.tvStatus.setTextColor(context.getResources().getColor(android.R.color.white));
            } else if ("Rejected".equalsIgnoreCase(status)) {
                holder.tvStatus.setBackgroundResource(R.drawable.status_rejected_bg);
                holder.tvStatus.setTextColor(context.getResources().getColor(android.R.color.white));
            } else {
                holder.tvStatus.setBackgroundResource(R.drawable.status_pending_bg);
                holder.tvStatus.setTextColor(context.getResources().getColor(android.R.color.white));
            }

            // ✅ Load pet image
            loadPetImage(holder.ivPetImage, request.getImageUrl());

            // ✅ Disable buttons if already approved/rejected
            if ("Pending".equalsIgnoreCase(status)) {
                holder.btnApprove.setEnabled(true);
                holder.btnReject.setEnabled(true);
            } else {
                holder.btnApprove.setEnabled(false);
                holder.btnReject.setEnabled(false);
            }

            // ✅ Approve button click listener
            holder.btnApprove.setOnClickListener(v -> {
                if (request.getRequestId() != null) {
                    // 🛡️ VERIFY before approving
                    verifyAndApprove(request);
                }
            });

            // ✅ Reject button click listener
            holder.btnReject.setOnClickListener(v -> {
                if (request.getRequestId() != null) {
                    // 🛡️ VERIFY before rejecting
                    verifyAndReject(request);
                }
            });

        } catch (Exception e) {
            Log.e(TAG, "Error binding request data", e);
        }
    }

    /**
     * 🛡️ VERIFY AND APPROVE: Double-check PET ownership before approval
     * ❌ NEVER approve without PET validation
     */
    private void verifyAndApprove(AdoptionRequestModel request) {
        db.collection("pets")
                .document(request.getPetId())
                .get()
                .addOnSuccessListener(petDoc -> {
                    try {
                        if (!petDoc.exists()) {
                            Log.w(TAG, "🔴 APPROVAL BLOCKED: Pet not found: " + request.getPetId());
                            Toast.makeText(context, "Pet not found", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        String petEmail = petDoc.getString("emailAddress");
                        String petShelterId = petDoc.getString("shelterId");

                        // 🔥 STRICT OWNERSHIP CHECK before approval
                        if (petEmail != null &&
                            petEmail.equals(request.getShelterEmail()) &&
                            petShelterId != null &&
                            petShelterId.equals(request.getShelterId())) {
                            
                            // ✅ APPROVED
                            Log.d(TAG, "✅ APPROVAL GRANTED for request: " + request.getRequestId());
                            updateRequestStatus(request.getRequestId(), "Approved");
                        } else {
                            // ❌ BLOCKED
                            Log.w(TAG, "🔴 APPROVAL BLOCKED: Pet ownership mismatch");
                            Log.w(TAG, "  Expected email: " + request.getShelterEmail() + " | Pet email: " + petEmail);
                            Log.w(TAG, "  Expected shelterId: " + request.getShelterId() + " | Pet shelterId: " + petShelterId);
                            Toast.makeText(context, "Cannot approve: Pet ownership mismatch", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error verifying pet for approval", e);
                        Toast.makeText(context, "Error verifying pet", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "🔴 APPROVAL BLOCKED: Firestore error fetching pet", e);
                    Toast.makeText(context, "Error verifying pet", Toast.LENGTH_SHORT).show();
                });
    }

    /**
     * 🛡️ VERIFY AND REJECT: Double-check PET ownership before rejection
     * ❌ NEVER reject without PET validation
     */
    private void verifyAndReject(AdoptionRequestModel request) {
        db.collection("pets")
                .document(request.getPetId())
                .get()
                .addOnSuccessListener(petDoc -> {
                    try {
                        if (!petDoc.exists()) {
                            Log.w(TAG, "🔴 REJECTION BLOCKED: Pet not found: " + request.getPetId());
                            Toast.makeText(context, "Pet not found", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        String petEmail = petDoc.getString("emailAddress");
                        String petShelterId = petDoc.getString("shelterId");

                        // 🔥 STRICT OWNERSHIP CHECK before rejection
                        if (petEmail != null &&
                            petEmail.equals(request.getShelterEmail()) &&
                            petShelterId != null &&
                            petShelterId.equals(request.getShelterId())) {
                            
                            // ✅ REJECTED
                            Log.d(TAG, "✅ REJECTION GRANTED for request: " + request.getRequestId());
                            updateRequestStatus(request.getRequestId(), "Rejected");
                        } else {
                            // ❌ BLOCKED
                            Log.w(TAG, "🔴 REJECTION BLOCKED: Pet ownership mismatch");
                            Log.w(TAG, "  Expected email: " + request.getShelterEmail() + " | Pet email: " + petEmail);
                            Log.w(TAG, "  Expected shelterId: " + request.getShelterId() + " | Pet shelterId: " + petShelterId);
                            Toast.makeText(context, "Cannot reject: Pet ownership mismatch", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error verifying pet for rejection", e);
                        Toast.makeText(context, "Error verifying pet", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "🔴 REJECTION BLOCKED: Firestore error fetching pet", e);
                    Toast.makeText(context, "Error verifying pet", Toast.LENGTH_SHORT).show();
                });
    }

    /**
     * ✅ Update request status in Firestore
     */
    private void updateRequestStatus(String requestId, String newStatus) {
        try {
            db.collection("AdoptionRequests")
                    .document(requestId)
                    .update("status", newStatus)
                    .addOnSuccessListener(aVoid -> {
                        Log.d(TAG, "Request status updated: " + newStatus);
                        Toast.makeText(context, "Request " + newStatus, Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Error updating status", e);
                        Toast.makeText(context, "Error updating request", Toast.LENGTH_SHORT).show();
                    });
        } catch (Exception e) {
            Log.e(TAG, "Exception in updateRequestStatus", e);
        }
    }

    /**
     * ✅ Load pet image using Glide or Base64
     */
    private void loadPetImage(ImageView imageView, String imageUrl) {
        try {
            if (imageUrl != null && !imageUrl.isEmpty()) {
                if (imageUrl.startsWith("http")) {
                    // Load from URL
                    Glide.with(context)
                            .load(imageUrl)
                            .placeholder(R.drawable.ic_pet_placeholder)
                            .error(R.drawable.ic_pet_placeholder)
                            .centerCrop()
                            .into(imageView);
                } else {
                    // Try Base64 decode
                    try {
                        byte[] decodedString = Base64.decode(imageUrl, Base64.DEFAULT);
                        Bitmap decodedBitmap = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                        if (decodedBitmap != null) {
                            imageView.setImageBitmap(decodedBitmap);
                        } else {
                            imageView.setImageResource(R.drawable.ic_pet_placeholder);
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error decoding Base64", e);
                        imageView.setImageResource(R.drawable.ic_pet_placeholder);
                    }
                }
            } else {
                imageView.setImageResource(R.drawable.ic_pet_placeholder);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading image", e);
            imageView.setImageResource(R.drawable.ic_pet_placeholder);
        }
    }

    @Override
    public int getItemCount() {
        return requestList != null ? requestList.size() : 0;
    }

    /**
     * ✅ VIEW HOLDER CLASS
     */
    public static class RequestViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPetImage;
        TextView tvPetName, tvUserId, tvStatus;
        MaterialButton btnApprove, btnReject;

        public RequestViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPetImage = itemView.findViewById(R.id.ivPetImage);
            tvPetName = itemView.findViewById(R.id.tvPetName);
            tvUserId = itemView.findViewById(R.id.tvUserId);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnApprove = itemView.findViewById(R.id.btnApprove);
            btnReject = itemView.findViewById(R.id.btnReject);
        }
    }
}



