# 📱 Registration Flow Reference

## Complete Registration Flow

```
┌─────────────────────────────────────────────────────────┐
│            REGISTRATION ACTIVITY STARTS                 │
│  (RegisterActivity.onCreate())                          │
└──────────────────────┬──────────────────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────────┐
│    ✅ INITIALIZE FIREBASE                               │
│  - Firebase Auth instance                              │
│  - Firestore instance                                  │
│  - FirestoreHelper class                               │
└──────────────────────┬──────────────────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────────┐
│    ✅ INITIALIZE UI COMPONENTS                          │
│  - Text fields (name, email, phone, password)          │
│  - Role radio buttons                                  │
│  - Register button                                     │
│  - Progress bar                                        │
└──────────────────────┬──────────────────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────────┐
│    ✅ SET UP EVENT LISTENERS                            │
│  - Role selection listener                             │
│  - Register button listener                            │
│  - Login link listener                                 │
└──────────────────────┬──────────────────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────────┐
│         USER FILLS REGISTRATION FORM                    │
│  - Name: "John Doe"                                    │
│  - Email: "john@example.com"                           │
│  - Phone: "9876543210"                                 │
│  - Password: "Password123"                             │
│  - Confirm: "Password123"                              │
│  - Role: "Client" or "Shelter"                         │
└──────────────────────┬──────────────────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────────┐
│         USER CLICKS REGISTER BUTTON                     │
└──────────────────────┬──────────────────────────────────┘
                       │
                       ▼
         ┌─────────────────────────────────┐
         │   VALIDATE FORM INPUT           │
         │  (validateForm())                │
         └────────────┬────────────────────┘
                      │
                ┌─────┴─────┐
                ▼           ▼
        ❌ INVALID    ✅ VALID
        (Show error)  │
                      ▼
        ┌─────────────────────────────────┐
        │  CREATE FIREBASE AUTH ACCOUNT   │
        │  mAuth.createUserWithPassword() │
        └────────────┬────────────────────┘
                     │
                ┌────┴────┐
                ▼         ▼
           ❌ FAILED   ✅ SUCCESS
         (Auth error) │
                      ▼
        ┌─────────────────────────────────┐
        │   GET USER UID                  │
        │  mAuth.getCurrentUser().getUid()│
        └────────────┬────────────────────┘
                     │
                     ▼
        ┌─────────────────────────────────┐
        │   CREATE USER OBJECT            │
        │  createUserObject()              │
        │  (Includes address if Shelter)  │
        └────────────┬────────────────────┘
                     │
                     ▼
        ┌─────────────────────────────────┐
        │   SAVE TO FIRESTORE             │
        │  firestoreHelper.saveUser()     │
        └────────────┬────────────────────┘
                     │
                ┌────┴──────────────────┐
                ▼                       ▼
        ❌ FIRESTORE FAILED    ✅ FIRESTORE SUCCESS
        (Show error toast)     │
                               ▼
                    ┌──────────────────────────┐
                    │  SHOW SUCCESS MESSAGE    │
                    │  "Registration Success!" │
                    └────────────┬─────────────┘
                                 │
                                 ▼
                    ┌──────────────────────────┐
                    │  WAIT 1.5 SECONDS        │
                    │  (User reads message)    │
                    └────────────┬─────────────┘
                                 │
                                 ▼
                    ┌──────────────────────────┐
                    │  NAVIGATE TO DASHBOARD   │
                    │  proceedToDashboard()    │
                    │  (Pass role to MainActivity)
                    └──────────────────────────┘
```

---

## FirestoreHelper.saveUser() Flow

```
┌──────────────────────────────────┐
│   saveUser(user, callback)       │
└────────────┬─────────────────────┘
             │
             ▼
    ┌────────────────────┐
    │ Validate Inputs    │
    └────────┬───────────┘
             │
    ┌────────┴─────────┐
    ▼                  ▼
  User!=null      User.uid!=empty
    ✅              ✅
    │                │
    └────────┬───────┘
             ▼
   ┌────────────────────┐
   │ Validate Firestore │
   │ db != null?        │
   └────────┬───────────┘
             │
         ✅  │  ❌
            │   └──→ Return error: "Firestore not initialized"
            │
            ▼
   ┌────────────────────────────────┐
   │ db.collection("users")         │
   │   .document(user.getUid())     │
   │   .set(user)                   │
   └────────┬─────────────────────┘
            │
       ┌────┴────┐
       ▼         ▼
  ✅ SUCCESS  ❌ FAILURE
    │           │
    ▼           ▼
  Log OK    Log Error
  │         │
  └────┬────┘
       ▼
  Return to Callback
  (success, message)
```

---

## Data Structure in Firestore

```
Firestore Database
│
└── users (Collection)
    │
    ├── abc123def456 (Document - UID)
    │   ├── uid: "abc123def456"
    │   ├── name: "John Doe"
    │   ├── email: "john@example.com"
    │   ├── phone: "9876543210"
    │   ├── role: "client"
    │   ├── address: ""
    │   ├── city: ""
    │   ├── state: ""
    │   ├── zipCode: ""
    │   ├── createdAt: Timestamp
    │   ├── profileImageUrl: ""
    │   └── isActive: true
    │
    └── xyz789abc123 (Document - UID)
        ├── uid: "xyz789abc123"
        ├── name: "Shelter Name"
        ├── email: "shelter@example.com"
        ├── phone: "9876543211"
        ├── role: "shelter"
        ├── address: "123 Shelter St"
        ├── city: "New York"
        ├── state: "NY"
        ├── zipCode: "10001"
        ├── createdAt: Timestamp
        ├── profileImageUrl: ""
        └── isActive: true
```

---

## Error Handling Flow

```
┌──────────────────────────────┐
│  Error Occurs at Any Step    │
└────────────┬─────────────────┘
             │
             ▼
┌──────────────────────────────┐
│  Log Full Error Details      │
│  - Error message             │
│  - Error type                │
│  - Stack trace               │
└────────────┬─────────────────┘
             │
             ▼
┌──────────────────────────────┐
│  Return to Callback          │
│  (success=false, message)    │
└────────────┬─────────────────┘
             │
             ▼
┌──────────────────────────────┐
│  Show Error Toast to User    │
│  "❌ Error: [message]"       │
└────────────┬─────────────────┘
             │
             ▼
┌──────────────────────────────┐
│  Re-enable Register Button   │
│  Hide Progress Bar           │
└──────────────────────────────┘
```

---

## Validation Rules

| Field | Rule | Example |
|-------|------|---------|
| Name | 3+ chars | ✅ John Doe |
| Email | Valid format | ✅ john@example.com |
| Phone | 10+ digits | ✅ 9876543210 |
| Password | 6+ chars | ✅ Password123 |
| Confirm | Must match | ✅ Password123 |
| Shelter Address | Not empty | ✅ 123 Main St |
| Shelter City | Not empty | ✅ New York |
| Shelter ZipCode | Not empty | ✅ 10001 |

---

## Logcat Debug Indicators

### Success Indicators ✅
```
D/RegisterActivity: ✅ Firebase Auth and Firestore initialized
D/RegisterActivity: ✅ Form validation passed
D/RegisterActivity: ✅ Firebase Auth successful
D/RegisterActivity: User UID: abc123...
D/RegisterActivity: ✅ User saved to Firestore successfully
D/FirestoreHelper: ✅ User saved successfully
```

### Warning Indicators ⚠️
```
W/RegisterActivity: Form has missing fields
W/FirestoreHelper: Retrying Firestore connection
```

### Error Indicators ❌
```
E/RegisterActivity: ❌ Invalid user object
E/RegisterActivity: ❌ Firestore save failed
E/FirestoreHelper: ❌ Error saving user
E/FirestoreHelper: ❌ Firestore instance is null
```

---

## Firebase Configuration Checklist

| Component | Status | Check |
|-----------|--------|-------|
| Firebase Project | ✅ | Must exist in Firebase Console |
| Firestore Database | ✅ | Must be created in Firebase |
| Authentication | ✅ | Email/Password must be enabled |
| Security Rules | ✅ | Must allow "users" collection write |
| google-services.json | ✅ | Must be in app/ folder |
| Firebase SDK | ✅ | BOM version 33.0.0+ required |

---

## Testing Steps

```
Step 1: Prepare
├─ Configure Firestore Rules
├─ Build project (./gradlew clean build)
└─ Clear app data

Step 2: Register
├─ Open app
├─ Go to Register
├─ Fill form with valid data
└─ Click Register

Step 3: Monitor
├─ Watch Logcat for success
├─ Check progress bar
└─ Wait for navigation

Step 4: Verify
├─ Open Firebase Console
├─ Firestore Database → Data
├─ Look for users collection
└─ Find your user document

Step 5: Validate
├─ Check all fields are present
├─ Verify correct values
├─ Confirm createdAt timestamp
└─ Ensure isActive = true
```

---

## Quick Reference Commands

### Build
```bash
./gradlew clean build
```

### Install & Run
```bash
./gradlew installDebug
adb shell am start -n com.example.pet/.RegisterActivity
```

### View Logs
```bash
adb logcat | grep -E "RegisterActivity|FirestoreHelper"
```

### Clear Cache
```bash
adb shell pm clear com.example.pet
```

---

**Quick Reference Version:** 1.0
**Last Updated:** March 13, 2026
**Format:** Visual Flow Diagrams

