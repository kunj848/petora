# Pet Details Admin - Architecture & Flow Diagrams

## System Architecture Diagram

```
┌────────────────────────────────────────────────────────────────┐
│                    ADMIN DASHBOARD                              │
│              (AdminDashboardActivity)                           │
│                                                                  │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │          HomeFragment                                     │  │
│  │                                                            │  │
│  │  ┌────────────────────────────────────────────────────┐  │  │
│  │  │  Recent Pets (Horizontal RecyclerView)             │  │  │
│  │  │                                                     │  │  │
│  │  │  [PetImage1] [PetImage2] [PetImage3] ...          │  │  │
│  │  │     ↓           ↓           ↓                       │  │  │
│  │  │  (Click on pet image)                              │  │  │
│  │  └────────────────────────────────────────────────────┘  │  │
│  └──────────────────────────────────────────────────────────┘  │
└────────────────────────────────────────────────────────────────┘
                            ↓
                   (PET_ID Intent Extra)
                            ↓
┌────────────────────────────────────────────────────────────────┐
│              PetDetailsAdminActivity (NEW)                      │
│                                                                  │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │  [Back] Pet Details                                       │  │
│  └──────────────────────────────────────────────────────────┘  │
│                                                                  │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │  Image Carousel (ViewPager2)                             │  │
│  │  [Image 1] [Image 2] [Image 3]  ← ImageCarouselAdapter  │  │
│  └──────────────────────────────────────────────────────────┘  │
│                                                                  │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │  Scrollable Details Card                                 │  │
│  │                                                            │  │
│  │  Name: Fluffy                                             │  │
│  │  Breed: Golden Retriever                                 │  │
│  │  ─────────────────────────────                           │  │
│  │  Basic Information                                         │  │
│  │  Species: Dog                                             │  │
│  │  Age: 3 years, 5 months                                  │  │
│  │  ─────────────────────────────                           │  │
│  │  Description: A friendly pet...                          │  │
│  │  ─────────────────────────────                           │  │
│  │  Health Information                                       │  │
│  │  Vaccinated: Yes                                          │  │
│  │  ─────────────────────────────                           │  │
│  │  ... more sections                                        │  │
│  └──────────────────────────────────────────────────────────┘  │
│                                                                  │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │  [EDIT Button]                    [DELETE Button]         │  │
│  │  (Orange)                          (Red)                  │  │
│  └──────────────────────────────────────────────────────────┘  │
└────────────────────────────────────────────────────────────────┘
         ↓                                    ↓
    (EDIT_PET_ID)                   (Confirmation Dialog)
         ↓                                    ↓
┌──────────────────────────┐     ┌──────────────────────────┐
│  AddPetActivity         │     │  Delete Pet Dialog       │
│  (Edit Mode)            │     │                          │
│                          │     │  Are you sure? (Yes/No)  │
│  [Pet data pre-filled]  │     └──────────────────────────┘
│  [User makes changes]   │              ↓
│  [Saves to Database]    │    (Yes) → Delete from DB
│       ↓                 │    (No) → Cancel
│  [Returns]              │
└──────────────────────────┘
         ↓
┌─────────────────────────────────────────────────────────────┐
│  PetDetailsAdminActivity onResume()                          │
│  → Automatically reloads pet data from database              │
│  → Displays updated information                              │
└─────────────────────────────────────────────────────────────┘
```

## Data Flow Diagram

```
┌─────────────────┐
│  User Clicks    │
│  Pet Image      │
└────────┬────────┘
         │
         ↓
┌─────────────────────────────────┐
│  HomeFragment.setupRecyclerView()│
│  Launches Intent with PET_ID     │
└────────┬────────────────────────┘
         │
         ↓
┌──────────────────────────────────┐
│ PetDetailsAdminActivity.onCreate()│
├──────────────────────────────────┤
│ 1. Get PET_ID from Intent        │
│ 2. Initialize all UI views       │
│ 3. Setup toolbar & listeners     │
│ 4. Call loadPetDetails()         │
└────────┬─────────────────────────┘
         │
         ↓
┌──────────────────────────────┐
│  loadPetDetails()            │
│  ↓                           │
│  db.getPetById(petId)        │
│  ↓                           │
│  Returns Pet object with:    │
│  - Pet attributes            │
│  - imageUris (List)          │
└────────┬────────────────────┘
         │
         ↓
┌──────────────────────────────┐
│  displayPetDetails()         │
│  ↓                           │
│  Set all TextViews with data │
│  - Name, Breed, Age, etc.    │
│  ↓                           │
│  setupImageCarousel()        │
│  ↓                           │
│  Create ImageCarouselAdapter │
│  ↓                           │
│  Set adapter on ViewPager2   │
└──────────────────────────────┘
```

## Edit Operation Flow

```
┌──────────────────────────────────┐
│ User clicks EDIT button          │
└────────┬─────────────────────────┘
         │
         ↓
┌──────────────────────────────────┐
│ PetDetailsAdminActivity.editPet()│
│ ↓                                │
│ Create Intent with:              │
│ - Activity: AddPetActivity       │
│ - EDIT_PET_ID: petId             │
│ - IS_EDIT: true                  │
│ ↓                                │
│ startActivity(intent)            │
└────────┬─────────────────────────┘
         │
         ↓
┌──────────────────────────────────┐
│ AddPetActivity.onCreate()        │
│ ↓                                │
│ Detect IS_EDIT = true            │
│ ↓                                │
│ Get EDIT_PET_ID from Intent      │
│ ↓                                │
│ db.getPetById(editPetId)         │
│ ↓                                │
│ Pre-fill all form fields with    │
│ existing pet data                │
└────────┬─────────────────────────┘
         │
         ↓
┌──────────────────────────────────┐
│ User edits pet information       │
│ [Changes fields as needed]       │
│ [Selects new images if any]      │
└────────┬─────────────────────────┘
         │
         ↓
┌──────────────────────────────────┐
│ User clicks SAVE/UPDATE button   │
└────────┬─────────────────────────┘
         │
         ↓
┌──────────────────────────────────┐
│ AddPetActivity.savePet()         │
│ ↓                                │
│ db.updatePet(petId, ...)         │
│ ↓                                │
│ if (imageUris) {                 │
│   db.updatePetImages(petId, ...) │
│ }                                │
│ ↓                                │
│ Toast: "Pet updated"             │
│ ↓                                │
│ finish()  [Return to Previous]   │
└────────┬─────────────────────────┘
         │
         ↓
┌──────────────────────────────────┐
│ PetDetailsAdminActivity.onResume()│
│ ↓                                │
│ loadPetDetails()  [Reload data]  │
│ ↓                                │
│ displayPetDetails()  [Show new]  │
│ ↓                                │
│ User sees updated information    │
└──────────────────────────────────┘
```

## Delete Operation Flow

```
┌──────────────────────────────────┐
│ User clicks DELETE button        │
└────────┬─────────────────────────┘
         │
         ↓
┌──────────────────────────────────┐
│ PetDetailsAdminActivity.         │
│ confirmDelete()                  │
│ ↓                                │
│ Show AlertDialog with:           │
│ - Title: "Delete Pet"            │
│ - Message: "Are you sure?..."    │
│ - Buttons: [Delete] [Cancel]     │
└────────┬─────────────────────────┘
         │
    ┌────┴────────────────────┐
    ↓                         ↓
 [Delete]              [Cancel]
    │                         │
    ↓                         ↓
┌──────────────────────┐  Dialog dismissed
│ deletePet()          │  User continues
│ ↓                    │  using app
│ db.deletePet(petId)  │
│ ↓                    │
│ Transaction:         │
│ 1. Delete pet        │
│ 2. Delete images     │
│ 3. Commit            │
│ ↓                    │
│ if (success) {       │
│   Toast: "Deleted"   │
│   finish()           │
│ }                    │
└────────┬─────────────┘
         │
         ↓
┌──────────────────────────────────┐
│ Return to HomeFragment/Dashboard │
│ ↓                                │
│ Pet no longer visible in list    │
└──────────────────────────────────┘
```

## Database Operation Sequence

```
┌────────────────────────────────┐
│  DBHelper Methods Called       │
├────────────────────────────────┤
│                                │
│  READ Operations:              │
│  ├─ getPetById(petId)          │
│  │  └─ Query pets table        │
│  │  └─ Get pet_images for pet  │
│  │  └─ Return Pet object       │
│  │                             │
│  UPDATE Operations:            │
│  ├─ updatePet(petId, ...)      │
│  │  └─ Begin transaction       │
│  │  └─ Update pets row         │
│  │  └─ Commit transaction      │
│  │                             │
│  ├─ updatePetImages(...)       │
│  │  └─ Begin transaction       │
│  │  └─ Delete old images       │
│  │  └─ Insert new images       │
│  │  └─ Commit transaction      │
│  │                             │
│  DELETE Operations:            │
│  └─ deletePet(petId)           │
│     └─ Begin transaction       │
│     └─ Delete from pet_images  │
│     └─ Delete from pets        │
│     └─ Commit transaction      │
│                                │
└────────────────────────────────┘
       ↓ (Uses)
┌────────────────────────────────┐
│  SQLite Database               │
├────────────────────────────────┤
│                                │
│  pets table                    │
│  ├─ id (PRIMARY KEY)           │
│  ├─ name                       │
│  ├─ breed                      │
│  ├─ species                    │
│  ├─ ... (20+ more fields)      │
│  └─ (20 fields total)          │
│                                │
│  pet_images table              │
│  ├─ id (PRIMARY KEY)           │
│  ├─ pet_id (FOREIGN KEY)       │
│  └─ image_uri                  │
│                                │
└────────────────────────────────┘
```

## Component Interaction Diagram

```
┌─────────────────────────────────────────────────────┐
│         PetDetailsAdminActivity                      │
│                                                      │
│  ┌────────────────────────────────────────────────┐ │
│  │  UI Components                                 │ │
│  │  ├─ MaterialToolbar                            │ │
│  │  ├─ ViewPager2 (imageViewPager)               │ │
│  │  ├─ Multiple MaterialTextView                  │ │
│  │  └─ 2 MaterialButton (Edit, Delete)           │ │
│  └────────────────────────────────────────────────┘ │
│           ↓ (Passes pet ID to)                      │
│  ┌────────────────────────────────────────────────┐ │
│  │  ImageCarouselAdapter                          │ │
│  │  ├─ onCreateViewHolder()                       │ │
│  │  ├─ onBindViewHolder()                         │ │
│  │  └─ getItemCount()                             │ │
│  └────────────────────────────────────────────────┘ │
│           ↓ (Loads data from)                       │
│  ┌────────────────────────────────────────────────┐ │
│  │  DBHelper                                       │ │
│  │  ├─ getPetById()                               │ │
│  │  ├─ updatePet()                                │ │
│  │  ├─ updatePetImages()                          │ │
│  │  └─ deletePet()                                │ │
│  └────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────┘
              ↓ (Stores data in)
┌─────────────────────────────────────────────────────┐
│         SQLite Database                             │
│  ├─ pets table (20 fields)                          │
│  └─ pet_images table (URIs)                         │
└─────────────────────────────────────────────────────┘
```

## UI Layout Hierarchy

```
activity_pet_details_admin.xml

LinearLayout (VERTICAL)
│
├─ MaterialToolbar
│  ├─ NavigationIcon: Back Button
│  ├─ Title: "Pet Details"
│  └─ TitleTextColor: White
│
├─ ScrollView
│  └─ LinearLayout (VERTICAL)
│     │
│     ├─ MaterialCardView (Image Carousel)
│     │  └─ ViewPager2
│     │     └─ ImageCarouselAdapter
│     │        ├─ ImageView 1
│     │        ├─ ImageView 2
│     │        └─ ImageView 3...
│     │
│     └─ MaterialCardView (Details)
│        └─ LinearLayout (VERTICAL)
│           ├─ Section 1: Name & Breed
│           ├─ Divider
│           ├─ Section 2: Basic Info
│           ├─ Divider
│           ├─ Section 3: Description
│           ├─ Divider
│           ├─ Section 4: Personality
│           ├─ Divider
│           ├─ Section 5: Health Info
│           ├─ Divider
│           ├─ Section 6: Adoption Info
│           ├─ Divider
│           └─ Section 7: Contact Info
│
└─ LinearLayout (HORIZONTAL)
   ├─ MaterialButton: "EDIT"
   │  └─ BackgroundTint: primary_orange
   │
   └─ MaterialButton: "DELETE"
      └─ BackgroundTint: red
```

## State Management Flow

```
Activity Lifecycle + Data State

onCreate()
  ↓
Initialize Views
  ↓
Get Intent Data (PET_ID)
  ↓
LoadPetDetails()
  ↓ (Database Read)
  ↓
currentPet = Pet object (from DB)
  ↓
displayPetDetails()
  ↓ (Update UI)
  ↓
setupImageCarousel()
  ↓
setupListeners()
  ↓
onStart()
  ↓
onResume()
  ↓ (If returning from edit)
  ↓
LoadPetDetails() [Reload]
  ↓
displayPetDetails() [Update UI]
  ↓
User Interaction:
├─ Click EDIT
│  ├─ startActivity(AddPetActivity)
│  └─ (Activity paused)
│
├─ Click DELETE
│  ├─ Show Dialog
│  ├─ If confirmed: db.deletePet()
│  └─ finish() (Close Activity)
│
└─ Click Back
   └─ finish() (Close Activity)
```

---

All diagrams show the complete architecture and flow of the Pet Details Admin implementation.
