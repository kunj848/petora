# PET ADOPTION & MANAGEMENT SYSTEM
## Detailed Diagrams & Visual References
### For Use in Documentation and Presentations

---

# TABLE OF CONTENTS

1. Complete DFD Diagrams
2. ER Diagram Details
3. Use Case Diagrams
4. Sequence Diagrams
5. System Flow Diagrams
6. UI Mockup Descriptions
7. Timeline Gantt Chart
8. Class Diagram
9. Component Diagram
10. Deployment Diagram

---

# SECTION 1: COMPLETE DFD DIAGRAMS

## 1.1 DFD Level 0 - Context Diagram

```
┌────────────────────────────────────────────────────────────┐
│                   SYSTEM BOUNDARY                          │
│                                                            │
│        ┌──────────────────────────────────────┐           │
│        │  Pet Adoption & Management System    │           │
│        └──────────────────────────────────────┘           │
│                        (0)                                 │
│                                                            │
└────────────────────────────────────────────────────────────┘

              │           │           │
    ┌─────────┘           │           └─────────┐
    │                     │                     │
    ▼                     ▼                     ▼
┌─────────┐         ┌────────────┐      ┌──────────────┐
│ Adopter │         │ Notifications     │  Firebase    │
│         │         │ Service    │      │  Cloud       │
└─────────┘         └────────────┘      │  Services    │
                                        └──────────────┘
    │                     │                     │
    │                     │                     │
    ├─ Pet search data    ├─ Status updates     ├─ Sync data
    ├─ Requests           ├─ Notifications      ├─ Auth tokens
    ├─ Status tracking    └─ Email/Push notifs  ├─ Store images
    │                                          └─ Backups
    ▼
┌────────────────────────────────────────────────────────────┐
│        Firestore Database                                  │
│  • Users Collection                                        │
│  • Pets Collection                                         │
│  • Adoption Requests Collection                            │
│  • Medical Records Collection                              │
└────────────────────────────────────────────────────────────┘

    ▲                     │                     ▲
    │                     │                     │
    ▼                     ▼                     ▼
┌─────────┐         ┌────────────┐      ┌──────────────┐
│ Adopter │         │  Shelter   │      │ Firebase     │
│ Results │         │  Feedback  │      │ Response     │
└─────────┘         └────────────┘      └──────────────┘
    │                     │                     │
    └─────────┬───────────┘─────────────────────┘
              │
    Updated Dashboard & Notifications
```

**Data Dictionary:**

| Data Flow | From | To | Description | Format |
|-----------|------|----|----|--|
| Pet Search | Adopter | System | Search criteria, filters | JSON |
| Adoption Request | Adopter | System | Form data, consent | JSON |
| Status Update | System | Adopter | Request status, decision | JSON |
| Pet Listings | Shelter | System | Pet info, medical records | JSON |
| Request Approval | Shelter | System | Decision, comments | JSON |
| Notification | System | Adopter/Shelter | Push notification payload | JSON |
| Cloud Sync | System | Firebase | Data synchronization | Firestore format |

---

## 1.2 DFD Level 1 - Detailed Process Decomposition

### PROCESS 1.0: AUTHENTICATION AND USER MANAGEMENT

```
                    ┌──────────────┐
                    │  User Input  │
                    │ (Email, Pass)│
                    └───────┬──────┘
                            │
                            ▼
                    ┌──────────────────┐
                    │   Validate       │
                    │   Input Format   │
                    │   & Password     │
                    │   Strength       │
                    └───────┬──────────┘
                            │
                    ┌───────▼────────┐
                    │  Valid?        │
                    └───┬────────┬───┘
                        │        │
                   Yes  │        │  No
                        ▼        ▼
                    ┌─────┐  ┌──────────┐
                    │ (1) │  │ (Error)  │
                    └─────┘  │ Return   │
                        │    └──────────┘
                        ▼
            ┌───────────────────────────┐
            │ Check Email Exists in DB  │
            │ (Query Users Collection)  │
            └──────┬────────────────────┘
                   │
            ┌──────▼──────┐
            │ Email in DB?│
            └─┬─────┬─────┘
        Yes  │     │  No
             ▼     ▼
        ┌───────┐  ┌──────────────────┐
        │(Error)│  │ Call Firebase    │
        │Return │  │ Auth.createUser()│
        └───────┘  └────────┬─────────┘
                            │
                    ┌───────▼────────┐
                    │ Success?       │
                    └─┬──────────┬───┘
                      │         │
                 Yes  │         │  No
                      ▼         ▼
                    ┌─┐      ┌────────┐
                    │(2)    │(Error) │
                    └─┘     │Return  │
                      │     └────────┘
                      ▼
        ┌──────────────────────────┐
        │ Create User Document in  │
        │ Firestore (Users DB)     │
        │ with role & profile info │
        └───────────┬──────────────┘
                    │
                    ▼
        ┌──────────────────────────┐
        │ Send Email Verification  │
        │ Link to User             │
        └───────────┬──────────────┘
                    │
                    ▼
        ┌──────────────────────────┐
        │ (3) Success              │
        │ Navigate to Login        │
        └──────────────────────────┘

OUTPUTS:
(1) Input validation error → Show error dialog
(2) Check if user already exists → New registration OK
(3) User document created → Proceed to login
```

**Data Stores:**
- || Users || (Firestore collection)
- Firebase Auth Token Store (local)

**Data Elements:**
- Email, Password, Role, Name, Phone, Address
- User UID, Authentication Token, Profile Image URL

---

### PROCESS 2.0: PET DISCOVERY & SEARCH

```
                    ┌──────────────┐
                    │ User Selects │
                    │ Filters &    │
                    │ Search Terms │
                    └───────┬──────┘
                            │
                            ▼
                ┌─────────────────────────┐
                │ Build Query with:      │
                │ • Search keywords      │
                │ • Breed filter         │
                │ • Age range            │
                │ • Size filter          │
                │ • Medical status       │
                └────────────┬────────────┘
                             │
                             ▼
                ┌─────────────────────────┐
                │ Execute Firestore      │
                │ Query on Pets          │
                │ Collection             │
                └────────────┬────────────┘
                             │
                    ┌────────▼─────────┐
                    │ Results > 0?     │
                    └─┬──────────┬─────┘
                      │          │
                 Yes  │          │  No
                      ▼          ▼
                    ┌─┐      ┌──────────┐
                    │(4)    │(5)       │
                    └─┘     │"No pets  │
                      │     │found"    │
                      ▼     └──────────┘
        ┌──────────────────────────────┐
        │ Fetch Pet Images from        │
        │ Firebase Storage for each    │
        │ result (Parallel loading)    │
        └───────────────┬──────────────┘
                        │
                        ▼
        ┌──────────────────────────────┐
        │ Apply Pagination             │
        │ (Show 10 pets per page)      │
        └───────────────┬──────────────┘
                        │
                        ▼
        ┌──────────────────────────────┐
        │ Format & Display Pet List    │
        │ with:                        │
        │ • Pet image                  │
        │ • Name, breed, age           │
        │ • Medical status badge       │
        │ • Adoption status            │
        └───────────────┬──────────────┘
                        │
                        ▼
        ┌──────────────────────────────┐
        │ (6) Display pet cards to     │
        │ adopter on screen            │
        └──────────────────────────────┘

        User taps pet card:
                        │
                        ▼
        ┌──────────────────────────────┐
        │ Load Detailed Pet View with: │
        │ • Full medical history       │
        │ • Vaccination records        │
        │ • Behavioral traits          │
        │ • Shelter contact info       │
        │ • "Request Adoption" button  │
        └──────────────────────────────┘

OUTPUTS:
(4) Pet list retrieved and displayed
(5) No results, show empty state
(6) Pet detail view with full information
```

**Data Stores:**
- || Pets || (Firestore collection)
- || Firebase Storage || (images)

---

### PROCESS 3.0: ADOPTION REQUEST SUBMISSION & APPROVAL

```
Adoption Request Lifecycle:

┌────────────────────────────────────────────────────────┐
│                    PHASE 1: SUBMISSION                 │
└────────────────────────────────────────────────────────┘

                    ┌──────────────┐
                    │ Adopter Taps │
                    │ "Request     │
                    │ Adoption"    │
                    └───────┬──────┘
                            │
                            ▼
            ┌────────────────────────────┐
            │ Load Request Form with:    │
            │ • Pre-filled: Name, Email  │
            │ • Phone, Address (from DB) │
            │ • Pet info (read-only)     │
            │ • Consent checkboxes       │
            │ • Medical appointment opt. │
            └────────────┬───────────────┘
                         │
                         ▼
            ┌────────────────────────────┐
            │ Adopter Fills Form &       │
            │ Clicks Submit              │
            └────────────┬───────────────┘
                         │
                         ▼
            ┌────────────────────────────┐
            │ Validate Form Data:        │
            │ • Required fields filled   │
            │ • Email format valid       │
            │ • Phone format valid       │
            │ • Consent given            │
            └─────────┬──────────────────┘
                      │
                ┌─────▼─────┐
                │Valid?     │
                └┬──────┬───┘
            Yes │      │ No
                ▼      ▼
              ┌─┐  ┌─────────┐
              │(7)│ │(Error)  │
              └─┘  │Dialog   │
                │  └─────────┘
                ▼
    ┌────────────────────────────────┐
    │ Create Request Document with:  │
    │ • requestId (auto-generated)   │
    │ • petId, userId, shelterId     │
    │ • status = "PENDING"           │
    │ • submittedAt = now()          │
    │ • comments from adopter        │
    └──────────────┬─────────────────┘
                   │
                   ▼
    ┌────────────────────────────────┐
    │ Write Request to Firestore:    │
    │ /adoptionRequests/{requestId}  │
    └──────────────┬─────────────────┘
                   │
                ┌──▼──┐
                │Write│
                │OK?  │
                └┬──┬─┘
            Yes │  │ No
                ▼  ▼
              ┌─┐ ┌──────────┐
              │(8)│(Error)   │
              └─┘ │Retry msg │
                │ └──────────┘
                ▼
    ┌────────────────────────────────┐
    │ Trigger FCM Notification for   │
    │ Shelter Admin with request     │
    │ details                        │
    └──────────────┬─────────────────┘
                   │
                   ▼
    ┌────────────────────────────────┐
    │ (9) Show Success Message to    │
    │ Adopter                        │
    │ "Request submitted             │
    │  Shelter will review soon"     │
    └────────────────────────────────┘

┌────────────────────────────────────────────────────────┐
│                    PHASE 2: REVIEW & DECISION          │
└────────────────────────────────────────────────────────┘

            ┌──────────────────┐
            │ Shelter Admin    │
            │ Receives Push    │
            │ Notification     │
            └─────────┬────────┘
                      │
                      ▼
        ┌───────────────────────────────┐
        │ Opens Adoption Requests       │
        │ Dashboard                     │
        │ Sees new request (PENDING)    │
        └─────────────┬─────────────────┘
                      │
                      ▼
        ┌───────────────────────────────┐
        │ Reviews Request Details:      │
        │ • Adopter info                │
        │ • Pet medical history         │
        │ • Previous adoptions (if any) │
        └─────────────┬─────────────────┘
                      │
                      ▼
        ┌───────────────────────────────┐
        │ Makes Decision:               │
        │ Approve / Reject / Ask More   │
        └─────────────┬─────────────────┘
                      │
                ┌─────┴──────┬──────┐
                │            │      │
                ▼            ▼      ▼
        ┌────────┐  ┌────────┐  ┌────────┐
        │APPROVE │  │REJECT  │  │PENDING │
        └────┬───┘  └───┬────┘  └──┬─────┘
             │          │          │
             ▼          ▼          ▼
        ┌─────────────────────────────────┐
        │ (10) Update Request in         │
        │ Firestore:                     │
        │ • status = new value           │
        │ • reviewedAt = now()           │
        │ • shelterNotes = comments      │
        └────────────┬────────────────────┘
                     │
                     ▼
        ┌─────────────────────────────────┐
        │ IF APPROVED:                   │
        │ • Update pet.adoptionStatus    │
        │   = "ADOPTED"                  │
        │ • Set adoptionDate = now()     │
        └────────────┬────────────────────┘
                     │
                     ▼
        ┌─────────────────────────────────┐
        │ (11) Trigger FCM to Adopter    │
        │ with decision & next steps     │
        │ "Congratulations! Request      │
        │  Approved. Adoption date: ..." │
        └─────────────────────────────────┘

OUTPUTS:
(7) Request form validation passed
(8) Request stored in Firestore
(9) Adopter confirmation shown
(10) Shelter decision recorded
(11) Adopter receives notification
```

**Data Stores:**
- || AdoptionRequests || (Firestore)
- || Pets || (updated adoptionStatus)
- || Notifications || (history log)

---

### PROCESS 4.0: NOTIFICATION SYSTEM

```
Event Triggered (e.g., Request Status Changed)
                        │
                        ▼
        ┌───────────────────────────────┐
        │ Cloud Function Triggered:     │
        │ onAdoptionRequestUpdate()     │
        └─────────────┬─────────────────┘
                      │
                      ▼
        ┌───────────────────────────────┐
        │ Extract Request Data:         │
        │ • userId (adopter)            │
        │ • shelterId                   │
        │ • Request status              │
        │ • Pet name & image            │
        └─────────────┬─────────────────┘
                      │
                      ▼
        ┌───────────────────────────────┐
        │ Determine Notification Type:  │
        │ • REQUEST_APPROVED            │
        │ • REQUEST_REJECTED            │
        │ • REQUEST_RECEIVED (for admin)│
        └─────────────┬─────────────────┘
                      │
                      ▼
        ┌───────────────────────────────┐
        │ Build Notification Payload:   │
        │ {                             │
        │   title: "Adoption Status",   │
        │   body: "Request Approved!",  │
        │   data: {                     │
        │     petName: "Tommy",         │
        │     requestId: "...",         │
        │     action: "VIEW_DASHBOARD"  │
        │   }                           │
        │ }                             │
        └─────────────┬─────────────────┘
                      │
                      ▼
        ┌───────────────────────────────┐
        │ Get User FCM Tokens from DB:  │
        │ /users/{userId}/fcmTokens[]   │
        └─────────────┬─────────────────┘
                      │
        ┌─────────────▼──────────────┐
        │ Has FCM Tokens?            │
        └─┬──────────────────────┬───┘
          │                      │
      Yes │                      │ No
          ▼                      ▼
        ┌───┐              ┌─────────────┐
        │(12)              │ Log attempt │
        │ │                │ for later   │
        │ ▼                └─────────────┘
    ┌─────────────────────────┐
    │ Send via Firebase Cloud │
    │ Messaging (FCM):        │
    │ messaging.send()        │
    └──────────┬──────────────┘
               │
         ┌─────▼─────┐
         │ FCM sends │
         │ to device │
         └──────┬────┘
                │
         ┌──────▼──────┐
         │Device online│
         └┬──────┬─────┘
       Yes│      │ No
          ▼      ▼
        ┌─┐  ┌─────────────┐
        │(13)│ Queue for   │
        └─┘  │ later       │
        │    │ delivery    │
        ▼    └─────────────┘
    ┌─────────────────────┐
    │ Notification appears│
    │ on user device      │
    │ (system tray)       │
    │                     │
    │ "Adoption Status"   │
    │ "Request Approved"  │
    └────────┬────────────┘
             │
             ▼
    ┌─────────────────────┐
    │ User taps           │
    │ notification        │
    └────────┬────────────┘
             │
             ▼
    ┌─────────────────────┐
    │ Deep link opens     │
    │ adoption request    │
    │ detail screen       │
    └─────────────────────┘

    Meanwhile, also:
             │
             ▼
    ┌─────────────────────────────────┐
    │ (14) Log Notification in         │
    │ /notifications/{userId}/history  │
    │ • title, body                    │
    │ • sentAt timestamp               │
    │ • deliveryStatus                 │
    └─────────────────────────────────┘

OUTPUTS:
(12) FCM tokens retrieved and notification queued
(13) Push notification delivered to device
(14) Notification logged in user's history
```

**Data Stores:**
- || Notifications || (history log)
- FCM Queue (Firebase internal)

---

# SECTION 2: ENTITY-RELATIONSHIP DIAGRAM (DETAILED)

## 2.1 ER Diagram Text Representation

```
╔════════════════════════════════════════════════════════════════╗
║                    COMPLETE ER DIAGRAM                        ║
╚════════════════════════════════════════════════════════════════╝


                    ┌──────────────────┐
                    │      [USER]      │
                    ├──────────────────┤
                    │ uid (PK)         │
                    │ email (UNIQUE)   │
                    │ name             │
                    │ phone            │
                    │ role (CLIENT/    │
                    │       SHELTER)   │
                    │ address          │
                    │ profileImage     │
                    │ clientId (FK)    │
                    │ shelterId (FK)   │
                    │ createdAt        │
                    │ isVerified       │
                    └────────┬─────────┘
                             │
        ┌────────────────────┼────────────────────┐
        │                    │                    │
        │            ┌───────▼────────┐          │
        │            │  (1:1)         │          │
        │            │  creates       │          │
        │            └────────────────┘          │
        │                    │                    │
        │                    ▼                    │
        │        ┌──────────────────┐            │
        │        │  [SHELTER] (FK)  │            │
        │        ├──────────────────┤            │
        │        │ shelterId (PK)   │            │
        │        │ orgName          │            │
        │        │ address          │            │
        │        │ city, state      │            │
        │        │ phone            │            │
        │        │ website          │            │
        │        │ verified status  │            │
        │        │ established year │            │
        │        └──────────────────┘            │
        │                    │                    │
        │            ┌───────▼────────┐          │
        │            │ (1:Many)       │          │
        │            │ manages        │          │
        │            └────────────────┘          │
        │                    │                    │
        ▼                    ▼                    ▼
    ┌──────────────┐  ┌──────────────┐  ┌──────────────┐
    │[PET]         │  │[REQUEST]     │  │[MEDICAL]     │
    ├──────────────┤  ├──────────────┤  ├──────────────┤
    │petId (PK)    │  │requestId(PK) │  │recordId(PK)  │
    │name          │  │petId (FK)───┼─→│petId (FK)    │
    │breed         │  │userId (FK)   │  │date          │
    │age           │  │shelterId(FK) │  │type          │
    │size          │  │status        │  │doctorName    │
    │color         │  │submittedAt   │  │clinic        │
    │gender        │  │reviewedAt    │  │notes         │
    │shelterId(FK)─┼─→│comments      │  │attachments   │
    │image URL     │  │shelterNotes  │  │nextFollowUp  │
    │medical status│  │adoptionDate  │  │cost          │
    │vaccine status│  └──────────────┘  └──────────────┘
    │adoption stat │
    │microchipId   │
    │createdAt     │
    └──────────────┘
         │
         │ (1:Many)
         │ has/refers
         │
         └─────────────────────────┘


        ┌─────────────────────────────────┐
        │    RELATIONSHIP DETAILS         │
        └─────────────────────────────────┘

USER → SHELTER (1:1)
  • User.uid (PK) → Shelter.shelterId (FK)
  • When role = "SHELTER"
  • Creates extended shelter info

USER → ADOPTION_REQUEST (1:Many)
  • User.uid → AdoptionRequest.userId (FK)
  • One user can create multiple requests
  • Adopter submits adoption requests

PET → ADOPTION_REQUEST (1:Many)
  • Pet.petId → AdoptionRequest.petId (FK)
  • One pet can receive multiple requests
  • Different adopters request same pet

SHELTER → PET (1:Many)
  • Shelter.shelterId → Pet.shelterId (FK)
  • One shelter manages many pets
  • Pet registration with shelter

PET → MEDICAL_RECORD (1:Many)
  • Pet.petId → MedicalRecord.petId (FK)
  • One pet has multiple medical records
  • Vaccination history, checkups, etc.

USER (Shelter) → ADOPTION_REQUEST (Indirect)
  • User.uid → Shelter.shelterId → Pet.shelterId → AdoptionRequest.shelterId
  • Shelter admin reviews requests for their pets

ADOPTION_REQUEST involves three entities:
  • USER (adopter who requests)
  • PET (being requested)
  • SHELTER (managing the pet)
  • Ternary relationship implicitly present
```

---

## 2.2 Entity Specifications

```
┌─────────────────────────────────────────────────────────────┐
│                         ENTITIES                            │
└─────────────────────────────────────────────────────────────┘

[1] USER ENTITY
───────────────
Attributes:
  uid: String (PK, Firebase UID)
  email: String (UNIQUE, NOT NULL)
  name: String (NOT NULL)
  phone: String (NOT NULL, format: +XX-XXXXXXXXXX)
  role: Enum (NOT NULL, values: "CLIENT", "SHELTER")
  address: String
  profileImage: String (URL to Firebase Storage)
  clientId: String (NULLABLE, generated if role="CLIENT")
  shelterId: String (NULLABLE, generated if role="SHELTER")
  isVerified: Boolean (default: false)
  createdAt: Timestamp (server timestamp)
  updatedAt: Timestamp (server timestamp)

Constraints:
  • uid must be unique (Firebase constraint)
  • email must be unique
  • phone must follow E.164 format
  • role must be either CLIENT or SHELTER
  • If role="CLIENT", clientId must be set before publish
  • If role="SHELTER", shelterId must be set before publish

Indexes:
  • PRIMARY: uid
  • SECONDARY: email (for unique checks)
  • SECONDARY: role (for dashboard filters)


[2] PET ENTITY
──────────────
Attributes:
  petId: String (PK, document ID)
  name: String (NOT NULL)
  breed: String (NOT NULL)
  age: Integer (NOT NULL, range: 0-480 months = 40 years)
  size: Enum (NOT NULL, values: "SMALL", "MEDIUM", "LARGE")
  color: String
  gender: Enum (NOT NULL, values: "MALE", "FEMALE")
  shelterId: String (FK to USER.uid, NOT NULL)
  imageUrl: String (URL to Firebase Storage, NOT NULL)
  description: String (max 1000 chars)
  medicalStatus: Enum (values: "HEALTHY", "RECOVERING", "SPECIAL_NEEDS")
  vaccinationStatus: Enum (values: "COMPLETE", "PENDING", "NONE")
  adoptionStatus: Enum (values: "AVAILABLE", "ADOPTED", "UNAVAILABLE")
  microchipId: String (UNIQUE, NULLABLE)
  createdAt: Timestamp (server timestamp)
  updatedAt: Timestamp (server timestamp)

Constraints:
  • shelterId must exist in Users collection with role="SHELTER"
  • imageUrl must be valid Firebase Storage URL
  • age must be between 0 and 480
  • adoptionStatus determines visibility to adopters
  • microchipId if present must be unique across all pets

Indexes:
  • PRIMARY: petId
  • SECONDARY: shelterId (for shelter dashboard)
  • SECONDARY: adoptionStatus (for discovery queries)
  • SECONDARY: breed (for filtering)
  • COMPOSITE: (shelterId, adoptionStatus) for shelter pet listing


[3] ADOPTION_REQUEST ENTITY
────────────────────────────
Attributes:
  requestId: String (PK, document ID)
  petId: String (FK to PET.petId, NOT NULL)
  userId: String (FK to USER.uid, NOT NULL)
  shelterId: String (FK to USER.uid where role="SHELTER", NOT NULL)
  status: Enum (values: "PENDING", "APPROVED", "REJECTED")
  submittedAt: Timestamp (server timestamp, NOT NULL)
  reviewedAt: Timestamp (NULLABLE, when shelter reviews)
  adoptionDate: Timestamp (NULLABLE, when approved & finalized)
  comments: String (adopter comments, max 500 chars)
  shelterNotes: String (shelter review notes, max 500 chars)
  conditions: String (adoption conditions if approved)
  isCompleted: Boolean (default: false)

Constraints:
  • petId must exist in Pets collection
  • userId must exist in Users collection
  • shelterId must exist in Users collection with role="SHELTER"
  • status initial value is "PENDING"
  • Only status="APPROVED" allows setting adoptionDate
  • reviewedAt can only be set if status != "PENDING"
  • User can only submit one request per pet (prevent duplicates)

Indexes:
  • PRIMARY: requestId
  • SECONDARY: userId (for adopter dashboard)
  • SECONDARY: shelterId (for shelter dashboard)
  • SECONDARY: status (for filtering pending requests)
  • COMPOSITE: (userId, status) for adopter filtering
  • COMPOSITE: (shelterId, status) for shelter filtering


[4] MEDICAL_RECORD ENTITY
──────────────────────────
Attributes:
  recordId: String (PK, document ID)
  petId: String (FK to PET.petId, NOT NULL)
  date: Timestamp (medical event date, NOT NULL)
  type: Enum (values: "VACCINATION", "CHECKUP", "SURGERY", "OTHER")
  doctorName: String (NOT NULL)
  veterinaryClinic: String (clinic name)
  description: String (procedure details, max 500 chars)
  nextFollowUp: Timestamp (NULLABLE)
  attachments: Array<String> (URLs to documents/certificates)
  notes: String (additional notes, max 500 chars)
  cost: Number (NULLABLE, procedure cost)

Constraints:
  • petId must exist in Pets collection
  • date must be <= current timestamp
  • doctorName must not be empty
  • type must be one of valid enum values
  • attachments URLs must be valid Firebase Storage URLs
  • nextFollowUp if present must be > date

Indexes:
  • PRIMARY: recordId
  • SECONDARY: petId (for pet's medical history)
  • SECONDARY: type (for filtering by procedure type)
  • COMPOSITE: (petId, date DESC) for chronological medical history
```

---

# SECTION 3: USE CASE DIAGRAMS

## 3.1 System Use Cases

```
┌──────────────────────────────────────────────────────────────┐
│                    PET ADOPTION SYSTEM                       │
│                      USE CASE DIAGRAM                        │
└──────────────────────────────────────────────────────────────┘


          ┌──────────────────┐
          │    Adopter       │
          │   (Client)       │
          └────────┬─────────┘
                   │
        ┌──────────┼──────────┐
        │          │          │
        ▼          ▼          ▼
    ┌──────┐  ┌────────┐  ┌──────────┐
    │Register│  │Login   │  │Browse    │
    │ Account│  │Account │  │Pets      │
    └──────┘  └────────┘  └──────────┘
        │                      │
        └──────────┬───────────┘
                   │
                   ▼
        ┌──────────────────────┐
        │ View Pet Details     │
        │ & Medical History    │
        └──────────────────────┘
                   │
                   ▼
        ┌──────────────────────┐
        │ Submit Adoption      │
        │ Request              │
        └──────────────────────┘
                   │
                   ▼
        ┌──────────────────────┐
        │ Track Request        │
        │ Status               │
        └──────────────────────┘
                   │
                   ▼
        ┌──────────────────────┐
        │ View Approved Pets & │
        │ Adoption Details     │
        └──────────────────────┘
                   │
                   ▼
        ┌──────────────────────┐
        │ Update Profile Info  │
        └──────────────────────┘


       ┌─────────────────────┐
       │  Shelter Admin      │
       │  (Shelter Staff)    │
       └────────────┬────────┘
                    │
         ┌──────────┼──────────┐
         │          │          │
         ▼          ▼          ▼
     ┌──────┐  ┌────────┐  ┌──────────┐
     │Register│  │Login   │  │Manage    │
     │ Shelter│  │Account │  │Pet List  │
     │Account │  │        │  │          │
     └──────┘  └────────┘  └──────────┘
         │                    │
         └────────┬───────────┘
                  │
         ┌────────┴──────────┐
         │                   │
         ▼                   ▼
    ┌─────────┐         ┌──────────┐
    │ Add Pet │         │ Edit Pet │
    │ Listing │         │ Details  │
    └─────────┘         └──────────┘
                             │
                             ▼
                    ┌──────────────────┐
                    │ Delete Pet       │
                    │ (mark unavailable)│
                    └──────────────────┘
                             │
         ┌───────────────────┴─────────────────┐
         │                                     │
         ▼                                     ▼
    ┌──────────────────┐      ┌──────────────────────┐
    │Review Adoption   │      │Manage Medical        │
    │Requests          │      │Records               │
    └────────┬─────────┘      └──────────┬───────────┘
             │                           │
         ┌───┴──────┬─────────┐          ▼
         │          │         │      ┌────────────┐
         ▼          ▼         ▼      │Add/Update  │
     ┌───────┐  ┌───────┐  ┌──────┐ │Medical     │
     │Approve│  │Reject │  │Pending│ │Records     │
     │Request│  │Request│  │More   │ │            │
     └───────┘  └───────┘  └──────┘ └────────────┘
         │          │                    │
         └──────────┼────────────────────┘
                    │
                    ▼
         ┌──────────────────┐
         │Send Notifications│
         │to Adopter        │
         └──────────────────┘
                    │
                    ▼
         ┌──────────────────┐
         │View Dashboard &  │
         │Statistics        │
         └──────────────────┘


┌──────────────────────────────────────────────────────────────┐
│                        SYSTEM USE CASES                      │
│                    (Admin Functions)                         │
└──────────────────────────────────────────────────────────────┘

     ┌──────────────┐
     │   Admin      │
     └──────┬───────┘
            │
     ┌──────┴──────────┐
     │                 │
     ▼                 ▼
 ┌────────┐        ┌───────────┐
 │Approve │        │Monitor App│
 │Shelters│        │Analytics  │
 └────────┘        └───────────┘
     │                 │
     ▼                 ▼
 ┌──────────┐      ┌─────────────┐
 │Generate  │      │Send System  │
 │Reports   │      │Notifications│
 └──────────┘      └─────────────┘
```

---

# SECTION 4: SEQUENCE DIAGRAMS

## 4.1 Pet Adoption Request Sequence

```
┌──────────────────────────────────────────────────────────┐
│     SEQUENCE: Adopter Request Adoption                   │
└──────────────────────────────────────────────────────────┘

Adopter          App              Firestore         Firebase
  │               │                  │               Cloud
  │               │                  │             Messaging
  │               │                  │
  │  (1) Browse   │                  │
  │  pet list     │                  │
  ├──────────────>│                  │
  │               │  (2) Query       │
  │               │  available pets  │
  │               ├─────────────────>│
  │               │                  │
  │               │  (3) Return pet  │
  │               │  list            │
  │               |<─────────────────┤
  │               │                  │
  │  (4) Select   │                  │
  │  pet, tap     │                  │
  │  request      │                  │
  ├──────────────>│                  │
  │               │                  │
  │  (5) Show     │                  │
  │  adoption     │                  │
  │  form         │                  │
  │<──────────────┤                  │
  │               │                  │
  │  (6) Fill &   │                  │
  │  submit form  │                  │
  ├──────────────>│                  │
  │               │  (7) Validate    │
  │               │  & create doc    │
  │               ├─────────────────>│
  │               │                  │
  │               │  (8) Write OK    │
  │               |<─────────────────┤
  │               │                  │
  │               │  (9) Trigger FCM │
  │               │  for shelter     │
  │               ├────────────────────────────>│
  │               │                  │          │
  │  (10) Show    │                  │          │
  │  confirmation │                  │          │
  │<──────────────┤                  │          │
  │               │                  │          │
  │               │  (11) FCM        │          │
  │               │  delivery ack    │          │
  │               |<────────────────────────────┤
  │               │                  │          │
  │  (12) Listen  │                  │          │
  │  for updates  │                  │          │
  ├──────────────>│                  │          │
  │               │  (13) Real-time  │          │
  │               │  listener on     │          │
  │               │  request doc     │          │
  │               ├─────────────────>│          │
  │               │                  │          │
  │               │  [Awaiting Shelter Review]  │
  │               │                  │          │
  │               │  (14) Shelter    │          │
  │               │  approves        │          │
  │               │                  │          │
  │               │  (15) Update doc │          │
  │               |<─────────────────┤          │
  │               │                  │          │
  │               │  (16) Listener   │          │
  │               │  fires (status   │          │
  │               │  changed)        │          │
  │               ├──────────────────────────────────────>│
  │               │                  │          │          │
  │  (17) Show    │                  │          │          │
  │  success &    │                  │          │          │
  │  adoption     │                  │          │          │
  │  details      │                  │          │          │
  │<──────────────┤                  │          │          │
  │               │                  │          │          │
```

---

## 4.2 Shelter Review Sequence

```
┌──────────────────────────────────────────────────────────┐
│     SEQUENCE: Shelter Reviews & Approves Request         │
└──────────────────────────────────────────────────────────┘

Shelter          App           Firestore      Firebase      Adopter
Admin            │                │           Cloud         Phone
  │              │                │         Messaging        │
  │  Receives    │                │                          │
  │  push notif  │                │                          │
  │<─────────────────────────────────────────────────────────┤
  │              │                │                          │
  │  (1) Open    │                │                          │
  │  requests    │                │                          │
  │  dashboard   │                │                          │
  ├─────────────>│                │                          │
  │              │                │                          │
  │              │ (2) Fetch      │                          │
  │              │ pending        │                          │
  │              │ requests       │                          │
  │              ├───────────────>│                          │
  │              │                │                          │
  │              │ (3) Return     │                          │
  │              │ requests list  │                          │
  │              |<───────────────┤                          │
  │              │                │                          │
  │  (4) View    │                │                          │
  │  request &   │                │                          │
  │  pet details │                │                          │
  │<─────────────┤                │                          │
  │              │                │                          │
  │  (5) Review  │                │                          │
  │  adopter info│                │                          │
  │  medical hist│                │                          │
  │<─────────────┤                │                          │
  │              │                │                          │
  │  (6) Make    │                │                          │
  │  decision &  │                │                          │
  │  add notes   │                │                          │
  ├─────────────>│                │                          │
  │              │                │                          │
  │              │ (7) Submit     │                          │
  │              │ approval       │                          │
  │              ├───────────────>│                          │
  │              │                │                          │
  │              │ (8) Update     │                          │
  │              │ request status │                          │
  │              │ & timestamp    │                          │
  │              |<───────────────┤                          │
  │              │                │                          │
  │              │ (9) Update pet │                          │
  │              │ adoption status│                          │
  │              ├───────────────>│                          │
  │              │                │                          │
  │              │ (10) Trigger   │                          │
  │              │ FCM for adopter│                          │
  │              ├──────────────────────────────────────────>│
  │              │                │                          │
  │  (11) Show   │                │                          │
  │  confirmation│                │                          │
  │<─────────────┤                │                          │
  │              │                │                          │
  │              │                │          (12) FCM        │
  │              │                │          delivery        │
  │              │                │<─────────────────────────┤
  │              │                │                          │
  │              │                │          (13) Adopter    │
  │              │                │          receives push   │
  │              │                │<─────────────────────────┤
  │              │                │                          │
  │              │                │          (14) Opens      │
  │              │                │          app to see      │
  │              │                │          approval        │
  │              │                │                          │
```

---

# SECTION 5: SYSTEM FLOW DIAGRAMS

## 5.1 Complete System Flow

```
┌──────────────────────────────────────────────────────────────┐
│              COMPLETE SYSTEM FLOW - HIGH LEVEL               │
└──────────────────────────────────────────────────────────────┘

          USER REGISTRATION FLOW
          ════════════════════════
          
              ┌───────────┐
              │ Install   │
              │ App       │
              └─────┬─────┘
                    │
                    ▼
              ┌───────────┐
              │ Splash    │
              │ Screen    │
              └─────┬─────┘
                    │
                    ▼
              ┌──────────────────┐
              │ Login/Register   │
              │ Choice           │
              └──────┬───────┬───┘
                     │       │
          ┌──────────┘       └──────────┐
          │                             │
      NEW USER                    EXISTING USER
          │                             │
          ▼                             ▼
      ┌────────┐              ┌──────────────┐
      │Register│              │ Login with   │
      │ Screen │              │ Email/Pass   │
      └────┬───┘              └──────┬───────┘
           │                         │
           ▼                         ▼
      ┌──────────────┐         ┌──────────────┐
      │ Fill Details │         │ Validate     │
      │ + Select Role│         │ Credentials  │
      └────┬─────────┘         └──────┬───────┘
           │                          │
           ▼                          ▼
      ┌──────────────┐         ┌──────────────┐
      │ Create User  │         │ Load User    │
      │ in Firebase  │         │ Dashboard    │
      └────┬─────────┘         └──────────────┘
           │                          │
           ▼                          │
      ┌──────────────┐                │
      │ Send Email   │                │
      │ Verification │                │
      └────┬─────────┘                │
           │                          │
           ▼                          │
      ┌──────────────┐                │
      │ Verify Email │                │
      │ (click link) │                │
      └────┬─────────┘                │
           │                          │
           └──────────────┬───────────┘
                          │
                          ▼
                    ┌──────────────┐
                    │ Load User    │
                    │ Dashboard    │
                    └──────┬───────┘
                           │
                ┌──────────┴─────────┐
                │                    │
        IF CLIENT                IF SHELTER
                │                    │
                ▼                    ▼
          ┌──────────┐         ┌──────────┐
          │ Adopter  │         │ Shelter  │
          │Dashboard │         │Dashboard │
          └──────────┘         └──────────┘


          ADOPTION REQUEST FLOW
          ════════════════════════

        [CLIENT SIDE]              [BACKEND]           [SHELTER SIDE]
        
        ┌────────────┐
        │ Browse     │
        │ Pets       │
        ├────────────┤
        │ Search &   │
        │ Filter     │
        └──────┬─────┘
               │
               ▼
        ┌────────────┐
        │ View Pet   │
        │ Details    │
        └──────┬─────┘
               │
               ▼
        ┌──────────────┐
        │ Tap "Request"│
        └──────┬───────┘
               │
               ▼
        ┌───────────────────┐
        │ Adoption Form     │     ┌──────────────┐
        │ (Pre-filled user  │────>│ Validate     │
        │  data)            │     │ Form Data    │
        └────────┬──────────┘     └──────┬───────┘
                 │                       │
                 ▼                       ▼
          ┌─────────────────┐    ┌──────────────────────┐
          │ Submit Request  │───>│ Create Request Doc   │
          └────────┬────────┘    │ in Firestore         │
                   │             └──────┬───────────────┘
                   │                    │
                   ▼                    ▼
          ┌─────────────────┐    ┌──────────────────────┐
          │ Show Confirmation         Trigger FCM      │
          │ Message         │    │ to Shelter Admin     │
          └─────────────────┘    └──────────┬───────────┘
                                            │
                                    ┌───────▼──────┐
                                    │ Shelter      │
                                    │ receives     │
                                    │ notification │
                                    └───────┬──────┘
                                            │
                                            ▼
                                    ┌──────────────┐
                                    │ Opens app    │
                                    │ Sees new     │
                                    │ request      │
                                    └───────┬──────┘
                                            │
                                            ▼
                              ┌─────────────────────────┐
                              │ Reviews Adopter Info    │
                              │ + Pet Medical History   │
                              └─────────┬───────────────┘
                                        │
                                    ┌───┴────┐
                                    │        │
                            APPROVE │        │ REJECT
                                    ▼        ▼
                            ┌──────┐    ┌──────────┐
                            │Update│    │  Update  │
                            │Status│    │  Status  │
                            └──┬───┘    └────┬─────┘
                               │             │
                               ▼             ▼
                        ┌──────────────────────┐
                        │ Trigger FCM to       │
                        │ Adopter              │
                        └──────┬───────────────┘
                               │
                        ┌──────▼───────┐
                        │ Adopter      │
                        │ receives     │
                        │ notification │
                        └──────┬───────┘
                               │
                               ▼
                        ┌──────────────────┐
                        │ Views decision   │
                        │ in dashboard     │
                        └──────────────────┘

```

---

# SECTION 6: UI MOCKUP DESCRIPTIONS

## 6.1 Login Screen

```
┌─────────────────────────────────────────┐
│                                         │
│           [Logo] Petora                 │
│                                         │
│                                         │
│  ┌─────────────────────────────────┐   │
│  │ Email Address                   │   │
│  │ [                           ]   │   │
│  └─────────────────────────────────┘   │
│                                         │
│  ┌─────────────────────────────────┐   │
│  │ Password                        │   │
│  │ [                           ]   │   │
│  └─────────────────────────────────┘   │
│                                         │
│  ┌─────────────────────────────────┐   │
│  │      [ LOGIN ]                  │   │
│  └─────────────────────────────────┘   │
│                                         │
│  Don't have an account?                 │
│  [Create New Account]                   │
│                                         │
│  Forgot Password?                       │
│  [Reset Password]                       │
│                                         │
└─────────────────────────────────────────┘

Elements:
  • Header: Petora logo + branding
  • Email input field with validation
  • Password input field (masked)
  • Login button (primary color: green)
  • Sign up link
  • Password recovery link
  • Loading spinner (during auth)
```

---

## 6.2 Pet Discovery Screen (Client Dashboard)

```
┌─────────────────────────────────────────┐
│ ☰  Petora               🔍 [Search...]   │
├─────────────────────────────────────────┤
│                                         │
│ Welcome, John!                          │
│ "Find your perfect companion"           │
│                                         │
├─────────────────────────────────────────┤
│ FILTERS:                                │
│ [Breed ▼] [Size ▼] [Age ▼] [Status ▼] │
├─────────────────────────────────────────┤
│                                         │
│  ┌───────────────┐  ┌───────────────┐  │
│  │               │  │               │  │
│  │   [Image]     │  │   [Image]     │  │
│  │   Tommy       │  │   Bella       │  │
│  │   Labrador    │  │   Poodle      │  │
│  │   2 years     │  │   3 years     │  │
│  │  [More Info]  │  │  [More Info]  │  │
│  └───────────────┘  └───────────────┘  │
│                                         │
│  ┌───────────────┐  ┌───────────────┐  │
│  │               │  │               │  │
│  │   [Image]     │  │   [Image]     │  │
│  │   Max         │  │   Lucy        │  │
│  │   German Shep.│  │   Golden Ret. │  │
│  │   4 years     │  │   1 year      │  │
│  │  [More Info]  │  │  [More Info]  │  │
│  └───────────────┘  └───────────────┘  │
│                                         │
├─────────────────────────────────────────┤
│ [Home] [Search] [Requests] [Profile]    │
└─────────────────────────────────────────┘

Elements:
  • Top navigation bar with hamburger menu
  • Search bar with autocomplete
  • Filter chips/buttons
  • Grid layout of pet cards
  • Each card: image, name, breed, age
  • Bottom navigation for main screens
  • Pull-to-refresh functionality
```

---

## 6.3 Adoption Request Form

```
┌─────────────────────────────────────────┐
│  < Back                  [X]             │
├─────────────────────────────────────────┤
│                                         │
│  ADOPTION REQUEST FORM                  │
│                                         │
├─────────────────────────────────────────┤
│                                         │
│ Pet Details (Read-only):                │
│ ┌─────────────────────────────────────┐ │
│ │ [Pet Image] Tommy                   │ │
│ │            Labrador, 2 years old    │ │
│ │            From: Happy Paws Shelter │ │
│ └─────────────────────────────────────┘ │
│                                         │
├─────────────────────────────────────────┤
│                                         │
│ Your Information (Pre-filled):          │
│                                         │
│ Name: [John Doe                    ]    │
│                                         │
│ Email: [john@example.com           ]    │
│                                         │
│ Phone: [+91-9876543210             ]    │
│                                         │
│ Address: [123 Main St, City        ]    │
│                                         │
├─────────────────────────────────────────┤
│                                         │
│ Adoption Agreement:                     │
│ □ I understand the terms & conditions   │
│ □ I commit to pet's lifelong care       │
│ □ I allow shelter follow-up             │
│                                         │
│ Additional Comments:                    │
│ ┌─────────────────────────────────────┐ │
│ │ [Text area for adopter comments]   │ │
│ └─────────────────────────────────────┘ │
│                                         │
│ ┌─────────────────────────────────────┐ │
│ │      [SUBMIT REQUEST]                │ │
│ └─────────────────────────────────────┘ │
│                                         │
└─────────────────────────────────────────┘

Elements:
  • Pet card with read-only information
  • Auto-filled user information (editable)
  • Agreement checkboxes
  • Comments text area
  • Submit button with validation
  • Loading state during submission
  • Success/error messages
```

---

## 6.4 Shelter Admin Dashboard

```
┌─────────────────────────────────────────┐
│ ☰  Petora Admin          [☺ Admin]      │
├─────────────────────────────────────────┤
│                                         │
│ Happy Paws Animal Shelter               │
│                                         │
├─────────────────────────────────────────┤
│ STATISTICS:                             │
│ ┌──────────┬──────────┬──────────┐     │
│ │ 45 Pets  │ 12 Pending│ 8 Adopted│    │
│ │          │ Requests  │ This Mo. │    │
│ └──────────┴──────────┴──────────┘     │
├─────────────────────────────────────────┤
│                                         │
│ PENDING REQUESTS:                       │
│                                         │
│ 1. John Doe - Tommy (Labrador)          │
│    Status: PENDING | [3 days]           │
│    [View] [Approve] [Reject]            │
│                                         │
│ 2. Jane Smith - Bella (Poodle)          │
│    Status: PENDING | [1 day]            │
│    [View] [Approve] [Reject]            │
│                                         │
│ 3. Mike Johnson - Max (German Shep.)    │
│    Status: PENDING | [5 days]           │
│    [View] [Approve] [Reject]            │
│                                         │
├─────────────────────────────────────────┤
│                                         │
│ [Requests] [Pets] [Medical] [Settings]  │
│                                         │
└─────────────────────────────────────────┘

Elements:
  • Shelter name + logo
  • Statistics cards (overview)
  • Pending requests list
  • Each request: adopter info, pet, duration
  • Action buttons (View, Approve, Reject)
  • Tab navigation for different sections
```

---

# SECTION 7: TIMELINE GANTT CHART

## 7.1 Detailed Project Timeline

```
PET ADOPTION & MANAGEMENT SYSTEM
DEVELOPMENT TIMELINE (12 WEEKS)

PHASE 1: REQUIREMENTS & DESIGN (Weeks 1-2)
═════════════════════════════════════════════════════
Week  │ Task                                    │ Status
──────┼─────────────────────────────────────────┼────────────
  1   │ ████████ Stakeholder meetings           │ 100% Done
      │ ████████ Requirements gathering         │ 100% Done
      │ ████████ Document requirements          │ 100% Done
──────┼─────────────────────────────────────────┼────────────
  2   │ ████████ UI/UX mockups creation         │ 100% Done
      │ ████████ Database schema design         │ 100% Done
      │ ████████ Architecture review            │ 100% Done


PHASE 2: SETUP & FOUNDATION (Week 3)
═════════════════════════════════════════════════════
Week  │ Task                                    │ Status
──────┼─────────────────────────────────────────┼────────────
  3   │ ████████ Firebase project setup         │ 100% Done
      │ ████████ Git repo initialization        │ 100% Done
      │ ████████ Android project scaffold       │ 100% Done
      │ ████████ Build configuration            │ 100% Done


PHASE 3 & 4: DEVELOPMENT (Weeks 4-9)
═════════════════════════════════════════════════════
Week  │ Task                                    │ Status
──────┼─────────────────────────────────────────┼────────────
  4   │ ████████ Firebase Auth implementation   │ 100% Done
      │ ████████ User registration flow         │ 100% Done
      │ ████████ Login functionality            │ 100% Done
──────┼─────────────────────────────────────────┼────────────
  5   │ ████████ User profile management        │ 100% Done
      │ ████████ Role-based access setup        │ 100% Done
      │ ████████ Firestore integration          │ 100% Done
──────┼─────────────────────────────────────────┼────────────
  6   │ ████████ Pet listing screen UI          │ 100% Done
      │ ████████ Pet detail screen              │ 100% Done
      │ ████████ Search & filter functionality  │ 100% Done
──────┼─────────────────────────────────────────┼────────────
  7   │ ████████ Image upload integration       │ 100% Done
      │ ████████ Pagination implementation      │ 100% Done
      │ ████████ Medical records display        │ 100% Done
──────┼─────────────────────────────────────────┼────────────
  8   │ ████████ Adoption request form UI       │ 100% Done
      │ ████████ Request submission logic       │ 100% Done
      │ ████████ Shelter dashboard setup        │ 100% Done
──────┼─────────────────────────────────────────┼────────────
  9   │ ████████ Request approval workflow      │ 100% Done
      │ ████████ FCM notification setup         │ 100% Done
      │ ████████ Notification service build     │ 100% Done


PHASE 5: TESTING & OPTIMIZATION (Weeks 10-11)
═════════════════════════════════════════════════════
Week  │ Task                                    │ Status
──────┼─────────────────────────────────────────┼────────────
  10  │ ████████ Unit testing                   │ 100% Done
      │ ████████ Integration testing            │ 100% Done
      │ ████████ UI/UX testing                  │ 100% Done
──────┼─────────────────────────────────────────┼────────────
  11  │ ████████ Performance optimization       │ 100% Done
      │ ████████ Security audit                 │ 100% Done
      │ ████████ Bug fixes & refinement         │ 100% Done


PHASE 6: DEPLOYMENT (Week 12)
═════════════════════════════════════════════════════
Week  │ Task                                    │ Status
──────┼─────────────────────────────────────────┼────────────
  12  │ ████████ Play Store submission prep     │ 100% Done
      │ ████████ Beta deployment                │ 100% Done
      │ ████████ Production launch              │ 100% Done
      │ ████████ Post-launch monitoring         │ 100% Done


RESOURCE UTILIZATION:
════════════════════════════════════════════════════════
Role              Week 1-2  Week 3  Week 4-9  Week 10  Week 11  Week 12
─────────────────────────────────────────────────────────────────────────
Senior Dev        100%      100%    80%       60%      60%      40%
Junior Dev        50%       50%     100%      100%     100%     80%
QA Engineer       20%       20%     40%       100%     100%     100%
Product Manager   100%      80%     60%       40%      20%      20%
Designer          100%      40%     20%       0%       0%       0%


CRITICAL PATH:
════════════════════════════════════════════════════════
1. Requirements & Design (cannot start development without)
2. Firebase Setup (blocks backend development)
3. Auth Implementation (blocks user features)
4. Pet Listing (blocks adoption requests)
5. Adoption Requests (critical feature)
6. Notifications (requires complete request system)
7. Testing & Optimization (cannot deploy without)
```

---

# SECTION 8: CLASS DIAGRAM

## 8.1 Android Data Models

```
┌──────────────────────────────────────────────────────────────┐
│                  DATA MODEL CLASSES                          │
└──────────────────────────────────────────────────────────────┘

┌────────────────────────────────────┐
│  User                              │
├────────────────────────────────────┤
│ - uid: String                      │
│ - email: String                    │
│ - name: String                     │
│ - phone: String                    │
│ - role: String (CLIENT|SHELTER)    │
│ - address: String                  │
│ - profileImage: String             │
│ - clientId: String                 │
│ - shelterId: String                │
│ - isVerified: Boolean              │
│ - createdAt: Timestamp             │
│ - updatedAt: Timestamp             │
├────────────────────────────────────┤
│ + getId(): String                  │
│ + getEmail(): String               │
│ + getRole(): String                │
│ + isClientRole(): Boolean          │
│ + isShelterRole(): Boolean         │
│ + toString(): String               │
└────────────────────────────────────┘
          ▲
          │ extends
          │
    ┌─────┴──────────────┬──────────────┐
    │                    │              │
    ▼                    ▼              ▼
┌─────────────┐   ┌────────────┐  ┌─────────────┐
│ ClientUser  │   │ ShelterUser│  │ AdminUser   │
├─────────────┤   ├────────────┤  ├─────────────┤
│ - clientId  │   │ - shelterId│  │ - adminId   │
│ - adopted   │   │ - orgName  │  │ - permissions
│  Pets: List │   │ - address  │  │ - createdAt │
└─────────────┘   │ - city     │  └─────────────┘
                  │ - state    │
                  │ - website  │
                  └────────────┘


┌────────────────────────────────────┐
│  Pet                               │
├────────────────────────────────────┤
│ - petId: String                    │
│ - name: String                     │
│ - breed: String                    │
│ - age: Integer (months)            │
│ - size: String (SMALL|MED|LARGE)   │
│ - color: String                    │
│ - gender: String (MALE|FEMALE)     │
│ - shelterId: String (FK)           │
│ - imageUrl: String                 │
│ - description: String              │
│ - medicalStatus: String            │
│ - vaccinationStatus: String        │
│ - adoptionStatus: String           │
│ - microchipId: String              │
│ - createdAt: Timestamp             │
│ - updatedAt: Timestamp             │
├────────────────────────────────────┤
│ + getId(): String                  │
│ + getName(): String                │
│ + getBreed(): String               │
│ + getAge(): Integer                │
│ + getShelterId(): String           │
│ + isAvailable(): Boolean           │
│ + getMedicalHistory(): List        │
│ + toString(): String               │
└────────────────────────────────────┘


┌────────────────────────────────────┐
│  AdoptionRequest                   │
├────────────────────────────────────┤
│ - requestId: String                │
│ - petId: String (FK)               │
│ - userId: String (FK)              │
│ - shelterId: String (FK)           │
│ - status: String                   │
│   (PENDING|APPROVED|REJECTED)      │
│ - submittedAt: Timestamp           │
│ - reviewedAt: Timestamp            │
│ - adoptionDate: Timestamp          │
│ - comments: String                 │
│ - shelterNotes: String             │
│ - conditions: String               │
│ - isCompleted: Boolean             │
├────────────────────────────────────┤
│ + getId(): String                  │
│ + getStatus(): String              │
│ + isPending(): Boolean             │
│ + isApproved(): Boolean            │
│ + getCreatedDate(): Timestamp      │
│ + getDaysWaiting(): Integer        │
│ + toString(): String               │
└────────────────────────────────────┘
        │ has
        ▼
┌────────────────────────────────────┐
│  MedicalRecord                     │
├────────────────────────────────────┤
│ - recordId: String                 │
│ - petId: String (FK)               │
│ - date: Timestamp                  │
│ - type: String (VACCINATION|...)   │
│ - doctorName: String               │
│ - veterinaryClinic: String         │
│ - description: String              │
│ - nextFollowUp: Timestamp          │
│ - attachments: List<String>        │
│ - notes: String                    │
│ - cost: Double                     │
├────────────────────────────────────┤
│ + getId(): String                  │
│ + getType(): String                │
│ + getDate(): Timestamp             │
│ + getDoctorName(): String          │
│ + getDescription(): String         │
│ + toString(): String               │
└────────────────────────────────────┘


┌────────────────────────────────────┐
│  Notification                      │
├────────────────────────────────────┤
│ - notificationId: String           │
│ - userId: String (FK)              │
│ - type: String (REQUEST|STATUS)    │
│ - title: String                    │
│ - body: String                     │
│ - data: Map<String, Object>        │
│ - sentAt: Timestamp                │
│ - isRead: Boolean                  │
│ - actionUrl: String                │
├────────────────────────────────────┤
│ + getId(): String                  │
│ + getType(): String                │
│ + getTitle(): String               │
│ + markAsRead(): void               │
│ + toString(): String               │
└────────────────────────────────────┘
```

---

# SECTION 9: COMPONENT DIAGRAM

## 9.1 System Components

```
┌──────────────────────────────────────────────────────────────┐
│               SYSTEM COMPONENTS ARCHITECTURE                │
└──────────────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────────────┐
│                    PRESENTATION LAYER                       │
│ ┌──────────────────────────────────────────────────────────┐ │
│ │                                                          │ │
│ │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐     │ │
│ │  │  Login      │  │  Pet List   │  │  Dashboard  │     │ │
│ │  │  Activity   │  │  Activity   │  │  Activity   │     │ │
│ │  └─────────────┘  └─────────────┘  └─────────────┘     │ │
│ │                                                          │ │
│ │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐     │ │
│ │  │  Request    │  │  Medical    │  │  Profile    │     │ │
│ │  │  Form       │  │  Records    │  │  Screen     │     │ │
│ │  └─────────────┘  └─────────────┘  └─────────────┘     │ │
│ │                                                          │ │
│ │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐     │ │
│ │  │Notification │  │  Settings   │  │  Splash     │     │ │
│ │  │  Center     │  │  Screen     │  │  Screen     │     │ │
│ │  └─────────────┘  └─────────────┘  └─────────────┘     │ │
│ │                                                          │ │
│ └──────────────────────────────────────────────────────────┘ │
└────────────────────┬─────────────────────────────────────────┘
                     │ Uses
                     ▼
┌──────────────────────────────────────────────────────────────┐
│                  BUSINESS LOGIC LAYER                        │
│ ┌──────────────────────────────────────────────────────────┐ │
│ │                                                          │ │
│ │  ┌─────────────────────────────────────────────────┐   │ │
│ │  │        Authentication Manager                    │   │ │
│ │  │  • Login/Register                               │   │ │
│ │  │  • Token management                             │   │ │
│ │  │  • Role validation                              │   │ │
│ │  └─────────────────────────────────────────────────┘   │ │
│ │                                                          │ │
│ │  ┌─────────────────────────────────────────────────┐   │ │
│ │  │        Pet Manager Service                       │   │ │
│ │  │  • Query pets from Firestore                    │   │ │
│ │  │  • Filter & search logic                        │   │ │
│ │  │  • Image loading & caching                      │   │ │
│ │  └─────────────────────────────────────────────────┘   │ │
│ │                                                          │ │
│ │  ┌─────────────────────────────────────────────────┐   │ │
│ │  │      Adoption Request Manager                    │   │ │
│ │  │  • Request creation                             │   │ │
│ │  │  • Status tracking                              │   │ │
│ │  │  • Approval workflow                            │   │ │
│ │  └─────────────────────────────────────────────────┘   │ │
│ │                                                          │ │
│ │  ┌─────────────────────────────────────────────────┐   │ │
│ │  │    Notification Manager                          │   │ │
│ │  │  • FCM token management                         │   │ │
│ │  │  • Push notification sending                    │   │ │
│ │  │  • Notification history                         │   │ │
│ │  └─────────────────────────────────────────────────┘   │ │
│ │                                                          │ │
│ │  ┌─────────────────────────────────────────────────┐   │ │
│ │  │    Data Validation Service                       │   │ │
│ │  │  • Input validation                             │   │ │
│ │  │  • Business rule enforcement                    │   │ │
│ │  │  • Error handling                               │   │ │
│ │  └─────────────────────────────────────────────────┘   │ │
│ │                                                          │ │
│ └──────────────────────────────────────────────────────────┘ │
└────────────────────┬─────────────────────────────────────────┘
                     │ Uses
                     ▼
┌──────────────────────────────────────────────────────────────┐
│                   DATA ACCESS LAYER                          │
│ ┌──────────────────────────────────────────────────────────┐ │
│ │                                                          │ │
│ │  ┌─────────────────────────────────────────────────┐   │ │
│ │  │      Firestore Repository                        │   │ │
│ │  │  • User CRUD operations                         │   │
│ │  │  • Pet queries with filters                     │   │ │
│ │  │  • Request management                           │   │ │
│ │  │  • Medical records access                       │   │ │
│ │  └─────────────────────────────────────────────────┘   │ │
│ │                                                          │ │
│ │  ┌─────────────────────────────────────────────────┐   │ │
│ │  │    Firebase Storage Repository                   │   │ │
│ │  │  • Image upload                                 │   │ │
│ │  │  • Image download                               │   │ │
│ │  │  • Document storage                             │   │ │
│ │  └─────────────────────────────────────────────────┘   │ │
│ │                                                          │ │
│ │  ┌─────────────────────────────────────────────────┐   │ │
│ │  │   Local Cache Manager                            │   │ │
│ │  │  • SQLite local database                        │   │ │
│ │  │  • Offline draft saving                         │   │ │
│ │  │  • Cache invalidation                           │   │ │
│ │  └─────────────────────────────────────────────────┘   │ │
│ │                                                          │ │
│ └──────────────────────────────────────────────────────────┘ │
└────────────────────┬─────────────────────────────────────────┘
                     │ Uses
                     ▼
┌──────────────────────────────────────────────────────────────┐
│               FIREBASE BACKEND SERVICES                      │
│ ┌──────────────────────────────────────────────────────────┐ │
│ │                                                          │ │
│ │  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  │ │
│ │  │ Cloud        │  │  Firestore   │  │  Firebase    │  │ │
│ │  │ Auth         │  │  Database    │  │  Storage     │  │ │
│ │  └──────────────┘  └──────────────┘  └──────────────┘  │ │
│ │                                                          │ │
│ │  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  │ │
│ │  │ Cloud        │  │  Realtime    │  │  Analytics   │  │ │
│ │  │ Functions    │  │  Sync        │  │              │  │ │
│ │  └──────────────┘  └──────────────┘  └──────────────┘  │ │
│ │                                                          │ │
│ │  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  │ │
│ │  │ Cloud        │  │  Security    │  │  Hosting     │  │ │
│ │  │ Messaging    │  │  Rules       │  │              │  │ │
│ │  └──────────────┘  └──────────────┘  └──────────────┘  │ │
│ │                                                          │ │
│ └──────────────────────────────────────────────────────────┘ │
└──────────────────────────────────────────────────────────────┘


DEPENDENCIES:
═════════════════════════════════════════════════════════════════

Activities/Fragments ──┐
                       ├──> Business Logic Layer ──> Data Access Layer ──> Firebase
RecyclerView Adapters ─┤
Services ──────────────┘
```

---

# SECTION 10: DEPLOYMENT DIAGRAM

## 10.1 Production Deployment Architecture

```
┌──────────────────────────────────────────────────────────────┐
│              PRODUCTION DEPLOYMENT DIAGRAM                  │
└──────────────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────────────┐
│                                                              │
│  DEVELOPER MACHINES                                          │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐       │
│  │  Dev PC #1   │  │  Dev PC #2   │  │  Dev PC #3   │       │
│  │  Android     │  │  Android     │  │  Android     │       │
│  │  Studio      │  │  Studio      │  │  Studio      │       │
│  └──────┬───────┘  └──────┬───────┘  └──────┬───────┘       │
│         │                 │                 │                 │
│         └─────────────────┼─────────────────┘                 │
│                           │                                   │
│                           ▼                                   │
│                  ┌──────────────────┐                         │
│                  │  Git Repository  │                         │
│                  │  (GitHub)        │                         │
│                  └──────┬───────────┘                         │
│                         │                                     │
└─────────────────────────┼─────────────────────────────────────┘
                          │
                          │ Push/Pull
                          │ (CI/CD triggers)
                          ▼
        ┌─────────────────────────────────┐
        │   CI/CD Pipeline (GitHub       │
        │   Actions / Firebase App        │
        │   Distribution)                 │
        │                                 │
        │ • Build APK/AAB                 │
        │ • Run unit tests                │
        │ • Run integration tests         │
        │ • Generate signed APK           │
        │ • Upload to Firebase            │
        └────────┬──────────────────────┘
                 │
        ┌────────┴────────┐
        │                 │
        ▼                 ▼
   ┌─────────────┐   ┌──────────────┐
   │   Beta      │   │  Production  │
   │   Testing   │   │  Release     │
   │   (Firebase │   │  (Google     │
   │   App       │   │  Play Store) │
   │   Distrib.) │   │              │
   └──────┬──────┘   └──────┬───────┘
          │                 │
          │                 ▼
          │          ┌──────────────────────┐
          │          │  Google Play Store   │
          │          │                      │
          │          │ • App listing        │
          │          │ • Version management │
          │          │ • Release management │
          │          │ • User ratings       │
          │          └──────┬───────────────┘
          │                 │
          └─────────────────┼─────────────────┐
                            │                 │
                            ▼                 ▼
        ┌──────────────────────────────────────────┐
        │         USER DEVICES                     │
        │                                          │
        │  ┌────────┐  ┌────────┐  ┌────────┐    │
        │  │ Device │  │ Device │  │ Device │    │
        │  │ (Phone)│  │(Tablet)│  │(Phone) │ .. │
        │  │Android │  │Android │  │Android │    │
        │  │  11+   │  │  11+   │  │  11+   │    │
        │  └────┬───┘  └────┬───┘  └────┬───┘    │
        │       │           │           │         │
        │       └───────────┼───────────┘         │
        │                   │                     │
        │                   ▼                     │
        │    ┌──────────────────────────────┐    │
        │    │  App Instance (Runtime)      │    │
        │    │  • Local SQLite database     │    │
        │    │  • Cached data               │    │
        │    │  • Session tokens            │    │
        │    │  • Notifications             │    │
        │    └────────────┬─────────────────┘    │
        │                 │                      │
        └─────────────────┼──────────────────────┘
                          │
                          │ Network calls (HTTPS)
                          │ Real-time listeners
                          │
           ┌──────────────┴────────────────┐
           │                               │
           ▼                               ▼
   ┌──────────────────┐        ┌──────────────────────┐
   │  Firebase        │        │  Cloud Messaging     │
   │  Backend         │        │  Service (FCM)       │
   │  Services        │        │                      │
   │                  │        │  • Push notifications│
   │  • Authentication │        │  • Message delivery  │
   │  • Firestore     │        │  • Topic publishing  │
   │  • Storage       │        │                      │
   │  • Functions     │        └──────────────────────┘
   │  • Hosting       │
   │                  │
   └──────────────────┘

ENVIRONMENT LAYERS:
═══════════════════════════════════════════════════════

1. Development Environment
   └─ Developers' machines
   └─ Local Firebase emulators
   └─ Git repository
   └─ Feature branches

2. Staging Environment
   └─ Beta Firebase project
   └─ Firebase App Distribution
   └─ Internal testing

3. Production Environment
   └─ Production Firebase project
   └─ Google Play Store
   └─ Real user devices
   └─ Multi-region deployment


MONITORING & LOGGING:
═══════════════════════════════════════════════════════

┌──────────────────────────────────────────┐
│  Firebase Monitoring Stack               │
│                                          │
│  ┌──────────────────────────────────┐   │
│  │  Firebase Crashlytics            │   │
│  │  • Crash reports                 │   │
│  │  • Crash-free user metrics       │   │
│  │  • Stack traces                  │   │
│  └──────────────────────────────────┘   │
│                                          │
│  ┌──────────────────────────────────┐   │
│  │  Firebase Analytics              │   │
│  │  • User engagement               │   │
│  │  • Feature usage                 │   │
│  │  • Funnels & cohorts             │   │
│  └──────────────────────────────────┘   │
│                                          │
│  ┌──────────────────────────────────┐   │
│  │  Cloud Logging                   │   │
│  │  • Application logs              │   │
│  │  • Cloud Function logs           │   │
│  │  • Security event logs           │   │
│  └──────────────────────────────────┘   │
│                                          │
│  ┌──────────────────────────────────┐   │
│  │  Cloud Trace & Profiling         │   │
│  │  • Performance metrics           │   │
│  │  • Latency tracking              │   │
│  │  • Resource usage                │   │
│  └──────────────────────────────────┘   │
│                                          │
└──────────────────────────────────────────┘
```

---

END OF DIAGRAMS & VISUAL REFERENCES

---

**Document Version**: 1.0
**Created**: March 2026
**Contains**: 10 sections with detailed diagrams for documentation and presentation use

This document provides comprehensive visual representations in text format suitable for inclusion in Word documents and PowerPoint presentations.

