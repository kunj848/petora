# DFD ENTITIES - DETAILED REFERENCE

## Document: Admin Level DFD - External Entities
**Date:** March 26, 2026  
**Version:** 1.0

---

## EXTERNAL ENTITIES REGISTRY

### 🧑 ENTITY 1: SHELTER ADMIN / ADMINISTRATOR

**Entity ID:** E1  
**Entity Type:** Primary Actor / User  
**System Role:** Administrative User  

#### Profile
- Authority Level: Full Administrative Access
- Permissions:
  - Read/Write pet records
  - Read/Write adoption requests
  - Approve/Reject adoptions
  - Access all medical records
  - View system statistics
  - Manage other admins (if multi-admin)

#### Key Attributes
```
{
  adminId: string (unique identifier),
  username: string,
  email: string,
  password_hash: string (encrypted),
  role: "ADMIN",
  permissions: [
    "manage_pets",
    "review_adoptions",
    "access_medical_records",
    "view_statistics",
    "send_notifications"
  ],
  loginHistory: object[],
  createdAt: timestamp,
  updatedAt: timestamp,
  isActive: boolean,
  lastLogin: timestamp
}
```

#### Interactions with System

| Interaction | Direction | Data | Process |
|---|---|---|---|
| **Login** | Admin → System | Credentials | P0 (Authentication) |
| **Pet Management Command** | Admin → System | Add/Edit/Delete Request | P1 (Manage Pets) |
| **Pet Form Submission** | Admin → System | Pet Details | P1.1, P1.2, P1.3 |
| **View Pending Requests** | Admin → System | Query Command | P2.1 (View Requests) |
| **Request Review** | Admin → System | Select Request ID | P2.2 (Review Details) |
| **Adoption Decision** | Admin → System | Approve/Reject + Feedback | P2.3, P2.4, P2.5 |
| **View Medical Records** | Admin → System | Pet ID | P4 (Medical Records) |
| **View Statistics** | Admin → System | Query Command | P5 (Statistics) |
| **Receive Confirmation** | System → Admin | Message/Notification | P1, P2, P3, P5 |
| **Receive Audit Reports** | System → Admin | Audit Logs | P1, P2 |

#### Use Cases
1. **UC-E1-1:** Login and Access Dashboard
2. **UC-E1-2:** Add New Pet to Shelter
3. **UC-E1-3:** Edit Pet Information
4. **UC-E1-4:** Delete/Archive Pet Record
5. **UC-E1-5:** Review Pending Adoption Requests
6. **UC-E1-6:** Approve Adoption Request
7. **UC-E1-7:** Reject Adoption Request with Feedback
8. **UC-E1-8:** Access Pet Medical History
9. **UC-E1-9:** View System Statistics & Dashboard

#### Data Inputs to System
- Admin Credentials
- Pet Management Commands
- Pet Detailed Information (Name, Breed, Age, Size, Color, Gender, Medical Status)
- Image Files (for pet photos)
- Adoption Decision (Approve/Reject)
- Feedback/Rejection Reasons
- Medical Record Requests

#### Data Outputs from System
- Dashboard Menu
- Confirmation Messages
- Pet Records
- Adoption Request Details
- Adopter Information
- Medical Records
- System Statistics
- Audit Logs

#### System Access Pattern
```
Start
  ↓
Admin initiates Login → P0 (Authentication)
  ↓
Access Granted → Display Main Menu
  ↓
Select Option:
  ├─→ 1. Manage Pets → P1
  ├─→ 2. Review Adoptions → P2
  ├─→ 3. Medical Records → P4
  └─→ 4. View Statistics → P5
  ↓
Perform Action → Update Database (DS1, DS2, DS3, DS4)
  ↓
Return to Menu or Logout
```

---

### 👥 ENTITY 2: ADOPTER / END USER

**Entity ID:** E2  
**Entity Type:** Secondary Actor / User  
**System Role:** Adoption Requestor  

#### Profile
- Authority Level: Limited Access
- Permissions:
  - Submit adoption requests
  - Receive notifications
  - View pet adoption status
  - (External to admin dashboard)

#### Key Attributes
```
{
  userId: string (unique identifier),
  name: string,
  email: string,
  phone: string,
  address: string,
  city: string,
  state: string,
  zipCode: string,
  dateOfBirth: date,
  idProof: object {
    type: string (Aadhar, Passport, DL),
    number: string,
    verificationStatus: string
  },
  fcmToken: string (device token for push notifications),
  previousAdoptions: string[] (array of petIds),
  adoptionHistory: object[],
  accountStatus: string (ACTIVE, INACTIVE, SUSPENDED),
  registeredAt: timestamp,
  updatedAt: timestamp,
  lastLogin: timestamp
}
```

#### Interactions with System

| Interaction | Direction | Data | Process |
|---|---|---|---|
| **Submit Adoption Request** | Adopter → System | Pet ID + Adopter Details | External/P2 |
| **Receive Decision Notification** | System → Adopter | Approval/Rejection Message | P3 (Notifications) |
| **View Request Status** | Adopter → System | Request ID | External Display |
| **Receive Approval** | System → Adopter | Adoption Approved Message | P3 (FCM) |
| **Receive Rejection** | System → Adopter | Rejection + Feedback | P3 (FCM) |

#### Notification Trigger
When adoption request is processed:
- **Status:** PENDING → APPROVED
  - Notification: "Your adoption request for [PET_NAME] has been APPROVED! Contact us to proceed."
  
- **Status:** PENDING → REJECTED
  - Notification: "Your adoption request for [PET_NAME] has been REJECTED. Reason: [FEEDBACK]"

#### Role in DFD
- **Originator:** Adoption requests come from adopter
- **Receiver:** Notifications are sent to adopter
- **Trigger:** Admin approval/rejection triggers FCM notification to adopter

---

### 🔔 ENTITY 3: FIREBASE CLOUD MESSAGING (FCM) SERVICE

**Entity ID:** E3  
**Entity Type:** External Service Provider  
**System Role:** Notification Delivery Service  

#### Service Details
- **Provider:** Google Firebase
- **Protocol:** HTTP/REST API
- **Purpose:** Send push notifications to mobile devices
- **Authentication:** Firebase Server Key / Service Account

#### Configuration
```
{
  serviceProvider: "Firebase",
  service: "Cloud Messaging (FCM)",
  apiEndpoint: "https://fcm.googleapis.com/fcm/send",
  serverKey: "SECRET_KEY",
  senderID: "123456789",
  databaseURL: "https://pet-shelter.firebaseio.com",
  projectID: "pet-shelter-project"
}
```

#### Notification Payload Structure
```
{
  to: "adopter_fcm_token",
  notification: {
    title: "Adoption Request Decision",
    body: "Your adoption request for [PET_NAME] has been [STATUS]",
    icon: "ic_notification",
    sound: "default",
    color: "#4CAF50"
  },
  data: {
    requestId: "request_id",
    petId: "pet_id",
    status: "APPROVED / REJECTED",
    decision: "Admin comments/feedback",
    adoptionDate: "date",
    timestamp: "timestamp"
  },
  priority: "high"
}
```

#### Interactions with System

| Interaction | Direction | Data | Process |
|---|---|---|---|
| **Receive Notification Request** | System → FCM | Notification Payload | P3 (Send Notifications) |
| **Send Push Notification** | FCM → Adopter Device | Notification Message | E2 Device |
| **Receive Delivery Status** | FCM → System | Success/Failure Status | P3 (Callback) |

#### Integration Points
1. **When to Trigger:**
   - After admin approves adoption request
   - After admin rejects adoption request

2. **Required Data:**
   - Adopter's FCM token
   - Request status
   - Pet name
   - Decision feedback (if rejection)

3. **Error Handling:**
   - Invalid FCM token → Log error, mark token as invalid
   - Network failure → Retry mechanism (exponential backoff)
   - Rate limiting → Queue notifications

#### Notification Types

| Type | Trigger | Title | Body Example |
|---|---|---|---|
| **Approval** | P2.4 (Approve) | Adoption Approved! | Your adoption request for Buddy has been APPROVED! |
| **Rejection** | P2.5 (Reject) | Adoption Request Declined | Your adoption request for Buddy has been REJECTED. |
| **Status Update** | Any status change | Adoption Update | Your adoption request status has been updated. |
| **Medical Alert** | Medical issue found | Medical Concern | Pet [NAME] requires attention. |

---

## ENTITY INTERACTION MATRIX

```
┌─────────────────────────────────────────────────────────────┐
│                   ENTITY INTERACTIONS                        │
├──────────────────────────────────────────────────────────────┤
│                                                              │
│  E1 (Admin) ←→ P0, P1, P2, P3, P4, P5 (All Processes)      │
│  E1 (Admin) ←→ DS1, DS2, DS3, DS4 (All Data Stores)         │
│                                                              │
│  E2 (Adopter) ← P2 (Adoption System)                         │
│  E2 (Adopter) ← P3 (Notifications via FCM)                   │
│  E2 (Adopter) ← DS2 (Adoption Requests)                      │
│  E2 (Adopter) → DS3 (User Profile Update)                    │
│                                                              │
│  E3 (FCM) ← P3 (Notification Trigger)                        │
│  E3 (FCM) → E2 (Adopter Device Notification)                 │
│                                                              │
└──────────────────────────────────────────────────────────────┘
```

---

## ENTITY RESPONSIBILITIES TABLE

| Entity | Responsibility | Data Created | Data Consumed | Data Modified |
|---|---|---|---|---|
| **E1 (Admin)** | Manage system, make decisions | Pet records, decisions | Pet data, requests | Pet status, request status |
| **E2 (Adopter)** | Submit requests, receive notifications | Adoption requests, profile | Notification messages | Request status |
| **E3 (FCM)** | Deliver notifications | Delivery logs | Admin decision | Notification status |

---

**End of Entities Reference Document**

