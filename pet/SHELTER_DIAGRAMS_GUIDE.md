# SHELTER DIAGRAMS - COMPLETE GUIDE WITH JPG REPRESENTATIONS
## Shelter Review Sequence & DFD Level 1

**Created**: March 26, 2026
**Files**: 2 professional diagrams ready for JPG export
**Status**: ✅ 100% READY

---

# 📦 FILES CREATED

## File 1: DRAWIO_SHELTER_SEQUENCE.xml ✅
**Diagram Type**: Sequence Diagram
**Purpose**: Shelter Review Process (Step-by-Step)
**Elements**: 14 interaction steps, 4 actors, timelines

## File 2: DRAWIO_SHELTER_DFD_LEVEL1.xml ✅
**Diagram Type**: DFD Level 1 (Data Flow Diagram)
**Purpose**: Complete Shelter Operations
**Processes**: 2 main (Manage Pets, Review Requests)

---

# 🎨 VISUAL REPRESENTATIONS (JPG FORMAT)

## DIAGRAM 1: SHELTER REVIEW SEQUENCE

```
┌────────────────────────────────────────────────────────────────────────┐
│                   SHELTER REVIEW SEQUENCE DIAGRAM                      │
├────────────────────────────────────────────────────────────────────────┤
│                                                                        │
│  Shelter Admin │ Android App │ Firestore │ Firebase FCM │ Adopter    │
│       │        │      │      │     │     │      │      │     │      │
│       │        │      │      │     │     │      │      │     │      │
│◄─────────────────────────────────────────────────────────────────────┤
│ 1.Notification │      │      │     │     │      │      │ PUSH       │
│       │        │      │      │     │     │      │      │     │      │
│       │        │      │      │     │     │      │      │     │      │
│───────┼───────>│      │      │     │     │      │      │     │      │
│ 2.Open │       │      │      │     │     │      │      │     │      │
│ Dashboard     │      │      │     │     │      │      │     │      │
│       │        │      │      │     │     │      │      │     │      │
│       │───────────────┼─────>│     │     │      │      │     │      │
│ 3.Fetch Requests    │      │     │     │      │      │     │      │
│       │        │      │      │     │     │      │      │     │      │
│       │        │      │<─────┼─────┤     │      │      │     │      │
│ 4.Return List │     │     │      │      │     │      │
│       │        │      │      │     │     │      │      │     │      │
│       │<───────┼──────┼──────┼─────┤     │      │      │     │      │
│ 5.View Details│      │     │     │      │      │     │      │
│       │        │      │      │     │     │      │      │     │      │
│       │        │      │      │     │     │      │      │     │      │
│ 6.Review Info │      │     │     │      │      │     │      │
│       │        │      │      │     │     │      │      │     │      │
│───────┼───────>│      │      │     │     │      │      │     │      │
│ 7.Decision    │      │      │     │     │      │      │     │      │
│ + Notes       │      │      │     │     │      │      │     │      │
│       │        │      │      │     │     │      │      │     │      │
│       │───────────────┼─────>│     │     │      │      │     │      │
│ 8.Submit Approval  │      │     │      │      │     │      │
│       │        │      │      │     │     │      │      │     │      │
│       │        │      │<─────┼─────┤     │      │      │     │      │
│ 9.Update Status    │     │      │      │     │      │
│       │        │      │      │     │     │      │      │     │      │
│       │        │      │<─────┼─────┤     │      │      │     │      │
│ 10.Update Pet     │     │      │      │     │      │
│       │        │      │      │     │     │      │      │     │      │
│       │───────────────┼─────────────┼─────┼──────┼──────┼─────┼──────>│
│ 11.Trigger FCM   FCM Delivery    Device Online   Push Received   │
│       │        │      │      │     │     │      │      │     │      │
│───────┼───────>│      │      │     │     │      │      │     │      │
│ 14.Confirm    │      │     │     │      │      │     │      │
│       │        │      │      │     │     │      │      │     │      │
│  ✓ APPROVED   │      │     │     │      │      │ ✓ APPROVED  │      │
│              │      │     │     │      │      │    │      │
│              │      │     │     │      │      │    │      │
│              ▼      ▼     ▼     ▼      ▼      ▼    ▼      │
│         ◄────────────────────────────────────────────────┤
│         Adopter Opens App → Sees Approval → Download Records
│
└────────────────────────────────────────────────────────────────────────┘

LEGEND:
──────> Request/Response Arrow
◄────── Two-way Communication
Solid   Synchronous Call
Dotted  Asynchronous (FCM)
```

### Interaction Steps Detailed:

```
1. NOTIFICATION → Shelter receives FCM push about new request
2. DASHBOARD   → Opens Android app to view requests
3. QUERY       → App queries Firestore for pending requests
4. RESPONSE    → Firestore returns list of pending requests
5. DETAILS     → Shelter views full request details
6. REVIEW      → Reviews adopter info & pet medical history
7. DECISION    → Shelter makes approval/rejection decision
8. SUBMIT      → Submits decision with optional notes
9. UPDATE_REQ  → Firestore updates request status & timestamp
10. UPDATE_PET → Firestore updates pet adoption status
11. FCM_NOTIFY → Triggers FCM notification to adopter
12. FCM_QUEUE  → FCM queues message for device delivery
13. DELIVERED  → Push notification delivered to adopter's device
14. CONFIRM    → Shows confirmation to shelter admin

RESULT: Request APPROVED ✓ → Pet Status = ADOPTED → Adopter Notified 🔔
```

---

## DIAGRAM 2: SHELTER DFD LEVEL 1

```
┌────────────────────────────────────────────────────────────────────────┐
│              DFD LEVEL 1: SHELTER OPERATIONS & MANAGEMENT              │
├────────────────────────────────────────────────────────────────────────┤
│                                                                        │
│                    SHELTER ADMIN LOGS IN                              │
│                            │                                          │
│                            ▼                                          │
│                    ┌─────────────────┐                               │
│                    │ DASHBOARD MENU  │                               │
│                    ├─────────────────┤                               │
│                    │ 1. Manage Pets  │                               │
│                    │ 2. Review Reqs  │                               │
│                    │ 3. Med Records  │                               │
│                    │ 4. Statistics   │                               │
│                    └────────┬────────┘                               │
│                             │                                        │
│          ┌──────────────────┼──────────────────┐                     │
│          │                  │                  │                     │
│          ▼                  ▼                  ▼                     │
│    ┌──────────────┐  ┌──────────────┐  ┌──────────────┐            │
│    │ MANAGE PETS  │  │ REVIEW REQ   │  │ MED RECORDS  │            │
│    │              │  │              │  │              │            │
│    ├──────────────┤  ├──────────────┤  ├──────────────┤            │
│    │ 1. Add Pet   │  │ 1. View List │  │ 1. Select Pet│            │
│    │ 2. Edit Pet  │  │ 2. Details   │  │ 2. View Hist │            │
│    │ 3. Delete Pet│  │ 3. APPROVE   │  │ 3. Add Record│            │
│    └────────┬─────┘  │ 4. REJECT    │  │ 4. Upload    │            │
│             │        │ 5. Notes     │  │ 5. Update    │            │
│             │        └────────┬─────┘  └────────┬─────┘            │
│             │                 │                 │                   │
│             │         ┌───────▼────────┐        │                   │
│             │         │  DECISION BOX  │        │                   │
│             │         │  APPROVE/REJECT│        │                   │
│             │         └───┬────────┬───┘        │                   │
│             │             │        │            │                   │
│             │        YES  │        │  NO        │                   │
│             │             │        │            │                   │
│             │             ▼        ▼            │                   │
│             │      ┌────────┐  ┌────────┐      │                   │
│             │      │ APPROVE │ │ REJECT │      │                   │
│             │      │ ✓ Status│ │ ✗ Status      │                   │
│             │      │ Pet=ADO │ │ Pet=AVAIL      │                   │
│             │      └────┬────┘  └────┬──┘      │                   │
│             │           │            │         │                   │
│             │           └────┬───────┘         │                   │
│             │                │                 │                   │
│             │                ▼                 │                   │
│             │      ┌──────────────────┐        │                   │
│             │      │ TRIGGER FCM      │        │                   │
│             │      │ Notify Adopter   │        │                   │
│             │      └────────┬─────────┘        │                   │
│             │               │                   │                   │
│             ▼               ▼                   ▼                   │
│      ┌────────────┐  ┌────────────┐  ┌─────────────────┐           │
│      │FIRESTORE DB│  │FIREBASE FCM│  │ FIREBASE STORAGE│           │
│      │            │  │            │  │                 │           │
│      │ /pets      │  │  Messaging │  │  /petImages     │           │
│      │ /requests  │  │  Service   │  │  /documents     │           │
│      │ /medical   │  │            │  │                 │           │
│      └────────────┘  └────────────┘  └─────────────────┘           │
│                                                                      │
│                  ✓ SHELTERS CAN:                                   │
│          Add/Edit/Delete Pets                                       │
│          Review Adoption Requests                                   │
│          Approve or Reject Requests                                 │
│          Manage Medical Records                                     │
│          View Statistics & Analytics                                │
│                                                                      │
└────────────────────────────────────────────────────────────────────┘
```

### Process Details:

```
PROCESS 1: MANAGE PETS
═══════════════════════

Option 1: ADD NEW PET
├─ Form Fields:
│  ├─ Name, Breed, Age (required)
│  ├─ Size (Small/Medium/Large)
│  ├─ Color, Gender
│  ├─ Medical Status
│  ├─ Vaccination Status
│  └─ Upload Image
├─ Validation:
│  └─ All required fields filled
└─ Save: /pets/{petId} in Firestore

Option 2: EDIT EXISTING PET
├─ Select Pet from List
├─ Modify Details
├─ Update Medical Info
└─ Save Changes

Option 3: DELETE/ARCHIVE PET
├─ Confirm Deletion
├─ Archive Records
└─ Keep History for Reports


PROCESS 2: REVIEW ADOPTION REQUESTS
════════════════════════════════════

Step 1: VIEW PENDING REQUESTS
├─ Display List with:
│  ├─ Adopter Name
│  ├─ Pet Name
│  ├─ Submission Date
│  └─ Days Waiting

Step 2: REVIEW DETAILS
├─ Adopter Information:
│  ├─ Name, Email, Phone
│  ├─ Address, Profile
│  └─ Previous Adoptions
├─ Pet Information:
│  ├─ Full Details
│  ├─ Medical History
│  └─ Vaccination Records

Step 3: MAKE DECISION
├─ Option A: APPROVE ✓
│  └─ Update Status
│  └─ Set Pet = ADOPTED
│  └─ Record Approval Date
│
├─ Option B: REJECT ✗
│  └─ Update Status
│  └─ Keep Pet AVAILABLE
│  └─ Add Feedback

Step 4: NOTIFY ADOPTER
└─ Trigger FCM → Push Notification
   ├─ If Approved: "Congratulations!"
   └─ If Rejected: "We're sorry..."


FIRESTORE UPDATES:
══════════════════

/adoptionRequests/{requestId}
├─ status: "APPROVED" or "REJECTED"
├─ reviewedAt: timestamp
├─ shelterNotes: feedback
└─ adoptionDate: if approved

/pets/{petId}
├─ adoptionStatus: "ADOPTED" (if approved)
└─ adoptionDate: timestamp


RESULT:
════════
✓ Request Status Updated
✓ Pet Status Updated
✓ Adopter Notified via FCM
✓ Medical Records Accessible
✓ Complete Audit Trail
```

---

# 🚀 HOW TO EXPORT TO JPG

## Step 1: Open draw.io
```
Go to: https://www.draw.io/
```

## Step 2: Import Shelter Sequence Diagram
```
1. File → Open → Device
2. Select: DRAWIO_SHELTER_SEQUENCE.xml
3. Wait for load (20-30 sec)
```

## Step 3: Export as JPG
```
1. File → Export As → JPG
2. Settings:
   ├─ Zoom: 150%
   ├─ Quality: 100%
   ├─ Background: White
   └─ Size: Auto
3. Click: Export
4. Save: SHELTER_SEQUENCE.jpg
```

## Step 4: Repeat for Shelter DFD
```
1. File → Open → Device
2. Select: DRAWIO_SHELTER_DFD_LEVEL1.xml
3. File → Export As → JPG
4. Save: SHELTER_DFD_LEVEL1.jpg
```

---

# 📊 EXPECTED JPG OUTPUT SIZES

```
SHELTER_SEQUENCE.jpg
├─ Width: 1200 px
├─ Height: 1200 px
├─ File Size: ~300 KB
└─ Quality: Professional

SHELTER_DFD_LEVEL1.jpg
├─ Width: 1200 px
├─ Height: 1800 px
├─ File Size: ~350 KB
└─ Quality: Professional
```

---

# 📂 FILE LOCATIONS

Both files are ready in:
```
C:\Users\Kunj_Khatri\AndroidStudioProjects\final_project\pet\

DRAWIO_SHELTER_SEQUENCE.xml      (~2.5 KB)
DRAWIO_SHELTER_DFD_LEVEL1.xml    (~3.2 KB)
```

---

# 🎨 COLOR SCHEME

| Color | Meaning | Elements |
|-------|---------|----------|
| 🟢 GREEN | Start/End/Success | Start, End, Approve |
| 🔵 BLUE | Process/Data | Forms, Operations, App |
| 🟠 ORANGE | Decision/Important | Menu, Decision Box |
| 🔴 RED | Rejection/Error | Reject, Error States |
| 🟣 PURPLE | Cloud Services | Firestore, FCM |

---

# ✅ QUALITY CHECKLIST

After exporting each JPG:

### Shelter Sequence Diagram
- ☑ All 4 actors visible (Admin, App, Firestore, FCM)
- ☑ 14 interaction steps clear
- ☑ Timeline flows left to right
- ☑ Messages labeled with numbers
- ☑ Colors distinct

### Shelter DFD Level 1
- ☑ Dashboard menu at top
- ☑ 3 process boxes clear
- ☑ Decision diamond visible
- ☑ Database connections shown
- ☑ All text readable

---

# 📋 USE CASES

## Shelter Sequence Diagram - Use For:
- Technical documentation
- Developer training
- System design presentations
- Understanding interaction flow
- Sequence of operations

## Shelter DFD Level 1 - Use For:
- Business process documentation
- Shelter feature overview
- Process flow diagrams
- Stakeholder presentations
- System requirements
- Operational procedures

---

# 🎯 NEXT STEPS

1. Go to: https://www.draw.io/
2. Import: DRAWIO_SHELTER_SEQUENCE.xml
3. Verify: Diagram looks correct
4. Export: As SHELTER_SEQUENCE.jpg
5. Repeat: For SHELTER_DFD_LEVEL1.xml
6. Save: Both JPGs in project folder
7. Use: In Word, PowerPoint, documentation

---

# ✨ SUMMARY

**2 Professional Shelter Diagrams Created:**
✅ DRAWIO_SHELTER_SEQUENCE.xml
✅ DRAWIO_SHELTER_DFD_LEVEL1.xml

**Ready for JPG Export:**
✅ Just import to draw.io
✅ Click Export
✅ Save as JPG
✅ Use in any document

**Total Time**: 10 minutes to export both

---

**Status**: ✅ **100% COMPLETE & READY**

Open draw.io and start exporting now! 🚀


