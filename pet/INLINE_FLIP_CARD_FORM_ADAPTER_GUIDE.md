# 🎯 INLINE FLIP CARD ADOPTION FORM + PAYMENT - ADAPTER LOGIC

## 📋 IMPLEMENTATION OVERVIEW

This guide shows how to implement the inline adoption form + payment system inside the ClientRequestAdapter for the flip card.

---

## 🔧 ViewHolder Updates

Add these fields to your `ViewHolder` class in `ClientRequestAdapter.java`:

```java
public static class ViewHolder extends RecyclerView.ViewHolder {
    // ...existing views...
    
    // ✅ FORM FIELDS
    EditText etFullName, etEmail, etPhone, etAddress, etFamilySize;
    EditText etReason, etHoursAlone;
    Spinner spnLivingType;
    RadioButton rbExpYes, rbExpNo, rbPetsYes, rbPetsNo;
    RadioButton rbQrPayment, rbCardPayment;
    
    // ✅ CARD FIELDS
    FrameLayout cardFieldsContainer;
    EditText etCardNumber, etExpiry, etCVV;
    Button btnPayNow;
    
    // ✅ STATE
    private String currentPaymentMethod = "QR";
    private String currentRequestId;
    private String currentPetId;
    private double currentFees;

    public ViewHolder(@NonNull View itemView) {
        super(itemView);
        // ...existing code...
        
        // ✅ Initialize form fields
        etFullName = itemView.findViewById(R.id.etFullName);
        etEmail = itemView.findViewById(R.id.etEmail);
        etPhone = itemView.findViewById(R.id.etPhone);
        etAddress = itemView.findViewById(R.id.etAddress);
        etFamilySize = itemView.findViewById(R.id.etFamilySize);
        etReason = itemView.findViewById(R.id.etReason);
        etHoursAlone = itemView.findViewById(R.id.etHoursAlone);
        spnLivingType = itemView.findViewById(R.id.spnLivingType);
        
        rbExpYes = itemView.findViewById(R.id.rbExpYes);
        rbExpNo = itemView.findViewById(R.id.rbExpNo);
        rbPetsYes = itemView.findViewById(R.id.rbPetsYes);
        rbPetsNo = itemView.findViewById(R.id.rbPetsNo);
        rbQrPayment = itemView.findViewById(R.id.rbQrPayment);
        rbCardPayment = itemView.findViewById(R.id.rbCardPayment);
        
        cardFieldsContainer = itemView.findViewById(R.id.cardFieldsContainer);
        etCardNumber = itemView.findViewById(R.id.etCardNumber);
        etExpiry = itemView.findViewById(R.id.etExpiry);
        etCVV = itemView.findViewById(R.id.etCVV);
        btnPayNow = itemView.findViewById(R.id.btnPayNow);
        
        // ✅ Setup spinners
        setupSpinners();
        
        // ✅ Setup listeners
        setupFormListeners();
    }
    
    /**
     * ✅ Setup spinner adapter
     */
    private void setupSpinners() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                itemView.getContext(), 
                R.array.living_types, 
                android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnLivingType.setAdapter(adapter);
    }
    
    /**
     * ✅ Setup form listeners
     */
    private void setupFormListeners() {
        // Payment method toggle
        rbQrPayment.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                currentPaymentMethod = "QR";
                cardFieldsContainer.setVisibility(View.GONE);
            }
        });
        
        rbCardPayment.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                currentPaymentMethod = "CARD";
                cardFieldsContainer.setVisibility(View.VISIBLE);
            }
        });
        
        // Pay Now button
        btnPayNow.setOnClickListener(v -> {
            // Will be handled in adapter
        });
    }
}
```

---

## 🔥 onBindViewHolder Logic

Add this to your `onBindViewHolder()` method:

```java
@Override
public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
    DocumentSnapshot doc = list.get(position);
    String requestId = doc.getId();
    String petId = doc.getString("petId");
    String petName = doc.getString("petName");
    
    // ✅ Store for later use
    holder.currentRequestId = requestId;
    holder.currentPetId = petId;
    
    // ...existing front side binding...
    
    // ✅ Setup Pay Now button
    holder.btnPayNow.setOnClickListener(v -> {
        if (validateFormFields(holder)) {
            processInlinePayment(holder, requestId, petId);
        }
    });
    
    // ✅ Fetch fees for Payment
    FirebaseFirestore.getInstance()
            .collection("Pets")
            .document(petId)
            .get()
            .addOnSuccessListener(petDoc -> {
                if (petDoc.exists()) {
                    Object feesObj = petDoc.get("fees");
                    holder.currentFees = feesObj != null ? 
                            ((Number) feesObj).doubleValue() : 0;
                    
                    // Generate QR with fees
                    generateQrCodeInline(holder, petId, holder.currentFees);
                }
            });
}

/**
 * ✅ Validate form fields
 */
private boolean validateFormFields(ViewHolder holder) {
    if (holder.etFullName.getText().toString().trim().isEmpty()) {
        holder.etFullName.setError("Required");
        return false;
    }
    
    if (!android.util.Patterns.EMAIL_ADDRESS.matcher(
            holder.etEmail.getText().toString()).matches()) {
        holder.etEmail.setError("Invalid email");
        return false;
    }
    
    if (holder.etPhone.getText().toString().trim().length() != 10) {
        holder.etPhone.setError("10 digits required");
        return false;
    }
    
    if (holder.etAddress.getText().toString().trim().isEmpty()) {
        holder.etAddress.setError("Required");
        return false;
    }
    
    if ("CARD".equals(holder.currentPaymentMethod)) {
        String cardNum = holder.etCardNumber.getText().toString()
                .replaceAll("\\s", "");
        if (cardNum.length() != 16) {
            holder.etCardNumber.setError("16 digits");
            return false;
        }
        
        if (holder.etCVV.getText().toString().trim().length() != 3) {
            holder.etCVV.setError("3 digits");
            return false;
        }
    }
    
    return true;
}

/**
 * ✅ Generate QR code inline
 */
private void generateQrCodeInline(ViewHolder holder, String petId, double fees) {
    try {
        String qrData = "PET_ID:" + petId + "|FEES:" + (int)fees;
        BarcodeEncoder encoder = new BarcodeEncoder();
        Bitmap qrBitmap = encoder.encodeBitmap(
                qrData,
                BarcodeFormat.QR_CODE,
                250,
                250
        );
        
        holder.ivQrCode.setImageBitmap(qrBitmap);
        holder.tvQrValue.setText("Amount: ₹" + (int)fees);
    } catch (WriterException e) {
        Log.e("ClientRequestAdapter", "Error generating QR: " + e.getMessage());
    }
}

/**
 * ✅ Process payment inline
 */
private void processInlinePayment(ViewHolder holder, String requestId, String petId) {
    // Collect form data
    Map<String, Object> paymentData = new HashMap<>();
    
    paymentData.put("fullName", holder.etFullName.getText().toString());
    paymentData.put("email", holder.etEmail.getText().toString());
    paymentData.put("phone", holder.etPhone.getText().toString());
    paymentData.put("address", holder.etAddress.getText().toString());
    paymentData.put("livingType", holder.spnLivingType.getSelectedItem().toString());
    paymentData.put("familySize", holder.etFamilySize.getText().toString());
    paymentData.put("experience", holder.rbExpYes.isChecked() ? "Yes" : "No");
    paymentData.put("reason", holder.etReason.getText().toString());
    paymentData.put("hoursAlone", holder.etHoursAlone.getText().toString());
    paymentData.put("otherPets", holder.rbPetsYes.isChecked() ? "Yes" : "No");
    
    paymentData.put("petId", petId);
    paymentData.put("petName", holder.tvPetName.getText().toString());
    paymentData.put("fees", holder.currentFees);
    paymentData.put("paymentMethod", holder.currentPaymentMethod);
    
    if ("CARD".equals(holder.currentPaymentMethod)) {
        String cardNum = holder.etCardNumber.getText().toString()
                .replaceAll("\\s", "");
        paymentData.put("cardLast4", cardNum.substring(cardNum.length() - 4));
    }
    
    paymentData.put("status", "Paid");
    paymentData.put("timestamp", System.currentTimeMillis());
    paymentData.put("userId", "guest_user");
    
    // ✅ Save to Firestore
    FirebaseFirestore db = FirebaseFirestore.getInstance();
    
    db.collection("form_payment")
            .add(paymentData)
            .addOnSuccessListener(doc -> {
                Log.d("ClientRequestAdapter", "✅ Payment saved");
                
                // ✅ Delete request
                db.collection("AdoptionRequests")
                        .document(requestId)
                        .delete()
                        .addOnSuccessListener(v -> {
                            Log.d("ClientRequestAdapter", "✅ Request deleted");
                            
                            // ✅ Show success
                            Toast.makeText(context, 
                                    "✅ Payment Successful!", 
                                    Toast.LENGTH_SHORT).show();
                            
                            // ✅ Update UI - can remove from list
                            // Refresh adapter if needed
                        })
                        .addOnFailureListener(e -> {
                            Log.e("ClientRequestAdapter", "Error deleting: " + e);
                            Toast.makeText(context, "Error: " + e.getMessage(), 
                                    Toast.LENGTH_SHORT).show();
                        });
            })
            .addOnFailureListener(e -> {
                Log.e("ClientRequestAdapter", "Error saving: " + e);
                Toast.makeText(context, "Error: " + e.getMessage(), 
                        Toast.LENGTH_SHORT).show();
            });
}
```

---

## ⚠️ IMPORTANT HANDLING

### State Management:
```java
// Use setIsRecyclable(false) to preserve form data during scroll
holder.setIsRecyclable(false);  // ✅ ADD IN onBindViewHolder
```

### Reset Form:
```java
// Clear form on rebind
holder.etFullName.setText("");
holder.etEmail.setText("");
// ... etc
```

---

## 🎯 KEY POINTS

✅ All form logic inside ViewHolder  
✅ Payment method toggle visibility  
✅ Inline validation  
✅ Direct Firestore save  
✅ No separate activity  
✅ No navigation needed  
✅ Smooth user experience  

---

**Status:** Ready for Integration

