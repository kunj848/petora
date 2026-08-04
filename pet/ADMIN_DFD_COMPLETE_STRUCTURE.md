# Admin Level DFD - Complete Structure

## Project: Pet Shelter Management System
**Document Date:** March 26, 2026  
**Version:** 1.0  
**Level:** DFD Level 1 - Shelter Operations & Management

---

## 📊 OVERVIEW
This document provides a comprehensive breakdown of the Admin Dashboard system showing all Entities, Processes, Data Stores, and Data Flows.

---

## 1️⃣ EXTERNAL ENTITIES

### Entity 1.1: Shelter Admin
- **ID:** E1
- **Type:** User/Actor
- **Role:** System User with Administrative Privileges
- **Responsibilities:**
  - Login to the system
  - Manage pet records (Add, Edit, Delete)
  - Review adoption requests
  - Approve/Reject adoptions
  - Access medical records
  - View statistics
- **Interactions:**
  - Initiates login
  - Sends pet management commands
  - Submits adoption decisions

### Entity 1.2: Adopter/User
- **ID:** E2
- **Type:** User/Actor (External)
- **Role:** System User - Adoption Requestor
- **Responsibilities:**
  - Submit adoption requests
  - Receive notifications
- **Interactions:**
  - Receives FCM notifications about request status

### Entity 1.3: Firebase Cloud Messaging (FCM)
- **ID:** E3
- **Type:** External Service
- **Role:** Notification Service Provider
- **Responsibilities:**
  - Send push notifications to adopters
  - Deliver approval/rejection messages
- **Interactions:**
  - Receives notification triggers from system

---

## 2️⃣ PROCESSES

### Process 0: Main System
- **ID:** P0
- **Name:** Shelter Dashboard System
- **Description:** Entry point for shelter admin operations
- **Inputs:** Admin credentials
- **Outputs:** Menu options
- **Data Stores Used:** None
- **Sub-processes:** P1, P2, P3, P4

---

### Process 1: Manage Pets
- **ID:** P1
- **Name:** Pet Management System
- **Description:** Complete pet lifecycle management
- **Inputs:** 
  - Pet management commands (Add/Edit/Delete)
  - Pet details (Name, Breed, Age, Size, Color, Gender, Medical Status, Image)
- **Outputs:** 
  - Confirmation messages
  - Updated pet records
- **Data Stores Used:** DS1 (Pets Collection)
- **Sub-processes:**
  - **P1.1: Add New Pet**
    - Input: Pet form data
    - Process: Validate and create new pet record
    - Output: New pet saved to database
    - Data Flow: Add Pet Form → Firestore
  
  - **P1.2: Edit Pet**
    - Input: Selected pet ID + updated fields
    - Process: Validate and update existing pet record
    - Output: Updated pet record
    - Data Flow: Edit Pet Form → Firestore
  
  - **P1.3: Delete/Archive Pet**
    - Input: Pet ID + confirmation
    - Process: Archive pet and maintain history
    - Output: Pet status updated to archived
    - Data Flow: Delete Confirmation → Firestore

---

### Process 2: Review Adoption Requests
- **ID:** P2
- **Name:** Adoption Request Review & Decision
- **Description:** Review and make decisions on pending adoption requests
- **Inputs:**
  - Pending adoption requests
  - Adopter information
  - Pet medical history
  - Previous adoption records
- **Outputs:**
  - Approval/Rejection decision
  - FCM notification trigger
- **Data Stores Used:** DS1 (Pets), DS2 (Adoption Requests), DS3 (Adopters)
- **Sub-processes:**
  - **P2.1: View Pending Requests**
    - Query: Get all requests with Status = PENDING
    - Data Store: DS2 (Adoption Requests)
  
  - **P2.2: Review Details**
    - Input: Selected request ID
    - Access: Adopter info, pet medical history, previous adoptions
    - Data Stores: DS1, DS2, DS3
  
  - **P2.3: Make Decision**
    - Decision Point: Approve or Reject?
    - Input: Admin decision + optional feedback
    - Data Stores: DS1, DS2
  
  - **P2.4: APPROVE Path**
    - Update: Request Status = APPROVED
    - Update: Pet Status = ADOPTED
    - Set: Adoption Date
    - Data Store: DS1, DS2
  
  - **P2.5: REJECT Path**
    - Update: Request Status = REJECTED
    - Update: Pet Status = AVAILABLE
    - Add: Rejection feedback
    - Data Store: DS1, DS2

---

### Process 3: Send Notifications
- **ID:** P3
- **Name:** Notification Trigger System
- **Description:** Send FCM notifications to adopters about their request status
- **Inputs:**
  - Decision (Approved/Rejected)
  - Adopter FCM token
  - Adoption request ID
- **Outputs:**
  - FCM notification sent
- **External Service:** E3 (Firebase Cloud Messaging)
- **Data Stores Used:** DS3 (Adopters)

---

### Process 4: Access Medical Records
- **ID:** P4
- **Name:** Medical Records Management
- **Description:** View and manage pet medical information
- **Inputs:** Selected pet ID
- **Outputs:** Medical history and records
- **Data Stores Used:** DS1 (Pets - Medical info), DS4 (Medical Records)

---

### Process 5: View Statistics
- **ID:** P5
- **Name:** Dashboard Statistics
- **Description:** Display system statistics and analytics
- **Inputs:** None (reads from database)
- **Outputs:**
  - Total pets count
  - Adoption success rate
  - Pending requests count
  - Medical alerts
- **Data Stores Used:** DS1, DS2

---

## 3️⃣ DATA STORES / DATABASES

### Data Store 1: Pets Collection
- **ID:** DS1
- **Name:** Pets
- **Type:** Firestore Collection
- **Path:** `/pets/{petId}`
- **Purpose:** Store all pet information
- **Primary Data Elements:**
  ```
  {
    petId: string (unique identifier),
    name: string,
    breed: string,
    age: number,
    size: string (Small, Medium, Large),
    color: string,
    gender: string (Male, Female),
    medicalStatus: object {
      vaccinated: boolean,
      neutered: boolean,
      healthConditions: string[],
      lastCheckup: date,
      nextCheckup: date,
      medications: string[]
    },
    images: string[] (URLs),
    status: string (AVAILABLE, ADOPTED, ARCHIVED),
    adoptionDate: date (optional),
    createdAt: timestamp,
    updatedAt: timestamp,
    createdBy: string (admin ID),
    archivedData: object (if archived)
  }
  ```
- **Accessed By:** P1 (Manage Pets), P2 (Review Requests), P4 (Medical Records), P5 (Statistics)

---

### Data Store 2: Adoption Requests Collection
- **ID:** DS2
- **Name:** Adoption Requests
- **Type:** Firestore Collection
- **Path:** `/adoptionRequests/{requestId}`
- **Purpose:** Store adoption request information and status
- **Primary Data Elements:**
  ```
  {
    requestId: string (unique identifier),
    petId: string (reference to DS1),
    adopterId: string (reference to DS3),
    status: string (PENDING, APPROVED, REJECTED),
    submittedDate: timestamp,
    reviewedDate: timestamp (optional),
    approvalDate: timestamp (optional),
    rejectionReason: string (optional),
    adminDecision: string (optional),
    adminId: string (admin who made decision),
    petDetails: object (snapshot),
    adopterDetails: object (snapshot)
  }
  ```
- **Accessed By:** P2 (Review Requests), P3 (Notifications), P5 (Statistics)

---

### Data Store 3: Adopters/Users Collection
- **ID:** DS3
- **Name:** Adopters
- **Type:** Firestore Collection
- **Path:** `/users/{userId}`
- **Purpose:** Store adopter information and contact details
- **Primary Data Elements:**
  ```
  {
    userId: string (unique identifier),
    name: string,
    email: string,
    phone: string,
    address: string,
    fcmToken: string (for notifications),
    previousAdoptions: string[] (petIds),
    adoptionHistory: object[],
    registeredAt: timestamp,
    updatedAt: timestamp,
    status: string (ACTIVE, INACTIVE)
  }
  ```
- **Accessed By:** P2 (Review Requests), P3 (Notifications)

---

### Data Store 4: Medical Records Collection
- **ID:** DS4
- **Name:** Medical Records
- **Type:** Firestore Collection
- **Path:** `/medicalRecords/{recordId}`
- **Purpose:** Store detailed medical history for each pet
- **Primary Data Elements:**
  ```
  {
    recordId: string (unique identifier),
    petId: string (reference to DS1),
    visitDate: date,
    veterinarian: string,
    diagnosis: string,
    treatment: string,
    medications: object[],
    notes: string,
    nextFollowUp: date,
    cost: number,
    documentUrl: string (optional)
  }
  ```
- **Accessed By:** P2 (Review Requests - history), P4 (Medical Records)

---

## 4️⃣ DATA FLOWS

### Data Flow 1: Admin Login
```
E1 (Shelter Admin) → P0 (Authentication) → System Access Granted
```

### Data Flow 2: Pet Management
```
E1 (Add/Edit/Delete Command) → P1 (Manage Pets) → DS1 (Firestore Pets Collection)
E1 (Pet Form Data) → P1.1/P1.2/P1.3 → DS1 (Confirmed)
```

### Data Flow 3: Adoption Request Submission
```
E2 (Adopter) → External System → DS2 (Adoption Requests Collection)
```

### Data Flow 4: Review Adoption Requests
```
DS2 → P2.1 (View Pending) → E1 (Display pending list)
E1 → P2.2 (Select request) → DS1, DS2, DS3, DS4 (Fetch details)
DS1, DS2, DS3, DS4 → P2.2 → E1 (Display review details)
E1 (Approve/Reject) → P2.3/P2.4/P2.5 (Decision) → DS1, DS2 (Update status)
```

### Data Flow 5: Notification
```
DS2, DS3 → P3 (Decision details) → E3 (FCM Service)
E3 → E2 (Adopter - Push Notification)
```

### Data Flow 6: Medical Records Access
```
E1 (Select pet) → P4 (Query medical) → DS1, DS4 (Fetch)
DS1, DS4 → P4 → E1 (Display medical info)
```

### Data Flow 7: Statistics Display
```
DS1, DS2 → P5 (Aggregate) → E1 (Display dashboard stats)
```

---

## 5️⃣ CONTEXT DIAGRAM (Level 0)

```
┌─────────────────────────────────────────────────────┐
│                                                     │
│        Shelter Admin (E1)                           │
│         ↓    ↑                                       │
│         │    │                                       │
│    ┌────▼────┴─────────────────────────────────┐   │
│    │                                            │   │
│    │   SHELTER DASHBOARD SYSTEM (P0)            │   │
│    │                                            │   │
│    └────┬────┬────────────────────────────────┘   │
│         │    │                                       │
│         │    │                                       │
│    Adopter (E2)  FCM Service (E3)                   │
│         ↓         ↓                                   │
│         └─────────┘                                   │
└─────────────────────────────────────────────────────┘
```

---

## 6️⃣ LEVEL 1 DFD SUMMARY

| Element Type | Count | Details |
|---|---|---|
| **External Entities** | 3 | Shelter Admin, Adopter, FCM Service |
| **Processes** | 5 | P1 (Manage Pets), P2 (Review Requests), P3 (Notifications), P4 (Medical Records), P5 (Statistics) |
| **Sub-processes** | 8+ | Add Pet, Edit Pet, Delete Pet, View Requests, Review Details, Approve, Reject, Send Notification |
| **Data Stores** | 4 | Pets, Adoption Requests, Adopters, Medical Records |
| **Data Flows** | 7+ | Login, Pet Management, Request Submission, Review, Notification, Medical Access, Statistics |

---

## 7️⃣ PROCESS HIERARCHY

```
P0: SHELTER DASHBOARD SYSTEM
│
├── P1: MANAGE PETS
│   ├── P1.1: Add New Pet
│   ├── P1.2: Edit Pet
│   └── P1.3: Delete/Archive Pet
│
├── P2: REVIEW ADOPTION REQUESTS
│   ├── P2.1: View Pending Requests
│   ├── P2.2: Review Details
│   ├── P2.3: Make Decision
│   ├── P2.4: APPROVE Path
│   └── P2.5: REJECT Path
│
├── P3: SEND NOTIFICATIONS
│   └── Trigger FCM to Adopter
│
├── P4: ACCESS MEDICAL RECORDS
│   └── View Pet Medical History
│
└── P5: VIEW STATISTICS
    └── Display Dashboard Analytics
```

---

## 8️⃣ FIRESTORE DATABASE STRUCTURE

```
pet-shelter/
├── pets/
│   ├── petId1/
│   │   ├── name: "Buddy"
│   │   ├── breed: "Golden Retriever"
│   │   ├── status: "AVAILABLE"
│   │   └── medicalStatus: {...}
│   └── petId2/
│
├── adoptionRequests/
│   ├── requestId1/
│   │   ├── petId: "petId1"
│   │   ├── adopterId: "userId1"
│   │   ├── status: "PENDING"
│   │   └── submittedDate: timestamp
│   └── requestId2/
│
├── users/
│   ├── userId1/
│   │   ├── name: "John Doe"
│   │   ├── email: "john@example.com"
│   │   └── fcmToken: "token123"
│   └── userId2/
│
└── medicalRecords/
    ├── recordId1/
    │   ├── petId: "petId1"
    │   ├── visitDate: date
    │   └── diagnosis: "Healthy"
    └── recordId2/
```

---

## 9️⃣ KEY FEATURES MAPPED TO PROCESSES

| Feature | Process | Data Store |
|---|---|---|
| Add Pet to System | P1.1 | DS1 |
| Edit Pet Information | P1.2 | DS1 |
| Archive/Delete Pet | P1.3 | DS1 |
| View Pending Adoptions | P2.1 | DS2 |
| Review Adopter Details | P2.2 | DS2, DS3 |
| Review Pet Medical History | P2.2 | DS1, DS4 |
| Approve Adoption | P2.4 | DS1, DS2 |
| Reject Adoption | P2.5 | DS1, DS2 |
| Notify Adopter | P3 | DS2, DS3 |
| Access Medical Records | P4 | DS4 |
| View Statistics | P5 | DS1, DS2 |

---

## 1️⃣0️⃣ SYSTEM CONSTRAINTS & NOTES

1. **Authentication:** Admin must be authenticated before accessing any process
2. **Authorization:** Only authorized admins can approve/reject adoptions
3. **Data Integrity:** All pet edits maintain audit trail via `updatedAt` and `updatedBy`
4. **Notifications:** Only sent after admin decision is saved to database
5. **Medical Records:** Automatically linked to pets and updated during vet visits
6. **Archive Policy:** Deleted pets are archived (not permanently deleted) to maintain historical records
7. **Status Transitions:**
   - Pet: AVAILABLE → ADOPTED (after approval) or AVAILABLE → ARCHIVED (delete)
   - Request: PENDING → APPROVED/REJECTED

---

**End of Document**

