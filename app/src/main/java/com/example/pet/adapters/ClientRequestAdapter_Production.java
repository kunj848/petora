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
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.pet.PaymentActivity;
import com.example.pet.R;
import com.example.pet.helpers.AdoptionDetailsHelper;
import com.example.pet.helpers.UPIPaymentHelper;
import com.example.pet.models.AdoptionDetails;
import com.example.pet.utils.CardFlipAnimationHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Production-Level ClientRequestAdapter with Comprehensive Adoption Form
 * Inline flip card with all adopter details + QR payment system
 * Features:
 * - Dynamic form fields (spinners, switches, text inputs)
 * - UPI QR code generation
 * - Auto-fill from Firestore
 * - Complete validation
 * - Firestore integration
 */
public class ClientRequestAdapter_Production extends RecyclerView.Adapter<ClientRequestAdapter_Production.ViewHolder> {

    private static final String TAG = "ClientRequestAdapter_Production";
    private final Context context;
    private final List<DocumentSnapshot> list;
    private final Map<String, String> feesCache = new HashMap<>();
    private final AdoptionDetailsHelper adoptionDetailsHelper;

    public ClientRequestAdapter_Production(Context context, List<DocumentSnapshot> list) {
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

        holder.tvFees.setText("Fees: ₹...");
        holder.tvPrice.setText("₹...");

        loadPetImage(holder.ivPetImage, imageUrl);
        fetchAndCacheFees(petId, holder, position);
        applyStatusUI(holder, status);

        // --- Interaction Logic ---
        CardFlipAnimationHelper.resetCardState(holder.frontLayout, holder.backLayout);

        if ("approved".equalsIgnoreCase(status)) {
            // APPROVED STATE - Enable flip
            holder.cardView.setCardBackgroundColor(Color.parseColor("#E8F5E9")); // Light Green
            holder.tvApprovedMessage.setVisibility(View.VISIBLE);

            holder.itemView.setOnClickListener(v -> {
                // If front is visible, flip to back
                if (holder.backLayout.getVisibility() == View.GONE) {
                    prepareBackSide(holder, doc, petId, userId, position);
                    CardFlipAnimationHelper.flipToBack(holder.frontLayout, holder.backLayout, null);
                } else {
                    // Back is visible, flip to front
                    CardFlipAnimationHelper.flipToFront(holder.backLayout, holder.frontLayout, null);
                }
            });

            // Submit button - save all details
            holder.btnPayNow.setOnClickListener(v -> saveAdopterDetails(holder, requestId, petId));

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
        String petFees = feesCache.containsKey(petId) ? feesCache.get(petId) : "0";

        // Initialize spinners and dropdowns
        initializeSpinners(holder);

        // Fetch existing adoption details and pre-fill
        adoptionDetailsHelper.getAdoptionDetails(requestId, details -> {
            if (details != null && holder.getAdapterPosition() == position) {
                autoFillForm(holder, details);
            }
        });

        // Generate QR code
        generateQRCode(holder, requestId, petFees);
    }

    private void initializeSpinners(ViewHolder holder) {
        // Gender
        ArrayAdapter<String> genderAdapter = new ArrayAdapter<>(context,
                android.R.layout.simple_dropdown_item_1line,
                new String[]{"Male", "Female", "Other"});
        holder.spinnerGender.setAdapter(genderAdapter);

        // Occupation
        ArrayAdapter<String> occupationAdapter = new ArrayAdapter<>(context,
                android.R.layout.simple_dropdown_item_1line,
                new String[]{"Student", "Employed", "Self-employed", "Unemployed", "Retired"});
        holder.spinnerOccupation.setAdapter(occupationAdapter);

        // Work Schedule
        ArrayAdapter<String> scheduleAdapter = new ArrayAdapter<>(context,
                android.R.layout.simple_dropdown_item_1line,
                new String[]{"9-5 Job", "Flexible", "Work from Home", "Part-time", "Shift Work"});
        holder.spinnerWorkSchedule.setAdapter(scheduleAdapter);

        // Household Type
        ArrayAdapter<String> householdAdapter = new ArrayAdapter<>(context,
                android.R.layout.simple_dropdown_item_1line,
                new String[]{"Apartment", "House", "Farm", "Condo"});
        holder.spinnerHouseholdType.setAdapter(householdAdapter);

        // Experience Level
        ArrayAdapter<String> experienceAdapter = new ArrayAdapter<>(context,
                android.R.layout.simple_dropdown_item_1line,
                new String[]{"Beginner", "Intermediate", "Advanced", "Expert"});
        holder.spinnerExperienceLevel.setAdapter(experienceAdapter);
    }

    private void autoFillForm(ViewHolder holder, AdoptionDetails details) {
        // Personal Information
        if (details.getName() != null) holder.etAdopterName.setText(details.getName());
        if (details.getAge() != null) holder.etAdopterAge.setText(details.getAge());
        if (details.getGender() != null) holder.spinnerGender.setText(details.getGender());
        if (details.getPhone() != null) holder.etAdopterPhone.setText(details.getPhone());
        if (details.getEmail() != null) holder.etAdopterEmail.setText(details.getEmail());

        // Address
        if (details.getAddressLine1() != null) holder.etAddressLine1.setText(details.getAddressLine1());
        if (details.getAddressLine2() != null) holder.etAddressLine2.setText(details.getAddressLine2());
        if (details.getCity() != null) holder.etCity.setText(details.getCity());
        if (details.getState() != null) holder.etState.setText(details.getState());
        if (details.getPincode() != null) holder.etPincode.setText(details.getPincode());

        // Occupation & Lifestyle
        if (details.getOccupation() != null) holder.spinnerOccupation.setText(details.getOccupation());
        if (details.getWorkSchedule() != null) holder.spinnerWorkSchedule.setText(details.getWorkSchedule());
        if (details.getHouseholdType() != null) holder.spinnerHouseholdType.setText(details.getHouseholdType());
        holder.switchLivesAlone.setChecked(details.isLivesAlone());
        if (details.getFamilyMembers() != null) holder.etFamilyMembers.setText(details.getFamilyMembers());

        // Pet Experience
        holder.switchOwnedPetBefore.setChecked(details.isOwnedPetBefore());
        if (details.getPreviousPetType() != null) holder.etPreviousPetType.setText(details.getPreviousPetType());
        if (details.getExperienceLevel() != null) holder.spinnerExperienceLevel.setText(details.getExperienceLevel());
        holder.switchHasCurrentPets.setChecked(details.isHasCurrentPets());

        // Home Environment
        holder.switchEnoughSpace.setChecked(details.isEnoughSpace());
        holder.switchPetFriendly.setChecked(details.isPetFriendlyHome());
    }

    private void generateQRCode(ViewHolder holder, String requestId, String petFees) {
        try {
            String upiString = UPIPaymentHelper.generateUPIString(petFees, requestId);
            Bitmap qrBitmap = UPIPaymentHelper.generateQRFromUPI(upiString);

            if (qrBitmap != null) {
                holder.ivQrCode.setImageBitmap(qrBitmap);
                holder.tvQrValue.setText("Amount: " + UPIPaymentHelper.getAmountDisplay(petFees));
                Log.d(TAG, "QR Code generated successfully");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error generating QR code: ", e);
            holder.tvQrValue.setText("QR Error");
        }
    }

    private void saveAdopterDetails(ViewHolder holder, String requestId, String petId) {
        // Collect all data from form
        String name = holder.etAdopterName.getText().toString().trim();
        String age = holder.etAdopterAge.getText().toString().trim();
        String gender = holder.spinnerGender.getText().toString().trim();
        String phone = holder.etAdopterPhone.getText().toString().trim();
        String email = holder.etAdopterEmail.getText().toString().trim();

        String addressLine1 = holder.etAddressLine1.getText().toString().trim();
        String addressLine2 = holder.etAddressLine2.getText().toString().trim();
        String city = holder.etCity.getText().toString().trim();
        String state = holder.etState.getText().toString().trim();
        String pincode = holder.etPincode.getText().toString().trim();

        String occupation = holder.spinnerOccupation.getText().toString().trim();
        String workSchedule = holder.spinnerWorkSchedule.getText().toString().trim();
        String householdType = holder.spinnerHouseholdType.getText().toString().trim();
        boolean livesAlone = holder.switchLivesAlone.isChecked();
        String familyMembers = holder.etFamilyMembers.getText().toString().trim();

        boolean ownedPetBefore = holder.switchOwnedPetBefore.isChecked();
        String previousPetType = holder.etPreviousPetType.getText().toString().trim();
        String experienceLevel = holder.spinnerExperienceLevel.getText().toString().trim();
        boolean hasCurrentPets = holder.switchHasCurrentPets.isChecked();

        boolean enoughSpace = holder.switchEnoughSpace.isChecked();
        boolean petFriendly = holder.switchPetFriendly.isChecked();

        // Validation
        if (!validateForm(holder, name, age, gender, phone, email, addressLine1, city, state, pincode, occupation, experienceLevel)) {
            return;
        }

        // Create adoption details object
        AdoptionDetails details = new AdoptionDetails(requestId, "", petId);
        details.setName(name);
        details.setAge(age);
        details.setGender(gender);
        details.setPhone(phone);
        details.setEmail(email);

        details.setAddressLine1(addressLine1);
        details.setAddressLine2(addressLine2);
        details.setCity(city);
        details.setState(state);
        details.setPincode(pincode);
        details.setCountry("India");

        details.setOccupation(occupation);
        details.setWorkSchedule(workSchedule);
        details.setHouseholdType(householdType);
        details.setLivesAlone(livesAlone);
        details.setFamilyMembers(familyMembers);

        details.setOwnedPetBefore(ownedPetBefore);
        details.setPreviousPetType(previousPetType);
        details.setExperienceLevel(experienceLevel);
        details.setHasCurrentPets(hasCurrentPets);

        details.setEnoughSpace(enoughSpace);
        details.setPetFriendlyHome(petFriendly);

        details.setPaymentStatus("COMPLETED");
        details.setPaymentMethod("UPI");
        details.setPetFees(feesCache.getOrDefault(petId, "0"));

        // Save to Firestore
        FirebaseFirestore.getInstance()
                .collection("AdoptionDetails")
                .document(requestId)
                .set(details.toMap())
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(context, "✓ Adoption details saved successfully!", Toast.LENGTH_LONG).show();
                    Log.d(TAG, "Adoption details saved for requestId: " + requestId);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Error saving adoption details", e);
                });
    }

    private boolean validateForm(ViewHolder holder, String name, String age, String gender, String phone,
                                 String email, String addressLine1, String city, String state, String pincode,
                                 String occupation, String experienceLevel) {
        // Name validation
        if (name.isEmpty()) {
            holder.etAdopterName.setError("Name is required");
            Toast.makeText(context, "Please enter your name", Toast.LENGTH_SHORT).show();
            return false;
        }

        // Age validation
        if (age.isEmpty()) {
            holder.etAdopterAge.setError("Age is required");
            Toast.makeText(context, "Please enter your age", Toast.LENGTH_SHORT).show();
            return false;
        }
        try {
            int ageVal = Integer.parseInt(age);
            if (ageVal < 18 || ageVal > 120) {
                holder.etAdopterAge.setError("Age must be between 18-120");
                return false;
            }
        } catch (NumberFormatException e) {
            holder.etAdopterAge.setError("Invalid age");
            return false;
        }

        // Gender validation
        if (gender.isEmpty()) {
            Toast.makeText(context, "Please select gender", Toast.LENGTH_SHORT).show();
            return false;
        }

        // Phone validation
        if (phone.isEmpty() || phone.length() != 10 || !phone.matches("\\d{10}")) {
            holder.etAdopterPhone.setError("Phone must be 10 digits");
            Toast.makeText(context, "Please enter valid 10-digit phone number", Toast.LENGTH_SHORT).show();
            return false;
        }

        // Email validation
        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            holder.etAdopterEmail.setError("Valid email required");
            Toast.makeText(context, "Please enter valid email address", Toast.LENGTH_SHORT).show();
            return false;
        }

        // Address validation
        if (addressLine1.isEmpty()) {
            holder.etAddressLine1.setError("Address is required");
            Toast.makeText(context, "Please enter address", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (city.isEmpty()) {
            holder.etCity.setError("City is required");
            return false;
        }

        if (state.isEmpty()) {
            holder.etState.setError("State is required");
            return false;
        }

        if (pincode.isEmpty() || pincode.length() != 6 || !pincode.matches("\\d{6}")) {
            holder.etPincode.setError("Pincode must be 6 digits");
            Toast.makeText(context, "Please enter valid 6-digit pincode", Toast.LENGTH_SHORT).show();
            return false;
        }

        // Occupation validation
        if (occupation.isEmpty()) {
            Toast.makeText(context, "Please select occupation", Toast.LENGTH_SHORT).show();
            return false;
        }

        // Experience level validation
        if (experienceLevel.isEmpty()) {
            Toast.makeText(context, "Please select experience level", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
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

        // Occupation & Lifestyle
        AutoCompleteTextView spinnerOccupation, spinnerWorkSchedule, spinnerHouseholdType;
        SwitchMaterial switchLivesAlone;
        EditText etFamilyMembers;

        // Pet Experience
        SwitchMaterial switchOwnedPetBefore;
        EditText etPreviousPetType;
        AutoCompleteTextView spinnerExperienceLevel;
        SwitchMaterial switchHasCurrentPets;

        // Home Environment
        SwitchMaterial switchEnoughSpace, switchPetFriendly;

        // Payment
        ImageView ivQrCode;
        TextView tvQrValue;
        MaterialButton btnPayNow;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            // Front side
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

            // Back side
            backLayout = itemView.findViewById(R.id.backLayout);

            // Personal Information
            etAdopterName = itemView.findViewById(R.id.etAdopterName);
            etAdopterAge = itemView.findViewById(R.id.etAdopterAge);
            spinnerGender = itemView.findViewById(R.id.spinnerGender);
            etAdopterPhone = itemView.findViewById(R.id.etAdopterPhone);
            etAdopterEmail = itemView.findViewById(R.id.etAdopterEmail);

            // Address
            etAddressLine1 = itemView.findViewById(R.id.etAddressLine1);
            etAddressLine2 = itemView.findViewById(R.id.etAddressLine2);
            etCity = itemView.findViewById(R.id.etCity);
            etState = itemView.findViewById(R.id.etState);
            etPincode = itemView.findViewById(R.id.etPincode);

            // Occupation & Lifestyle
            spinnerOccupation = itemView.findViewById(R.id.spinnerOccupation);
            spinnerWorkSchedule = itemView.findViewById(R.id.spinnerWorkSchedule);
            spinnerHouseholdType = itemView.findViewById(R.id.spinnerHouseholdType);
            switchLivesAlone = itemView.findViewById(R.id.switchLivesAlone);
            etFamilyMembers = itemView.findViewById(R.id.etFamilyMembers);

            // Pet Experience
            switchOwnedPetBefore = itemView.findViewById(R.id.switchOwnedPetBefore);
            etPreviousPetType = itemView.findViewById(R.id.etPreviousPetType);
            spinnerExperienceLevel = itemView.findViewById(R.id.spinnerExperienceLevel);
            switchHasCurrentPets = itemView.findViewById(R.id.switchHasCurrentPets);

            // Home Environment
            switchEnoughSpace = itemView.findViewById(R.id.switchEnoughSpace);
            switchPetFriendly = itemView.findViewById(R.id.switchPetFriendly);

            // Payment
            ivQrCode = itemView.findViewById(R.id.ivQrCode);
            tvQrValue = itemView.findViewById(R.id.tvQrValue);
            btnPayNow = itemView.findViewById(R.id.btnPayNow);
        }
    }
}

