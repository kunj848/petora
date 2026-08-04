package com.example.pet.adapters;

import android.content.Context;
import android.graphics.Color;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.pet.R;
import com.example.pet.helpers.AdoptionDetailsHelper;
import com.example.pet.models.AdoptionDetails;
import com.example.pet.utils.CardFlipAnimationHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Simplified Production ClientRequestAdapter - Form-Based Adoption Only
 * Features:
 * - Pure form-based adoption (NO PAYMENT)
 * - Personal Information (Name, Age, Gender, Phone, Email)
 * - Address Details (Line 1, Line 2, City, State, Pincode)
 * - Complete validation
 * - Success popup with animation
 * - Auto-delete from AdoptionRequests
 * - Firestore AdoptionDetails storage
 */
public class ClientRequestAdapter_Simplified extends RecyclerView.Adapter<ClientRequestAdapter_Simplified.ViewHolder> {

    private static final String TAG = "ClientRequestAdapter";
    private final Context context;
    private final List<DocumentSnapshot> list;
    private final Map<String, String> feesCache = new HashMap<>();
    private final AdoptionDetailsHelper adoptionDetailsHelper;

    public ClientRequestAdapter_Simplified(Context context, List<DocumentSnapshot> list) {
        this.context = context;
        this.list = list;
        this.adoptionDetailsHelper = new AdoptionDetailsHelper();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_adoption_request_enhanced, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DocumentSnapshot doc = list.get(position);
        if (doc == null) return;

        String requestId = doc.getId();
        String petId = doc.getString("petId");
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

        holder.tvFees.setText("Fees: ₹...");
        holder.tvPrice.setText("₹...");

        loadPetImage(holder.ivPetImage, imageUrl);
        fetchAndCacheFees(petId, holder, position);
        applyStatusUI(holder, status);

        // --- Interaction Logic ---
        CardFlipAnimationHelper.resetCardState(holder.frontLayout, holder.backLayout);

        if ("approved".equalsIgnoreCase(status)) {
            // APPROVED STATE - Enable flip
            holder.cardView.setCardBackgroundColor(Color.parseColor("#E8F5E9"));
            holder.tvApprovedMessage.setVisibility(View.VISIBLE);

            holder.itemView.setOnClickListener(v -> {
                if (holder.backLayout.getVisibility() == View.GONE) {
                    prepareBackSide(holder, doc, position);
                    CardFlipAnimationHelper.flipToBack(holder.frontLayout, holder.backLayout, null);
                } else {
                    CardFlipAnimationHelper.flipToFront(holder.backLayout, holder.frontLayout, null);
                }
            });

            // Submit button
            holder.btnPayNow.setText("Complete Adoption");
            holder.btnPayNow.setOnClickListener(v -> saveAdoptionDetails(holder, requestId, petId, doc));

            holder.btnDelete.setVisibility(View.GONE);
        } else {
            holder.cardView.setCardBackgroundColor(Color.WHITE);
            holder.tvApprovedMessage.setVisibility(View.GONE);
            holder.itemView.setOnClickListener(null);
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

    private void prepareBackSide(ViewHolder holder, DocumentSnapshot doc, int position) {
        String requestId = doc.getId();

        // Fetch existing adoption details and pre-fill
        adoptionDetailsHelper.getAdoptionDetails(requestId, details -> {
            if (details != null && holder.getAdapterPosition() == position) {
                autoFillForm(holder, details);
            }
        });
    }

    private void autoFillForm(ViewHolder holder, AdoptionDetails details) {
        if (details.getName() != null) holder.etAdopterName.setText(details.getName());
        if (details.getAge() != null) holder.etAdopterAge.setText(details.getAge());
        if (details.getPhone() != null) holder.etAdopterPhone.setText(details.getPhone());
        if (details.getEmail() != null) holder.etAdopterEmail.setText(details.getEmail());

        if (details.getAddressLine1() != null) holder.etAddressLine1.setText(details.getAddressLine1());
        if (details.getAddressLine2() != null) holder.etAddressLine2.setText(details.getAddressLine2());
        if (details.getCity() != null) holder.etCity.setText(details.getCity());
        if (details.getState() != null) holder.etState.setText(details.getState());
        if (details.getPincode() != null) holder.etPincode.setText(details.getPincode());
    }

    private void saveAdoptionDetails(ViewHolder holder, String requestId, String petId, DocumentSnapshot doc) {
        // Collect form data
        String name = holder.etAdopterName.getText().toString().trim();
        String age = holder.etAdopterAge.getText().toString().trim();
        String phone = holder.etAdopterPhone.getText().toString().trim();
        String email = holder.etAdopterEmail.getText().toString().trim();

        String addressLine1 = holder.etAddressLine1.getText().toString().trim();
        String addressLine2 = holder.etAddressLine2.getText().toString().trim();
        String city = holder.etCity.getText().toString().trim();
        String state = holder.etState.getText().toString().trim();
        String pincode = holder.etPincode.getText().toString().trim();

        // Validate
        if (!validateForm(name, age, phone, email, addressLine1, city, state, pincode)) {
            return;
        }

        // Disable button during processing
        holder.btnPayNow.setEnabled(false);
        Toast.makeText(context, "Processing adoption...", Toast.LENGTH_SHORT).show();

        // Get pet info
        String petName = doc.getString("petName");
        String imageUrl = doc.getString("imageUrl");
        String userEmail = doc.getString("userEmail");

        // Prepare data
        Map<String, Object> adoptionData = new HashMap<>();
        adoptionData.put("userEmail", userEmail);
        adoptionData.put("name", name);
        adoptionData.put("age", age);
        adoptionData.put("phone", phone);
        adoptionData.put("email", email);
        adoptionData.put("addressLine1", addressLine1);
        adoptionData.put("addressLine2", addressLine2);
        adoptionData.put("city", city);
        adoptionData.put("state", state);
        adoptionData.put("pincode", pincode);
        adoptionData.put("petId", petId);
        adoptionData.put("petName", petName);
        adoptionData.put("petImage", imageUrl);
        adoptionData.put("status", "ADOPTED");
        adoptionData.put("timestamp", System.currentTimeMillis());

        // Save to AdoptionDetails
        FirebaseFirestore.getInstance()
                .collection("AdoptionDetails")
                .document(requestId)
                .set(adoptionData)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Adoption saved: " + requestId);

                    // Delete from AdoptionRequests
                    FirebaseFirestore.getInstance()
                            .collection("AdoptionRequests")
                            .document(requestId)
                            .delete()
                            .addOnSuccessListener(aVoid2 -> {
                                // Show success
                                showSuccessPopup(holder, petName);
                                holder.btnPayNow.setEnabled(true);
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(context, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                holder.btnPayNow.setEnabled(true);
                            });
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Error saving: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    holder.btnPayNow.setEnabled(true);
                });
    }

    private void showSuccessPopup(ViewHolder holder, String petName) {
        holder.tvPaymentSuccess.setVisibility(View.VISIBLE);
        Toast.makeText(context, "🐾 HURRY YOUR PET DONE 🐾", Toast.LENGTH_LONG).show();
        holder.btnPayNow.setVisibility(View.GONE);

        new AlertDialog.Builder(context)
                .setTitle("🎉 Adoption Confirmed!")
                .setMessage("Congratulations! " + petName + " is now yours!\n\nWe've saved your details and will contact you soon with next steps.")
                .setPositiveButton("View My Adoptions", (dialog, which) -> {
                    Toast.makeText(context, "Navigate to My Adoptions", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Done", null)
                .show();
    }

    private boolean validateForm(String name, String age, String phone, String email,
                                 String addressLine1, String city, String state, String pincode) {
        if (name.isEmpty()) {
            Toast.makeText(context, "Name is required", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (phone.isEmpty() || phone.length() != 10 || !phone.matches("\\d{10}")) {
            Toast.makeText(context, "Valid 10-digit phone required", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(context, "Valid email required", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (addressLine1.isEmpty()) {
            Toast.makeText(context, "Address is required", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (city.isEmpty() || state.isEmpty() || pincode.isEmpty()) {
            Toast.makeText(context, "City, State, and Pincode required", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (pincode.length() != 6 || !pincode.matches("\\d{6}")) {
            Toast.makeText(context, "Pincode must be 6 digits", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private void confirmDelete(String requestId, int position) {
        new AlertDialog.Builder(context)
                .setTitle("Delete Request")
                .setMessage("Are you sure you want to delete this request?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    FirebaseFirestore.getInstance()
                            .collection("AdoptionRequests")
                            .document(requestId)
                            .delete()
                            .addOnSuccessListener(aVoid ->
                                    Toast.makeText(context, "Request deleted", Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        // Front side
        MaterialCardView cardView;
        ImageView ivPetImage;
        TextView tvPetName, tvBreed, tvAgeGender, tvStatus, tvPrice, tvFees, tvApprovedMessage;
        MaterialButton btnDelete;
        LinearLayout frontLayout;

        // Back side
        ScrollView backLayout;

        // Personal Information
        EditText etAdopterName, etAdopterAge, etAdopterPhone, etAdopterEmail;
        AutoCompleteTextView spinnerGender;

        // Address
        EditText etAddressLine1, etAddressLine2, etCity, etState, etPincode;

        // Success
        TextView tvPaymentSuccess;
        MaterialButton btnPayNow;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            // Front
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

            // Back
            backLayout = itemView.findViewById(R.id.backLayout);
            etAdopterName = itemView.findViewById(R.id.etAdopterName);
            etAdopterAge = itemView.findViewById(R.id.etAdopterAge);
            spinnerGender = itemView.findViewById(R.id.spinnerGender);
            etAdopterPhone = itemView.findViewById(R.id.etAdopterPhone);
            etAdopterEmail = itemView.findViewById(R.id.etAdopterEmail);
            etAddressLine1 = itemView.findViewById(R.id.etAddressLine1);
            etAddressLine2 = itemView.findViewById(R.id.etAddressLine2);
            etCity = itemView.findViewById(R.id.etCity);
            etState = itemView.findViewById(R.id.etState);
            etPincode = itemView.findViewById(R.id.etPincode);

//            tvPaymentSuccess = itemView.findViewById(R.id.tvPaymentSuccess);
//            btnPayNow = itemView.findViewById(R.id.btnPayNow);
        }
    }
}

