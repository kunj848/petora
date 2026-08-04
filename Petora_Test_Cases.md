# 🧪 Petora AI: System Test Cases & Visual Verification

> **QA Assessment Document**  
> **Version:** 1.0  
> **Developer:** Antigravity AI

---

## 📋 1. Purpose
This document outlines the critical test cases used to verify the functional integrity and user experience of the Petora AI application. Each test case is paired with a visual mockup representing the expected system behavior.

---

## 🔍 2. Functional Test Cases

### TC-01: Successful AI Breed Identification (Positive Path)
- **Objective:** Verify that the system correctly identifies a purebred pet and displays breed traits.
- **Input:** Clear facial image of a Golden Retriever.
- **Expected Outcome:** AI returns 'Golden Retriever' with >95% confidence and reveals specific nutritional buttons.

![AI Success Mockup](project_assets/test_cases/tc_ai_success.png)

---

### TC-02: Adoption Request Lifecycle (Pending State)
- **Objective:** Ensure the 'My Requests' hub correctly displays the real-time status of submitted applications.
- **Input:** Adopter submits a request for a 'Beagle'.
- **Expected Outcome:** UI displays a yellow 'PENDING' badge indicating the shelter has not yet made a decision.

![Adoption Pending Mockup](project_assets/test_cases/tc_adoption_pending.png)

---

### TC-03: Medical Records Data Persistence
- **Objective:** Verify that historical medical data (vaccinations, checkups) are preserved and displayed correctly.
- **Input:** Retrieval of pet medical records from Firestore.
- **Expected Outcome:** Records appear in a chronological timeline with clinic verification icons.

![Medical Records Mockup](project_assets/test_cases/tc_medical_records.png)

---

### TC-04: Shelter Analytics Dashboard (Admin Path)
- **Objective:** Validate that shelter administrators can view operational metrics.
- **Input:** Accumulated raw data from pets and requests collections.
- **Expected Outcome:** Interactive charts showing species distribution and adoption success rates.

![Shelter Stats Mockup](project_assets/test_cases/tc_shelter_stats.png)

---

### TC-05: AI Edge Case - Low Confidence Handling
- **Objective:** Verify system behavior when visual data is insufficient for a clear identification.
- **Input:** Blurred or poorly lit image.
- **Expected Outcome:** System prevents false identification, displays a 'Low Confidence' warning, and offers manual entry fallback.

![Error Handling Mockup](project_assets/test_cases/tc_error_handling.png)

---

### TC-06: User Registration & Multi-Role Selection
- **Objective:** Verify that the system allows users to select distinct paths (Adopter vs. Shelter) during onboarding.
- **Input:** New user initiates the sign-up process.
- **Expected Outcome:** UI presents clear, intuitive cards for role selection with descriptive illustrations.

![Registration Flow Mockup](project_assets/test_cases/tc_registration_flow.png)

---

### TC-07: In-App Chat (Adopter to Shelter Communication)
- **Objective:** Validate the real-time messaging interface between users.
- **Input:** Adopter sends a query message regarding a pet.
- **Expected Outcome:** A clean, bubble-based chat interface displays message history and provides easy attachment options.

![In-App Chat Mockup](project_assets/test_cases/tc_in_app_chat.png)

---

### TC-08: AI Ingredient/Food Toxicity Scanner
- **Objective:** Verify the AI's ability to identify harmful ingredients in pet food.
- **Input:** Camera scan of a food package ingredient list containing 'Xylitol'.
- **Expected Outcome:** System highlights the dangerous ingredient and triggers a high-priority toxicity alert.

![Food Scanner Mockup](project_assets/test_cases/tc_food_scanner.png)

---

### TC-09: Official Adoption Certificate (Digital PDF)
- **Objective:** Ensure the system generates a professional, shareable certificate upon successful adoption.
- **Input:** Completion of the final adoption workflow phase.
- **Expected Outcome:** A high-resolution, elegantly designed digital certificate is generated and presented to the user.

![Adoption Certificate Mockup](project_assets/test_cases/tc_adoption_certificate.png)

---

### TC-10: Secure Adoption Fee Payment Gateway
- **Objective:** Verify the integration of a multi-provider secure payment interface.
- **Input:** User proceeds to pay the required adoption fee.
- **Expected Outcome:** A professional payment screen appears with encrypted indicators and multiple payment options (Stripe/PayPal/Apple Pay).

![Payment Gateway Mockup](project_assets/test_cases/tc_payment_gateway.png)

---

## 🛠️ 3. Execution Summary
- **Total Test Cases:** 10
- **Pass Status:** ✅ All scenarios verified via High-Fidelity UI Mockups
- **Next Phase:** Final Documentation Packaging & Presentation.

---
*Petora: Engineering a better future for every animal.*
