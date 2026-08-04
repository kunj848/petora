package com.example.pet.adapters;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.pet.PaymentActivity;
import com.example.pet.R;
import com.example.pet.helpers.AdoptionDetailsHelper;
import com.example.pet.models.AdoptionDetails;
import com.example.pet.utils.CardFlipAnimationHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.journeyapps.barcodescanner.BarcodeEncoder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Production-level ClientRequestAdapter with Dynamic Adoption Details
 * Optimized with Caching, Real-time status handling, and Flip animation for APPROVED requests.
 * Integrates Firestore AdoptionDetails for dynamic data binding.
 */
public class ClientRequestAdapter extends RecyclerView.Adapter<ClientRequestAdapter.ViewHolder> {

    private final Context context;
    private final List<DocumentSnapshot> list;
    private final Map<String, String> feesCache = new HashMap<>();
    private final AdoptionDetailsHelper adoptionDetailsHelper;
    private static final String PAYMENT_LINK = "https://example.com/payment-form"; // Replace with actual link

    public ClientRequestAdapter(Context context, List<DocumentSnapshot> list) {
        this.context = context;
        this.list = list;
        this.adoptionDetailsHelper = new AdoptionDetailsHelper();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_adoption_request, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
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
        String gender = doc.getString("gender");
        String imageUrl = doc.getString("imageUrl");

        // --- Front Side UI Binding ---
        holder.tvPetName.setText(petName != null ? petName : "Pet");
        holder.tvBreed.setText(breed != null ? breed : "-");
        holder.tvAgeGender.setText(age + " | " + (gender != null ? gender : "-"));

        // Default Fees UI
        holder.tvFees.setText("Fees: ₹...");
        holder.tvPrice.setText("₹...");

        loadPetImage(holder.ivPetImage, imageUrl);
        fetchAndCacheFees(petId, holder, position);
        applyStatusUI(holder, status);

        // --- Interaction Logic ---
        CardFlipAnimationHelper.resetCardState(holder.frontLayout, holder.backLayout);

        if ("approved".equalsIgnoreCase(status)) {
            // APPROVED STATE
            holder.cardView.setCardBackgroundColor(Color.parseColor("#E8F5E9")); // Light Green
            holder.tvApprovedMessage.setVisibility(View.VISIBLE);

            holder.itemView.setOnClickListener(v -> {
                String currentRequestId = doc.getId();
                int currentPosition = holder.getAdapterPosition();

                // If front is visible, flip to back
                if (holder.backLayout.getVisibility() == View.GONE) {
                    // Prepare back side with adoption details
                    prepareBackSide(holder, doc, petId, userId, currentPosition);
                    // Perform smooth flip animation
                    CardFlipAnimationHelper.flipToBack(holder.frontLayout, holder.backLayout, null);
                } else {
                    // Back is visible, flip to front
                    CardFlipAnimationHelper.flipToFront(holder.backLayout, holder.frontLayout, null);
                }
            });

            // Long click to open payment form directly
            holder.itemView.setOnLongClickListener(v -> {
                openPaymentForm(requestId, petId);
                return true;
            });

            // Save Details button click - save inline form data to Firestore
            holder.btnPayNow.setOnClickListener(v -> {
                saveAdopterDetails(holder, requestId, petId);
            });

            holder.btnDelete.setVisibility(View.GONE);
        } else {
            // PROCESSING or REJECTED
            holder.cardView.setCardBackgroundColor(Color.WHITE);
            holder.tvApprovedMessage.setVisibility(View.GONE);
            holder.itemView.setOnClickListener(null);
            holder.itemView.setOnLongClickListener(null);
            holder.btnDelete.setVisibility(View.VISIBLE);
        }

        holder.btnDelete.setOnClickListener(v -> confirmDelete(requestId, position));
    }

    private void loadPetImage(ImageView imageView, String imageUrl) {
        if (imageUrl == null || imageUrl.isEmpty()) {
            imageView.setImageResource(R.drawable.ic_pet_placeholder);
            return;
        }

        if (imageUrl.startsWith("http")) {
            Glide.with(context)
                    .load(imageUrl)
                    .placeholder(R.drawable.ic_pet_placeholder)
                    .into(imageView);
        } else {
            try {
                byte[] decodedString = Base64.decode(imageUrl, Base64.DEFAULT);
                Glide.with(context)
                        .load(decodedString)
                        .placeholder(R.drawable.ic_pet_placeholder)
                        .into(imageView);
            } catch (Exception e) {
                imageView.setImageResource(R.drawable.ic_pet_placeholder);
            }
        }
    }

    private void fetchAndCacheFees(String petId, ViewHolder holder, int position) {
        if (petId == null) return;
        if (feesCache.containsKey(petId)) {
            String fees = feesCache.get(petId);
            holder.tvFees.setText("Fees: ₹" + fees);
            holder.tvPrice.setText("₹" + fees);
        } else {
            FirebaseFirestore.getInstance().collection("Pets").document(petId).get()
                    .addOnSuccessListener(petDoc -> {
                        if (petDoc.exists()) {
                            Object feesObj = petDoc.get("Fees");
                            if (feesObj == null) feesObj = petDoc.get("fees");
                            String fees = String.valueOf(feesObj != null ? feesObj : "0");
                            feesCache.put(petId, fees);
                            if (holder.getAdapterPosition() == position) {
                                holder.tvFees.setText("Fees: ₹" + fees);
                                holder.tvPrice.setText("₹" + fees);
                            }
                        }
                    });
        }
    }

    private void applyStatusUI(ViewHolder holder, String status) {
        holder.tvStatus.setText(status.toUpperCase());
        if ("APPROVED".equalsIgnoreCase(status)) {
            holder.tvStatus.setText("Approved ✅");
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_approved);
        } else if ("REJECTED".equalsIgnoreCase(status)) {
            holder.tvStatus.setText("Rejected ❌");
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_rejected);
        } else {
            holder.tvStatus.setText("Processing...");
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_pending);
        }
    }

    private void prepareBackSide(ViewHolder holder, DocumentSnapshot doc, String petId, String userId, int position) {
        String requestId = doc.getId();

        // Fetch adoption details to pre-fill EditTexts
        adoptionDetailsHelper.getAdoptionDetails(requestId, details -> {
            if (details != null && holder.getAdapterPosition() == position) {
                // Pre-fill with existing data
                holder.etAdopterName.setText(details.getName() != null ? details.getName() : "");
                holder.etAdopterEmail.setText(details.getEmail() != null ? details.getEmail() : "");
                holder.etAdopterPhone.setText(details.getPhone() != null ? details.getPhone() : "");
                holder.etAdopterAge.setText(details.getAge() != null ? details.getAge() : "");
                holder.etAdopterAddress.setText(details.getAddressLine1() != null ? details.getAddressLine1() : "");
            } else if (holder.getAdapterPosition() == position) {
                // No data exists, leave EditTexts empty for user input
                holder.etAdopterName.setText("");
                holder.etAdopterEmail.setText("");
                holder.etAdopterPhone.setText("");
                holder.etAdopterAge.setText("");
                holder.etAdopterAddress.setText("");
            }
        });

        // Pet Details on Back
        holder.tvPetNameBack.setText(doc.getString("petName"));
        holder.tvPetBreedBack.setText(doc.getString("breed"));
        holder.tvPetAgeBack.setText(String.valueOf(doc.get("age")));
        holder.tvPetGenderBack.setText(doc.getString("gender"));

        String fees = feesCache.containsKey(petId) ? feesCache.get(petId) : "0";
        holder.tvPetFeesBack.setText("₹" + fees);

        loadPetImage(holder.ivPetImageBack, doc.getString("imageUrl"));
        generateQrCode(holder, petId, fees);
    }

    private void generateQrCode(ViewHolder holder, String petId, String fees) {
        try {
            String qrData = "PET_ADOPTION:" + petId + "|FEES:" + fees;
            BarcodeEncoder encoder = new BarcodeEncoder();
            Bitmap qrBitmap = encoder.encodeBitmap(qrData, BarcodeFormat.QR_CODE, 350, 350);
            holder.ivQrCode.setImageBitmap(qrBitmap);
            holder.tvQrValue.setText("Amount: ₹" + fees);
        } catch (WriterException e) {
            holder.tvQrValue.setText("QR Error");
        }
    }

    private void saveAdopterDetails(ViewHolder holder, String requestId, String petId) {
        // Collect data from EditTexts
        String name = holder.etAdopterName.getText().toString().trim();
        String email = holder.etAdopterEmail.getText().toString().trim();
        String phone = holder.etAdopterPhone.getText().toString().trim();
        String age = holder.etAdopterAge.getText().toString().trim();
        String address = holder.etAdopterAddress.getText().toString().trim();

        // Validation
        if (name.isEmpty()) {
            holder.etAdopterName.setError("Name is required");
            return;
        }
        if (email.isEmpty() || !email.contains("@")) {
            holder.etAdopterEmail.setError("Valid email required");
            return;
        }
        if (phone.isEmpty() || !phone.matches("\\d{10}")) {
            holder.etAdopterPhone.setError("Phone must be 10 digits");
            return;
        }
        if (age.isEmpty() || !age.matches("\\d{1,3}")) {
            holder.etAdopterAge.setError("Valid age required");
            return;
        }
        if (address.isEmpty()) {
            holder.etAdopterAddress.setError("Address is required");
            return;
        }

        // Create data map for Firestore
        Map<String, Object> map = new HashMap<>();
        map.put("requestId", requestId);
        map.put("petId", petId);
        map.put("name", name);
        map.put("email", email);
        map.put("phone", phone);
        map.put("age", age);
        map.put("address", address);
        map.put("timestamp", System.currentTimeMillis());

        // Save to Firestore: AdoptionDetails/{requestId}
        FirebaseFirestore.getInstance()
                .collection("AdoptionDetails")
                .document(requestId)
                .set(map)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(context, "Details saved successfully!", Toast.LENGTH_SHORT).show();
                    Log.d("ClientRequestAdapter", "Adopter details saved for requestId: " + requestId);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Error saving details: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    Log.e("ClientRequestAdapter", "Error saving adopter details", e);
                });
    }

    private void openPaymentForm(String requestId, String petId) {
        try {
            Intent intent = new Intent(context, PaymentActivity.class);
            intent.putExtra("requestId", requestId);
            intent.putExtra("petId", petId);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Exception e) {
            Log.e("ClientRequestAdapter", "Error opening payment form", e);
            Toast.makeText(context, "Cannot open payment form", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete(String requestId, int position) {
        new AlertDialog.Builder(context)
                .setTitle("Delete Request")
                .setMessage("Are you sure you want to delete this request?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    FirebaseFirestore.getInstance().collection("AdoptionRequests").document(requestId).delete()
                            .addOnSuccessListener(aVoid -> Toast.makeText(context, "Request deleted", Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardView;
        ImageView ivPetImage, ivPetImageBack, ivQrCode;
        TextView tvPetName, tvBreed, tvAgeGender, tvStatus, tvPrice, tvFees, tvApprovedMessage;
        EditText etAdopterName, etAdopterEmail, etAdopterPhone, etAdopterAge, etAdopterAddress;
        TextView tvPetNameBack, tvPetBreedBack, tvPetAgeBack, tvPetGenderBack, tvPetFeesBack, tvQrValue;
        MaterialButton btnDelete, btnPayNow;
        LinearLayout frontLayout;
        ScrollView backLayout;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardView);
            ivPetImage = itemView.findViewById(R.id.ivPetImage);
            tvPetName = itemView.findViewById(R.id.tvPetName);
            tvBreed = itemView.findViewById(R.id.tvBreed);
            tvAgeGender = itemView.findViewById(R.id.tvAgeGender);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvFees = itemView.findViewById(R.id.tvFees);
            tvApprovedMessage = itemView.findViewById(R.id.tvApprovedMessage);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            frontLayout = itemView.findViewById(R.id.frontLayout);
            backLayout = itemView.findViewById(R.id.backLayout);

            ivPetImageBack = itemView.findViewById(R.id.ivPetImageBack);
            etAdopterName = itemView.findViewById(R.id.etAdopterName);
            etAdopterEmail = itemView.findViewById(R.id.etAdopterEmail);
            etAdopterPhone = itemView.findViewById(R.id.etAdopterPhone);
            etAdopterAge = itemView.findViewById(R.id.etAdopterAge);
            etAdopterAddress = itemView.findViewById(R.id.etAdopterAddress);
            tvPetNameBack = itemView.findViewById(R.id.tvPetNameBack);
            tvPetBreedBack = itemView.findViewById(R.id.tvPetBreedBack);
            tvPetAgeBack = itemView.findViewById(R.id.tvPetAgeBack);
            tvPetGenderBack = itemView.findViewById(R.id.tvPetGenderBack);
            tvPetFeesBack = itemView.findViewById(R.id.tvPetFeesBack);
            ivQrCode = itemView.findViewById(R.id.ivQrCode);
            tvQrValue = itemView.findViewById(R.id.tvQrValue);
            btnPayNow = itemView.findViewById(R.id.btnPayNow);
        }
    }
}
