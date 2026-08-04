# 🔧 Firebase Configuration & Setup Guide

## ⚠️ IMPORTANT: Fixing "Registration Failed: Internal Error"

This guide will help you fix the registration error and properly configure Firebase Firestore.

---

## 🔍 Root Cause Analysis

The error **"Registration failed: An internal error has occurred"** typically occurs due to:

1. ❌ Missing or invalid `google-services.json`
2. ❌ Cloud Firestore not enabled in Firebase Console
3. ❌ Incorrect Firestore security rules
4. ❌ Package name mismatch
5. ❌ Firebase project not properly initialized

---

## ✅ STEP-BY-STEP FIREBASE SETUP

### Step 1: Download google-services.json

1. Go to **Firebase Console**: https://console.firebase.google.com
2. Select your project: **pet-63b7d63f**
3. Click **Settings** (⚙️) → **Project Settings**
4. Scroll to **Your Apps** section
5. Find your Android app (com.example.pet)
6. Click **Download google-services.json**
7. Save file to: **`app/google-services.json`**

```
pet/
└── app/
    └── google-services.json  ← PLACE FILE HERE
```

### Step 2: Verify Android App Registration

In Firebase Console:
1. **Settings** → **Project Settings**
2. Go to **General** tab
3. Verify **Project ID**: `pet-63b7d63f` ✅
4. Under **Your Apps**, check Android app:
   - Package Name: `com.example.pet` ✅
   - App Name: Match your Android app name ✅
   - SHA-1: Generate from Android Studio

### Step 3: Enable Cloud Firestore

1. Firebase Console → **Build** (left menu)
2. Click **Cloud Firestore**
3. Click **Create Database**
4. Choose:
   - **Start in test mode** (for development)
   - **Location**: `us-central1` (or closest to you)
5. Click **Create**

### Step 4: Configure Firestore Security Rules

⚠️ **IMPORTANT**: These rules allow unrestricted access for development ONLY!

In Firebase Console:
1. **Cloud Firestore** → **Rules** tab
2. Replace ALL content with:

```firestore
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Allow all read/write for development (TEST MODE)
    match /{document=**} {
      allow read, write: if true;
    }
    
    // Alternative: Stricter rules for production
    // match /users/{uid} {
    //   allow create: if request.auth != null;
    //   allow read, update, delete: if request.auth.uid == uid;
    // }
  }
}
```

3. Click **Publish**

### Step 5: Enable Firebase Authentication

1. Firebase Console → **Build** → **Authentication**
2. Click **Get Started**
3. Enable **Email/Password**:
   - Click **Email/Password** provider
   - Toggle **Enabled** ✅
   - Click **Save**
4. Enable **Google Sign-In** (Optional):
   - Click **Google** provider
   - Toggle **Enabled** ✅
   - Select your Project Support Email
   - Click **Save**

---

## 🔐 Firestore Collections & Data Structure

### Create Collection: `users`

**Collection Name**: `users`
**Document ID**: Firebase Auth UID (auto-generated)

**Document Fields**:

```json
{
  "uid": "string (Firebase UID)",
  "name": "string",
  "email": "string",
  "phone": "string",
  "role": "string (client|shelter)",
  "address": "string (optional, for shelters)",
  "city": "string (optional, for shelters)",
  "state": "string (optional, for shelters)",
  "zipCode": "string (optional, for shelters)",
  "createdAt": "timestamp"
}
```

**Example Documents**:

**Client User**:
```json
{
  "uid": "abcdef123456",
  "name": "John Doe",
  "email": "john@example.com",
  "phone": "1234567890",
  "role": "client",
  "createdAt": "2026-03-13 10:30:00"
}
```

**Shelter User**:
```json
{
  "uid": "ghijkl789012",
  "name": "Happy Paws Shelter",
  "email": "contact@happypaws.com",
  "phone": "9876543210",
  "role": "shelter",
  "address": "123 Main Street",
  "city": "New York",
  "state": "NY",
  "zipCode": "10001",
  "createdAt": "2026-03-13 11:45:00"
}
```

---

## 📱 Android App Configuration

### build.gradle (App Level)

Verify Firebase dependencies in `app/build.gradle.kts`:

```kotlin
android {
    namespace = "com.example.pet"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.pet"
        minSdk = 23
        targetSdk = 36
    }
}

dependencies {
    // Firebase BOM (Bill of Materials)
    implementation(platform("com.google.firebase:firebase-bom:34.10.0"))
    
    // Firebase services
    implementation("com.google.firebase:firebase-firestore")
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-storage")
}
```

### AndroidManifest.xml

Verify permissions:

```xml
<manifest ...>
    <!-- Required for Firebase -->
    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
    
    <application ...>
        <!-- Activities -->
    </application>
</manifest>
```

---

## 🧪 Testing Registration

### Test Case: Client Registration

**Steps:**
1. Open app
2. Go to **RegisterActivity**
3. Fill form:
   - **Name**: Test User
   - **Email**: testuser@example.com
   - **Phone**: 1234567890
   - **Password**: Test@123 (min 6 chars)
   - **Confirm**: Test@123
   - **Role**: ✓ Client

4. Click **REGISTER**

**Expected Results:**
- ✅ Toast: "Firebase initialized"
- ✅ Toast: "Creating account..."
- ✅ LogCat: "✅ Firebase Authentication successful"
- ✅ LogCat: "User UID: abcdef123456..."
- ✅ LogCat: "Created Client user object"
- ✅ LogCat: "Saving user to Firestore collection: users/{uid}"
- ✅ Toast: "✅ Registration Successful! Data saved to Firestore"
- ✅ Navigate to MainActivity
- ✅ Check Firebase Console → Cloud Firestore → users collection
- ✅ Verify document with user data exists

### Test Case: Shelter Registration

**Steps:**
1. Open app → RegisterActivity
2. Fill form:
   - **Name**: Happy Paws Shelter
   - **Email**: shelter@example.com
   - **Phone**: 9876543210
   - **Password**: Shelter@123
   - **Confirm**: Shelter@123
   - **Role**: ✓ Shelter (address fields appear)
   - **Address**: 123 Main St
   - **City**: New York
   - **ZipCode**: 10001

3. Click **REGISTER**

**Expected Results:**
- ✅ All client test results plus:
- ✅ Address fields visible and required
- ✅ Shelter data saved in Firestore with address fields
- ✅ Document includes: address, city, state, zipCode

---

## 🔍 Troubleshooting Firebase Errors

### Error 1: "Registration failed: Invalid API Key"

**Cause:** google-services.json not found or invalid

**Solution:**
```
1. Go to Firebase Console
2. Download fresh google-services.json
3. Place in: app/google-services.json
4. Sync Gradle: File → Sync Now
5. Rebuild: Build → Rebuild Project
```

### Error 2: "PERMISSION_DENIED: Missing read permission"

**Cause:** Firestore security rules blocking access

**Solution:**
```firestore
# Set rules to test mode (development only)
match /{document=**} {
  allow read, write: if true;
}
```

### Error 3: "Network error when trying to fetch service"

**Cause:** Internet connectivity or Firebase services down

**Solution:**
```
1. Check internet connection
2. Verify Firebase is accessible
3. Check Firebase Status: https://status.firebase.google.com
4. Wait 2-3 minutes and try again
```

### Error 4: "FirebaseAuth is not initialized"

**Cause:** Firebase SDK not properly initialized

**Solution:**
```java
// In RegisterActivity.onCreate()
try {
    mAuth = FirebaseAuth.getInstance();
    db = FirebaseFirestore.getInstance();
    Log.d(TAG, "Firebase initialized successfully");
} catch (Exception e) {
    Log.e(TAG, "Firebase error: " + e.getMessage(), e);
}
```

### Error 5: "Package name mismatch"

**Cause:** Android app package name doesn't match Firebase registered package

**Solution:**
1. Get actual package name from AndroidManifest.xml
2. Go to Firebase Console
3. Delete old app if wrong
4. Register new app with correct package: `com.example.pet`

---

## ✅ Verification Checklist

Before running the app, verify:

- [ ] `google-services.json` is in `app/` directory
- [ ] Firebase Project ID is `pet-63b7d63f`
- [ ] Cloud Firestore is **enabled** and in **test mode**
- [ ] Authentication (Email/Password) is **enabled**
- [ ] Firestore Rules allow read/write for development
- [ ] Android package name matches: `com.example.pet`
- [ ] Internet permission is in AndroidManifest.xml
- [ ] Firebase dependencies are in build.gradle.kts
- [ ] Project is synced: File → Sync Now
- [ ] App is rebuilt: Build → Rebuild Project

---

## 🚀 Build & Run Commands

```bash
# Clean build
./gradlew clean

# Build the project
./gradlew build

# Install on emulator/device
./gradlew installDebug

# Or use Android Studio
# Build → Build Bundle(s) / APK(s) → Build APK(s)
```

---

## 📊 Monitoring Registration in Firebase Console

1. Firebase Console → **Cloud Firestore**
2. Click **Collections** tab
3. Should see collection: `users`
4. Click `users` to expand
5. Each registered user appears as a document
6. Click document to see user data

**Example Structure:**
```
Firestore Database (default)
│
└── Collections
    └── users
        ├── abcdef123456 (Client)
        │   ├── uid: "abcdef123456"
        │   ├── name: "Test User"
        │   ├── email: "testuser@example.com"
        │   ├── phone: "1234567890"
        │   ├── role: "client"
        │   └── createdAt: March 13, 2026 10:30 AM
        │
        └── ghijkl789012 (Shelter)
            ├── uid: "ghijkl789012"
            ├── name: "Happy Paws"
            ├── email: "shelter@example.com"
            ├── phone: "9876543210"
            ├── role: "shelter"
            ├── address: "123 Main St"
            ├── city: "New York"
            ├── state: "NY"
            ├── zipCode: "10001"
            └── createdAt: March 13, 2026 11:45 AM
```

---

## 🔗 Important Links

- **Firebase Console**: https://console.firebase.google.com
- **Firebase Status**: https://status.firebase.google.com
- **Android Firebase Setup**: https://firebase.google.com/docs/android/setup
- **Firestore Documentation**: https://firebase.google.com/docs/firestore
- **Android Studio Emulator**: https://developer.android.com/studio/run/emulator

---

## ✨ Success Indicators

After successful registration:

✅ **In Android App:**
- Toast: "✅ Registration Successful! Data saved to Firestore"
- App navigates to MainActivity
- No error messages

✅ **In Firebase Console:**
- New document appears in `users` collection
- Document ID = Firebase Auth UID
- All user fields visible
- Timestamp shows current date/time

✅ **In Android Logcat:**
```
D/RegisterActivity: ✅ Firebase Authentication successful
D/RegisterActivity: User UID: abcdef123456...
D/RegisterActivity: Created Client user object
D/RegisterActivity: Saving user to Firestore...
D/FirestoreHelper: User saved successfully: abcdef123456...
```

---

## 🎯 Next Steps

1. ✅ Configure google-services.json
2. ✅ Enable Cloud Firestore
3. ✅ Configure Firestore Rules
4. ✅ Enable Firebase Authentication
5. ✅ Build Android app
6. ✅ Test registration (Client)
7. ✅ Test registration (Shelter)
8. ✅ Monitor Firebase Console
9. ✅ Verify data in Firestore
10. ✅ Test login functionality

---

**Document Version:** 1.0
**Last Updated:** March 13, 2026
**Firebase Project:** pet-63b7d63f
**Status:** ✅ COMPLETE & READY TO BUILD

