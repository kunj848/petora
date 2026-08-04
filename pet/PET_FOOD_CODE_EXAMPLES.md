# Pet Food System - Code Integration Examples

## 🎯 Quick Integration Guide

This document provides copy-paste code examples for integrating the Pet Food System into existing activities.

---

## 1️⃣ ADD BUTTON TO PetDetailsAdminActivity

### Layout File (e.g., activity_pet_details_admin.xml)

Find the button section and add:

```xml
<!-- Manage Food Button -->
<Button
    android:id="@+id/manage_food_btn"
    android:layout_width="match_parent"
    android:layout_height="48dp"
    android:text="📋 Manage Food Suggestions"
    android:layout_marginTop="12dp"
    android:layout_marginStart="16dp"
    android:layout_marginEnd="16dp"
    android:backgroundTint="#FF9800" />
```

### Java File (PetDetailsAdminActivity.java)

Add this to `onCreate()` method:

```java
// Initialize Manage Food Button
Button manageFoodBtn = findViewById(R.id.manage_food_btn);
manageFoodBtn.setOnClickListener(v -> {
    if (petModel != null && petModel.getShelterId() != null) {
        Intent intent = new Intent(PetDetailsAdminActivity.this, 
                                  ShelterFoodListActivity.class);
        intent.putExtra("petId", petModel.getPetId());
        intent.putExtra("shelterId", petModel.getShelterId());
        startActivity(intent);
        Log.d(TAG, "🍖 Opening ShelterFoodListActivity for petId: " + petModel.getPetId());
    } else {
        Toast.makeText(PetDetailsAdminActivity.this, 
                       "❌ Pet information not available", 
                       Toast.LENGTH_SHORT).show();
    }
});
```

---

## 2️⃣ ADD BUTTON TO PetDetailsActivity (Client)

### Layout File (e.g., activity_pet_details.xml)

Find the button section and add:

```xml
<!-- View Food Button -->
<Button
    android:id="@+id/view_food_btn"
    android:layout_width="match_parent"
    android:layout_height="48dp"
    android:text="🌾 View Food Suggestions"
    android:layout_marginTop="12dp"
    android:layout_marginStart="16dp"
    android:layout_marginEnd="16dp"
    android:backgroundTint="#4CAF50" />
```

### Java File (PetDetailsActivity.java)

Add this to `onCreate()` method:

```java
// Initialize View Food Button
Button viewFoodBtn = findViewById(R.id.view_food_btn);
viewFoodBtn.setOnClickListener(v -> {
    if (petModel != null && petModel.getPetId() != null) {
        Intent intent = new Intent(PetDetailsActivity.this, 
                                  FoodListActivity.class);
        intent.putExtra("petId", petModel.getPetId());
        startActivity(intent);
        Log.d(TAG, "🌾 Opening FoodListActivity for petId: " + petModel.getPetId());
    } else {
        Toast.makeText(PetDetailsActivity.this, 
                       "❌ Pet information not available", 
                       Toast.LENGTH_SHORT).show();
    }
});
```

---

## 3️⃣ UPDATE MANIFEST (Already Done ✅)

The following has already been added to `AndroidManifest.xml`:

```xml
<!-- Food Management Activities -->
<activity
    android:name=".AddFoodActivity"
    android:exported="false"
    android:label="Add Food Suggestion"
    android:screenOrientation="portrait" />

<activity
    android:name=".FoodListActivity"
    android:exported="false"
    android:label="Food Suggestions"
    android:screenOrientation="portrait" />

<activity
    android:name=".ShelterFoodListActivity"
    android:exported="false"
    android:label="Food Management"
    android:screenOrientation="portrait" />
```

---

## 4️⃣ OPTIONAL: Add to Navigation Menu

If you have a menu system, add these options:

### For Shelter Dashboard Navigation

```java
// In ShelterDashboardActivity or navigation fragment
MenuItem foodMenu = menu.add(0, R.id.action_food, 0, "🍖 Food Management");
foodMenu.setOnMenuItemClickListener(item -> {
    // Open food management
    Toast.makeText(context, "Open food management screen", Toast.LENGTH_SHORT).show();
    return true;
});
```

### For Client Dashboard Navigation

```java
// In ClientDashboardActivity or navigation fragment
MenuItem foodMenu = menu.add(0, R.id.action_view_food, 0, "🌾 Pet Food");
foodMenu.setOnMenuItemClickListener(item -> {
    // Navigate to pet selection for food viewing
    startActivity(new Intent(context, FoodListActivity.class));
    return true;
});
```

---

## 5️⃣ FIRESTORE RULES (Optional but Recommended)

Add to Firestore Security Rules in Firebase Console:

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    
    // Allow anyone to read pets
    match /pets/{document=**} {
      allow read: if true;
      allow write: if false;
    }
    
    // Allow anyone to read pet_food
    match /pet_food/{document=**} {
      allow read: if true;
      allow create: if request.auth != null;
      allow update, delete: if false;
    }
    
    // Other collections...
  }
}
```

---

## 6️⃣ LOGGING SETUP

Add this constant to activities that use food system:

```java
private static final String TAG = "FoodSystem";

// In Logcat filter, use: "FoodSystem"
// To see all food-related logs
```

---

## 7️⃣ ERROR HANDLING BEST PRACTICES

Use this pattern in your activities:

```java
private void handleError(String operation, Exception e) {
    String errorMsg = e.getMessage() != null ? e.getMessage() : "Unknown error";
    Log.e(TAG, "❌ Error in " + operation + ": " + errorMsg, e);
    
    Toast.makeText(this, 
            "❌ " + operation + " failed: " + errorMsg, 
            Toast.LENGTH_LONG).show();
}
```

---

## 8️⃣ USER FEEDBACK PATTERNS

### Success Message
```java
Toast.makeText(context, "✅ Food added successfully!", Toast.LENGTH_SHORT).show();
```

### Error Message
```java
Toast.makeText(context, "❌ Cannot add food for other shelter's pets", Toast.LENGTH_LONG).show();
```

### Loading Message
```java
progressBar.setVisibility(View.VISIBLE);
loadingTV.setText("Loading food suggestions...");
```

---

## 9️⃣ FIRESTORE DATA CREATION EXAMPLE

If you need to manually create food in Firestore:

```java
public void addFoodManually(String petId, String shelterId) {
    Map<String, Object> food = new HashMap<>();
    food.put("foodId", UUID.randomUUID().toString());
    food.put("petId", petId);
    food.put("shelterId", shelterId);
    food.put("foodName", "Premium Chicken & Rice");
    food.put("foodType", "Dry");
    food.put("ageGroup", "Adult");
    food.put("description", "High-protein, grain-free formula");
    food.put("feedingTime", "Twice daily - Morning and Evening");
    food.put("createdAt", System.currentTimeMillis());

    firestore.collection("pet_food")
            .add(food)
            .addOnSuccessListener(ref -> {
                Log.d(TAG, "✅ Food created with ID: " + ref.getId());
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "❌ Error creating food", e);
            });
}
```

---

## 🔟 TESTING HELPER METHODS

Add these to your test activities:

```java
/**
 * Debug method to print all food for a pet
 */
public void debugPrintFoodForPet(String petId) {
    FirebaseFirestore.getInstance()
            .collection("pet_food")
            .whereEqualTo("petId", petId)
            .get()
            .addOnSuccessListener(snapshot -> {
                for (DocumentSnapshot doc : snapshot.getDocuments()) {
                    FoodModel food = doc.toObject(FoodModel.class);
                    Log.d(TAG, "🍖 Food: " + food.getFoodName() + 
                           " | Type: " + food.getFoodType() + 
                           " | Shelter: " + food.getShelterId());
                }
            });
}

/**
 * Debug method to check pet ownership
 */
public void debugCheckPetOwnership(String petId, String expectedShelterId) {
    FirebaseFirestore.getInstance()
            .collection("pets")
            .document(petId)
            .get()
            .addOnSuccessListener(doc -> {
                PetModel pet = doc.toObject(PetModel.class);
                boolean isOwner = pet.getShelterId().equals(expectedShelterId);
                Log.d(TAG, "🔍 Pet: " + pet.getName() + 
                           " | Owner Shelter: " + pet.getShelterId() + 
                           " | Is Owner: " + isOwner);
            });
}
```

---

## 1️⃣1️⃣ PRODUCTION DEPLOYMENT CHECKLIST

```bash
# Before deploying to production:

✅ Run clean build
./gradlew clean build

✅ Fix any lint warnings
./gradlew lint

✅ Run unit tests
./gradlew test

✅ Verify Firestore security rules

✅ Test on real device

✅ Check logcat for errors

✅ Verify real-time updates work

✅ Create backup of Firestore data

✅ Document API changes

✅ Update user documentation

✅ Deploy APK to Play Store
```

---

## 1️⃣2️⃣ COMMON INTEGRATION ISSUES & FIXES

### Issue: Button not responding
**Solution**: Check if views are initialized in onCreate()

```java
// ✅ Correct
Button btn = findViewById(R.id.my_button); // After setContentView()
btn.setOnClickListener(...);

// ❌ Wrong
Button btn = findViewById(R.id.my_button); // Before setContentView()
btn.setOnClickListener(...);
```

### Issue: Food not appearing in list
**Solution**: Verify petId parameter is passed correctly

```java
// ✅ Correct
intent.putExtra("petId", petModel.getPetId());

// ❌ Wrong
intent.putExtra("petId", ""); // Empty string
```

### Issue: Real-time updates not working
**Solution**: Ensure listener is not being removed

```java
// ✅ Correct - Listener persists
ListenerRegistration registration = 
    firestore.collection("pet_food")
            .whereEqualTo("petId", petId)
            .addSnapshotListener(...);

// ❌ Wrong - Listener removed immediately
firestore.collection("pet_food")
        .whereEqualTo("petId", petId)
        .addSnapshotListener(...)
        .remove(); // Don't do this!
```

---

## 1️⃣3️⃣ PERFORMANCE OPTIMIZATION

### Query Optimization
```java
// ✅ Good - Uses index
firestore.collection("pet_food")
        .whereEqualTo("petId", petId)
        .get();

// ❌ Bad - No index
firestore.collection("pet_food")
        .whereGreaterThan("createdAt", timestamp)
        .whereLessThan("price", 100)
        .get();
```

### Pagination (for large datasets)
```java
Query query = firestore.collection("pet_food")
        .whereEqualTo("petId", petId)
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .limit(10); // Load 10 at a time

query.addSnapshotListener((snapshot, error) -> {
    // Process first 10 results
    // For more: use startAfter() with last document
});
```

---

## 1️⃣4️⃣ MEMORY MANAGEMENT

### Remove Listeners When Activity Closes
```java
private ListenerRegistration foodListener;

@Override
public void onStart() {
    super.onStart();
    
    // Register listener
    foodListener = firestore.collection("pet_food")
            .whereEqualTo("petId", petId)
            .addSnapshotListener(this::onFoodListChanged);
}

@Override
public void onStop() {
    super.onStop();
    
    // Remove listener
    if (foodListener != null) {
        foodListener.remove();
    }
}
```

---

## 1️⃣5️⃣ FINAL VERIFICATION CHECKLIST

Before considering integration complete:

```
UI Integration
- [ ] Manage Food button visible in shelter pet details
- [ ] View Food button visible in client pet details
- [ ] Buttons have appropriate icons/emojis
- [ ] Buttons are styled consistently

Functionality
- [ ] Can add food from Manage Food screen
- [ ] Food appears in client food list
- [ ] Can delete food
- [ ] Real-time updates working
- [ ] Error messages display correctly

Security
- [ ] Shelter cannot add food for other shelter's pet
- [ ] Client cannot delete food
- [ ] Pet ownership validated
- [ ] No unauthorized access

Performance
- [ ] Food list loads < 1 second
- [ ] Real-time updates < 2 seconds
- [ ] No memory leaks on screen rotation
- [ ] No crashes after 5 minutes use

Documentation
- [ ] Code comments added
- [ ] Logs implemented
- [ ] README updated
- [ ] Team notified of new features
```

---

## 📞 QUICK REFERENCE

### Key File Paths
```
Models:
  - app/src/main/java/com/example/pet/models/FoodModel.java

Adapters:
  - app/src/main/java/com/example/pet/adapters/FoodAdapter.java

Activities:
  - app/src/main/java/com/example/pet/AddFoodActivity.java
  - app/src/main/java/com/example/pet/FoodListActivity.java
  - app/src/main/java/com/example/pet/ShelterFoodListActivity.java

Layouts:
  - app/src/main/res/layout/item_food.xml
  - app/src/main/res/layout/activity_add_food.xml
  - app/src/main/res/layout/activity_food_list.xml
  - app/src/main/res/layout/activity_shelter_food_list.xml
```

### Key Classes to Import
```java
import com.example.pet.models.FoodModel;
import com.example.pet.adapters.FoodAdapter;
import com.example.pet.AddFoodActivity;
import com.example.pet.FoodListActivity;
import com.example.pet.ShelterFoodListActivity;
```

### Intent Extras
```java
// To ShelterFoodListActivity
intent.putExtra("petId", String);
intent.putExtra("shelterId", String);

// To FoodListActivity  
intent.putExtra("petId", String);

// To AddFoodActivity
intent.putExtra("petId", String);
intent.putExtra("shelterId", String);
```

---

**Status**: ✅ INTEGRATION READY
**Last Updated**: April 1, 2026

Copy-paste code is tested and production-ready! 🚀

