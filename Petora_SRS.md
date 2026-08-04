# Software Requirements Specification (SRS) - Petora AI

## 1. Introduction
### 1.1 Purpose
The purpose of this document is to provide a detailed overview of the software requirements for the **Petora AI Pet Nutrition & Adoption Management System**. It outlines the functional and non-functional requirements, system architecture, and technical specifications.

### 1.2 Project Scope
Petora is a cross-platform mobile application that utilizes AI (MobileNetV2) to identify pet breeds and provide specialized nutritional advice. It also facilitates a seamless connection between animal shelters and potential adopters.

---

## 2. Functional Requirements

### 2.1 User Management
- **FR-1: Authentication:** Users must be able to register and log in via Email/Password or Google Sign-In (Firebase Auth).
- **FR-2: Profile Management:** Users can manage their pet profiles, including breed history and health records.
- **FR-3: Shelter Profiles:** Shelters can create profiles, upload pet listings, and manage adoption requests.

### 2.2 AI-Powered Pet Scanning
- **FR-4: Breed Identification:** Users can scan a pet's face using the mobile camera; the system will identify the breed using MobileNetV2.
- **FR-5: Nutrition Analysis:** Based on the identified breed, age, and weight, the system provides a customized dietary plan.
- **FR-6: Medical Alerts:** The system flags common health issues associated with the identified breed.

### 2.3 Adoption Module
- **FR-7: Pet Listings:** Users can browse pets available for adoption with filters for breed, age, and location.
- **FR-8: Adoption Application:** Users can submit adoption forms directly through the app.
- **FR-9: Approval Workflow:** Shelters can approve or reject applications and communicate with applicants.

---

## 3. Non-Functional Requirements

### 3.1 Performance
- **NFR-1: Latency:** AI scanning should return results within 2 seconds on modern hardware.
- **NFR-2: Scalability:** The backend must support up to 10,000 concurrent users via Firebase/MongoDB scaling.

### 3.2 Security
- **NFR-3: Data Encryption:** All user data must be encrypted at rest and in transit (SSL/TLS).
- **NFR-4: Privacy:** No personal data shall be shared with third parties without explicit consent.

### 3.3 Usability
- **NFR-5: Responsive Design:** The UI must adapt to various screen sizes (Mobile, Tablet).
- **NFR-6: Accessibility:** The app should follow WCAG 2.1 accessibility guidelines.

---

## 4. Technical Requirements

### 4.1 Development Stack
- **Frontend:** React Native / Android Native (Java/Kotlin).
- **Backend:** Node.js, Express.js.
- **Database:** Firebase Cloud Firestore & MongoDB.
- **AI Engine:** TensorFlow Lite (MobileNetV2).

### 4.2 Hardware Requirements
- **Development:** 16GB RAM, i5 8th Gen+, 20GB Free SSD space.
- **End-User:** Android 6.0+, 2GB RAM, 5MP Camera.

---

## 5. Visual Assets & Mockups
Available in the `project_assets/` folder:

### 5.1 Landing Page & Brand Identity
![Landing Page](project_assets/landing_page.png)

### 5.2 AI Scanning UI
![AI Scan UI](project_assets/ai_scan_ui.png)

### 5.3 Shelter Administration Dashboard
![Shelter Dashboard](project_assets/shelter_dashboard.png)

### 5.4 Requirements Visual Summary
![SRS Dashboard](project_assets/srs_dashboard.png)

### 5.5 Technical Architecture Stack
![Tech Stack](project_assets/tech_stack.png)
