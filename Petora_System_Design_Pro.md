# 🐾 Petora AI: Professional System Design Document (Pro-Grade)

> **Project:** Petora AI (Pet Nutrition & Adoption Ecosystem)  
> **Version:** 3.0 (Comprehensive Edition)  
> **Classification:** Technical Infrastructure & Design Master
> **Date:** April 16, 2026

---

## 📖 1. Document Overview
This document provides a 360-degree technical deep-dive into the Petora system. It covers everything from the conceptual architecture and data models to the specific AI logic and security protocols. Petora is engineered to be a scalable, high-performance Android application that leverages edge-AI and real-time cloud services.

---

## 🏛️ 2. High-Level System Architecture

### 2.1 The "Cloud-Edge" Hybrid Model
Petora utilizes a hybrid architecture where computationally heavy tasks (AI Inference) are performed on the "Edge" (local device) to minimize latency and data costs, while coordination and persistence are handled in the Cloud.

![System Architecture Visualization](diagrams/app_architecture.png)

```mermaid
graph TD
    subgraph "Mobile Client (Android)"
        App[Petora App]
        TFLite[TensorFlow Lite Engine]
        UI[Material Design 3 UI]
        Cache[Local Glide Cache]
    end

    subgraph "Cloud Infrastructure (Firebase/GCP)"
        Auth[Firebase Auth]
        Store[Cloud Firestore]
        Storage[Firebase Storage]
        Functions[Cloud Functions]
    end

    subgraph "External API Layer"
        Cloudinary[Cloudinary CDN]
        Maps[Google Maps API]
    end

    App <--> Auth
    App <--> Store
    App <--> Storage
    App -- Breed Image --> TFLite
    App <--> Cloudinary
    App <--> Maps
```

### 2.2 Design Pattern: MVVM + Repository
The Android application follows the **Model-View-ViewModel (MVVM)** pattern combined with a **Repository Pattern** to ensure a clean separation of concerns and testability.

- **View:** `Activity`/`Fragment` - Responsible for UI rendering and observation of LiveData.
- **ViewModel:** Acts as a bridge, holding UI state and interacting with Repositories.
- **Repository:** `PetRepository`, `AuthRepository` - The single source of truth for data (Firestore + Local Cache).
- **Model:** Java POJOs (e.g., `AdoptionRequest`, `Pet`, `User`).

---

## 📊 3. Database & Entity Architecture

### 3.1 Firestore Schema Design
We use a denormalized NoSQL structure optimized for rapid reads in the discovery feed.

#### **Collections & Fields:**
| Collection | Key Fields | Relationships |
|:---|:---|:---|
| `users` | `uid`, `name`, `email`, `role`, `shelterID` | 1:N with `adoption_requests` |
| `pets` | `petID`, `name`, `breed`, `shelterID`, `status`, `fee` | 1:1 with `medical_records` |
| `adoption_requests` | `requestID`, `clientID`, `petID`, `status`, `timestamp` | Links `users` and `pets` |
| `nutrition_plans` | `breed`, `caloricNeeds`, `dietaryRestrictions` | Indexed by `breed` |
| `shelters` | `shelterID`, `address`, `contact`, `verificationStatus` | 1:N with `pets` |

### 3.2 Logical ER Diagram
Our ERD defines the structural relationships between Users, Pets, Adoption Requests, and Shelters, ensuring transactional integrity.

![Petora ER Diagram](diagrams/er_diagram.png)

```mermaid
erDiagram
    SHELTER ||--o{ PET : manages
    USER ||--o{ ADOPTION_REQUEST : submits
    PET ||--o{ ADOPTION_REQUEST : receives
    USER {
        string uid PK
        string role "Adopter|Shelter"
    }
```

---

## 🧠 4. AI Engine: MobileNetV2 Implementation
Petora's core differentiator is the on-device AI scanner. 

### 4.1 Inference Pipeline
1. **Source:** Device Camera (ImageProxy).
2. **Preprocessing:** Down-sampling to 224x224 RGB, normalization.
3. **Model:** MobileNetV2 (TensorFlow Lite).
4. **Post-processing:** Softmax output mapping to a 1000-class ImageNet labels filtered for dog/cat breeds.
5. **Enrichment:** Resulting breed ID triggers a Firestore lookup to `nutrition_plans`.

---

## 🔄 5. Core System Workflows

### 5.1 Adoption Lifecycle (Sequence)
The adoption process is a transactional state machine involving three entities.

```mermaid
sequenceDiagram
    participant A as Adopter
    participant V as ViewModel
    participant F as Firestore
    participant S as Shelter Admin

    A->>V: Fill & Submit Form
    V->>F: Create Request (Status: PENDING)
    F-->>S: Real-time Snapshot Update
    S->>V: Review & Approve
    V->>F: Update Request (Status: APPROVED)
    F->>F: Update Pet (Status: ADOPTED)
    F-->>A: LiveData Notification
```

---

## 🔄 6. Data Flow Analysis (DFD)

### 6.1 Level 0: Context Diagram
The Level 0 DFD illustrates the high-level data exchange between the Petora System and its external stakeholders.

![Petora DFD Level 0](diagrams/0_level_dfd.png)

```mermaid
graph LR
    subgraph "Petora AI Adoption System"
        P0((Petora AI Platform))
    end

    U[Adopter / User]
    S[Shelter Administrator]
    AI[AI & External Services]

    U -- "Search & Application" --> P0
    P0 -- "Pet Recommendations" --> U
    S -- "Pet Intake & Updates" --> P0
    P0 -- "Adoption Leads" --> S
    P0 -- "Image Data" --> AI
    AI -- "AI Insights" --> P0
```

### 6.2 Level 1: Client/Adopter Data Flow
This diagram breaks down the processes within the Adopter's journey, from authentication to the final adoption notification.

![Client Level 1 DFD](diagrams/client_level_dfd.png)

```mermaid
graph TD
    User([Adopter])
    db[(Firestore)]
    ai{{AI Engine}}

    subgraph "Petora Client System"
        P1[1.1 Auth & Role MGMT]
        P2[1.2 Discovery & AI Match]
        P3[1.3 Adoption Form Submission]
        P4[1.4 Notification Hub]
    end

    User <--> P1
    P1 <--> db
    User -- "Scan/Search" --> P2
    P2 <--> db
    P2 <--> ai
    User -- "Apply" --> P3
    P3 --> db
    db --> P4
    P4 -- "Notify" --> User
```

### 6.3 Level 1: Shelter Administrator Data Flow
Processes for shelter staff, focusing on AI-assisted pet intake and adoption request management.

![Shelter Level 1 DFD](diagrams/shelter_level_dfd.png)

```mermaid
graph TD
    S([Shelter Admin])
    db[(Firestore)]
    ai{{AI Engine}}

    subgraph "Petora Shelter System"
        P1[2.1 Intake & AI Assist]
        P2[2.2 Request Review]
        P3[2.3 Inventory MGMT]
        P4[2.4 Dashboard]
    end

    S -- "Details" --> P1
    P1 <--> ai
    P1 <--> db
    db -- "Alerts" --> P2
    P2 -- "Review" --> S
    S -- "Update" --> P3
    P3 --> db
    db --> P4
    P4 -- "Stats" --> S
```

---

## 🎨 7. UI/UX Design System
Petora follows the **Material Design 3 (Material You)** guidelines, focusing on accessibility, premium aesthetics, and fluid interactions.

### 7.1 Visual Overview
![Petora Premium UI](project_assets/srs_dashboard.png)

### 7.2 Key UI Components
- **The Discovery Feed:** Uses a `RecyclerView` with `StaggeredGridLayoutManager` for a modern, Pinterest-style feed.
- **Glassmorphism Detail Cards:** We use custom Background Drawables with `RenderEffect` (API 31+) or `ScriptIntrinsicBlur` (Legacy) to provide a premium frosted-glass look for pet details.
- **Lottie Micro-animations:** Used for "Success" states and heart-icon interactions.

---

## 🛡️ 8. Security & Resilience

### 8.1 Security Rules (Firestore)
```javascript
service cloud.firestore {
  match /databases/{database}/documents {
    // Users can only read their own profile
    match /users/{userId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
    // Only Shelters can create/update pets
    match /pets/{petId} {
      allow read: if true;
      allow write: if get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == 'Shelter';
    }
  }
}
```

### 8.2 Performance Optimization
- **Glide Image Transformation:** Images are resized to exact view dimensions before caching.
- **Firestore Indexing:** Composite indexes are used for filtered pet searches (e.g., `breed` + `status` + `timestamp`).
- **Offline Persistence:** Firestore local persistence enabled to allow discovery even without an active internet connection.

---

## 📈 9. Future Roadmap & Scalability
- **Phase 1 (Current):** Basic Adoption & AI Breed Scan.
- **Phase 2 (Q3-2026):** AR Integration (Preview the pet in your home using ARCore).
- **Phase 3 (2027):** Blockchain-based "Pet Identity" for immutable medical records.

---

## 📚 10. Technical Appendices (Deep-Dive)

### 10.1 Data Object Schema (JSON)
To ensure consistent implementation across Android and Backend, the following JSON schemas are enforced.

**Pet Object:**
```json
{
  "id": "pet_8829",
  "name": "Luna",
  "breed": "Siberian Husky",
  "age": 2,
  "gender": "Female",
  "size": "Medium",
  "fee": 150.00,
  "shelterId": "shelter_001",
  "status": "AVAILABLE",
  "media": [
    "https://cloudinary.com/petora/luna_1.jpg",
    "https://cloudinary.com/petora/luna_2.jpg"
  ],
  "medicalHistory": {
    "vaccinated": true,
    "neutered": true,
    "lastCheckup": "2026-03-15"
  }
}
```

### 10.2 Notification Payload (FCM)
Payload structure for adoption status updates.
```json
{
  "to": "/topics/user_client_123",
  "notification": {
    "title": "Adoption Update!",
    "body": "Your request for Luna has been APPROVED! Tap to see next steps."
  },
  "data": {
    "type": "ADOPTION_STATUS",
    "requestId": "req_554",
    "petId": "pet_8829"
  }
}
```

### 10.3 Detailed Component Interaction
The following diagram illustrates the interaction between the `PetAdapter`, `PetViewHolder`, and `PetDetailActivity` during the Transition Animation.

```mermaid
sequenceDiagram
    participant U as User
    participant A as PetAdapter
    participant VH as PetViewHolder
    participant D as PetDetailActivity

    U->>VH: Clicks Pet Card
    VH->>A: triggerOnPetClick(pet)
    A->>D: startIntentWithTransition(options)
    Note over D: Shared Element Animation (Image & Name)
    D->>D: Fetch Details from Firestore
    D->>U: Display Glassmorphism Details
```

### 10.4 Risk Mitigation & Scalability Strategies
| Risk | Mitigation Strategy |
|:---|:---|
| **High Latency** | Edge-AI (TFLite) + Firestore Persistence. |
| **Data Loss** | Multi-region Firestore replication. |
| **Concurrency** | Firestore Transactions for adoption status updates. |
| **Image Loading** | Glide-based progressive loading + WebP format. |

---
*End of Design Document - Comprehensive Edition*
