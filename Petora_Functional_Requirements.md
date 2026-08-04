# 🐾 Petora AI: Functional Requirements Specification

**Project Name:** Petora AI (Pet Nutrition & Adoption Management System)  
**Version:** 2.0 (Professional Standard)  
**Status:** Comprehensive Feature Definition  
**Target Platform:** Android (Native)

---

## 📋 1. Executive Summary
Petora is an AI-driven ecosystem designed to bridge the gap between animal shelters and prospective pet owners. It leverages **MobileNetV2 AI** for breed identification and provides a complete lifecycle management system for pet discovery, adoption applications, and post-adoption health tracking.

---

## 🏗️ 2. Functional Requirement Modules

### 🔐 2.1 Authentication & Access Control (AUTH)
| ID | Requirement Name | Description | Priority |
|:---|:---|:---|:---|
| **FR-1.1** | **Multi-Role Login** | System must support distinct login flows for **Adopters**, **Shelter Admins**, and **System Admins**. | Critical |
| **FR-1.2** | **Social Authentication** | Users can authenticate using Google Sign-In (Firebase) or traditional Email/Password. | High |
| **FR-1.3** | **Session Management** | Maintain secure persistent sessions and handle automatic logout for security. | Medium |
| **FR-1.4** | **Role-Based Routing** | Successfully authenticated users must be routed to their respective dashboard (Shelter vs. Client). | Critical |

---

### 📷 2.2 AI Pet Scanner Engine (AI-SCAN)
| ID | Requirement Name | Description | Priority |
|:---|:---|:---|:---|
| **FR-2.1** | **Real-Time Breed Scan** | Access device camera to capture pet images and process them via **MobileNetV2**. | High |
| **FR-2.2** | **AI Inference Display** | Return identified breed name, confidence score, and breed-specific traits. | High |
| **FR-2.3** | **Auto-Fill Integration** | Allow shelter staff to auto-fill breed details in the 'Add Pet' form based on AI scan results. | Medium |

```mermaid
graph LR
    A[Camera Capture] --> B{AI Engine}
    B -->|MobileNetV2| C[Breed Identification]
    C --> D[Trait Retrieval]
    D --> E[Display to User]
```

![AI Scanning Flow](diagrams/app_architecture.png)

---

### 🐕 2.3 Pet Inventory Management (PET-MGMT)
| ID | Requirement Name | Description | Priority |
|:---|:---|:---|:---|
| **FR-3.1** | **Pet Profile Creation** | Shelter admins can add pets with name, breed, age, gender, size, medical status, and adoption fee. | Critical |
| **FR-3.2** | **High-Res Media Upload** | Support for multiple image uploads stored via **Cloudinary/Firebase Storage**. | High |
| **FR-3.3** | **Status Tracking** | Pet status transitions between **Available**, **Pending**, **Adopted**, and **Archived**. | Critical |
| **FR-3.4** | **Medical History Link** | Every pet profile must link to a unique medical record collection in Firestore. | High |

---

### 🔍 2.4 Discovery & Filtering (DISCOVER)
| ID | Requirement Name | Description | Priority |
|:---|:---|:---|:---|
| **FR-4.1** | **Dynamic Home Feed** | Adopters view a card-based layout of available pets with real-time Firestore updates. | Critical |
| **FR-4.2** | **Multi-Criteria Filter** | Users can filter pets by **Breed**, **Age Group**, **Size**, and **Budget (Fees)**. | High |
| **FR-4.3** | **Pet Detail Flip-Card** | Display pet details with a 3D-flip animation to reveal adoption fees and medical highlights. | Medium |
| **FR-4.4** | **Location-Based Search** | Sort pets based on the shelter's proximity to the user. | Low |

---

### 📝 2.5 Adoption Application System (ADOPT)
| ID | Requirement Name | Description | Priority |
|:---|:---|:---|:---|
| **FR-5.1** | **Smart Application Form** | Multi-step form for adopters to submit contact info, housing details, and pet experience. | Critical |
| **FR-5.2** | **Data Persistence** | Save draft applications to allow users to finish submission later. | Low |
| **FR-5.3** | **Approval Workflow** | Shelter dashboard must list pending requests for review with **Approve/Reject** actions. | Critical |
| **FR-5.4** | **Status Synchronization** | Upon approval, the pet's status must automatically update to 'Adopted' across the platform. | Critical |

```mermaid
sequenceDiagram
    participant A as Adopter
    participant S as System
    participant SH as Shelter Admin
    A->>S: Submit Adoption Form
    S->>S: Validate & Save (Pending)
    S->>SH: Alert: New Request
    SH->>S: Review & Approve
    S->>A: Push Notification (Approved)
    S->>S: Update Pet Status to 'Adopted'
```

![Adoption Workflow](diagrams/user_level_dfd.png)

---

### 🥗 2.6 AI Nutrition & Health Assistant (HEALTH)
| ID | Requirement Name | Description | Priority |
|:---|:---|:---|:---|
| **FR-6.1** | **Meal Plan Generator** | Generate customized diet plans based on breed-specific caloric needs, age, and activity level. | Medium |
| **FR-6.2** | **Breed Predisposition Alerts** | Automatically flag common genetic health risks for identified breeds to the adopter. | Medium |
| **FR-6.3** | **Food Database** | Searchable database of pet-safe foods vs. toxic ingredients. | Low |

---

### 🔔 2.7 Real-Time Notification System (NOTIFY)
| ID | Requirement Name | Description | Priority |
|:---|:---|:---|:---|
| **FR-7.1** | **Application Status Alerts** | Send **FCM Push Notifications** when a shelter approves or rejects an application. | High |
| **FR-7.2** | **New Arrival Alerts** | Notify users when a pet matching their 'Favourited Breed' is added to the system. | Medium |
| **FR-7.3** | **In-App Messaging** | Facilitate direct communication between adopters and shelter staff. | Medium |

---

### 📊 2.8 Admin Dashboard & Analytics (ADMIN)
| ID | Requirement Name | Description | Priority |
|:---|:---|:---|:---|
| **FR-8.1** | **Operational Metrics** | Display total pets, successful adoptions, and pending requests in visual charts. | High |
| **FR-8.2** | **Adopter Insights** | Track popular breeds and user engagement trends. | Low |
| **FR-8.3** | **System Logs** | Maintain audit logs of all pet status changes and user registrations. | Medium |

---

## 🛡️ 3. Data Integrity & Security Requirements
- **FR-9.1: Data Mapping:** Every request must be strictly bound to a `clientId` and `shelterId`.
- **FR-9.2: Input Validation:** Strict regex validation for phone numbers, emails, and numeric fees.
- **FR-9.3: Access Control:** Only the owner-shelter can edit or delete a pet listing.

---
*Petora: Engineering a better future for every animal.*
