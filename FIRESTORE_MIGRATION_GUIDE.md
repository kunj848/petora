# Firebase Realtime Database to Firestore Migration Guide

## Overview
This document outlines the complete migration from Firebase Realtime Database to Cloud Firestore for the Pet Adoption Application.

## Migration Status

### Completed ✅
1. **Dependencies Updated** - `build.gradle.kts`
   - Removed: Firebase Realtime Database SDK
   - Added: Firebase Cloud Firestore SDK
   
2. **New Firestore Helper Created** - `FirestoreHelper.java`
   - Implements all CRUD operations for Firestore
   - Supports Users, Pets, Stores, Adoptions collections
   
3. **Updated Activities** (Firestore Integration):
   - ✅ LoginActivity - Uses FirestoreHelper for user search
   - ✅ RegisterActivity - Saves users to Firestore
   - ✅ ProfileActivity - Loads user profiles from Firestore
   - ✅ PetDetailActivity - Loads pet details from Firestore
   - ✅ PetDetailsAdminActivity - Admin pet details from Firestore
   - ✅ StoreDetailsAdminActivity - Store details from Firestore
   - ✅ AddPetActivity - Saves pets to Firestore
   
4. **Updated Fragments** (Firestore Integration):
   - ✅ StoresFragment - Lists stores from Firestore

### In Progress 🔄
Need to update remaining fragments and activities that still reference Firebase Realtime Database:

- HomeFragment.java
- ShelterHomeFragment.java
- ProfileFragment.java
- ClientNewFoodFragment.java
- PetAddFragment.java
- shelterAddPetFragment.java
- ShelterUpdatedAddPetFragment.java
- AddPetFragment.java
- ClientAdoptionFragment.java
- ClientFoodFragment.java
- ClientHomeFragment.java
- ClientNewAdoptionFragment.java
- ClientProfileFragment.java
- NewProfileShelterFragment.java
- FoodInfoFragment.java

### Firestore Collections Structure

```
Firestore Database Collections:
├── users/
│   └── {userId}
│       ├── id: string
│       ├── name: string
│       ├── email: string (indexed)
│       ├── phone: string
│       ├── password: string
│       ├── role: string (client/shelter)
│       ├── address: string
│       ├── city: string
│       ├── state: string
│       ├── zipCode: string
│       ├── status: string (Active/Disabled)
│       ├── timestamp: number
│       └── negativeTimestamp: number
│
├── pets/
│   └── {petId}
│       ├── id: string
│       ├── name: string
│       ├── species: string
│       ├── breed: string
│       ├── color: string
│       ├── gender: string
│       ├── ageYears: string
│       ├── ageMonths: string
│       ├── size: string
│       ├── location: string
│       ├── description: string
│       ├── personality: string
│       ├── medicalHistory: string
│       ├── vaccinated: boolean
│       ├── neutered: boolean
│       ├── goodWithKids: boolean
│       ├── goodWithPets: boolean
│       ├── fee: string
│       ├── ownerType: string
│       ├── contactName: string
│       ├── contactInfo: string
│       ├── postedByEmail: string
│       ├── approvalStatus: string
│       └── imageUrls: array<string>
│
├── stores/
│   └── {storeId}
│       ├── id: string
│       ├── name: string
│       ├── address: string
│       ├── city: string
│       ├── state: string
│       ├── zipCode: string
│       ├── phone: string
│       ├── email: string
│       ├── website: string
│       ├── description: string
│       └── hours: string
│
└── adoptions/
    └── {adoptionId}
        ├── id: string
        ├── petId: string (indexed)
        ├── userId: string (indexed)
        ├── status: string
        ├── timestamp: number
        └── notes: string
```

## Key Changes from Realtime DB to Firestore

### Query Patterns

#### User Search by Email (Realtime DB → Firestore)
**Before:**
```java
DatabaseReference usersRef = databaseReference.child("Users");
Query query = usersRef.orderByChild("email").equalTo(email);
query.addListenerForSingleValueEvent(new ValueEventListener() {...});
```

**After:**
```java
firestore.collection("users")
    .whereEqualTo("email", email)
    .limit(1)
    .get()
    .addOnSuccessListener(querySnapshot -> {...});
```

#### Load All Data with Listener (Realtime DB → Firestore)
**Before:**
```java
DatabaseReference ref = database.getReference("Pets");
ref.addValueEventListener(new ValueEventListener() {
    public void onDataChange(DataSnapshot snapshot) {...}
});
```

**After:**
```java
firestoreHelper.getPetsCollection()
    .get()
    .addOnSuccessListener(querySnapshot -> {
        for (var document : querySnapshot.getDocuments()) {
            Pet pet = document.toObject(Pet.class);
            pet.id = document.getId();
        }
    });
```

#### Save Data (Realtime DB → Firestore)
**Before:**
```java
petReference.child(petId).setValue(pet)
    .addOnSuccessListener(...);
```

**After:**
```java
firestoreHelper.updatePet(petId, pet, new FirestoreHelper.OnUpdateCompleteListener() {
    @Override
    public void onSuccess() {...}
});
```

## Migration Checklist

- [x] Update build.gradle.kts with Firestore dependency
- [x] Create FirestoreHelper.java with all CRUD operations
- [x] Update LoginActivity
- [x] Update RegisterActivity
- [x] Update ProfileActivity
- [x] Update PetDetailActivity
- [x] Update PetDetailsAdminActivity
- [x] Update StoreDetailsAdminActivity
- [x] Update AddPetActivity
- [x] Update StoresFragment
- [ ] Update HomeFragment
- [ ] Update ShelterHomeFragment
- [ ] Update ProfileFragment
- [ ] Update ClientNewFoodFragment
- [ ] Update PetAddFragment
- [ ] Update shelterAddPetFragment
- [ ] Update ShelterUpdatedAddPetFragment
- [ ] Update AddPetFragment
- [ ] Update ClientAdoptionFragment
- [ ] Update ClientFoodFragment
- [ ] Update ClientHomeFragment
- [ ] Update ClientNewAdoptionFragment
- [ ] Update ClientProfileFragment
- [ ] Update NewProfileShelterFragment
- [ ] Update FoodInfoFragment
- [ ] Update User model (remove IgnoreExtraProperties if needed)
- [ ] Run successful build
- [ ] Test all CRUD operations
- [ ] Test user authentication flow
- [ ] Test pet listing and details
- [ ] Migrate data from Realtime DB to Firestore

## Next Steps

### Batch Update Pattern
For all remaining fragments, follow this pattern:

1. **Replace imports:**
   ```java
   // Remove:
   import com.google.firebase.database.*;
   
   // Add:
   import com.example.pet.database.FirestoreHelper;
   import com.google.firebase.firestore.QuerySnapshot;
   ```

2. **Replace Firebase initialization:**
   ```java
   // Remove:
   private FirebaseDatabase database;
   private DatabaseReference reference;
   
   // Add:
   private FirestoreHelper firestoreHelper;
   ```

3. **Replace data loading in onCreate/onCreateView:**
   ```java
   // Remove:
   database = FirebaseDatabase.getInstance();
   reference = database.getReference("CollectionName");
   reference.addValueEventListener(new ValueEventListener() {...});
   
   // Add:
   firestoreHelper = FirestoreHelper.getInstance();
   firestoreHelper.getCollectionReference()
       .get()
       .addOnSuccessListener(querySnapshot -> {
           // Process querySnapshot.getDocuments()
       });
   ```

4. **Replace CRUD operations:**
   - Use `firestoreHelper.savePet()` for new pets
   - Use `firestoreHelper.updatePet()` for updates
   - Use `firestoreHelper.getPetById()` for single document
   - Use `firestoreHelper.getPetsCollection()` for queries

## Firestore Indexes to Create

For optimal query performance, create these indexes in Firestore:

1. **Collection: users**
   - Field: email (Ascending)
   
2. **Collection: pets**
   - Field: postedByEmail (Ascending)
   - Field: approvalStatus (Ascending)
   
3. **Collection: adoptions**
   - Field: petId (Ascending)
   - Field: userId (Ascending)

## Cost Optimization Notes

- Firestore charges per read/write operation
- Implement pagination for large lists to reduce reads
- Use `limit()` in queries to limit documents retrieved
- Consider offline caching for frequently accessed data

## Rollback Plan

If issues occur:
1. Keep Realtime Database backup running in parallel temporarily
2. Ensure all data is synced before disabling Realtime DB
3. Keep the old FirebaseHelper.java for reference
4. Document any issues found during testing

## Testing Checklist

- [ ] User registration works
- [ ] User login works
- [ ] User profile loads correctly
- [ ] Pet list displays
- [ ] Pet details load correctly
- [ ] Pets can be added
- [ ] Pets can be edited
- [ ] Pets can be deleted
- [ ] Store list displays
- [ ] Store details load correctly
- [ ] Adoption requests work
- [ ] No duplicate data
- [ ] Image URLs work correctly
- [ ] Pagination works (if implemented)

