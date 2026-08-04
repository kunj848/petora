# 🔍 FIRESTORE ADOPTION FLOW - CODE REFERENCE GUIDE

## Quick Code Lookup

---

## 1️⃣ PET ADAPTER - CARD CLICK LISTENER

**File:** `PetAdapter.java`  
**Location:** `onBindViewHolder()` method  

```java
// ✅ ENTIRE CARD CLICK LISTENER
holder.itemView.setOnClickListener(v -> {
    if (pet == null || pet.getPetId() == null) {
        Log.e(TAG, "Pet or petId is null");
        Toast.makeText(context, "Error: Pet information incomplete", 
            Toast.LENGTH_SHORT).show();
        return;
    }

    Log.d(TAG, "Pet card clicked: " + pet.getName());
    openPetDetailsActivity(pet);
});
```

---

## 2️⃣ OPEN DETAILS ACTIVITY

**File:** `PetAdapter.java`  
**New Method:** `openPetDetailsActivity()`  

```java
private void openPetDetailsActivity(PetModel pet) {
    try {
        // ✅ Validate petId
        if (pet == null || pet.getPetId() == null || pet.getPetId().isEmpty()) {
            Log.e(TAG, "Pet ID is missing");
            Toast.makeText(context, "Error: Invalid pet ID", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(context, DharaClientAdoptionActivity.class);
        
        // ✅ Pass ONLY petId - Activity will fetch from Firestore
        intent.putExtra("petId", pet.getPetId());
        
        Log.d(TAG, "Opening pet details for petId: " + pet.getPetId());
        context.startActivity(intent);
        
    } catch (Exception e) {
        Log.e(TAG, "Error opening pet details activity", e);
        Toast.makeText(context, "Error opening pet details", Toast.LENGTH_SHORT).show();
    }
}
```

---

## 3️⃣ RECEIVE PETID IN ACTIVITY

**File:** `DharaClientAdoptionActivity.java`  
**Method:** `getPetIdFromIntent()`  

```java
private void getPetIdFromIntent() {
    try {
        Intent intent = getIntent();
        petId = intent.getStringExtra("petId");

        // ✅ CRASH PREVENTION: Validate petId
        if (petId == null || petId.isEmpty()) {
            Log.e(TAG, "Pet ID is missing or empty");
            Toast.makeText(this, "Error: Pet ID not provided", Toast.LENGTH_SHORT).show();
            showLoadingState(false);
            finish();
            return;
        }

        Log.d(TAG, "Fetching pet data from Firestore for petId: " + petId);

        // ✅ Fetch from Firestore
        fetchPetFromFirestore(petId);

    } catch (Exception e) {
        Log.e(TAG, "Error getting petId from intent", e);
        Toast.makeText(this, "Error retrieving pet information", Toast.LENGTH_SHORT).show();
        showLoadingState(false);
        finish();
    }
}
```

---

## 4️⃣ FETCH FROM FIRESTORE

**File:** `DharaClientAdoptionActivity.java`  
**Method:** `fetchPetFromFirestore(String petId)`  

```java
private void fetchPetFromFirestore(String petId) {
    db.collection("Pets")
            .document(petId)
            .get()
            .addOnSuccessListener(documentSnapshot -> {
                try {
                    // ✅ CRASH PREVENTION: Check if document exists
                    if (!documentSnapshot.exists()) {
                        Log.e(TAG, "Pet document not found: " + petId);
                        Toast.makeText(DharaClientAdoptionActivity.this,
                                "Error: Pet not found", Toast.LENGTH_SHORT).show();
                        showLoadingState(false);
                        finish();
                        return;
                    }

                    // ✅ Convert Firestore document to PetModel
                    petData = documentSnapshot.toObject(PetModel.class);

                    if (petData == null) {
                        Log.e(TAG, "Failed to parse pet data");
                        Toast.makeText(DharaClientAdoptionActivity.this,
                                "Error: Invalid pet data", Toast.LENGTH_SHORT).show();
                        showLoadingState(false);
                        finish();
                        return;
                    }

                    Log.d(TAG, "Pet data fetched successfully: " + petData.getName());

                    // ✅ Display pet information
                    displayPetInformation();

                } catch (Exception e) {
                    Log.e(TAG, "Error processing pet data", e);
                    Toast.makeText(DharaClientAdoptionActivity.this,
                            "Error loading pet data: " + e.getMessage(), 
                            Toast.LENGTH_SHORT).show();
                    showLoadingState(false);
                }
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Firestore fetch failed", e);
                Toast.makeText(DharaClientAdoptionActivity.this,
                        "Failed to load pet data: " + e.getMessage(), 
                        Toast.LENGTH_SHORT).show();
                showLoadingState(false);
            });
}
```

---

## 5️⃣ DISPLAY PET INFORMATION

**File:** `DharaClientAdoptionActivity.java`  
**Method:** `displayPetInformation()`  

```java
private void displayPetInformation() {
    try {
        // ✅ CRASH PREVENTION: Null-safe text setting
        tvPetName.setText(petData.getName() != null ? petData.getName() : "Unknown Pet");
        tvPetBreed.setText(petData.getBreed() != null ? petData.getBreed() : "Unknown Breed");
        tvPetLocation.setText(petData.getLocation() != null ? petData.getLocation() : "Not specified");
        tvPetAge.setText(petData.getAge() != null ? petData.getAge() + " yrs" : "N/A");
        tvPetGender.setText(petData.getGender() != null ? petData.getGender() : "Unknown");
        tvPetType.setText(petData.getType() != null ? petData.getType() : "Unknown");
        tvPetDescription.setText(petData.getDescription() != null ? petData.getDescription() : "No description available");
        tvShelterName.setText(petData.getShelterName() != null ? petData.getShelterName() : "Shelter");
        tvShelterEmail.setText(petData.getShelterEmail() != null ? petData.getShelterEmail() : "Not provided");

        // ✅ Format Fees with Currency Symbol
        if (petData.getFees() != null && !petData.getFees().isEmpty()) {
            tvPetFees.setText(petData.getFormattedFees());
        } else {
            tvPetFees.setText("₹0");
        }

        // ✅ Load Pet Image
        loadPetImage();

        // ✅ Hide loading state
        showLoadingState(false);

    } catch (Exception e) {
        Log.e(TAG, "Error displaying pet information", e);
        Toast.makeText(this, "Error displaying information", Toast.LENGTH_SHORT).show();
        showLoadingState(false);
    }
}
```

---

## 6️⃣ LOADING STATE MANAGEMENT

**File:** `DharaClientAdoptionActivity.java`  
**Method:** `showLoadingState(boolean isLoading)`  

```java
private void showLoadingState(boolean isLoading) {
    if (isLoading) {
        progressBar.setVisibility(View.VISIBLE);
        contentLayout.setVisibility(View.GONE);
        btnSendRequest.setEnabled(false);
    } else {
        progressBar.setVisibility(View.GONE);
        contentLayout.setVisibility(View.VISIBLE);
        btnSendRequest.setEnabled(true);
    }
}
```

---

## 7️⃣ LAYOUT UPDATE

**File:** `dhara_client_adoption.xml`  

```xml
<!-- Add ID to NestedScrollView -->
<androidx.core.widget.NestedScrollView
    android:id="@+id/contentLayout"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    app:layout_behavior="@string/appbar_scrolling_view_behavior">
    <!-- Content inside -->
</androidx.core.widget.NestedScrollView>
```

---

## 🔄 COMPLETE FLOW (Line by Line)

```
1. User clicks pet card
   → holder.itemView.setOnClickListener() triggers
   → Validates pet.getPetId() != null
   → Calls openPetDetailsActivity(pet)

2. openPetDetailsActivity() executes
   → Creates Intent
   → intent.putExtra("petId", pet.getPetId())
   → context.startActivity(intent)

3. DharaClientAdoptionActivity.onCreate() runs
   → Calls initializeUI()
   → Calls getPetIdFromIntent()
   → showLoadingState(true)

4. getPetIdFromIntent() executes
   → Gets petId from intent.getStringExtra("petId")
   → Validates petId != null && !isEmpty()
   → Calls fetchPetFromFirestore(petId)

5. fetchPetFromFirestore(petId) starts
   → Calls db.collection("Pets").document(petId).get()
   → Async Firestore query

6. Firestore responds
   → addOnSuccessListener callback
   → Checks documentSnapshot.exists()
   → Converts to PetModel
   → Calls displayPetInformation()

7. displayPetInformation() executes
   → Sets all TextViews with pet data
   → Null-safe: field != null ? field : "Unknown"
   → Calls loadPetImage()
   → Calls showLoadingState(false)

8. showLoadingState(false)
   → Hides progressBar
   → Shows contentLayout
   → User sees pet details ✅
```

---

## 🎯 KEY VALIDATION CHECKS

```java
// CHECK 1: petId from Intent
if (petId == null || petId.isEmpty()) {
    Toast.makeText(this, "Error: Pet ID not provided", Toast.LENGTH_SHORT).show();
    finish();
    return;
}

// CHECK 2: Document exists
if (!documentSnapshot.exists()) {
    Toast.makeText(this, "Error: Pet not found", Toast.LENGTH_SHORT).show();
    finish();
    return;
}

// CHECK 3: PetModel conversion
if (petData == null) {
    Toast.makeText(this, "Error: Invalid pet data", Toast.LENGTH_SHORT).show();
    finish();
    return;
}

// CHECK 4: Field null-safety
tvPetName.setText(petData.getName() != null ? 
    petData.getName() : "Unknown");
```

---

## 🚨 ERROR HANDLING

```java
// Firestore Fetch Error
.addOnFailureListener(e -> {
    Log.e(TAG, "Firestore fetch failed", e);
    Toast.makeText(this, "Failed to load pet data: " + e.getMessage(), 
        Toast.LENGTH_SHORT).show();
    showLoadingState(false);
});

// General Exception
catch (Exception e) {
    Log.e(TAG, "Error: " + e.getMessage(), e);
    Toast.makeText(this, "Unexpected error occurred", Toast.LENGTH_SHORT).show();
    showLoadingState(false);
}
```

---

## 📊 FIRESTORE QUERY

```java
// Query Structure
db.collection("Pets")           // Collection name
    .document(petId)            // Document ID (petId)
    .get()                      // Async fetch

// Expected Result
DocumentSnapshot with fields:
- petId
- name
- breed
- gender
- age
- fees
- imageUrl
- location
- type
- description
- shelterName
- shelterEmail

// Conversion
PetModel petData = documentSnapshot.toObject(PetModel.class);
```

---

## 💡 BEST PRACTICES IMPLEMENTED

✅ **Async Operations**
- Firestore calls in callbacks
- Non-blocking UI thread
- Proper error handling

✅ **Null Safety**
- Every field checked
- Defaults provided
- No NullPointerException

✅ **Logging**
- Debug logs for flow
- Error logs for issues
- TAG prefix for filtering

✅ **User Feedback**
- Loading indicator
- Success/error toasts
- Clear messages

✅ **Resource Management**
- Activity cleanup on error
- Proper finish() calls
- State management

---

## 🔗 FILE REFERENCES

| File | Method | Purpose |
|------|--------|---------|
| PetAdapter.java | openPetDetailsActivity() | Open activity with petId |
| DharaClientAdoptionActivity.java | getPetIdFromIntent() | Receive & validate petId |
| DharaClientAdoptionActivity.java | fetchPetFromFirestore() | Firestore async query |
| DharaClientAdoptionActivity.java | displayPetInformation() | UI binding |
| DharaClientAdoptionActivity.java | showLoadingState() | Loading indicator |
| dhara_client_adoption.xml | NestedScrollView | Main content view |

---

**Version:** 2.0 - Firestore-Driven  
**Last Updated:** March 22, 2026  
**Status:** ✅ Production Ready

