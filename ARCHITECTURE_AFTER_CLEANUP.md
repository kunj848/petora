# 🏗️ ARCHITECTURE DIAGRAM - AFTER CLEANUP

## System Overview

```
┌─────────────────────────────────────────────────────────────┐
│                    PETORA CLIENT MODULE                     │
│                                                             │
│  ┌──────────────────────────────────────────────────────┐  │
│  │         ClientAdoptionActivity                       │  │
│  │  (Host for Fragment)                                 │  │
│  └────────────────┬─────────────────────────────────────┘  │
│                   │                                          │
│                   ▼                                          │
│  ┌──────────────────────────────────────────────────────┐  │
│  │      ClientAdoptionFragment                          │  │
│  │  • Loads adoption requests                           │  │
│  │  • Sets up RecyclerView                              │  │
│  │  • Real-time Firestore listener                      │  │
│  │  • Swipe-to-delete functionality                     │  │
│  └────────────────┬─────────────────────────────────────┘  │
│                   │                                          │
│                   ▼                                          │
│  ┌──────────────────────────────────────────────────────┐  │
│  │      ClientRequestAdapter                            │  │
│  │  • Simple binding of adoption requests               │  │
│  │  • Status UI (Approved/Rejected/Pending)             │  │
│  │  • Pet display (name, breed, age, fees)              │  │
│  │  • Delete button click handler                       │  │
│  │  • Fees caching (optimization)                       │  │
│  └────────────────┬─────────────────────────────────────┘  │
│                   │                                          │
│                   ▼                                          │
│  ┌──────────────────────────────────────────────────────┐  │
│  │    item_adoption_request.xml                         │  │
│  │  • Pet image (ShapeableImageView)                    │  │
│  │  • Pet info (name, breed, age)                       │  │
│  │  • Fees display                                      │  │
│  │  • Status badge (Pending/Approved/Rejected)          │  │
│  │  • Delete button                                     │  │
│  └────────────────┬─────────────────────────────────────┘  │
│                   │                                          │
│                   ▼                                          │
│  ┌──────────────────────────────────────────────────────┐  │
│  │         Firebase Firestore                           │  │
│  │  Collections:                                        │  │
│  │  • AdoptionRequests (status, petId, userId, etc.)    │  │
│  │  • Pets (fees, name, breed, age, imageUrl, etc.)     │  │
│  └──────────────────────────────────────────────────────┘  │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

---

## Data Flow Diagram

```
┌─────────────────────────────────────────────────────────────┐
│                    DATA FLOW                                │
│                                                             │
│  1. LOAD ADOPTION REQUESTS                                  │
│     ┌──────────────────────────┐                            │
│     │ ClientAdoptionFragment   │                            │
│     │ loads all requests       │                            │
│     │ where userId == currentId│                            │
│     └──────────┬───────────────┘                            │
│                ▼                                            │
│     ┌──────────────────────────┐                            │
│     │ Real-time Listener       │                            │
│     │ addSnapshotListener()    │                            │
│     └──────────┬───────────────┘                            │
│                ▼                                            │
│     ┌──────────────────────────┐                            │
│     │ DocumentSnapshot[]       │                            │
│     │ passed to Adapter        │                            │
│     └──────────┬───────────────┘                            │
│                │                                            │
│  2. BIND EACH ITEM                                          │
│     ┌──────────────────────────┐                            │
│     │ ClientRequestAdapter     │                            │
│     │ .onBindViewHolder()      │                            │
│     └──────────┬───────────────┘                            │
│                ├─► Get petId from document                  │
│                ├─► Check fees cache                         │
│                │   ├─ If cached: use immediately           │
│                │   └─ If not: fetch from Pets collection   │
│                ├─► Get status from document                │
│                ├─► Display pet image                       │
│                ├─► Display status badge                    │
│                └─► Attach delete handler                   │
│                                                             │
│  3. USER ACTION: DELETE                                     │
│     ┌──────────────────────────┐                            │
│     │ User clicks Delete       │                            │
│     └──────────┬───────────────┘                            │
│                ▼                                            │
│     ┌──────────────────────────┐                            │
│     │ Confirmation Dialog      │                            │
│     └──────────┬───────────────┘                            │
│                ▼                                            │
│     ┌──────────────────────────┐                            │
│     │ Delete from Firestore    │                            │
│     │ .delete()                │                            │
│     └──────────┬───────────────┘                            │
│                ▼                                            │
│     ┌──────────────────────────┐                            │
│     │ List updates             │                            │
│     │ via snapshot listener    │                            │
│     └──────────────────────────┘                            │
└─────────────────────────────────────────────────────────────┘
```

---

## Component Interaction

```
CLIENT ADOPTION ACTIVITY
    │
    └─► FRAGMENT: ClientAdoptionFragment
            │
            ├─ Real-time Listener (Firestore)
            │   └─► Query: AdoptionRequests
            │       where userId == currentUserId
            │
            └─► RecyclerView
                    │
                    └─► ADAPTER: ClientRequestAdapter
                            │
                            ├─ For each DocumentSnapshot
                            │   ├─ Extract petId, status
                            │   ├─ Fetch fees (with cache)
                            │   └─ Bind to ViewHolder
                            │
                            └─► LAYOUT: item_adoption_request.xml
                                    │
                                    ├─ Pet Image
                                    ├─ Pet Name
                                    ├─ Breed
                                    ├─ Age
                                    ├─ Fees
                                    ├─ Status Badge
                                    └─ Delete Button
                                        │
                                        └─► DELETE
                                            └─ Firestore update
```

---

## Removed Components

```
❌ REMOVED (Not in system anymore)
│
├─ FrameLayout (flipContainer)
│  └─ Used for card flip animation
│
├─ ScrollView (backLayout)
│  ├─ Adopter Details (name, email, phone)
│  ├─ Pet Details Duplicate
│  ├─ QR Code Section
│  │  └─ QRCode Image Generation
│  │  └─ QR Value Display
│  └─ Fees Retrieval (complex async)
│
├─ AdoptionAdapter Methods
│  ├─ generateQrCode() - ❌ REMOVED
│  ├─ setupCardFlip() - ❌ REMOVED
│  ├─ fetchPetDetailsFromFirestore() - ❌ REMOVED
│  ├─ createBitmapFromBitMatrix() - ❌ REMOVED
│  └─ Complex async operations - ❌ REMOVED
│
├─ ClientRequestAdapter Methods
│  ├─ Flip confirmation dialog - ❌ REMOVED
│  ├─ Multi-level async operations - ❌ REMOVED
│  ├─ CardFlipAnimationHelper calls - ❌ REMOVED
│  └─ Complex Firestore queries - ❌ REMOVED
│
└─ External Dependencies
   └─ com.google.zxing.* (QR code library) - ❌ REFERENCES REMOVED
```

---

## Current Data Model

```
┌─ FIRESTORE COLLECTIONS
│
├─ AdoptionRequests
│  ├─ requestId (auto-generated)
│  ├─ userId
│  ├─ petId ◄─── KEY FOR FEES LOOKUP
│  ├─ petName
│  ├─ status ◄─── "Pending" | "Approved" | "Rejected"
│  ├─ timestamp
│  └─ (no inline form data)
│
├─ Pets
│  ├─ petId
│  ├─ name
│  ├─ breed
│  ├─ age
│  ├─ gender (if available)
│  ├─ imageUrl
│  ├─ Fees ◄─── USED FOR DISPLAY & CACHING
│  └─ (other pet details)
│
└─ Users (for future adopter info)
   ├─ userId
   ├─ name
   ├─ email
   ├─ phone
   └─ (profile info)
```

---

## Simplified Adapter Flow

```
onBindViewHolder(ViewHolder holder, int position)
│
├─ 1. GET DOCUMENT DATA
│  ├─ petName = doc.getString("petName")
│  ├─ breed = doc.getString("breed")
│  ├─ status = doc.getString("status")
│  └─ petId = doc.getString("petId")
│
├─ 2. BIND TO UI
│  ├─ holder.tvPetName.setText(petName)
│  ├─ holder.tvBreed.setText(breed)
│  ├─ holder.tvAgeGender.setText(age)
│  ├─ Glide.load(imageUrl).into(holder.ivPetImage)
│  └─ holder.tvStatus.setText(status)
│
├─ 3. SET STATUS BACKGROUND
│  ├─ if (APPROVED) → GREEN
│  ├─ else if (REJECTED) → RED
│  └─ else (PENDING) → YELLOW
│
├─ 4. FETCH FEES (OPTIMIZED)
│  ├─ if (feesCache.contains(petId))
│  │  └─ setFeesText(holder, cachedFees)
│  └─ else
│     ├─ db.collection("Pets").document(petId).get()
│     ├─ Extract fees
│     ├─ Cache fees
│     └─ setFeesText(holder, fees)
│
└─ 5. ATTACH LISTENERS
   └─ btnDelete.setOnClickListener()
      └─ deleteRequest()
```

---

## Performance Improvements

```
BEFORE ❌
│
├─ Card flip animation
│  └─ Multiple layout visibility changes
│
├─ Firestore queries
│  ├─ Query by petId
│  └─ Fallback query by petName
│
├─ Pet details fetch
│  ├─ Multiple async callbacks
│  └─ Complex null checking
│
├─ QR code generation
│  ├─ BitMatrix creation
│  ├─ Bitmap conversion
│  └─ Pixel-by-pixel drawing
│
└─ Handler delays
   └─ postDelayed for animation

AFTER ✅
│
├─ No animation
│  └─ Single layout rendering
│
├─ Firestore query
│  ├─ Direct document access by petId
│  └─ Single query per item
│
├─ No async complexity
│  ├─ Synchronous binding
│  └─ Cache reuse
│
├─ No QR generation
│  └─ Removed entirely
│
└─ No delays
   └─ Immediate rendering

RESULT: 
• Faster item binding
• Fewer network calls
• Reduced CPU usage
• Better memory efficiency
• Smoother RecyclerView scrolling
```

---

## Status Display Logic

```
┌─ STATUS DETERMINATION
│
├─ Get from Firestore: doc.getString("status")
│
├─ Values: "Pending" | "Approved" | "Rejected"
│
└─ UI Mapping:
   │
   ├─ "APPROVED"
   │  ├─ Badge Color: GREEN (bg_status_approved)
   │  ├─ Text: "Approved ✅"
   │  └─ Delete Button: HIDDEN
   │
   ├─ "REJECTED"
   │  ├─ Badge Color: RED (bg_status_rejected)
   │  ├─ Text: "Rejected ❌"
   │  └─ Delete Button: VISIBLE
   │
   └─ "PENDING"
      ├─ Badge Color: YELLOW (bg_status_pending)
      ├─ Text: "Processing..."
      └─ Delete Button: VISIBLE
```

---

## Summary

✅ **Clean Architecture**
- Simple one-way data flow
- No flip containers or animations
- Direct Firestore queries
- Optimized with caching

✅ **Performance**
- Faster rendering
- Fewer network calls
- Reduced CPU usage
- Better UX

✅ **Maintainability**
- Less code to maintain
- Clear responsibilities
- Easy to modify
- Production-ready

---

*Architecture Diagram Generated: March 21, 2026*  
*Status: ✅ Production Ready*

