# DFD PROCESSES - DETAILED REFERENCE

## Document: Admin Level DFD - All Processes
**Date:** March 26, 2026  
**Version:** 1.0

---

## PROCESS REGISTRY

---

## 🎯 PROCESS 0: SHELTER DASHBOARD SYSTEM

**Process ID:** P0  
**Name:** Main System Entry Point & Authentication  
**Type:** Primary Process  
**Level:** Level 0 (Context)  

### Description
The main entry point for the shelter admin dashboard system. Handles authentication and presents main menu options.

### Inputs
- Admin Username
- Admin Password

### Outputs
- Authentication Status
- Main Menu Display

### Processing Logic
```
IF Credentials Valid:
  ├─ Generate Session Token
  ├─ Log Login Event
  ├─ Display Main Menu
  └─ Wait for User Selection
ELSE:
  ├─ Display Error Message
  └─ Allow Retry
```

### Data Stores Accessed
- Admin Credentials (from DS3 - Adopters collection, Admin role)
- Login History

### Sub-Processes
- P1: Manage Pets
- P2: Review Adoption Requests
- P3: Send Notifications
- P4: Access Medical Records
- P5: View Statistics

---

## 📋 PROCESS 1: MANAGE PETS

**Process ID:** P1  
**Name:** Pet Management System  
**Type:** Major Process  
**Level:** Level 1  

### Description
Complete lifecycle management for pet records in the shelter system. Includes adding new pets, editing existing pet information, and archiving/deleting pets.

### Inputs
- **Source:** E1 (Shelter Admin)
- **Command:** Add Pet / Edit Pet / Delete Pet
- **Data:** Pet details form

### Outputs
- **Destination:** E1 (Shelter Admin)
- **Data:** Confirmation message, Updated pet list

### Data Stores
- **DS1:** Pets Collection (Primary)
- **DS4:** Medical Records (Secondary - reference)

### Processing Flow

#### 🟢 SUB-PROCESS 1.1: ADD NEW PET

**ID:** P1.1  
**Name:** Add New Pet  
**Type:** Create Operation  

**Inputs:**
```
{
  name: string (required),
  breed: string (required),
  age: number (required),
  size: string [Small/Medium/Large] (required),
  color: string,
  gender: string [Male/Female],
  medicalStatus: {
    vaccinated: boolean,
    neutered: boolean,
    healthConditions: string[],
    medications: string[]
  },
  images: file[] (optional)
}
```

**Processing Logic:**
```
START P1.1
  ↓
VALIDATE Inputs
  ├─ Check Required Fields
  ├─ Check Data Types
  └─ Check File Sizes (for images)
  ↓
IF Validation Fails:
  └─ Return Error Message → E1
ELSE:
  ↓
  GENERATE petId (UUID)
  ↓
  UPLOAD Images (if provided) to Firebase Storage
  ↓
  CREATE Pet Document
  {
    petId: generated_id,
    name: input_name,
    breed: input_breed,
    status: "AVAILABLE",
    createdAt: current_timestamp,
    createdBy: admin_id,
    ... (other fields)
  }
  ↓
  SAVE to DS1 (/pets/{petId})
  ↓
  LOG Activity: "Pet Created: [name]"
  ↓
  RETURN Success Message → E1
  ↓
END P1.1
```

**Output:**
```
{
  status: "SUCCESS",
  message: "Pet added successfully",
  petId: generated_id,
  petDetails: {...}
}
```

---

#### 🟠 SUB-PROCESS 1.2: EDIT PET

**ID:** P1.2  
**Name:** Edit Existing Pet  
**Type:** Update Operation  

**Inputs:**
```
{
  petId: string (required),
  fieldsToUpdate: {
    name: string (optional),
    breed: string (optional),
    age: number (optional),
    medicalStatus: object (optional),
    images: file[] (optional),
    ... (any updatable field)
  }
}
```

**Processing Logic:**
```
START P1.2
  ↓
VALIDATE petId
  ├─ Query DS1 for petId
  └─ IF Not Found: Return Error
  ↓
VALIDATE Input Fields
  ├─ Check Data Types
  └─ Check Constraints
  ↓
IF Validation Fails:
  └─ Return Error Message → E1
ELSE:
  ↓
  RETRIEVE Current Pet Data from DS1
  ↓
  MERGE Updates with Current Data
  ↓
  UPDATE Medical Records (if medical status changed):
    ├─ CREATE new Medical Record entry in DS4
    ├─ Reference to DS1 (petId)
    └─ Include Change Notes
  ↓
  UPDATE Pet Document in DS1
  {
    ...existing_fields,
    ...updated_fields,
    updatedAt: current_timestamp,
    updatedBy: admin_id
  }
  ↓
  LOG Activity: "Pet Modified: [petId] - Changes: [list]"
  ↓
  RETURN Success Message → E1
  ↓
END P1.2
```

**Output:**
```
{
  status: "SUCCESS",
  message: "Pet information updated successfully",
  petId: pet_id,
  updatedFields: [list of changed fields]
}
```

---

#### 🔴 SUB-PROCESS 1.3: DELETE/ARCHIVE PET

**ID:** P1.3  
**Name:** Delete/Archive Pet Record  
**Type:** Delete/Archive Operation  

**Inputs:**
```
{
  petId: string (required),
  reason: string (optional - why archived),
  confirmed: boolean (confirmation flag)
}
```

**Processing Logic:**
```
START P1.3
  ↓
VALIDATE petId & Confirmation
  ├─ Query DS1 for petId
  └─ IF Not Confirmed: Return Confirmation Dialog
  ↓
RETRIEVE Pet Data from DS1
  ↓
ARCHIVE Pet Record (Soft Delete):
  ├─ UPDATE Pet Document Status: "ARCHIVED"
  ├─ SET archivedAt: current_timestamp
  ├─ SET archivedBy: admin_id
  ├─ SET archivedReason: reason
  └─ SAVE to DS1
  ↓
PRESERVE History:
  ├─ KEEP All Medical Records (DS4)
  ├─ KEEP All Adoption History
  └─ CREATE Archive Entry (Timestamp + Reason)
  ↓
UPDATE All Adoption Requests:
  ├─ Find All Requests for this petId
  └─ IF Status = PENDING:
       └─ AUTO-REJECT with message: "Pet no longer available"
  ↓
LOG Activity: "Pet Archived: [petId] - Reason: [reason]"
  ↓
RETURN Success Message → E1
  ↓
END P1.3
```

**Output:**
```
{
  status: "SUCCESS",
  message: "Pet archived successfully",
  petId: pet_id,
  archivedAt: timestamp,
  affectedRequests: number_of_requests_auto_rejected
}
```

---

### Process 1 Summary Table

| Sub-Process | Operation | Input | Output | Data Store |
|---|---|---|---|---|
| **P1.1** | Create | Pet Form | Pet Created | DS1 |
| **P1.2** | Update | Pet ID + Updates | Pet Updated | DS1, DS4 |
| **P1.3** | Archive | Pet ID + Reason | Pet Archived | DS1, DS2 |

---

## 📋 PROCESS 2: REVIEW ADOPTION REQUESTS

**Process ID:** P2  
**Name:** Adoption Request Review & Decision System  
**Type:** Major Process  
**Level:** Level 1  

### Description
Review pending adoption requests, assess adopter eligibility, make approval/rejection decisions, and trigger notifications.

### Inputs
- **Source:** E1 (Shelter Admin)
- **Command:** Review Adoption Requests
- **Selection:** Request ID

### Outputs
- **Destination:** E1 (Shelter Admin)
- **Data:** Request list, Request details, Decision confirmation

### Data Stores
- **DS1:** Pets Collection
- **DS2:** Adoption Requests Collection (Primary)
- **DS3:** Adopters Collection
- **DS4:** Medical Records Collection

### Processing Flow

#### 🟢 SUB-PROCESS 2.1: VIEW PENDING REQUESTS

**ID:** P2.1  
**Name:** Fetch and Display Pending Adoption Requests  
**Type:** Read Operation  

**Inputs:**
- Admin click on "Review Adoption Requests"

**Processing Logic:**
```
START P2.1
  ↓
QUERY DS2 (Adoption Requests)
  WHERE Status = "PENDING"
  ORDER BY submittedDate ASC
  ↓
RETRIEVE All Matching Requests
  ↓
FOR EACH Request:
  ├─ FETCH Pet Name (from DS1)
  ├─ FETCH Adopter Name (from DS3)
  └─ Prepare Display Data
  ↓
BUILD Request List
  {
    requestId,
    petName,
    adopterName,
    submittedDate,
    petBreed,
    petStatus
  }
  ↓
DISPLAY List → E1
  ↓
END P2.1
```

**Output:**
```
[
  {
    requestId: "req_123",
    petName: "Buddy",
    adopterName: "John Doe",
    submittedDate: "2026-03-15",
    petBreed: "Golden Retriever",
    status: "PENDING"
  },
  ...
]
```

---

#### 🟡 SUB-PROCESS 2.2: REVIEW DETAILS

**ID:** P2.2  
**Name:** Review Adoption Request Details  
**Type:** Read Operation  

**Inputs:**
```
{
  requestId: string (admin selected request)
}
```

**Processing Logic:**
```
START P2.2
  ↓
QUERY DS2 for requestId
  ↓
IF Not Found:
  └─ Return Error → E1
ELSE:
  ↓
  FETCH Request Details:
  {
    requestId,
    petId,
    adopterId,
    status,
    submittedDate,
    reason_for_adoption,
    previous_pets_owned
  }
  ↓
  FETCH Pet Details from DS1 (using petId):
  {
    name,
    breed,
    age,
    medicalStatus,
    healthConditions,
    vaccineStatus
  }
  ↓
  FETCH Pet Medical History from DS4:
  {
    visitHistory,
    lastCheckupDate,
    currentMedications,
    allergies
  }
  ↓
  FETCH Adopter Details from DS3 (using adopterId):
  {
    name,
    email,
    phone,
    address,
    previousAdoptions,
    adoptionHistory
  }
  ↓
  QUERY DS2 for All Previous Adoptions by Adopter:
  {
    previousAdoptionCount,
    adoptionSuccessRate,
    petReturns,
    complaints
  }
  ↓
  BUILD Complete Review Package:
  {
    request: {...},
    petInfo: {...},
    petMedicalHistory: {...},
    adopterInfo: {...},
    adopterHistory: {...},
    assessmentScore: calculated_score
  }
  ↓
  DISPLAY to E1 (Admin Review Screen)
  ↓
END P2.2
```

**Output:**
```
{
  request: {requestId, reason, submittedDate},
  petInfo: {name, breed, age, status},
  medicalHistory: [{visitDate, diagnosis, treatment}],
  adopterInfo: {name, email, phone, address},
  adopterHistory: {
    previousAdoptions: 2,
    successRate: 95%,
    complaints: 0,
    petReturns: 0
  },
  recommendation: "ELIGIBLE_FOR_ADOPTION"
}
```

---

#### 🟠 SUB-PROCESS 2.3: MAKE DECISION (DECISION POINT)

**ID:** P2.3  
**Name:** Admin Decision Making  
**Type:** Decision Logic  

**Inputs:**
```
{
  requestId: string,
  decision: string [APPROVE / REJECT],
  adminFeedback: string (optional),
  adminId: string
}
```

**Processing Logic:**
```
START P2.3
  ↓
VALIDATE Admin Permission
  ├─ Check if admin has approve/reject permissions
  └─ IF Not Permitted: Return Error
ELSE:
  ↓
  VALIDATE Decision Input
  ├─ Check Decision is APPROVE or REJECT
  ├─ IF REJECT: Ensure Feedback is provided
  └─ IF Invalid: Return Error
ELSE:
  ↓
  DECISION GATE:
  ├─ IF Decision = "APPROVE":
  │   └─ PROCEED to P2.4 (Approve Path)
  │
  └─ IF Decision = "REJECT":
      └─ PROCEED to P2.5 (Reject Path)
  ↓
END P2.3
```

---

#### 🟢 SUB-PROCESS 2.4: APPROVE ADOPTION

**ID:** P2.4  
**Name:** Approve Adoption Request  
**Type:** Update Operation  

**Inputs:**
```
{
  requestId: string,
  adminId: string,
  notes: string (optional)
}
```

**Processing Logic:**
```
START P2.4
  ↓
RETRIEVE Request and Pet Details:
  ├─ QUERY DS2 for requestId
  ├─ EXTRACT petId and adopterId
  └─ QUERY DS1 for pet details
  ↓
UPDATE Adoption Request in DS2:
  {
    ...existing_request,
    status: "APPROVED",
    reviewedDate: current_timestamp,
    approvalDate: current_timestamp,
    adminId: admin_id,
    adminNotes: notes,
    approvedAt: current_timestamp
  }
  ↓
UPDATE Pet Status in DS1:
  {
    ...existing_pet,
    status: "ADOPTED",
    adoptedBy: adopterId,
    adoptionDate: current_timestamp,
    previousOwners: [...previous, adopterId]
  }
  ↓
CREATE Adoption Record:
  {
    adoptionId: generated_id,
    petId: pet_id,
    adopterId: adopter_id,
    adoptionDate: current_timestamp,
    approvalDate: current_timestamp,
    adminId: admin_id
  }
  ↓
SAVE All Updates:
  ├─ SAVE to DS1 (Pet)
  ├─ SAVE to DS2 (Request)
  └─ SAVE to Adoptions Collection (History)
  ↓
LOG Activity: "Adoption Approved: Request [requestId] for Pet [petName]"
  ↓
PREPARE Notification Trigger:
  ├─ FETCH Adopter FCM Token from DS3
  └─ PASS to P3 (Send Notifications)
  ↓
RETURN Success Status → E1
  ↓
END P2.4
```

**Output:**
```
{
  status: "APPROVED",
  requestId: request_id,
  petId: pet_id,
  adopterId: adopter_id,
  adoptionDate: timestamp,
  message: "Adoption approved successfully!",
  notificationQueued: true
}
```

---

#### 🔴 SUB-PROCESS 2.5: REJECT ADOPTION

**ID:** P2.5  
**Name:** Reject Adoption Request  
**Type:** Update Operation  

**Inputs:**
```
{
  requestId: string,
  rejectionReason: string (required),
  adminFeedback: string,
  adminId: string
}
```

**Processing Logic:**
```
START P2.5
  ↓
VALIDATE Rejection Reason
  ├─ Check Reason is provided
  └─ IF Not: Return Error
ELSE:
  ↓
RETRIEVE Request and Pet Details:
  ├─ QUERY DS2 for requestId
  ├─ EXTRACT petId and adopterId
  └─ QUERY DS1 for pet status
  ↓
UPDATE Adoption Request in DS2:
  {
    ...existing_request,
    status: "REJECTED",
    reviewedDate: current_timestamp,
    rejectionDate: current_timestamp,
    rejectionReason: reason,
    adminFeedback: feedback,
    adminId: admin_id,
    rejectedAt: current_timestamp
  }
  ↓
UPDATE Pet Status in DS1:
  {
    ...existing_pet,
    status: "AVAILABLE"  (Pet remains available)
  }
  ↓
SAVE All Updates:
  ├─ SAVE to DS1 (Pet)
  └─ SAVE to DS2 (Request)
  ↓
LOG Activity: "Adoption Rejected: Request [requestId] - Reason: [reason]"
  ↓
PREPARE Notification Trigger:
  ├─ FETCH Adopter FCM Token from DS3
  ├─ INCLUDE Rejection Reason
  └─ PASS to P3 (Send Notifications)
  ↓
RETURN Success Status → E1
  ↓
END P2.5
```

**Output:**
```
{
  status: "REJECTED",
  requestId: request_id,
  rejectionReason: reason_provided,
  petId: pet_id,
  petStatus: "AVAILABLE",
  message: "Adoption request rejected successfully!",
  notificationQueued: true
}
```

---

### Process 2 Summary Table

| Sub-Process | Operation | Input | Output | Data Store |
|---|---|---|---|---|
| **P2.1** | Read | None | Request List | DS2, DS1 |
| **P2.2** | Read | Request ID | Full Details | DS2, DS1, DS3, DS4 |
| **P2.3** | Decision | Decision + Feedback | Route Decision | None |
| **P2.4** | Update | Approval | Pet Adopted | DS1, DS2 |
| **P2.5** | Update | Rejection | Pet Available | DS1, DS2 |

---

## 📋 PROCESS 3: SEND NOTIFICATIONS

**Process ID:** P3  
**Name:** Notification Delivery System  
**Type:** Support Process  
**Level:** Level 1  

### Description
Send FCM push notifications to adopters about their adoption request status (approval/rejection).

### Inputs
- **Source:** P2 (Adoption Request Processing)
- **Data:** Adopter FCM Token, Decision Status, Pet Name, Feedback

### Outputs
- **Destination:** E3 (Firebase Cloud Messaging)
- **Destination:** E2 (Adopter Device)

### Data Stores
- **DS3:** Adopters Collection (to fetch FCM tokens)
- **DS2:** Adoption Requests Collection (for context)

### Processing Logic

```
START P3
  ↓
RECEIVE Notification Trigger from P2:
  {
    requestId,
    petId,
    adopterId,
    decision: "APPROVED" / "REJECTED",
    feedback: optional_string
  }
  ↓
VALIDATE Adopter Exists:
  ├─ QUERY DS3 for adopterId
  └─ IF Not Found: Log Error & Exit
ELSE:
  ↓
  FETCH Adopter FCM Token:
  {
    fcmToken,
    email,
    language_preference
  }
  ↓
  IF fcmToken is null or invalid:
    ├─ Log Warning: "Invalid FCM Token for Adopter [adopterId]"
    ├─ Mark Token as Invalid in DS3
    └─ Fallback: Send Email Notification (Email Service)
ELSE:
  ↓
  FETCH Pet Name from DS1:
  petName = DS1.pets[petId].name
  ↓
  BUILD Notification Payload:
  {
    IF Decision = "APPROVED":
      {
        title: "🎉 Adoption Approved!",
        body: f"Your adoption request for {petName} has been APPROVED!",
        icon: "ic_check_circle",
        color: "#4CAF50"
      }
    ELSE IF Decision = "REJECTED":
      {
        title: "Adoption Request Status",
        body: f"Your adoption request for {petName} has been REJECTED.",
        icon: "ic_close_circle",
        color: "#F44336"
      }
  }
  ↓
  ADD Metadata to Payload:
  {
    requestId: request_id,
    petId: pet_id,
    decision: decision,
    timestamp: current_timestamp,
    feedback: feedback (if rejection)
  }
  ↓
  CALL FCM API (E3):
  POST /fcm/send
  {
    to: fcmToken,
    notification: {...},
    data: {...},
    priority: "high"
  }
  ↓
  HANDLE FCM Response:
    ├─ IF Success (Status 200):
    │   ├─ UPDATE DS2: notification_sent = true
    │   ├─ UPDATE DS3: last_notification_date = timestamp
    │   └─ Log Success
    │
    ├─ IF Invalid Token (Status 401):
    │   ├─ Remove/Mark invalid token in DS3
    │   └─ Fallback to Email
    │
    └─ IF Other Error:
        ├─ Log Error with details
        ├─ Retry up to 3 times (with exponential backoff)
        └─ If all retries fail: Fallback to Email
  ↓
  RETURN Notification Status:
  {
    status: "SENT" / "FAILED" / "QUEUED",
    fcmMessageId: message_id,
    timestamp: timestamp,
    adopterId: adopter_id
  }
  ↓
END P3
```

### Notification Templates

**APPROVAL TEMPLATE:**
```
Title: "🎉 Adoption Approved!"
Body: "Your adoption request for [PET_NAME] has been APPROVED! 
Please contact our shelter to complete the adoption process."
Data: {
  requestId: "...",
  decision: "APPROVED",
  petName: "...",
  action_url: "app://adoption/request/[requestId]"
}
```

**REJECTION TEMPLATE:**
```
Title: "Adoption Request Update"
Body: "Your adoption request for [PET_NAME] has been REJECTED.
Reason: [FEEDBACK]"
Data: {
  requestId: "...",
  decision: "REJECTED",
  petName: "...",
  feedback: "...",
  action_url: "app://adoption/request/[requestId]"
}
```

---

## 📋 PROCESS 4: ACCESS MEDICAL RECORDS

**Process ID:** P4  
**Name:** Medical Records Management & Retrieval  
**Type:** Support Process  
**Level:** Level 1  

### Description
Retrieve and display pet medical records and history for admin review.

### Inputs
- **Source:** E1 (Shelter Admin)
- **Data:** Pet ID

### Outputs
- **Destination:** E1 (Shelter Admin)
- **Data:** Medical records, Visit history, Current status

### Data Stores
- **DS1:** Pets Collection (pet info)
- **DS4:** Medical Records Collection (Primary)

### Processing Logic

```
START P4
  ↓
RECEIVE Pet Selection from E1:
  petId = admin_selection
  ↓
VALIDATE Pet Exists:
  ├─ QUERY DS1 for petId
  └─ IF Not Found: Return Error → E1
ELSE:
  ↓
  FETCH Pet Basic Info from DS1:
  {
    name,
    breed,
    age,
    medicalStatus: {
      vaccinated,
      neutered,
      healthConditions,
      medications,
      allergies
    }
  }
  ↓
  QUERY DS4 (Medical Records):
  WHERE petId = selected_petId
  ORDER BY visitDate DESC
  ↓
  RETRIEVE Medical History:
  [
    {
      recordId,
      visitDate,
      veterinarian,
      diagnosis,
      treatment,
      medications: [{name, dosage, frequency}],
      notes,
      nextFollowUp,
      cost
    },
    ... (all historical records)
  ]
  ↓
  CALCULATE Health Metrics:
  {
    lastVetVisit: most_recent_date,
    nextScheduledCheckup: upcoming_date,
    currentMedications: active_list,
    allergies: known_allergies,
    healthStatus: "HEALTHY" / "UNDER_TREATMENT" / "NEEDS_ATTENTION"
  }
  ↓
  BUILD Medical Report:
  {
    petInfo: {...},
    currentStatus: {...},
    medicalHistory: [...],
    alerts: [list_of_medical_alerts],
    recommendations: [vet_recommendations]
  }
  ↓
  DISPLAY Medical Records → E1
  ↓
END P4
```

---

## 📋 PROCESS 5: VIEW STATISTICS

**Process ID:** P5  
**Name:** Dashboard Statistics & Analytics  
**Type:** Support Process  
**Level:** Level 1  

### Description
Display system-wide statistics and analytics on the admin dashboard.

### Inputs
- **Source:** E1 (Shelter Admin - Dashboard load)

### Outputs
- **Destination:** E1 (Shelter Admin)
- **Data:** Aggregated statistics

### Data Stores
- **DS1:** Pets Collection
- **DS2:** Adoption Requests Collection

### Statistics Calculated

```
STATISTICS DASHBOARD:

1. PET STATISTICS:
   ├─ Total Pets in Shelter
   ├─ Available Pets
   ├─ Adopted Pets
   ├─ Archived Pets
   ├─ Pets by Breed (top 5)
   ├─ Pets by Size
   ├─ Average Pet Age
   └─ Medical Alert Count

2. ADOPTION STATISTICS:
   ├─ Total Adoption Requests
   ├─ Pending Requests
   ├─ Approved Adoptions
   ├─ Rejected Requests
   ├─ Approval Rate (%)
   ├─ Average Review Time
   ├─ Most Popular Pet Breed
   └─ Adoption Success Trend (Monthly)

3. OPERATIONAL METRICS:
   ├─ New Pets Added (This Month)
   ├─ Adoptions Completed (This Month)
   ├─ Admin Actions Count
   ├─ System Health Status
   └─ Last Updated Timestamp
```

### Processing Logic

```
START P5
  ↓
AGGREGATE FROM DS1 (Pets):
  ├─ COUNT WHERE status = "AVAILABLE"
  ├─ COUNT WHERE status = "ADOPTED"
  ├─ COUNT WHERE status = "ARCHIVED"
  ├─ COUNT All Records
  ├─ GROUP BY breed, size, gender
  └─ CALCULATE average age
  ↓
AGGREGATE FROM DS2 (Adoption Requests):
  ├─ COUNT WHERE status = "PENDING"
  ├─ COUNT WHERE status = "APPROVED"
  ├─ COUNT WHERE status = "REJECTED"
  ├─ CALCULATE approval_rate = APPROVED / (APPROVED + REJECTED) * 100
  ├─ CALCULATE avg_review_time = (reviewedDate - submittedDate)
  └─ GROUP adoption by month for trend
  ↓
BUILD Statistics Object:
  {
    petStats: {...},
    adoptionStats: {...},
    operationalMetrics: {...},
    generatedAt: current_timestamp
  }
  ↓
DISPLAY Dashboard → E1
  {
    Visual Charts:
    ├─ Pie Chart: Pet Status Distribution
    ├─ Bar Chart: Adoptions by Month
    ├─ Line Chart: Adoption Rate Trend
    └─ Table: Top Statistics
  }
  ↓
END P5
```

---

## PROCESS HIERARCHY TREE

```
P0: SHELTER DASHBOARD SYSTEM (Context Level)
│
├─── P1: MANAGE PETS (Major Process)
│    ├─ P1.1: Add New Pet
│    ├─ P1.2: Edit Pet
│    └─ P1.3: Delete/Archive Pet
│
├─── P2: REVIEW ADOPTION REQUESTS (Major Process)
│    ├─ P2.1: View Pending Requests
│    ├─ P2.2: Review Details
│    ├─ P2.3: Make Decision (Decision Point)
│    ├─ P2.4: Approve Adoption
│    └─ P2.5: Reject Adoption
│
├─── P3: SEND NOTIFICATIONS (Support Process)
│    └─ FCM Push Notification Delivery
│
├─── P4: ACCESS MEDICAL RECORDS (Support Process)
│    └─ Retrieve Medical History
│
└─── P5: VIEW STATISTICS (Support Process)
     └─ Dashboard Analytics

```

---

**End of Processes Reference Document**

