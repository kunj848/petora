# 🏛️ Petora AI: Comprehensive System Design & Architecture

> **Official Project Documentation**  
> **Status:** ✅ VERIFIED & COMPLETE  
> **Date:** April 16, 2026

---

## 📋 1. Executive Summary
Petora is an AI-powered ecosystem designed to revolutionize the pet adoption process. By combining **In-Device AI (MobileNetV2)** with a scalable **Cloud Infrastructure**, Petora provides real-time breed identification, nutritional guidance, and a seamless bridge between shelters and adopters.

---

## 🏗️ 2. High-Level Architecture
The system follows a modern mobile-first architecture, leveraging Firebase for real-time data synchronization and Cloud Storage for high-resolution media.

![App Architecture](diagrams/app_architecture.png)

**Key Components:**
- **Frontend:** Android Native (Java/Kotlin) with premium Material Design 3.
- **Backend:** Node.js/Express (API Layer) + Firebase Functions.
- **Storage:** Firestore (NoSQL) & Cloudinary/Firebase Storage.
- **AI Engine:** TensorFlow Lite (MobileNetV2) running locally on the device for zero-latency inference.

---

## 🔄 3. Data Flow Diagrams (DFD)

### 3.1 DFD Level 0: Context Diagram
The Context Diagram highlights the external entities interacting with the Petora System.

![DFD Level 0](diagrams/0_level_dfd.png)

### 3.2 DFD Level 1: Detail Process Model
This diagram shows the decomposition of internal processes: Authentication, Pet Scanning, Adoption Workflow, and Notification Management.

![DFD Level 1](diagrams/1st_level_dfd.png)

### 3.3 Client/Adopter Data Flow (Level 1)
Detailed logic for the Adopter role, including AI-driven matching and adoption requests.

![Client Level 1 DFD](diagrams/client_level_dfd.png)

### 3.4 Shelter Administrator Data Flow (Level 1)
Data flows related to shelter inventory, AI scanning for intake, and request approvals.

![Shelter Level 1 DFD](diagrams/shelter_level_dfd.png)

### 3.5 Role-Specific Data Flows
We have specialized data flows for each primary stakeholder role:

| User Flow | Shelter Flow | Admin Flow |
|:---:|:---:|:---:|
| ![User DFD](diagrams/user_level_dfd.png) | ![Shelter DFD](diagrams/shelter_level_dfd.png) | ![Admin DFD](diagrams/admin_level_dfd.png) |

---

## 📊 4. Database & Entity Relationship
The database is structured to balance read performance and data integrity across different collections.

### 4.1 Logical ER Diagram
Our ERD defines the relationships between Users, Pets, Adoption Requests, and Medical Records.

![ER Diagram](diagrams/er_diagram.png)

### 4.2 Firestore Table Structures
Detailed schema mapping for the Firestore Collections.

![Firestore Tables](diagrams/firestore_tables.png)

---

## 🎭 5. Use Case Analysis
The Use Case diagram outlines the functional boundaries and interactions for all user roles.

![Use Case Diagram](diagrams/use_case_diagram.png)

---

## 📁 6. Documentation Inventory
The project documentation is split into specialized modules for clarity:

| Module | Description | File Link |
|:---|:---|:---|
| **Test Cases & Visuals** | QA scenarios with integrated UI verification mockups. | [Petora_Test_Cases.md](Petora_Test_Cases.md) |
| **System Workflow Analysis** | Detailed narrative of the project's logic and user lifecycles. | [Petora_System_Workflow_Detailed_Analysis.md](Petora_System_Workflow_Detailed_Analysis.md) |
| **Functional Requirements** | Detailed breakdown of all system features. | [Petora_Functional_Requirements.md](Petora_Functional_Requirements.md) |
| **SRS Document** | Formal Software Requirements Specification. | [Petora_SRS.md](Petora_SRS.md) |
| **Advantages Analysis** | Strategic benefits of the Petora platform. | [Petora_Project_Advantages_Detailed.md](Petora_Project_Advantages_Detailed.md) |
| **Disadvantages & Risks** | Comprehensive risk and technical limitation assessment. | [Petora_Additional_Disadvantages_Analysis.md](Petora_Additional_Disadvantages_Analysis.md) |

---

## ✨ 7. Visual Assets & Premium Mockups
For presentation and branding, refer to the high-fidelity mockups in the `project_assets/` folder:

- **Landing Page Design:** `landing_page.png`
- **AI Scanning Interface:** `ai_scan_ui.png`
- **Shelter Dashboard:** `shelter_dashboard.png`
- **SRS Visual Summary:** `srs_dashboard.png`
- **Technical Stack Overview:** `tech_stack.png`

---
*Petora: Engineering a better future for every animal.*
