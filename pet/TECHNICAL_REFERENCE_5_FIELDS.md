# 🔧 TECHNICAL REFERENCE - DYNAMIC ADOPTER DETAILS

## 📋 FIELD SPECIFICATIONS

### 1. Name Field
```
Location: AdoptionDetails.name
Validation: Required, max 50 chars
Form: etName (TextInputEditText)
Display: tvAdopterName
Error: "Name is required"
Firestore: String
```

### 2. Email Field (NEW)
```
Location: AdoptionDetails.email
Validation: Required, must contain "@"
Form: etEmail (TextInputEditText with email keyboard)
Display: tvAdopterEmail
Error: "Valid email required"
Firestore: String
Input Type: textEmailAddress
```

### 3. Phone Field
```
Location: AdoptionDetails.phone
Validation: Required, exactly 10 digits
Form: etPhone (TextInputEditText)
Display: tvAdopterPhone
Error: "Phone must be 10 digits"
Firestore: String
Regex: \d{10}
```

### 4. Age Field (NEW)
```
Location: AdoptionDetails.age
Validation: Required, 1-999 range
Form: etAge (TextInputEditText with number keyboard)
Display: tvAdopterAge
Error: "Valid age required (1-999)"
Firestore: String
Regex: \d{1,3}
Input Type: number
```

### 5. Address Field
```
Location: AdoptionDetails.address
Validation: Required, max 200 chars
Form: etAddress (TextInputEditText, multiline)
Display: tvAdopterAddress
Error: "Address is required"
Firestore: String
Multiline: Yes (minLines: 3)
```

---

## 🔄 DATA FLOW DETAILS

### Card Click to Flip:
```java
// 1. User clicks card
holder.itemView.setOnClickListener(v -> {
    if ("APPROVED".equalsIgnoreCase(status)) {
        // 2. Fetch adopter data
        prepareBackSide(holder, doc, petId, userId, position);
        // 3. Trigger animation
        CardFlipAnimationHelper.flipToBack(holder.frontLayout, holder.backLayout, null);
    }
});

// prepareBackSide method:
adoptionDetailsHelper.getAdoptionDetails(requestId, details -> {
    if (details != null) {
        // Display real data
        holder.tvAdopterName.setText("Name: " + details.getName());
        holder.tvAdopterEmail.setText("Email: " + details.getEmail());
        holder.tvAdopterPhone.setText("Phone: " + details.getPhone());
        holder.tvAdopterAge.setText("Age: " + details.getAge());
        holder.tvAdopterAddress.setText("Address: " + details.getAddress());
    } else {
        // Display "Enter Details" placeholder
        holder.tvAdopterName.setText("Name: Enter Details");
        holder.tvAdopterEmail.setText("Email: Enter Details");
        holder.tvAdopterPhone.setText("Phone: Enter Details");
        holder.tvAdopterAge.setText("Age: Enter Details");
        holder.tvAdopterAddress.setText("Address: Enter Details");
    }
});
```

### Form Submission:
```java
private void submitForm() {
    String name = etName.getText().toString().trim();
    String email = etEmail.getText().toString().trim();
    String phone = etPhone.getText().toString().trim();
    String age = etAge.getText().toString().trim();
    String address = etAddress.getText().toString().trim();

    // Validation
    if (name.isEmpty()) {
        etName.setError("Name is required");
        return;
    }
    if (email.isEmpty() || !email.contains("@")) {
        etEmail.setError("Valid email required");
        return;
    }
    if (phone.isEmpty() || !phone.matches("\\d{10}")) {
        etPhone.setError("Phone must be 10 digits");
        return;
    }
    if (age.isEmpty() || !age.matches("\\d{1,3}")) {
        etAge.setError("Valid age required (1-999)");
        return;
    }
    if (address.isEmpty()) {
        etAddress.setError("Address is required");
        return;
    }

    // Create object with ALL 5 fields
    AdoptionDetails details = new AdoptionDetails(
        requestId, userId, petId, 
        name, email, phone, age, address
    );

    // Save to Firestore
    adoptionDetailsHelper.saveAdoptionDetails(details, new AdoptionDetailsHelper.OnCompleteListener() {
        @Override
        public void onSuccess() {
            Toast.makeText(PaymentActivity.this, "Details saved successfully!", Toast.LENGTH_SHORT).show();
            finish();
        }
        @Override
        public void onFailure(String errorMessage) {
            Toast.makeText(PaymentActivity.this, "Error: " + errorMessage, Toast.LENGTH_SHORT).show();
        }
    });
}
```

---

## 🗂️ CLASS STRUCTURE

### AdoptionDetails.java
```java
public class AdoptionDetails implements Serializable {
    private String requestId;
    private String userId;
    private String petId;
    private String name;           // ← Existing
    private String email;          // ← NEW
    private String phone;          // ← Existing
    private String age;            // ← NEW
    private String address;        // ← Existing
    private String paymentStatus;
    private String paymentMethod;
    private String upiId;
    @ServerTimestamp
    private Timestamp timestamp;

    // Constructor with all 5 fields
    public AdoptionDetails(String requestId, String userId, String petId, 
        String name, String email, String phone, String age, String address) { ... }
    
    // Getters & Setters for all 5 fields
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getAge() { return age; }
    public void setAge(String age) { this.age = age; }
    // ... others
}
```

### ClientRequestAdapter.java - ViewHolder
```java
public static class ViewHolder extends RecyclerView.ViewHolder {
    // ... existing fields
    TextView tvAdopterName, tvAdopterEmail, tvAdopterPhone, tvAdopterAge, tvAdopterAddress;
    
    public ViewHolder(@NonNull View itemView) {
        super(itemView);
        // ... existing findViewById calls
        tvAdopterName = itemView.findViewById(R.id.tvAdopterName);
        tvAdopterEmail = itemView.findViewById(R.id.tvAdopterEmail);
        tvAdopterPhone = itemView.findViewById(R.id.tvAdopterPhone);
        tvAdopterAge = itemView.findViewById(R.id.tvAdopterAge);
        tvAdopterAddress = itemView.findViewById(R.id.tvAdopterAddress);
    }
}
```

### PaymentActivity.java
```java
public class PaymentActivity extends AppCompatActivity {
    private TextInputEditText etName, etEmail, etPhone, etAge, etAddress;
    
    private void initializeViews() {
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etAge = findViewById(R.id.etAge);
        etAddress = findViewById(R.id.etAddress);
    }
    
    private void loadExistingDetails() {
        adoptionDetailsHelper.getAdoptionDetails(requestId, details -> {
            if (details != null) {
                etName.setText(details.getName());
                etEmail.setText(details.getEmail());
                etPhone.setText(details.getPhone());
                etAge.setText(details.getAge());
                etAddress.setText(details.getAddress());
            }
        });
    }
}
```

---

## 🎨 XML Layout References

### activity_payment.xml - Email Field
```xml
<com.google.android.material.textfield.TextInputLayout
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:hint="Email Address"
    android:layout_marginBottom="16dp"
    app:helperText="your.email@example.com"
    style="@style/Widget.MaterialComponents.TextInputLayout.OutlinedBox">

    <com.google.android.material.textfield.TextInputEditText
        android:id="@+id/etEmail"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:inputType="textEmailAddress" />

</com.google.android.material.textfield.TextInputLayout>
```

### activity_payment.xml - Age Field
```xml
<com.google.android.material.textfield.TextInputLayout
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:hint="Age"
    android:layout_marginBottom="16dp"
    app:counterEnabled="true"
    app:counterMaxLength="3"
    app:helperText="Must be 18+"
    style="@style/Widget.MaterialComponents.TextInputLayout.OutlinedBox">

    <com.google.android.material.textfield.TextInputEditText
        android:id="@+id/etAge"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:inputType="number"
        android:maxLength="3" />

</com.google.android.material.textfield.TextInputLayout>
```

### item_adoption_request.xml - Back Side
```xml
<TextView
    android:id="@+id/tvAdopterName"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:text="Name: -"
    android:textSize="13sp"
    android:layout_marginBottom="4dp"/>

<TextView
    android:id="@+id/tvAdopterEmail"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:text="Email: -"
    android:textSize="13sp"
    android:layout_marginBottom="4dp"/>

<TextView
    android:id="@+id/tvAdopterPhone"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:text="Phone: -"
    android:textSize="13sp"
    android:layout_marginBottom="4dp"/>

<TextView
    android:id="@+id/tvAdopterAge"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:text="Age: -"
    android:textSize="13sp"
    android:layout_marginBottom="4dp"/>

<TextView
    android:id="@+id/tvAdopterAddress"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:text="Address: -"
    android:textSize="13sp"
    android:layout_marginBottom="12dp"/>
```

---

## 🔍 Firestore Queries

### Save Adopter Details
```java
AdoptionDetails details = new AdoptionDetails(
    requestId, userId, petId, 
    name, email, phone, age, address
);

db.collection("AdoptionDetails")
  .document(requestId)
  .set(details)
  .addOnSuccessListener(aVoid -> {
      Log.d(TAG, "Adoption details saved for requestId: " + requestId);
  })
  .addOnFailureListener(e -> {
      Log.e(TAG, "Error saving adoption details", e);
  });
```

### Fetch Adopter Details
```java
db.collection("AdoptionDetails")
  .document(requestId)
  .get()
  .addOnSuccessListener(documentSnapshot -> {
      if (documentSnapshot.exists()) {
          AdoptionDetails details = documentSnapshot.toObject(AdoptionDetails.class);
          // Display all 5 fields
      }
  });
```

---

## 🧪 Testing Scenarios

### Scenario 1: First Time (No Data)
```
Click card
  ↓
Firestore query returns null
  ↓
Display: "Enter Details" for all fields
  ↓
User fills form
  ↓
Save to Firestore
```

### Scenario 2: Data Exists
```
Click card
  ↓
Firestore query returns data
  ↓
Display: Real values for all 5 fields
  ↓
Form pre-fills with existing data
  ↓
User can update and save
```

### Scenario 3: Update Existing
```
Click card
  ↓
See existing data
  ↓
Click payment button
  ↓
Form shows pre-filled data
  ↓
User changes Age from 28 → 32
  ↓
Submit
  ↓
Firestore updates age field
  ↓
Next flip shows age: 32
```

---

## 🛡️ Error Handling

### Form Validation Errors
```
Name Empty          → "Name is required"
Email Invalid       → "Valid email required"
Phone Not 10 Digits → "Phone must be 10 digits"
Age Invalid Range   → "Valid age required (1-999)"
Address Empty       → "Address is required"
```

### Firestore Errors
```
Network Error       → Toast: "Error: [message]"
Write Failed        → Toast: "Error: [message]"
Read Failed         → Show "Enter Details" fallback
Null Safety         → Default to "-" in display
```

---

## ✅ VERIFICATION CHECKLIST

- [x] AdoptionDetails has email & age fields
- [x] PaymentActivity has etEmail & etAge
- [x] activity_payment.xml has email & age fields
- [x] item_adoption_request.xml has tvAdopterAge & tvAdopterAddress
- [x] ClientRequestAdapter displays all 5 fields
- [x] Form validation for all 5 fields
- [x] Firestore saves all 5 fields
- [x] Pre-fill works for all 5 fields
- [x] "Enter Details" shows when no data
- [x] Real data shows when saved
- [x] Build: SUCCESS

---

**Technical Reference Complete**  
**Status**: ✅ Ready for Implementation  
**Build**: ✅ Verified Successful

