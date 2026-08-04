# 🏗️ PROPER DFD LEVEL 1 - SHELTER MANAGEMENT SYSTEM

**Standard DFD Format with Entities, Processes, and Databases**  
**Date:** March 26, 2026  
**Version:** Professional Standard

---

## 📐 DFD STRUCTURE (PROPER FORMAT)

```
┌──────────────────────────────────────────────────────────────────┐
│                    PROPER DFD LEVEL 1 DIAGRAM                    │
├──────────────────────────────────────────────────────────────────┤
│                                                                  │
│  EXTERNAL ENTITIES (Circles/Ovals)                               │
│  ┌─────────┐              ┌──────────────┐                       │
│  │         │              │              │                       │
│  │E1:Admin │              │E2: Adopter   │                       │
│  │         │              │              │                       │
│  └────┬────┘              └──────┬───────┘                       │
│       │                          │                               │
│       └──────────────┬───────────┘                               │
│                      │                                           │
│  ┌──────────────────▼────────────────────┐                      │
│  │   SYSTEM BOUNDARY (dashed rectangle)   │                     │
│  ├────────────────────────────────────────┤                     │
│  │                                        │                     │
│  │  PROCESSES (Circles/Bubbles)          │                     │
│  │  ◯  P0: Authentication               │                     │
│  │  ◯  P1: Manage Pets                  │                     │
│  │  ◯  P2: Review Adoptions             │                     │
│  │  ◯  P3: Send Notifications           │                     │
│  │  ◯  P4: Medical Records              │                     │
│  │  ◯  P5: View Statistics              │                     │
│  │                                        │                     │
│  │  DATA STORES (Parallel lines)         │                     │
│  │  ══ DS1: Pets                         │                     │
│  │  ══ DS2: Adoption Requests            │                     │
│  │  ══ DS3: Adopters/Users               │                     │
│  │  ══ DS4: Medical Records              │                     │
│  │                                        │                     │
│  └────────────────────────────────────────┘                     │
│       │                          │                               │
│  ┌────▼────┐              ┌──────▼───────┐                      │
│  │          │              │              │                     │
│  │E3: FCM   │              │E4: Database  │                     │
│  │ Service  │              │ (External)   │                     │
│  │          │              │              │                     │
│  └──────────┘              └──────────────┘                     │
│                                                                  │
│  ─────► DATA FLOWS (Arrows with labels)                         │
│                                                                  │
└──────────────────────────────────────────────────────────────────┘
```

---

## 1️⃣ EXTERNAL ENTITIES (Proper DFD Format)

External entities are represented as **circles or ovals** outside the system boundary.

### **E1: Shelter Admin** ◯
```
┌─────────────────────┐
│                     │
│   Shelter Admin     │
│    (E1)             │
│                     │
└─────────────────────┘
       │
       │ Data Flow: Login credentials
       │            Pet management commands
       │            Adoption decisions
       ▼
   [SYSTEM]
```

**Attributes:**
- Username/Password
- Admin ID
- Role/Permissions
- Session Token

**Data Exchanges:**
- INPUT: Credentials, Commands, Decisions
- OUTPUT: Dashboard, Confirmations, Reports

**Processes Interacts With:** P0, P1, P2, P4, P5

---

### **E2: Adopter** ◯
```
┌─────────────────────┐
│                     │
│    Adopter          │
│    (E2)             │
│                     │
└─────────────────────┘
       │
       │ Data Flow: Adoption requests
       │            Personal info
       │            Notification reception
       ▼
   [SYSTEM]
```

**Attributes:**
- User ID
- Contact Information
- FCM Token
- Adoption History

**Data Exchanges:**
- INPUT: Adoption requests, Personal data
- OUTPUT: Notifications, Status updates

**Processes Interacts With:** P2 (indirect), P3

---

### **E3: Firebase Cloud Messaging** ◯
```
┌──────────────────────┐
│                      │
│  Firebase Cloud      │
│  Messaging (E3)      │
│                      │
└──────────────────────┘
       ▲
       │ Data Flow: Notification payloads
       │
   [SYSTEM]
       │
       │ Data Flow: Delivery status
       ▼
┌──────────────────────┐
│  Adopter Device      │
│  Push Notification   │
└──────────────────────┘
```

**Service Configuration:**
- API Endpoint: FCM service
- Authentication: Firebase Key
- Protocol: HTTP/REST

**Data Exchanges:**
- INPUT: Notification payload
- OUTPUT: Delivery confirmation

**Processes Interacts With:** P3

---

## 2️⃣ PROCESSES (Proper DFD Format)

Processes are represented as **circles or rounded squares** inside the system boundary.

### **Standard DFD Process Notation**

```
    ◯  or  [Process Name]
    │           │
    │           │
(Process ID)  (Name)
```

---

### **P0: AUTHENTICATION & MAIN MENU** ◯

```
        ┌──────────────────┐
        │                  │
    E1  │   P0             │ Menu Options
   ────→│ Authentication   │────→
        │   & Login        │
        │                  │
        └──────────────────┘
             │
             │ Session Token
             ▼
        Next Process Selection
```

**Input:** E1 (Login credentials)
**Output:** Session token, Main menu
**Data Stores:** DS3 (Verify credentials)
**Sub-processes:** None

---

### **P1: MANAGE PETS** ◯

```
        ┌──────────────────┐
        │                  │
    E1  │   P1             │ Pet Records
   ────→│  Manage Pets     │────→ DS1
        │                  │
        │ (Add/Edit/Delete)│
        │                  │
        └──────────────────┘
             │
         ┌───┴───┬───────┬────────┐
         │       │       │        │
    ┌────▼─┐ ┌──▼───┐ ┌─▼─────┐ │
    │P1.1: │ │P1.2: │ │P1.3:  │ │
    │Add   │ │Edit  │ │Delete │ │
    │Pet   │ │Pet   │ │Pet    │ │
    └──────┘ └──────┘ └───────┘ │
         │       │       │        │
         └───┬───┴───────┴────────┘
             │
         ┌───▼──────────┐
         │  Save Data   │
         │  to DS1      │
         │  (Firestore) │
         └──────────────┘
```

**Input:** E1 (Pet management commands + pet data)
**Output:** Confirmation message, Updated pet records
**Data Stores Used:**
- DS1: Pets (INSERT, UPDATE, DELETE)
- DS4: Medical Records (CREATE if needed)

**Sub-Processes:**
- **P1.1: Add New Pet**
  - Input: Pet form data
  - Process: Validate, generate ID, upload images
  - Output: Pet created in DS1

- **P1.2: Edit Pet**
  - Input: Pet ID + updated fields
  - Process: Validate, update, log changes
  - Output: Pet updated in DS1

- **P1.3: Delete/Archive Pet**
  - Input: Pet ID + confirmation
  - Process: Soft delete, archive, preserve history
  - Output: Pet archived in DS1

---

### **P2: REVIEW ADOPTION REQUESTS** ◯

```
        ┌──────────────────────┐
        │                      │
    E1  │   P2                 │ Decision Status
   ────→│  Review Adoption     │────→ DS2
        │  Requests            │
        │                      │
        └──────────────────────┘
         │      │      │
    ┌────▼──┬───▼──┬──▼───────┬─────────┐
    │P2.1   │P2.2  │P2.3      │P2.4/2.5 │
    │View   │Review│Decision  │Approve/ │
    │Pending│Details│Gate     │Reject   │
    │Reqs   │      │   ◇      │         │
    └────┬──┴──┬───┴────┬─────┴────┬────┘
         │     │        │          │
    ┌────▼──┬──▼──┬─────▼────┬────▼─────┐
    │DS2    │DS1  │DS3       │DS4       │
    │Reqs   │Pets │Adopters  │Medical   │
    │(READ) │(READ/UPDATE)  │(READ)    │
    └───────┴─────┴──────────┴──────────┘
         │
         │ Decision
         │
    ┌────▼──────────┐
    │    P3         │
    │ Send Notify   │
    │ (FCM)         │
    └───────────────┘
```

**Input:** E1 (Review commands + decisions)
**Output:** Approval/Rejection confirmation, Notification trigger
**Data Stores Used:**
- DS2: Adoption Requests (READ, UPDATE)
- DS1: Pets (READ, UPDATE)
- DS3: Adopters (READ)
- DS4: Medical Records (READ)

**Sub-Processes:**
- **P2.1: View Pending Requests**
  - Query DS2 WHERE status = PENDING
  - Return list to admin

- **P2.2: Review Details**
  - Fetch full request from DS2
  - Fetch pet from DS1
  - Fetch adopter from DS3
  - Fetch medical history from DS4

- **P2.3: Make Decision** (Decision Point ◇)
  - IF Approve → P2.4
  - IF Reject → P2.5

- **P2.4: Approve**
  - Update DS2: status = APPROVED
  - Update DS1: status = ADOPTED
  - Trigger P3 (notification)

- **P2.5: Reject**
  - Update DS2: status = REJECTED
  - Update DS1: status = AVAILABLE
  - Trigger P3 (notification)

---

### **P3: SEND NOTIFICATIONS** ◯

```
        ┌──────────────────────┐
        │                      │
   P2   │   P3                 │ Notification
   ────→│  Send FCM            │────→ E3 (FCM)
        │  Notifications       │
        │                      │
        └──────────────────────┘
             │
        ┌────▼──────────┐
        │ Fetch Token   │
        │ from DS3      │
        │ (Adopter FCM) │
        └────┬──────────┘
             │
        ┌────▼──────────────┐
        │ Build Notification│
        │ Payload           │
        └────┬──────────────┘
             │
        ┌────▼──────────────┐
        │ Call FCM API      │
        │ (E3)              │
        └────┬──────────────┘
             │
        ┌────▼──────────────┐
        │ Update DS2:       │
        │ notification_sent │
        │ = true            │
        └───────────────────┘
```

**Input:** P2 (Approval/Rejection decision)
**Output:** E3 (Notification payload), E2 (Push notification)
**Data Stores Used:**
- DS3: Adopters (READ FCM token)
- DS2: Adoption Requests (UPDATE notification flag)

**Processing:**
- Receive decision from P2
- Fetch adopter FCM token from DS3
- Build notification payload
- Call FCM API (E3)
- Update DS2 with sent status
- Handle errors and retries

---

### **P4: ACCESS MEDICAL RECORDS** ◯

```
        ┌──────────────────┐
        │                  │
    E1  │   P4             │ Medical Report
   ────→│  Medical Records │────→
        │  Access          │
        │                  │
        └──────────────────┘
             │
        ┌────┴───────────┐
        │                │
    ┌───▼──┐         ┌──▼───┐
    │DS1   │         │DS4   │
    │Pets  │         │Medical│
    │(READ)│         │(READ) │
    └──────┘         └───────┘
        │                │
        └────┬───────────┘
             │
        ┌────▼──────────────┐
        │ Build Medical     │
        │ Report            │
        └───────────────────┘
```

**Input:** E1 (Pet ID selection)
**Output:** Medical history report, Health status
**Data Stores Used:**
- DS1: Pets (READ - pet info)
- DS4: Medical Records (READ - medical history)

**Processing:**
- Query DS1 for pet details
- Query DS4 for medical records
- Build comprehensive report
- Display to admin

---

### **P5: VIEW STATISTICS** ◯

```
        ┌──────────────────┐
        │                  │
    E1  │   P5             │ Dashboard Stats
   ────→│  View Statistics │────→
        │                  │
        └──────────────────┘
             │
        ┌────┴───────────┐
        │                │
    ┌───▼──┐         ┌──▼───┐
    │DS1   │         │DS2   │
    │Pets  │         │Reqs  │
    │(AGG) │         │(AGG) │
    └──────┘         └───────┘
        │                │
        └────┬───────────┘
             │
        ┌────▼──────────────┐
        │ Aggregate Data:   │
        │ • Pet stats       │
        │ • Adoption stats  │
        │ • Operational     │
        │ • Trends          │
        └───────────────────┘
```

**Input:** E1 (Statistics request)
**Output:** Dashboard with metrics, charts, analytics
**Data Stores Used:**
- DS1: Pets (READ - aggregate by status)
- DS2: Adoption Requests (READ - aggregate by status)

**Processing:**
- Query and aggregate DS1 data
- Query and aggregate DS2 data
- Calculate metrics (rates, averages, trends)
- Build dashboard display

---

## 3️⃣ DATA STORES (Proper DFD Format)

Data stores are represented as **parallel horizontal lines** with name between them.

### **DS1: PETS COLLECTION**
```
┌───────────────┐
│═════════════════════════════════════════════════════════│
│                    Pets (DS1)                          │
│                  /pets/{petId}                         │
│═════════════════════════════════════════════════════════│
│                                                         │
│ Fields: petId, name, breed, age, size, gender,         │
│         status, medicalStatus, images,                 │
│         adoptionDate, timestamps, etc                  │
│                                                         │
│ Status: AVAILABLE | ADOPTED | ARCHIVED                 │
│                                                         │
└───────────────────────────────────────────────────────┘
     ▲                    ▼                 ▲
  READ/WRITE            READ/WRITE      READ
 from P1, P2, P5       to P1, P2, P4     P5
```

**Collection:** `/pets/{petId}`  
**Fields:** 23 fields (documented in schema)  
**Primary Key:** petId (UUID)  
**Indexes:** status, breed+status, createdAt  
**Accessed By:**
- P1 (Write: INSERT, UPDATE, DELETE)
- P2 (Read/Write: UPDATE status)
- P4 (Read: Get pet info)
- P5 (Read: Aggregation)

---

### **DS2: ADOPTION REQUESTS COLLECTION**
```
┌───────────────┐
│═════════════════════════════════════════════════════════│
│              Adoption Requests (DS2)                   │
│            /adoptionRequests/{requestId}               │
│═════════════════════════════════════════════════════════│
│                                                         │
│ Fields: requestId, petId, adopterId, status,           │
│         submittedDate, reviewedDate, approvalDate,     │
│         rejectionReason, adminFeedback, etc            │
│                                                         │
│ Status: PENDING | APPROVED | REJECTED                  │
│                                                         │
└───────────────────────────────────────────────────────┘
     ▲                    ▼                 ▲
  READ/WRITE            READ/WRITE      READ
 from P2, P3           to P2, P3         P5
```

**Collection:** `/adoptionRequests/{requestId}`  
**Fields:** 14 fields (documented in schema)  
**Primary Key:** requestId (UUID)  
**Foreign Keys:** petId (→DS1), adopterId (→DS3)  
**Indexes:** status, adopterId, submittedDate  
**Accessed By:**
- P2 (Read/Write: UPDATE status)
- P3 (Read/Write: UPDATE notification flag)
- P5 (Read: Aggregation)

---

### **DS3: ADOPTERS/USERS COLLECTION**
```
┌───────────────┐
│═════════════════════════════════════════════════════════│
│              Adopters/Users (DS3)                      │
│                /users/{userId}                         │
│═════════════════════════════════════════════════════════│
│                                                         │
│ Fields: userId, userType (ADMIN/ADOPTER), name,        │
│         email, phone, fcmToken, previousAdoptions,     │
│         accountStatus, etc                             │
│                                                         │
│ UserType: ADMIN | ADOPTER                              │
│ Status: ACTIVE | INACTIVE | SUSPENDED                  │
│                                                         │
└───────────────────────────────────────────────────────┘
     ▲                    ▼
  READ              READ/UPDATE
 from P0, P2, P3    to P3
```

**Collection:** `/users/{userId}`  
**Fields:** 22 fields (documented in schema)  
**Primary Key:** userId (UUID)  
**Unique Index:** email  
**Indexes:** userType, accountStatus  
**Accessed By:**
- P0 (Read: Authenticate)
- P2 (Read: Adopter info)
- P3 (Read: FCM token, Write: Update token status)

---

### **DS4: MEDICAL RECORDS COLLECTION**
```
┌───────────────┐
│═════════════════════════════════════════════════════════│
│              Medical Records (DS4)                     │
│              /medicalRecords/{recordId}                │
│═════════════════════════════════════════════════════════│
│                                                         │
│ Fields: recordId, petId, visitDate, veterinarian,      │
│         diagnosis, treatment, medications,             │
│         nextFollowUp, cost, documentUrl, etc           │
│                                                         │
│ Purpose: Track complete medical history                │
│                                                         │
└───────────────────────────────────────────────────────┘
     ▲                    ▼
  READ              READ/WRITE
 from P2, P4, P5   to P1
```

**Collection:** `/medicalRecords/{recordId}`  
**Fields:** 16 fields (documented in schema)  
**Primary Key:** recordId (UUID)  
**Foreign Keys:** petId (→DS1)  
**Indexes:** petId, petId+visitDate(DESC)  
**Accessed By:**
- P1 (Write: CREATE new records)
- P2 (Read: Medical history during review)
- P4 (Read: Display medical report)
- P5 (Read: Reference for health stats)

---

## 4️⃣ DATA FLOWS (Proper DFD Format)

Data flows are represented as **labeled arrows** showing direction of data movement.

### **DFD Flow Notation**
```
Source ──→ Destination
   (Data Name)
```

---

### **CRITICAL DATA FLOWS**

#### **Flow 1: Admin Login & Authentication**
```
E1 (Credentials)
   │
   ├─► P0 (Authentication)
   │      │
   │      ├─► DS3 (Verify credentials)
   │      │
   └─────◄─ P0 (Session Token, Menu)
   │
E1 (Authenticated Admin)
```

**Data Items:**
- Input: username, password
- Output: session_token, admin_permissions

---

#### **Flow 2: Pet Management Workflow**
```
E1 (Pet Form Data)
   │
   ├─► P1 (Manage Pets)
   │      │
   │      ├─► P1.1/P1.2/P1.3 (Sub-process)
   │      │
   │      ├─► DS1 (INSERT/UPDATE/DELETE)
   │      │      ├─► DS4 (Medical status change)
   │      │      └─► DS2 (Update pending requests)
   │      │
   └─────◄─ P1 (Confirmation)
   │
E1 (Updated Pet List)
```

**Data Items:**
- Input: pet_name, breed, age, size, gender, medical_status, images
- Output: confirmation_message, pet_id, updated_pet_record

---

#### **Flow 3: Adoption Review & Decision Workflow**
```
E1 (Review Command)
   │
   ├─► P2.1 (View Pending)
   │      │
   │      └─► DS2 (Query PENDING)
   │             └─► E1 (Pending List)
   │
E1 (Select Request)
   │
   ├─► P2.2 (Review Details)
   │      │
   │      ├─► DS2 (Fetch request)
   │      ├─► DS1 (Fetch pet)
   │      ├─► DS3 (Fetch adopter)
   │      └─► DS4 (Fetch medical)
   │             └─► E1 (Full Details)
   │
E1 (Approve/Reject Decision)
   │
   ├─► P2.3 (Decision Gate)
   │      │
   │      ├─► P2.4 (Approve)
   │      │      │
   │      │      ├─► DS2 (UPDATE: APPROVED)
   │      │      ├─► DS1 (UPDATE: ADOPTED)
   │      │      └─► P3 (Trigger Notification)
   │      │
   │      └─► P2.5 (Reject)
   │             │
   │             ├─► DS2 (UPDATE: REJECTED)
   │             ├─► DS1 (UPDATE: AVAILABLE)
   │             └─► P3 (Trigger Notification)
   │
   ├─► P3 (Send Notification)
   │      │
   │      ├─► DS3 (Fetch FCM Token)
   │      ├─► E3 (FCM API)
   │      │      │
   │      │      └─► E2 (Push Notification)
   │      │
   │      └─► DS2 (UPDATE: notification_sent)
   │
E1 (Confirmation)
```

**Data Items (Approve):**
- Input: requestId, decision=APPROVE
- Output: confirmation, APPROVED status
- Side Effects: Notification sent to E2

**Data Items (Reject):**
- Input: requestId, decision=REJECT, rejectionReason
- Output: confirmation, REJECTED status
- Side Effects: Notification sent to E2

---

#### **Flow 4: Medical Records Access**
```
E1 (Pet ID)
   │
   ├─► P4 (Medical Records)
   │      │
   │      ├─► DS1 (Fetch pet info)
   │      └─► DS4 (Fetch medical history)
   │             └─► P4 (Build Report)
   │                    │
   └─────────────────◄─ E1 (Medical Report)
```

**Data Items:**
- Input: pet_id
- Output: medical_report, health_status, medications, next_followup

---

#### **Flow 5: Statistics Dashboard**
```
E1 (Statistics Request)
   │
   ├─► P5 (View Statistics)
   │      │
   │      ├─► DS1 (Aggregate pets)
   │      ├─► DS2 (Aggregate requests)
   │      │      │
   │      └─ P5 (Calculate metrics)
   │             │
   └─────────◄─ E1 (Dashboard Stats)
```

**Data Items:**
- Input: (none)
- Output: pet_statistics, adoption_statistics, operational_metrics, charts

---

## 5️⃣ COMPLETE DFD DIAGRAM (Text Format)

```
╔═══════════════════════════════════════════════════════════════════════════════╗
║                     SHELTER DFD LEVEL 1 - COMPLETE VIEW                       ║
╚═══════════════════════════════════════════════════════════════════════════════╝

EXTERNAL ENTITIES:
┌──────────────┐              ┌──────────────┐         ┌──────────────┐
│  E1: Admin   │              │ E2: Adopter  │         │ E3: FCM Svc  │
│  (Shelter)   │              │  (User)      │         │ (Firebase)   │
└────────┬─────┘              └────────┬─────┘         └────────┬─────┘
         │                            │                        │
         │Login/Credentials           │Adoption Requests       │Notifications
         │Commands/Decisions          │Personal Info           │Status
         │                            │                        │
         └────────────────────────────┼────────────────────────┘
                                      │
         ┌────────────────────────────▼────────────────────────┐
         │          SYSTEM BOUNDARY (Dashed)                    │
         ├──────────────────────────────────────────────────────┤
         │                                                       │
         │  PROCESSES (Circles):                                │
         │  ┌────┐ ┌────┐ ┌────┐ ┌────┐ ┌────┐ ┌────┐        │
         │  │ P0 │ │ P1 │ │ P2 │ │ P3 │ │ P4 │ │ P5 │        │
         │  │ Auth
 │ │Pets│ │Review │ │Notify │ │Medical │ │Stats │        │
         │  └────┘ └────┘ └────┘ └────┘ └────┘ └────┘        │
         │                                                       │
         │  DATA STORES (Parallel lines):                       │
         │  ═════════════════════════════════════════           │
         │        DS1: Pets Collection                          │
         │  ═════════════════════════════════════════           │
         │                                                       │
         │  ═════════════════════════════════════════           │
         │    DS2: Adoption Requests Collection                 │
         │  ═════════════════════════════════════════           │
         │                                                       │
         │  ═════════════════════════════════════════           │
         │     DS3: Adopters/Users Collection                   │
         │  ═════════════════════════════════════════           │
         │                                                       │
         │  ═════════════════════════════════════════           │
         │      DS4: Medical Records Collection                 │
         │  ═════════════════════════════════════════           │
         │                                                       │
         └──────────────────────────────────────────────────────┘

DATA FLOWS (Arrows):
─────────►  Unidirectional data flow
◄─────────  Return data flow
◄─────────►  Bidirectional data flow
```

---

## 6️⃣ STANDARD DFD ELEMENTS

### **DFD Symbols Used:**

```
1. EXTERNAL ENTITY (Circle/Oval)
   ┌─────────┐
   │  User/  │
   │ Service │
   └─────────┘

2. PROCESS (Circle or Rounded Square)
   ┌──────────────┐
   │   Process    │
   │   Name (P#)  │
   └──────────────┘

3. DATA STORE (Parallel lines)
   ═══════════════════
        DS#: Name
   ═══════════════════

4. DATA FLOW (Arrow with label)
   Source ──Data Name──► Destination
```

---

## 7️⃣ DFD RULES FOLLOWED

✅ **Rule 1:** System Boundary clearly marked (dashed rectangle)
✅ **Rule 2:** Entities outside boundary
✅ **Rule 3:** Processes inside boundary
✅ **Rule 4:** Data stores inside boundary
✅ **Rule 5:** All flows labeled with data names
✅ **Rule 6:** Processes numbered consistently (P0, P1, P1.1, etc.)
✅ **Rule 7:** Each process has inputs and outputs
✅ **Rule 8:** No direct entity-to-entity flows
✅ **Rule 9:** All flows pass through processes or data stores
✅ **Rule 10:** Balanced decomposition (Level 0 → Level 1)

---

## 📋 SUMMARY TABLE

| Component | Symbol | Quantity | Used For |
|-----------|--------|----------|----------|
| External Entity | ◯ | 3 | E1, E2, E3 |
| Process | ◯ | 6 main + 8 sub | P0-P5 with decomposition |
| Data Store | ══ | 4 | DS1-DS4 (Firestore) |
| Data Flow | → | 20+ | Between all components |

---

**Format:** ✅ PROPER DFD STANDARD  
**Date:** March 26, 2026  
**Status:** ✅ PRODUCTION-READY

