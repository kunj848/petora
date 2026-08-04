# 🏗️ PETORA ADOPTION FLOW - TECHNICAL DOCUMENTATION

## ARCHITECTURE OVERVIEW

```
┌─────────────────────────────────────────────────────────┐
│                   CLIENT PRESENTATION LAYER              │
├─────────────────────────────────────────────────────────┤
│  PetAdapter (RecyclerView)                              │
│  └── onBindViewHolder()                                 │
│      └── holder.itemView.setOnClickListener()           │
│          └── openPetDetailsActivity()                   │
│              └── Intent → DharaClientAdoptionActivity  │
├─────────────────────────────────────────────────────────┤
│              DharaClientAdoptionActivity                │
│  ├── onCreate()                                         │
│  ├── receivePetData()                                   │
│  ├── displayPetInformation()                            │
│  ├── loadPetImage()                                     │
│  └── sendAdoptionRequest()                              │
├─────────────────────────────────────────────────────────┤
│                     BUSINESS LOGIC LAYER                │
│  ├── Validation                                         │
│  ├── Duplicate Detection                                │
│  └── Error Handling                                     │
├─────────────────────────────────────────────────────────┤
│                   DATA & PERSISTENCE LAYER              │
│  └── Firebase Firestore                                 │
│      └── adoption_requests Collection                   │
└─────────────────────────────────────────────────────────┘
```

---

## DETAILED COMPONENT BREAKDOWN

### 1. PetAdapter (Update Handler)

**File:** `PetAdapter.java`

**Responsibilities:**
- Bind pet data to RecyclerView items
- Load images (URL or Base64)
- Handle card click events
- Launch detail activity with data

**Key Methods:**

```java
public void onBindViewHolder(PetViewHolder holder, int position)
├── Validate position and pet data
├── Set pet information (name, breed, age, fees)
├── Load image
├── Add card click listener
│   └── Call: openPetDetailsActivity(pet)
└── Add adopt button listener (legacy)
    └── Call: createAdoptionRequest(pet, userId)

private void openPetDetailsActivity(PetModel pet)
├── Validate pet data
├── Create Intent
├── Pass pet object
├── Pass backup fields (for safety)
└── startActivity(intent)
```

**Data Passed to Activity:**
```
Primary:
- pet_object: Serialized PetModel

Backup Fields:
- petId, petName, breed, age, gender, fees, imageUrl
- location, type, description
- shelterName, shelterEmail, shelterId
```

---

### 2. DharaClientAdoptionActivity (Main Handler)

**File:** `DharaClientAdoptionActivity.java`

**Lifecycle Flow:**

```
onCreate()
├── Initialize Firebase (auth, db)
├── Initialize UI Components
├── Set toolbar with back button
├── receivePetData()
└── displayPetInformation()

onDestroy()
└── Clean up resources
```

**Detailed Method Documentation:**

#### receivePetData()
```java
Purpose: Extract pet data from Intent safely

Process:
1. Get SerializableExtra("pet_object")
2. If null, build from individual extras
3. Validate critical fields (petId required)
4. Handle missing optional fields with defaults
5. Call displayPetInformation()

Error Handling:
- Catch ClassCastException (wrong type)
- Catch NullPointerException (missing data)
- Validate petId before proceeding
```

#### displayPetInformation()
```java
Purpose: Bind pet data to UI elements

Process:
1. Set TextViews (name, breed, location, etc.)
2. Format fees with getFormattedFees()
3. Load image via loadPetImage()
4. Handle null values with defaults

Null Safety:
pet.getName() != null ? pet.getName() : "Unknown"
```

#### loadPetImage()
```java
Purpose: Load image from URL or Base64

Decision Tree:
├── IF imageUrl exists AND starts with "http"
│   └── Use Glide to load from URL
│       ├── .placeholder(R.drawable.ic_pet_placeholder)
│       ├── .error(R.drawable.ic_pet_placeholder)
│       ├── .centerCrop()
│       └── .into(ivPetImage)
├── ELSE IF Base64 exists
│   └── Decode and set bitmap
│       ├── Base64.decode()
│       ├── BitmapFactory.decodeByteArray()
│       └── setImageBitmap()
└── ELSE
    └── setImageResource(R.drawable.ic_pet_placeholder)

Exception Handling:
- Try-catch for IllegalArgumentException (bad Base64)
- Try-catch for OutOfMemoryError (large image)
- Always fallback to placeholder
```

#### sendAdoptionRequest()
```java
Purpose: Initiate adoption request submission

Validation Steps:
1. Check getCurrentUser() != null
2. Check petId != null && !isEmpty()
3. Check shelterEmail != null && !isEmpty()
4. Show loading indicator
5. Disable button

Next: checkForDuplicateRequest()
```

#### checkForDuplicateRequest(userId, petId)
```java
Purpose: Prevent duplicate requests

Firestore Query:
collection("adoption_requests")
  .whereEqualTo("userId", userId)
  .whereEqualTo("petId", petId)
  .get()

Logic:
├── IF querySnapshot.size() > 0
│   └── Show error toast "Already requested"
└── ELSE
    └── Call createAdoptionRequest()

Error Handling:
- If query fails, proceed anyway (allow offline)
```

#### createAdoptionRequest(userId)
```java
Purpose: Create Firestore document

Document Structure:
{
  "userId": userId,
  "petId": pet.getPetId(),
  "petName": pet.getName(),
  "breed": pet.getBreed(),
  "age": pet.getAge(),
  "gender": pet.getGender(),
  "fees": pet.getFees(),
  "imageUrl": pet.getImageUrl() || pet.getImageBase64(),
  "shelterEmail": pet.getShelterEmail(),
  "shelterName": pet.getShelterName(),
  "shelterId": pet.getShelterId(),
  "status": "pending",
  "timestamp": System.currentTimeMillis()
}

Firestore Operation:
db.collection("adoption_requests")
  .add(adoptionRequest)
  .addOnSuccessListener(docRef -> {
    Log.d("Success: " + docRef.getId())
    Toast.makeText("✅ Request sent!")
    finish()
  })
  .addOnFailureListener(e -> {
    Log.e("Error: " + e.getMessage())
    Toast.makeText("❌ Error: " + e.getMessage())
  })
```

---

## DATA FLOW DIAGRAM

```
User Interface Layer
    │
    ├─→ [Pet Card Clicked]
    │       │
    │       ↓
    │   openPetDetailsActivity()
    │       │
    ├─→ [Intent Created]
    │   - pet_object
    │   - petId, petName, breed, age, gender, fees
    │   - imageUrl, location, type, description
    │   - shelterName, shelterEmail, shelterId
    │
    ├─→ DharaClientAdoptionActivity Launches
    │       │
    │       ├─→ receivePetData()
    │       │   - Extract intent extras
    │       │   - Build PetModel if needed
    │       │   - Validate critical fields
    │       │
    │       ├─→ displayPetInformation()
    │       │   - Bind UI elements
    │       │   - Format fees
    │       │   - Call loadPetImage()
    │       │
    │       ├─→ loadPetImage()
    │       │   - Load URL (Glide) or Base64
    │       │   - Show placeholder if failed
    │       │
    │       └─→ [UI Ready]
    │
    ├─→ [User Reviews & Clicks "Send Request"]
    │       │
    │       ↓
    │   sendAdoptionRequest()
    │       │
    │       ├─→ Validate: User Auth + Pet Data
    │       ├─→ Show Loading
    │       │
    │       ├─→ checkForDuplicateRequest()
    │       │   - Query: (userId, petId)
    │       │   - If exists → Show error
    │       │   - If not → Proceed
    │       │
    │       └─→ createAdoptionRequest()
    │           │
    │           ├─→ Build Map with all pet data
    │           ├─→ Add status: "pending"
    │           ├─→ Add timestamp
    │           │
    │           ├─→ Firestore: db.collection("adoption_requests").add()
    │           │
    │           ├─→ Success
    │           │   - Log success
    │           │   - Show success toast
    │           │   - Finish activity
    │           │
    │           └─→ Failure
    │               - Log error
    │               - Show error toast
    │               - Keep activity open
    │
    └─→ [End]
```

---

## UI COMPONENT HIERARCHY

### Layout: `dhara_client_adoption.xml`

```xml
CoordinatorLayout (Root Container)
│
├── AppBarLayout
│   └── MaterialToolbar
│       ├── navigationIcon: ic_back
│       ├── title: "Pet Details"
│       └── titleTextColor: black
│
├── NestedScrollView (Scrollable Content)
│   └── LinearLayout (vertical, orientation)
│       │
│       ├── MaterialCardView (Image Banner)
│       │   ├── ImageView (ivPetImage)
│       │   │   ├── scaleType: centerCrop
│       │   │   ├── contentDescription: app_name
│       │   │   └── src: ic_pet_placeholder
│       │   │
│       │   └── MaterialButton (btnFavorite)
│       │       ├── position: top|end
│       │       ├── margin: 16dp
│       │       ├── icon: ic_favorite_empty
│       │       └── cornerRadius: 24dp
│       │
│       └── LinearLayout (Content, padding: 20dp)
│           │
│           ├── TextView (tvPetName)
│           │   ├── text: "Pet Name"
│           │   ├── textSize: 28sp
│           │   ├── textStyle: bold
│           │   └── fontFamily: sans-serif-black
│           │
│           ├── LinearLayout (Breed + Location)
│           │   ├── TextView (tvPetBreed)
│           │   ├── TextView (•)
│           │   └── TextView (tvPetLocation)
│           │
│           ├── View (Divider)
│           │
│           ├── LinearLayout (Info Cards)
│           │   ├── MaterialCardView (Age)
│           │   │   └── TextView (tvPetAge)
│           │   ├── MaterialCardView (Gender)
│           │   │   └── TextView (tvPetGender)
│           │   └── MaterialCardView (Type)
│           │       └── TextView (tvPetType)
│           │
│           ├── View (Divider)
│           │
│           ├── TextView (About This Pet header)
│           ├── TextView (tvPetDescription)
│           │
│           ├── View (Divider)
│           │
│           ├── TextView (Shelter Information header)
│           ├── MaterialCardView
│           │   ├── TextView (tvShelterName)
│           │   └── TextView (tvShelterEmail)
│           │
│           ├── View (Divider)
│           │
│           └── LinearLayout (Fees + Button)
│               ├── LinearLayout (Fees)
│               │   ├── TextView (Label: "Adoption Fees")
│               │   └── TextView (tvPetFees, "₹")
│               │
│               └── MaterialButton (btnSendRequest)
│                   ├── text: "Send Request"
│                   ├── textAllCaps: false
│                   ├── textSize: 14sp
│                   ├── icon: ic_favorite
│                   ├── backgroundTint: #2E7D32
│                   └── cornerRadius: 12dp
│
└── ProgressBar (progressBar)
    ├── visibility: gone (default)
    └── layout_gravity: center
```

---

## FIRESTORE INTEGRATION DETAILS

### Collection Schema

**Path:** `/adoption_requests/{documentId}`

**Fields:**

```
userId (String)
├── Source: FirebaseAuth.getInstance().getCurrentUser().getUid()
├── Usage: Query user's requests
└── Index: YES (composite with petId)

petId (String)
├── Source: pet.getPetId()
├── Usage: Identify pet in request
└── Index: YES (composite with userId)

petName (String)
├── Source: pet.getName()
├── Usage: Display in requests list
└── Required: YES

breed (String)
├── Source: pet.getBreed()
└── Display: YES

age (String)
├── Source: pet.getAge()
└── Display: YES

gender (String)
├── Source: pet.getGender()
└── Display: YES

fees (String)
├── Source: pet.getFees()
└── Display: YES (formatted)

imageUrl (String)
├── Source: pet.getImageUrl() || pet.getImageBase64()
├── Usage: Display pet image
└── Format: URL or Base64

shelterEmail (String)
├── Source: pet.getShelterEmail()
├── Usage: Contact shelter
└── Required: YES

shelterName (String)
├── Source: pet.getShelterName()
├── Usage: Display shelter
└── Required: YES

shelterId (String)
├── Source: pet.getShelterId()
├── Usage: Filter shelter requests
└── Required: YES

status (String)
├── Values: "pending" | "approved" | "rejected"
├── Initial: "pending"
├── Updated: By shelter admin
└── Index: YES

timestamp (Long)
├── Source: System.currentTimeMillis()
├── Usage: Sorting, filtering
└── Format: Milliseconds since epoch
```

### Firestore Rules Example

```json
{
  "rules": {
    "adoption_requests": {
      ".read": "request.auth.uid != null",
      ".create": "request.auth.uid != null && 
                 request.resource.data.userId == request.auth.uid && 
                 request.resource.data.petId != null &&
                 request.resource.data.status == 'pending'",
      ".update": "request.auth.uid == resource.data.userId || 
                 root.child('shelters').child(request.auth.uid).exists()",
      ".delete": "request.auth.uid == resource.data.userId"
    }
  }
}
```

### Composite Index Required

```
Collection: adoption_requests
Fields:
- userId (Ascending)
- petId (Ascending)
```

---

## ERROR HANDLING STRATEGY

### Validation Errors (Immediate)

```
Error: Pet not found
├── Check: petId == null || isEmpty()
└── Action: Show toast, finish activity

Error: User not authenticated
├── Check: auth.getCurrentUser() == null
└── Action: Show toast "Please log in", return

Error: Shelter info missing
├── Check: shelterEmail == null || isEmpty()
└── Action: Show toast "Shelter info incomplete", return
```

### Runtime Errors (Graceful)

```
Error: Image load failed
├── Exception: IllegalArgumentException (bad Base64)
├── Exception: OutOfMemoryError (large image)
└── Action: Show placeholder image

Error: Firestore write failed
├── Exception: FirebaseFirestoreException
└── Action: Show error toast with message, keep UI open

Error: Network unavailable
├── Exception: IOException
└── Action: Queue request or show offline message
```

### Null Safety Pattern

```java
// Pattern 1: Null coalescing
pet.getName() != null ? pet.getName() : "Unknown"

// Pattern 2: Safe navigation
if (pet != null && pet.getPetId() != null && !pet.getPetId().isEmpty()) {
    // Safe to proceed
}

// Pattern 3: Default provider
pet.getDescription() != null 
    ? pet.getDescription() 
    : "No description available"
```

---

## PERFORMANCE OPTIMIZATION

### Image Loading
```
- Glide handles memory management
- .placeholder() shows immediately
- .centerCrop() prevents distortion
- .error() handles failures
- Base64: Check size before decoding
```

### Firestore Queries
```
- Single document read: ~10-100ms
- Collection query: ~50-200ms
- Index on (userId, petId): Optimizes duplicate check
- Avoid: Wildcards, unconstrained queries
```

### UI Thread Safety
```
- Firestore callbacks on main thread
- Image loading on background (Glide handles)
- Toast on main thread (safe)
- Database operations: Async (addOnSuccessListener)
```

---

## TESTING CHECKLIST

### Unit Tests
```
✓ receivePetData() with null object
✓ displayPetInformation() with missing fields
✓ loadPetImage() with invalid URL
✓ loadPetImage() with bad Base64
✓ Duplicate detection query
```

### Integration Tests
```
✓ End-to-end adoption request flow
✓ Firestore write and read
✓ Image loading from URL
✓ Image loading from Base64
✓ Error recovery
```

### Manual Tests
```
✓ Click pet card → Activity opens
✓ Pet data displays correctly
✓ Images load properly
✓ Submit request → Firestore creates document
✓ Duplicate request prevented
✓ Error messages show clearly
✓ Loading states work
✓ Back button closes activity
```

---

## DEPLOYMENT CONSIDERATIONS

### Pre-Deployment
```
✓ Proguard/R8 rules configured
✓ Sensitive info not in code
✓ Logging enabled but not verbose
✓ Error tracking integrated
✓ Analytics events configured
```

### Production Checks
```
✓ Firebase project linked
✓ Firestore rules deployed
✓ Authentication working
✓ Storage quotas set
✓ Backup enabled
```

### Monitoring
```
✓ Crash reporting (Firebase Crashlytics)
✓ Analytics events logged
✓ Performance monitoring
✓ Error tracking
```

---

**Version:** 1.0 - Production  
**Last Updated:** March 22, 2026  
**Status:** ✅ Complete & Documented

