# 🎬 Card Flip with Adopter + Pet Details - Visual Guide

## 📱 UI Layout Transformation

### FRONT SIDE (Pet Information):
```
┌─────────────────────────────────┐
│ [Pet Image]  Pet Name           │
│              Breed              │
│              Age | Gender       │
│              Price Badge        │
│                                 │
│ Status: Approved ✅             │
└─────────────────────────────────┘
      (Front fully visible)
```

### BACK SIDE (Adopter + Pet Details):
```
┌─────────────────────────────────┐
│ 👤 Adopter Details              │
│                                 │
│ Name:  John Doe                 │
│ Email: john@example.com         │
│ Phone: +1-234-567-8900          │
│                                 │
│ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─      │
│                                 │
│ 🐾 Pet Details                  │
│                                 │
│ [Pet Image - 120dp]             │
│                                 │
│ Name:   Golden Retriever        │
│ Breed:  Retriever               │
│ Age:    3                       │
│ Gender: Male                    │
│ Fees:   $500                    │
└─────────────────────────────────┘
      (Back fully visible)
```

---

## 🔄 Animation Sequence

```
TIMELINE:

Click Event
    │
    ▼ (0ms)
┌──────────────────────────────────┐
│ DIALOG APPEARS                   │
│ "Confirm Flip?"                  │
│ [YES] [NO]                       │
└──────────────────────────────────┘
    │
    │ User clicks YES
    ▼ (~300ms dialog time)
┌──────────────────────────────────┐
│ START FIRESTORE QUERY            │
│ Query: Pets/{petId}              │
│ Fetch: name, breed, age, gender, │
│        fees, imageUrl            │
└──────────────────────────────────┘
    │
    ▼ (~300-500ms network delay)
┌──────────────────────────────────┐
│ FIRESTORE RESPONSE               │
│ Pet data received                │
│ Bind to UI                       │
│ Load image with Glide            │
└──────────────────────────────────┘
    │
    ▼ (~501-600ms)
┌──────────────────────────────────┐
│ WAIT 1ms DELAY                   │
│ (Allow UI update)                │
└──────────────────────────────────┘
    │
    ▼ (~601ms)
┌──────────────────────────────────┐
│ FLIP ANIMATION STARTS (400ms)    │
│                                  │
│ PHASE 1 (200ms):                 │
│ Front: 0° → 90° (hidden)        │
│ Back: set to -90°                │
│                                  │
│ PHASE 2 (200ms):                 │
│ Back: -90° → 0° (visible)       │
└──────────────────────────────────┘
    │
    ▼ (~1001ms)
┌──────────────────────────────────┐
│ FLIP COMPLETE                    │
│ Back side fully visible          │
│ All details displayed            │
│ Ready for interaction            │
└──────────────────────────────────┘
```

---

## 📊 Data Flow Diagram

```
ADOPTION REQUEST CARD
  │
  ├─ Front (displayed initially)
  │  ├─ Pet image
  │  ├─ Pet name
  │  ├─ Breed, Age, Gender
  │  └─ Price badge
  │
  └─ Back (hidden, populated on YES)
     │
     ├─ USER DATA (Pre-fetched)
     │  ├─ Adopter name
     │  ├─ Adopter email
     │  └─ Adopter phone
     │
     └─ PET DATA (Firestore fetch on YES)
        │
        ├─ Query Firestore
        │  └─ Collection: Pets
        │  └─ Document: {petId}
        │
        ├─ Receive pet details:
        │  ├─ name
        │  ├─ breed
        │  ├─ age
        │  ├─ gender
        │  ├─ fees/price
        │  └─ imageUrl
        │
        └─ Bind to UI:
           ├─ Display text fields
           ├─ Load image with Glide
           └─ Trigger animation
```

---

## 🎯 Dialog Flow Chart

```
USER SEES APPROVED CARD
        │
    [CLICK CARD]
        │
        ▼
    ┌────────────────────────────┐
    │  CONFIRMATION DIALOG       │
    │                            │
    │  "Are you sure you want    │
    │   to flip this approved    │
    │   request to view adopter  │
    │   and pet details?"        │
    │                            │
    │     [YES]    [NO]          │
    └──────┬────────┬────────────┘
           │        │
       ┌───┴─┐  ┌───┴────┐
       │     │  │        │
       ▼     │  ▼        ▼
    FETCH   │  DISMISS  CANCEL
    DATA    │  DIALOG   ACTION
       │    │
       └────┴─ Adopt same flow
          │
          ▼
       FLIP
          │
          ▼
    SHOW BACK
```

---

## 📱 Mobile Device Screen

```
┌─ ANDROID DEVICE ─────────────────────┐
│                                      │
│ ┌──────────────────────────────────┐ │
│ │ INITIAL STATE (Front Visible)    │ │
│ │                                  │ │
│ │ [Pet Image]  Pet Name            │ │
│ │              Breed               │ │
│ │              Age | Gender        │ │
│ │              Price Badge         │ │
│ │                                  │ │
│ │ Approved ✅  [Delete Button]    │ │
│ └──────────────────────────────────┘ │
│                                      │
│ ↓ User clicks                        │
│                                      │
│ ┌──────────────────────────────────┐ │
│ │  CONFIRMATION DIALOG             │ │
│ │                                  │ │
│ │  Confirm Flip                    │ │
│ │                                  │ │
│ │  "Are you sure you want to       │ │
│ │   flip this approved request     │ │
│ │   to view adopter and pet        │ │
│ │   details?"                      │ │
│ │                                  │ │
│ │      [ YES ]    [ NO ]           │ │
│ └──────────────────────────────────┘ │
│                                      │
│ ↓ User taps YES                      │
│ (Firestore fetch + Flip animation)  │
│                                      │
│ ┌──────────────────────────────────┐ │
│ │ BACK VIEW (Flipped)              │ │
│ │                                  │ │
│ │ 👤 Adopter Details              │ │
│ │                                  │ │
│ │ Name: John Doe                   │ │
│ │ Email: john@example.com          │ │
│ │ Phone: +1-234-567-8900           │ │
│ │                                  │ │
│ │ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─            │ │
│ │                                  │ │
│ │ 🐾 Pet Details                  │ │
│ │                                  │ │
│ │ [Pet Image]                      │ │
│ │                                  │ │
│ │ Name:   Golden Retriever         │ │
│ │ Breed:  Retriever                │ │
│ │ Age:    3                        │ │
│ │ Gender: Male                     │ │
│ │ Fees:   $500                     │ │
│ └──────────────────────────────────┘ │
│                                      │
└──────────────────────────────────────┘
```

---

## 🔥 Firestore Query Visualization

```
FIRESTORE DATABASE STRUCTURE:

Cloud Firestore (Default Database)
│
└── Collections
    │
    ├── Users
    │   └── {userId}
    │       ├── name: "John Doe"
    │       ├── email: "john@example.com"
    │       ├── phone: "+1-234-567-8900"
    │       └── ...
    │
    ├── AdoptionRequests
    │   └── {requestId}
    │       ├── petId: "pet123"
    │       ├── userId: "user456"
    │       ├── status: "APPROVED"
    │       └── ...
    │
    └── Pets ← QUERIED HERE
        └── {petId} ← "pet123"
            ├── name: "Golden Retriever"
            ├── breed: "Retriever"
            ├── age: 3
            ├── gender: "Male"
            ├── price: 500
            ├── Fees: 500
            ├── imageUrl: "https://..."
            └── ...


QUERY FLOW:

1. Get petId from AdoptionRequest
2. Query Pets collection
3. Get document with id = petId
4. Fetch fields:
   - name ✓
   - breed ✓
   - age ✓
   - gender ✓
   - price or Fees ✓
   - imageUrl or petImage ✓
5. Bind to UI
6. Load image with Glide
7. Trigger flip animation
```

---

## 💾 Data Binding Process

```
ADOPTER DATA (Pre-fetched):
User Collection → tvAdopterName, tvAdopterEmail, tvAdopterPhone

PET DATA (On YES Click):
Firestore Query → Bind Process:

petDoc.getString("name") 
  ↓
tvPetNameBack.setText(name != null ? name : "Not Available")

petDoc.get("age")
  ↓
tvPetAgeBack.setText(age)

petDoc.getString("imageUrl")
  ↓
Glide.with(context).load(imageUrl).into(ivPetImageBack)

All fields → Back layout complete → FLIP ANIMATION
```

---

## ✅ Visual Quality Checklist

- [x] Dialog appears centered
- [x] Front view displays pet correctly
- [x] Back view shows adopter info clearly
- [x] Back view shows pet info clearly
- [x] Pet image loads and displays
- [x] Text properly formatted
- [x] Divider separates sections
- [x] Emojis used for clarity (👤🐾)
- [x] Colors consistent with theme
- [x] Spacing and padding proper
- [x] No overlapping text
- [x] Readable on all screen sizes

---

**Visual Guide Complete!** ✅ Production quality display! 🎉

