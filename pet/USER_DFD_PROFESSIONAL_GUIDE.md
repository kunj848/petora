# USER DFD LEVEL 1 - PROFESSIONAL ENTITY/PROCESS FORMAT GUIDE
## Converting to Professional DFD with Draw.io Shapes

**Date**: March 26, 2026
**Status**: Complete Reference Guide for Professional DFD Format
**Purpose**: Show proper DFD symbols and entities for User/Adopter operations

---

# 🎨 PROFESSIONAL DFD FORMAT STRUCTURE

## DFD ELEMENTS EXPLAINED

### 1. EXTERNAL ENTITIES (Circles)
```
┌─────────────┐
│             │
│  Adopter    │
│    User     │
│             │
└─────────────┘

┌─────────────┐
│  Shelter    │
│   Backend   │
└─────────────┘

┌─────────────┐
│    FCM      │
│    Service  │
└─────────────┘
```

**Purpose**: Represent people/systems OUTSIDE the system boundary
**Examples**: User, Shelter, External APIs

### 2. PROCESSES (Rectangles)
```
┌──────────────┐
│    1.0       │
│ User Auth    │
└──────────────┘

┌──────────────┐
│    2.0       │
│ Pet Discovery│
└──────────────┘
```

**Purpose**: Operations that transform data
**Format**: "X.Y Process Name"
**Rules**: All data entering = all data leaving (balanced)

### 3. DATA STORES (Parallel Lines)
```
═══════════════════════════════════
    /users (Firestore Collection)
═══════════════════════════════════

═══════════════════════════════════
   /pets (Pet Data Store)
═══════════════════════════════════

═══════════════════════════════════
 /adoptionRequests (Request Store)
═══════════════════════════════════
```

**Purpose**: Store data (databases, files, cloud storage)
**Format**: Collection name + path
**No Logic**: Just storage

### 4. DATA FLOWS (Arrows)
```
User ──[Credentials]──→ Process
            ↓
     Data Store
            ↓
Process ──[Results]──→ User
```

**Purpose**: Show data movement
**Labels**: What data flows (name it!)
**Direction**: Arrows show direction of flow

---

# 📊 COMPLETE USER DFD LEVEL 1 - PROFESSIONAL FORMAT

```
┌─────────────────────────────────────────────────────────────────────────┐
│                    DFD LEVEL 1: ADOPTER USER OPERATIONS                 │
│                         (Professional Format)                            │
└─────────────────────────────────────────────────────────────────────────┘


EXTERNAL ENTITIES:
═══════════════════════════════════════════════════════════════════════════

    ┌─────────────────┐          ┌──────────────────┐
    │                 │          │                  │
    │  Adopter User   │          │  Shelter Backend │
    │  (External)     │          │  (External)      │
    │                 │          │                  │
    └────────┬────────┘          └────────┬─────────┘
             │                            │
             │        ┌──────────────┐   │
             │        │    FCM       │   │
             └────────│  Notifications   │
                      │   (External) │   │
                      └──────────────┘   │


PROCESSES & DATA FLOWS:
═══════════════════════════════════════════════════════════════════════════

     Adopter User
            │
            │ [Email, Password, Details]
            ▼
      ┌──────────────┐
      │     1.0      │
      │  User Auth & │─────[Firebase Auth]─────→ Users Store
      │  Registration│                          ═════════════
      └──────┬───────┘                          /users {uid}
             │
             │ [Auth Token, Profile]
             ▼
      ┌──────────────┐
      │  Dashboard   │
      │  (Ready)     │
      └──────┬───────┘
             │
      ┌──────┴──────┬──────────────┐
      │             │              │
      ▼             ▼              ▼
 ┌─────────┐  ┌─────────┐  ┌──────────────┐
 │  2.0    │  │  2.1    │  │    2.2       │
 │ Browse  │  │ Search  │  │ View Details │
 │ Pets    │  │ Pets    │  │ & Medical    │
 └────┬────┘  └────┬────┘  └──────┬───────┘
      │            │              │
      │     ┌──────┘──────┐       │
      │     ▼             ▼       │
      │  Pets Store     Favorites │
      │  ═════════════════════════ │
      │  /pets {petId}            │
      │                            │
      └────────────┬───────────────┘
                   │ [Selected Pet]
                   ▼
            ┌──────────────┐
            │     3.0      │
            │  Submit      │─────[Request Data]─────→ Requests Store
            │  Adoption    │                         ════════════════
            │  Request     │                   /adoptionRequests {reqId}
            └──────┬───────┘
                   │ [Request ID, Confirmation]
                   ▼
            ┌──────────────┐
            │     4.0      │
            │  Track       │◄──[Status Updates]──── Requests Store
            │  Request     │                        ════════════════
            │  Status      │
            └──────┬───────┘
                   │ [PENDING/APPROVED/REJECTED]
                   ▼
      [PENDING]  [APPROVED ✅]  [REJECTED ❌]
                     │
                     ▼ [Notification Event]
                  FCM Service
                  (External)
                     │
                     │ [Push Notification]
                     ▼
                Adopter User


DATA STORES (Firestore):
═══════════════════════════════════════════════════════════════════════════

╔═════════════════════════════════════╗
║     1. USERS STORE (/users)         ║
╠═════════════════════════════════════╣
║ • uid (Primary Key)                 ║
║ • email, name, phone                ║
║ • address, role (CLIENT)            ║
║ • clientId, createdAt               ║
╚═════════════════════════════════════╝

╔═════════════════════════════════════╗
║      2. PETS STORE (/pets)          ║
╠═════════════════════════════════════╣
║ • petId (Primary Key)               ║
║ • name, breed, age, gender          ║
║ • size, color, microchip            ║
║ • medicalStatus, vaccinationStatus  ║
║ • adoptionStatus, shelterId         ║
║ • imageUrl, description             ║
╚═════════════════════════════════════╝

╔═════════════════════════════════════╗
║ 3. ADOPTION REQUESTS STORE          ║
║    (/adoptionRequests)              ║
╠═════════════════════════════════════╣
║ • requestId (Primary Key)           ║
║ • petId (Foreign Key)               ║
║ • userId (Foreign Key)              ║
║ • status (PENDING/APPROVED/REJECTED)║
║ • submittedAt, reviewedAt           ║
║ • shelterNotes, adoptionDate        ║
╚═════════════════════════════════════╝

╔═════════════════════════════════════╗
║   4. FAVORITES STORE (/favorites)   ║
╠═════════════════════════════════════╣
║ • userId (Primary Key)              ║
║ • petIds[] (Array)                  ║
║ • savedDate                         ║
╚═════════════════════════════════════╝


PROCESS DESCRIPTIONS:
═══════════════════════════════════════════════════════════════════════════

PROCESS 1.0: USER AUTH & REGISTRATION
─────────────────────────────────────
Inputs:
  ├─ Email
  ├─ Password
  ├─ Name, Phone, Address
  └─ Role: CLIENT

Processing:
  ├─ Validate email format
  ├─ Validate password strength
  ├─ Create Firebase Auth user
  ├─ Verify email (send link)
  └─ Create Firestore document

Outputs:
  ├─ Auth Token
  ├─ User Profile
  ├─ Client ID
  └─ FCM Token Request

Data Store Used:
  └─ /users (Write operation)


PROCESS 2.0: PET DISCOVERY & SEARCH
──────────────────────────────────
Sub-processes:
  
  2.1 BROWSE PETS:
      Input:  User Navigation
      Process: Query /pets collection (no filters)
      Output:  Pet List (Grid)
      Store:   Read /pets
  
  2.2 SEARCH PETS:
      Input:  Search keywords, Filters
      Process: Build Firestore query
      Output:  Filtered Pet List
      Store:   Read /pets
  
  2.3 VIEW FAVORITES:
      Input:  User Request
      Process: Load saved pet IDs
      Output:  Favorites List
      Store:   Read /favorites


PROCESS 3.0: SUBMIT ADOPTION REQUEST
────────────────────────────────────
Inputs:
  ├─ Selected Pet ID
  ├─ User Data (pre-filled)
  ├─ Consent Checkboxes (✓)
  └─ Optional: Comments

Processing:
  ├─ Validate form fields
  ├─ Generate Request ID
  ├─ Create document with status=PENDING
  ├─ Record timestamp
  └─ Trigger notification to shelter

Outputs:
  ├─ Request Confirmation
  ├─ Request ID
  └─ Notification Event

Data Stores Used:
  ├─ Write: /adoptionRequests
  └─ Read: /users (for data)


PROCESS 4.0: TRACK REQUEST STATUS
─────────────────────────────────
Inputs:
  ├─ User Request (View My Requests)
  └─ Request ID

Processing:
  ├─ Query /adoptionRequests collection
  ├─ Filter by userId
  ├─ Sort by date
  ├─ Check current status
  └─ Listen for status changes

Outputs:
  ├─ Request List
  ├─ Status (PENDING/APPROVED/REJECTED)
  ├─ Decision Details
  └─ Next Actions

Data Stores Used:
  ├─ Read: /adoptionRequests
  ├─ Listen: Real-time updates
  └─ Display: Status changes


EXTERNAL INTERFACES:
═══════════════════════════════════════════════════════════════════════════

ADOPTER USER:
  ├─ Sends: Login credentials, search queries, requests
  └─ Receives: Notifications, status updates, pet lists

SHELTER BACKEND:
  ├─ Receives: Request submissions, approval data
  └─ Sends: Status updates, medical records, shelter info

FCM NOTIFICATIONS:
  ├─ Triggers: Request status changes, reminders
  └─ Delivers: Push notifications to device
```

---

# 🎯 PROPER DFD SYMBOLS FOR DRAW.IO

## Symbol Reference

| Symbol | Name | Use | Shape |
|--------|------|-----|-------|
| ⭕ | External Entity | User, external system | Circle/Ellipse |
| ▭ | Process | Data transformation | Rectangle |
| ═══ | Data Store | Database, collection | Parallel Lines |
| → | Data Flow | Data movement | Arrow with label |

## Draw.io Configuration

### For External Entities:
```
Style: Ellipse
Fill: Bright Color (Green/Orange/Red)
Font: Bold, White
Size: 140x80
```

### For Processes:
```
Style: Rounded Rectangle
Fill: Blue (#2196F3)
Font: Bold, White
Size: 100x80-100
Format: "X.Y ProcessName"
```

### For Data Stores:
```
Style: Two horizontal lines (or rectangle)
Label: Below with path (/users, /pets, etc.)
Fill: Light gray
Font: Small, monospace for path
```

### For Data Flows:
```
Style: Orthogonal arrows
Label: Data name (small font)
Color: Blue or Black
Direction: Clear from source to target
```

---

# 📋 COMPLETE ADOPTER USER DFD CHECKLIST

## Elements to Include:

### External Entities:
- ☑ Adopter User
- ☑ Shelter Backend
- ☑ FCM Service

### Processes:
- ☑ 1.0 User Auth & Registration
- ☑ 2.0 Pet Discovery (Browse, Search, Favorites)
- ☑ 3.0 Submit Adoption Request
- ☑ 4.0 Track Request Status

### Data Stores:
- ☑ /users (Authentication, Profile)
- ☑ /pets (Pet Listings)
- ☑ /adoptionRequests (Requests)
- ☑ /favorites (Saved Pets)

### Data Flows:
- ☑ User → Process (Input data)
- ☑ Process → Store (Write data)
- ☑ Store → Process (Read data)
- ☑ Process → User (Results)
- ☑ Process → External (Notifications)

---

# 🎨 COLOR CODING

```
External Entities:
  🟢 Green (#4CAF50): Adopter User (Primary)
  🟠 Orange (#FF9800): Shelter Backend
  🔴 Red (#F44336): FCM/External Services

Processes:
  🔵 Blue (#2196F3): All transformation processes

Data Stores:
  ⚪ Light Gray: Database/Collection labels

Data Flows:
  ⬛ Black: Normal data flow
  ⬜ Arrows: Direction indicator
```

---

# 📖 HOW TO BUILD IN DRAW.IO

## Step 1: Add External Entities
1. Insert → Shapes → Ellipse (4 times)
2. Label: Adopter User, Shelter, FCM, etc.
3. Color: Green, Orange, Red
4. Position: Corners/edges

## Step 2: Add Processes
1. Insert → Shapes → Rectangle
2. Label: "1.0 Auth", "2.0 Discovery", etc.
3. Color: Blue
4. Position: Center area
5. Round corners: Yes

## Step 3: Add Data Stores
1. Insert → Shapes → Line (2 times per store)
2. Close to form parallel lines
3. Label below: /users, /pets, /adoptionRequests
4. Color: Light gray

## Step 4: Add Data Flows
1. Insert → Connector → Orthogonal
2. Draw from source to target
3. Label: Data name (Request, Response, etc.)
4. Arrow: Plain (not filled)

## Step 5: Arrange & Balance
1. Check data in = data out per process
2. All stores labeled correctly
3. All external entities positioned
4. Clear, readable flow

---

# ✅ VALIDATION CHECKLIST

After creating DFD, verify:

- ☑ All external entities are circles
- ☑ All processes are rectangles
- ☑ All data stores are parallel lines
- ☑ Each process has number (1.0, 2.0, etc.)
- ☑ All data flows labeled
- ☑ No unlabeled arrows
- ☑ Entities positioned at boundaries
- ☑ Processes in center
- ☑ Stores distributed appropriately
- ☑ Color scheme consistent
- ☑ Font sizes readable
- ☑ Data balanced (in = out)

---

# 📊 COMPARISON TABLE

| Aspect | Professional DFD | Current Format |
|--------|-----------------|-----------------|
| Entities | Circles | Mixed shapes |
| Processes | Rectangles | Rounded rects |
| Stores | Parallel lines | Rectangles |
| Numbering | 1.0, 2.0, 2.1 | Process names |
| Data Flows | Labeled arrows | Labeled arrows |
| Layout | Boundary-driven | Flow-driven |
| Structure | Formal DFD | Process flow |

---

# 🎓 FINAL STRUCTURE SUMMARY

```
┌─────────────────────────────────────────────────────┐
│          PROFESSIONAL USER DFD LEVEL 1              │
├─────────────────────────────────────────────────────┤
│                                                     │
│ External │        PROCESSES       │ External │     │
│ Entities │ (Data Transformations) │ Systems  │     │
│          │                        │          │     │
│ Adopter  │   ┌──────────────┐    │ Shelter  │     │
│   ⭕     │   │    1.0 Auth  │    │   ⭕     │     │
│          │   └──────────────┘    │          │     │
│          │   ┌──────────────┐    │   FCM    │     │
│          │───│  2.0 Discover├────│   ⭕     │     │
│          │   └──────────────┘    │          │     │
│          │   ┌──────────────┐    │          │     │
│          │───│  3.0 Submit  ├────│──────────│     │
│          │   └──────────────┘    │          │     │
│          │   ┌──────────────┐    │          │     │
│          │───│  4.0 Track   ├────│──────────│     │
│          │   └──────────────┘    │          │     │
│          │                        │          │     │
│    DATA STORES                              │     │
│    ═════════════════════════════════════════│     │
│    /users, /pets, /requests, /favorites    │     │
│                                                     │
└─────────────────────────────────────────────────────┘
```

---

# 🚀 NEXT STEPS

1. Open draw.io
2. Import DRAWIO_USER_DFD_LEVEL1.xml
3. Enhance with professional DFD shapes:
   - Keep circles for entities
   - Keep rectangles for processes
   - Add parallel lines for data stores
   - Label all flows
4. Export as JPG
5. Use in documentation

---

**Status**: ✅ Professional DFD Format Guide Complete

This shows the proper way to create a professional DFD Level 1 diagram with correct symbols, structure, and data flow representation.


