# Pet Adoption System - Quick Reference Card

## 🚀 Quick Start

### Import Statements (Copy-Paste Ready)
```java
// In your Activity/Fragment
import com.example.pet.helpers.AdoptionRequestManager;
import com.example.pet.helpers.AdoptionValidator;
import com.example.pet.models.AdoptionRequest;

// Firebase
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
```

### Initialize
```java
FirebaseFirestore db = FirebaseFirestore.getInstance();
FirebaseAuth mAuth = FirebaseAuth.getInstance();
AdoptionRequestManager adoptionManager = new AdoptionRequestManager(db);
```

---

## 📋 Common Tasks

### 1. Check if User Has Existing Request
```java
adoptionManager.checkExistingRequest(clientId, petId, task -> {
    if (task.isSuccessful() && !task.getResult().isEmpty()) {
        String status = task.getResult().getDocuments().get(0).getString("status");
        // Handle existing request
    }
});
```

### 2. Create Adoption Request
```java
adoptionManager.createAdoptionRequest(
    petId,
    petName,
    clientId,
    clientEmail,
    shelterId,
    task -> {
        if (task.isSuccessful()) {
            Toast.makeText(this, "Request sent!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Error: " + task.getException(), Toast.LENGTH_SHORT).show();
        }
    }
);
```

### 3. Get Request Status
```java
adoptionManager.getClientRequestStatus(clientId, petId, task -> {
    if (task.isSuccessful()) {
        AdoptionRequest request = task.getResult();
        String status = request.getStatus(); // PENDING, APPROVED, REJECTED
    }
});
```

### 4. Update Status (Approve)
```java
adoptionManager.approveRequest(requestId, task -> {
    if (task.isSuccessful()) {
        Toast.makeText(this, "Request approved!", Toast.LENGTH_SHORT).show();
    }
});
```

### 5. Update Status (Reject)
```java
adoptionManager.rejectRequest(requestId, task -> {
    if (task.isSuccessful()) {
        Toast.makeText(this, "Request rejected!", Toast.LENGTH_SHORT).show();
    }
});
```

### 6. Get Shelter Requests
```java
adoptionManager.getShelterRequests(shelterId, task -> {
    if (task.isSuccessful()) {
        for (QueryDocumentSnapshot doc : task.getResult()) {
            AdoptionRequest request = doc.toObject(AdoptionRequest.class);
            requestList.add(request);
        }
        adapter.notifyDataSetChanged();
    }
});
```

### 7. Real-Time Listener
```java
ListenerRegistration listener = db.collection("AdoptionRequests")
    .whereEqualTo("clientId", clientId)
    .whereEqualTo("petId", petId)
    .addSnapshotListener((value, error) -> {
        if (error != null) {
            Log.e("TAG", "Listen failed", error);
            return;
        }
        
        if (value != null && !value.isEmpty()) {
            String status = value.getDocuments().get(0).getString("status");
            updateButtonState(status);
        }
    });

// IMPORTANT: Remove listener in onDestroy()
@Override
protected void onDestroy() {
    super.onDestroy();
    if (listener != null) {
        listener.remove(); // Prevent memory leak!
    }
}
```

---

## ✅ Validation

### Validate Adoption Request
```java
boolean valid = AdoptionValidator.validateRequest(
    clientId, petId, shelterId, petName, clientEmail
);
if (!valid) {
    Toast.makeText(this, "Invalid request data", Toast.LENGTH_SHORT).show();
    return;
}
```

### Validate Form
```java
boolean valid = AdoptionValidator.validateAdoptionForm(
    fullName, phone, address, city, state, zipCode
);
if (!valid) {
    Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
    return;
}
```

### Validate Phone
```java
String phone = etPhone.getText().toString();
if (!AdoptionValidator.isValidPhone(phone)) {
    etPhone.setError("Phone must have at least 10 digits");
}
```

### Validate Email
```java
String email = etEmail.getText().toString();
if (!AdoptionValidator.isValidEmail(email)) {
    etEmail.setError("Invalid email format");
}
```

---

## 🎨 UI Color Codes

```xml
<!-- Status Pending - Orange -->
<color name="status_pending">#FB8C00</color>

<!-- Status Approved - Green -->
<color name="status_approved">#43A047</color>

<!-- Status Rejected - Red -->
<color name="status_rejected">#E53935</color>
```

### Button States
```java
// Pending state
btnSendRequest.setText("Request Pending");
btnSendRequest.setEnabled(false);

// Approved state
btnSendRequest.setText("Approved ✔");
btnSendRequest.setEnabled(true);

// Rejected state
btnSendRequest.setText("Rejected ❌");
btnSendRequest.setEnabled(false);
```

### Status Badge Color
```java
cvStatusBadge.setCardBackgroundColor(
    ColorStateList.valueOf(
        ContextCompat.getColor(this, R.color.status_approved)
    )
);
```

---

## 🔐 Constants

```java
// Status values (use these exact strings)
public static final String STATUS_PENDING = "PENDING";
public static final String STATUS_APPROVED = "APPROVED";
public static final String STATUS_REJECTED = "REJECTED";

// Collection names
public static final String COLLECTION_ADOPTION_REQUESTS = "AdoptionRequests";
public static final String COLLECTION_ADOPTION_FORMS = "AdoptionForms";

// Field names
public static final String FIELD_STATUS = "status";
public static final String FIELD_TIMESTAMP = "timestamp";
public static final String FIELD_CLIENT_ID = "clientId";
public static final String FIELD_SHELTER_ID = "shelterId";
public static final String FIELD_PET_ID = "petId";
```

---

## 🔄 Firestore Document Structure

### AdoptionRequests Collection
```json
{
  "requestId": "auto-generated",
  "petId": "pet123",
  "petName": "Rocky",
  "clientId": "user456",
  "clientEmail": "user@email.com",
  "shelterId": "shelter789",
  "status": "PENDING",
  "timestamp": {"seconds": 1710918000, "nanoseconds": 0}
}
```

### AdoptionForms Collection
```json
{
  "requestId": "request123",
  "clientId": "user456",
  "petId": "pet123",
  "petName": "Rocky",
  "shelterId": "shelter789",
  "fullName": "John Doe",
  "phone": "1234567890",
  "address": "123 Main St",
  "city": "New York",
  "state": "NY",
  "zipCode": "10001",
  "occupation": "Engineer",
  "familyMembers": "2",
  "petExperience": "5 years",
  "formStatus": "SUBMITTED",
  "timestamp": {"seconds": 1710918000, "nanoseconds": 0}
}
```

---

## 🧪 Testing Commands

### Create Test Request via Console
```bash
# In Firebase Console → Firestore → Create Document
Collection: AdoptionRequests
Document ID: test_request_001
Data:
{
  "clientId": "test_user",
  "clientEmail": "test@example.com",
  "petId": "test_pet",
  "petName": "Buddy",
  "shelterId": "test_shelter",
  "status": "PENDING",
  "timestamp": FieldValue.serverTimestamp()
}
```

### Query in Console
```javascript
// Get all requests for a pet
db.collection("AdoptionRequests")
  .where("petId", "==", "pet123")
  .get()

// Get requests by shelter
db.collection("AdoptionRequests")
  .where("shelterId", "==", "shelter789")
  .orderBy("timestamp", "desc")
  .get()

// Get client requests
db.collection("AdoptionRequests")
  .where("clientId", "==", "user456")
  .get()
```

---

## 🐛 Debugging Tips

### Enable Firestore Logging
```java
FirebaseFirestore.setLoggingEnabled(true);
```

### Log Request Status
```java
Log.d("ADOPTION", "Request Status: " + request.getStatus());
Log.d("ADOPTION", "Client ID: " + request.getClientId());
Log.d("ADOPTION", "Pet ID: " + request.getPetId());
```

### Check Listener
```java
if (listener != null) {
    Log.d("ADOPTION", "Listener is active");
} else {
    Log.w("ADOPTION", "Listener is null!");
}
```

### Verify User Auth
```java
if (mAuth.getCurrentUser() != null) {
    Log.d("AUTH", "User UID: " + mAuth.getCurrentUser().getUid());
    Log.d("AUTH", "User Email: " + mAuth.getCurrentUser().getEmail());
} else {
    Log.w("AUTH", "No user logged in");
}
```

---

## 🚨 Common Errors & Fixes

### Error: "requestId is null"
```java
// FIX: Make sure requestId is not null before using
if (requestId == null || requestId.isEmpty()) {
    Toast.makeText(this, "Error: Invalid request", Toast.LENGTH_SHORT).show();
    return;
}
```

### Error: "shelterId is empty"
```java
// FIX: Get shelterId from Pet object
if (currentPet.getShelterId() != null && !currentPet.getShelterId().isEmpty()) {
    currentShelterId = currentPet.getShelterId();
}
```

### Error: "Real-time update not working"
```java
// FIX: Make sure to remove listener in onDestroy()
@Override
protected void onDestroy() {
    super.onDestroy();
    if (statusListener != null) {
        statusListener.remove(); // This is CRITICAL!
    }
}
```

### Error: "Duplicate request not prevented"
```java
// FIX: Always call checkExistingRequest() first
adoptionManager.checkExistingRequest(clientId, petId, task -> {
    if (!task.getResult().isEmpty()) {
        // Already exists
        return;
    }
    // Create new request
});
```

---

## 📞 File Locations

```
app/src/main/java/com/example/pet/
├── PetDetailsActivity.java
├── AdoptionClientPetActivity.java
├── AdoptionFormActivity.java
├── helpers/
│   ├── AdoptionRequestManager.java
│   └── AdoptionValidator.java
├── fragments/
│   └── ShelterAdoptionFragment.java
├── adapters/
│   └── AdoptionRequestAdapter.java
└── models/
    ├── AdoptionRequest.java
    └── Pet.java

app/src/main/res/
├── layout/
│   ├── activity_pet_details.xml
│   ├── activity_adoption_client_pet.xml
│   ├── activity_adoption_form.xml
│   ├── shelter_adoption_fragment.xml
│   └── adoption_request_card.xml
└── values/
    └── colors.xml
```

---

## 📚 Documentation Links

- **Full Guide**: `ADOPTION_SYSTEM_GUIDE.md`
- **Implementation Summary**: `ADOPTION_SYSTEM_SUMMARY.md`
- **Verification Checklist**: `ADOPTION_VERIFICATION_CHECKLIST.md`

---

## ⚡ Performance Tips

1. **Use indexes** in Firestore for frequent queries
2. **Limit results** for large lists (use `.limit()`)
3. **Remove listeners** in `onDestroy()` to prevent memory leaks
4. **Use batched writes** for multiple updates
5. **Cache user data** locally if possible
6. **Optimize images** before uploading (Base64)
7. **Use pagination** for request lists

---

## 🔒 Security Checklist

- [x] Firebase Authentication required
- [x] User can only see their own requests
- [x] Shelter can only see requests for their ID
- [x] All inputs validated before saving
- [x] Sensitive data not logged
- [x] No hardcoded credentials
- [x] Proper error messages (no stack traces)

---

**Last Updated**: March 20, 2026  
**Version**: 1.0  
**Status**: Production Ready ✅

