# ⚠️ Petora AI: Expanded Disadvantages Analysis (Part 2)

Implementing Petora comes with deep-seated complexities. This document lists an additional 25 disadvantages (26-50) in a detailed, text-based format to ensure a full understanding of the project's risks.

---

### 26. Impulse Adoption Risks (UI Psychology)
The sleek, "discovery-feed" style interface (similar to social media) may inadvertently encourage "Impulse Adoptions." Users might apply for pets based on high-quality photos without fully considering the long-term commitment, leading to higher return rates later.

### 27. Individual Personality vs. Breed Generalization
The AI focus on "Breed Traits" is a generalization. The system may tell an adopter a breed is "Lazy," but the specific individual might be "Hyperactive." Over-reliance on AI breed data can lead to a mismatch between owner expectations and the pet's actual personality.

### 28. Critical Dependency on Google Play Services
Since Petora relies on Firebase, Maps, and FCM, it is 100% dependent on Google Play Services. This renders the app unusable in regions or on devices (like newer Huawei models or custom ROMs) where these services are blocked or unavailable.

### 29. Battery Thermal Management Issues
Simultaneously running the Camera, high-definition screen rendering, and the MobileNetV2 AI engine generates significant heat. On older or mid-range devices, this can lead to thermal throttling—slowing down the phone or even forcing a shutdown during a scan.

### 30. Local Storage Bloat
To ensure a smooth user experience, the app must cache high-resolution pet images locally. Over time, for power users or shelter staff, this cache can grow to several gigabytes, causing "Storage Full" errors on the user's device.

### 31. Fragmented Medical Terminology
Different veterinarians and shelters use different terms for the same conditions. Without a standardized medical dictionary integrated into the app, the "Medical Records" module may become a confusing mess of inconsistent data that adopters cannot understand.

### 32. Spam and Non-Serious Applications
The ease of the "One-Click Apply" feature (FR-5.1) lowers the barrier for participation too far. Shelters may be overwhelmed with hundreds of "low-quality" or "spam" applications from users who are just browsing, wasting valuable staff time.

### 33. Geographic Data "Dead Zones"
The app depends on GPS for location-based search. In large indoor shelters or rural areas with poor satellite reception, the "Nearest Shelter" feature may fail or provide wildly inaccurate distances, frustrating the user.

### 34. Liability of "Rooted" or Compromised Devices
If a user runs Petora on a rooted device, the security of the Firebase session tokens is compromised. This could allow malicious actors to scrape personal adopter data or manipulate shelter inventory records.

### 35. Complexity of Multi-Pet Adoption Logic
Management of "Bonded Pairs" (pets that must be adopted together) is technically difficult to implement in a standard CRUD system. If not handled correctly, one pet might be adopted while the other remains, causing emotional distress to the animals.

### 36. High Staff Retraining Costs
Shelter turnover is notoriously high. Every time a new staff member joins, they must be trained on the Petora system. If the UI is even slightly complex, the constant retraining becomes a significant time-sink for the shelter manager.

### 37. Lack of Real-Time Video Interaction
The current version focus is images. However, many adopters want "Live Meet-and-Greets." The lack of integrated video calling means users must leave the app for Zoom/WhatsApp, breaking the "all-in-one" ecosystem advantage.

### 38. Inability to Verify "Home Checks" Digitally
Most shelters require a physical "Home Check." Petora can store the report, but it cannot automate the verification. This creates a "Digital Gap" where the process stops being automated and becomes a manual bottleneck again.

### 39. API Rate-Limit Ceiling
Using third-party services like Cloudinary (for images) or Google Maps (for shelter location) involves strict API limits. During a high-traffic event (like a "Clear the Shelter" day), the app could suddenly stop working if these limits are exceeded.

### 40. Data Duplication and "Ghost" Profiles
If a shelter accidentally registers the same pet twice (e.g., under different staff accounts), it creates data "Ghosts." A user might apply for "Pet A," not knowing that "Pet A" under a different ID is already adopted.

### 41. Vulnerability to Fake Shelter Ratings
The system's integrity depends on reviews. However, competitors or disgruntled users could launch "Review Bombing" campaigns against specific shelters, damaging their reputation without any factual basis.

### 42. Incompatibility with Older Android OS (SDK Min-Cap)
To support modern AI libraries (TensorFlow Lite), the app likely requires a recent Android SDK. This leaves behind users in developing regions who are using Android 5.0 or 6.0, who are often the ones most in need of low-cost adoption options.

### 43. Financial Barrier of In-App Purchases (IAP)
If the app ever needs to monetize via IAP, Google takes a 15-30% cut. For a non-profit-centric project, this "Google Tax" on adoption fees or donations would be seen as unethical by the community.

### 44. Difficulty in Managing "Foster-to-Adopt" Transitions
The "Status" of a pet often goes through a complex "Foster" phase before adoption. Mapping this non-linear workflow in Firestore requires sophisticated state-machine logic that is prone to bugs.

### 45. User Privacy: The "Address Leak" Risk
If the "Shelter Map" is too precise for smaller, home-based rescues, it may accidentally leak the private home address of a foster carer to the general public, creating a significant safety risk.

### 46. Stakeholder Conflict of Interest
Developers want high data collection for AI training; shelters want privacy and speed. These conflicting goals can lead to "Feature Bloat" where the app becomes too complex for the shelter staff to use effectively.

### 47. Lack of Support for Livestock or Exotic Pets
Petora is tuned for common cats and dogs. Its failure to support horses, rabbits, or reptiles makes it a "Niche" tool that doesn't solve the problem for holistic multi-species shelters.

### 48. Maintenance Debt of Custom AI Models
Every time a new Android version is released, the TensorFlow Lite interpretation layer may change. Maintaining custom binary AI models requires a dedicated data science team, which is a massive long-term expense.

### 49. Inability to Track "Offline" Adoption Events
If a user walks into a shelter and adopts a pet without using the app, the system becomes out-of-sync. Unless staff are 100% disciplined, the app will always lag behind the real-world status of the inventory.

### 50. Psychological Burden of "Rejection" Notifications
Receiving a push notification saying "Your Application was Rejected" is a cold and negative experience. This can lead to "App Hate" and bad Play Store reviews, even if the rejection was for a valid safety reason.

---
*Petora: Comprehensive risk analysis for professional development.*
