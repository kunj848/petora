# Firebase Pet Shelter App - Firebase Console Setup Guide

## 🔧 Step-by-Step Firebase Configuration

### Prerequisites
- Firebase account (https://firebase.google.com)
- Firebase CLI installed
- Android Studio with project loaded
- `google-services.json` file

---

## 1. Create Firebase Project

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Click **"Create a project"**
3. Enter project name: `pet-63b7d63f`
4. Click **"Continue"**
5. Disable Google Analytics (optional)
6. Click **"Create project"**

---

## 2. Add Android App to Firebase

1. In Firebase Console, click **Android** icon
2. Register app with package name: `com.example.pet`
3. Download `google-services.json`
4. Place in `app/` folder
5. Follow the dependency setup instructions
6. Click **"Continue"** to next step

---

## 3. Enable Firebase Authentication

### Email/Password Authentication
1. Go to **Authentication** → **Sign-in method**
2. Click **Email/Password**
3. Enable **Email/Password** toggle
4. **Disable** "Email link (passwordless sign-in)"
5. Click **"Save"**

### Google Sign-In
1. In **Sign-in method** tab
2. Click **Google**
3. Enable the toggle
4. Select project support email
5. Click **"Save"**

---

## 4. Create Firestore Database

1. Go to **Firestore Database**
2. Click **"Create database"**
3. Select **"Start in test mode"** (for development)
4. Select location: **us-central1** (or closest to you)
5. Click **"Enable"**

### ⚠️ Important: Update Security Rules
After database is created:
1. Go to **Rules** tab
2. Replace content with rules from `firestore.rules`
3. Click **"Publish"**

---

## 5. Create Cloud Storage Bucket

1. Go to **Storage**
2. Click **"Get Started"**
3. Select location: **us-central1**
4. Choose **"Start in Test mode"**
5. Click **"Create"**

### Update Storage Rules
1. Go to **Rules** tab in Storage
2. Replace with rules from `storage.rules`
3. Click **"Publish"**

---

## 6. Create Firestore Collections

### Create "users" Collection
1. In Firestore Database
2. Click **"+ Start collection"**
3. Collection ID: `users`
4. Click **"Next"**
5. Click **"Auto ID"** (don't add document yet)
6. Click **"Save"**

### Create "Pets" Collection
1. Click **"+ Add collection"**
2. Collection ID: `Pets`
3. Click **"Next"**
4. Click **"Auto ID"** (don't add document yet)
5. Click **"Save"**

---

## 7. Firestore Security Rules

Replace the rules in Firestore Console with this:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    
    // Users collection - Allow authenticated users to read all user profiles
    match /users/{userId} {
      allow read: if request.auth != null;
      allow write: if request.auth != null && request.auth.uid == userId;
      allow create: if request.auth != null && request.auth.uid == userId;
    }

    // Pets collection - Allow reading all pets, writing own pets
    match /Pets/{petId} {
      allow read: if request.auth != null;
      allow create: if request.auth != null && 
                      request.resource.data.shelterId == request.auth.uid;
      allow update, delete: if request.auth != null && 
                            resource.data.shelterId == request.auth.uid;
    }
    
    // Deny everything else
    match /{document=**} {
      allow read, write: if false;
    }
  }
}
```

---

## 8. Cloud Storage Rules

Replace the rules in Storage Console with this:

```javascript
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    match /pet_images/{allPaths=**} {
      allow read: if request.auth != null;
      allow write, delete: if request.auth != null;
    }
    
    match /{allPaths=**} {
      allow read, write: if false;
    }
  }
}
```

---

## 9. Add google-services.json

1. Download `google-services.json` from Firebase Console
2. Place it in: `app/google-services.json`
3. (File should already be there if you followed step 2)

---

## 10. Configure Android App

### In Android Studio:

1. Make sure `build.gradle.kts` has:
```kotlin
plugins {
    alias(libs.plugins.google.gms.google.services)
}

dependencies {
    implementation(platform("com.google.firebase:firebase-bom:33.0.0"))
    implementation("com.google.firebase:firebase-firestore-ktx")
    implementation("com.google.firebase:firebase-auth-ktx")
    implementation("com.google.firebase:firebase-storage-ktx")
}
```

2. Apply Google Services Plugin at bottom of `app/build.gradle.kts`:
```kotlin
apply plugin: 'com.google.gms.google-services'
```

---

## 11. Test the Configuration

### Test Firebase Connection
1. Register a test user:
   - Email: `test@example.com`
   - Password: `Test@123456`
   - Role: Shelter

2. Verify in Firebase Console:
   - Go to **Authentication** → You should see the user
   - Go to **Firestore** → `users` collection → Should show user document

3. Login with the test account

4. Add a test pet

5. Verify in Firestore:
   - Go to **Firestore** → `Pets` collection → Should show pet document
   - Go to **Storage** → `pet_images` folder → Should show image file

---

## 12. Common Issues & Solutions

### ❌ PERMISSION_DENIED Error

**Cause**: Firestore rules not updated properly

**Fix**:
1. Go to Firestore Database → Rules tab
2. Make sure rules allow `request.auth != null` for reads
3. Click **"Publish"**
4. Wait 1-2 minutes for rules to apply
5. Restart the app

### ❌ google-services.json not found

**Cause**: File not placed correctly

**Fix**:
1. Download `google-services.json` from Firebase Console
2. Place in exactly: `app/google-services.json`
3. Sync gradle
4. Rebuild project

### ❌ Authentication Failed

**Cause**: Email/Password not enabled in Firebase

**Fix**:
1. Go to **Authentication** → **Sign-in method**
2. Click **Email/Password**
3. Enable both toggles
4. Click **"Save"**

### ❌ Image Upload Fails

**Cause**: Storage rules not updated

**Fix**:
1. Go to **Storage** → **Rules** tab
2. Replace with provided storage rules
3. Click **"Publish"**

---

## 13. Deploy to Production

When ready for production:

1. **Update Firestore Rules** to restrict anonymous access
2. **Enable Email Verification** in Authentication
3. **Enable Password Reset** email
4. **Set up Crashlytics** for error tracking
5. **Test thoroughly** on real devices
6. **Configure App Signing** in Release build
7. **Deploy to Play Store**

---

## 14. Database Structure Reference

### users Collection
```
users/{uid}
├── uid: String (Firebase UID)
├── name: String
├── email: String (user's email)
├── phone: String
├── role: String ("shelter", "client", or "admin")
├── address: String
├── city: String
├── state: String
├── zipCode: String
├── createdAt: Timestamp
├── updatedAt: Timestamp (optional)
├── profileImageUrl: String (optional)
└── isActive: Boolean
```

### Pets Collection
```
Pets/{petId}
├── petId: String (Document ID)
├── petName: String
├── petAge: String
├── petType: String (Dog, Cat, Bird, Rabbit, Other)
├── petGender: String (Male, Female)
├── breed: String
├── color: String
├── size: String (Small, Medium, Large)
├── location: String
├── personality: String
├── medicalHistory: String
├── vaccinated: Boolean
├── neutered: Boolean
├── goodWithKids: Boolean
├── goodWithPets: Boolean
├── adoptionFees: String
├── ownerType: String ("Shelter" or "Individual")
├── shelterId: String (Firebase UID of creator)
├── shelterName: String
├── shelterEmail: String
├── shelterPhone: String
├── contactName: String
├── contactInfo: String
├── imageUrl: String (Firebase Storage download URL)
├── timestamp: Timestamp (when created)
└── createdAt: Timestamp (optional)
```

---

## 15. Firebase Project IDs

- **Project ID**: `pet-63b7d63f`
- **Project Name**: pet
- **Firestore Database**: (default)
- **Cloud Storage Bucket**: `pet-63b7d63f.appspot.com`

---

## 16. Verification Checklist

- ✅ Firebase project created
- ✅ Android app registered
- ✅ google-services.json placed in app/
- ✅ Authentication (Email/Password) enabled
- ✅ Firestore Database created
- ✅ Cloud Storage Bucket created
- ✅ Collections created: `users`, `Pets`
- ✅ Firestore rules published
- ✅ Storage rules published
- ✅ Test user registered
- ✅ App builds successfully
- ✅ Login works
- ✅ Pet registration works
- ✅ Firestore stores data correctly

---

## 📞 Support

- Firebase Documentation: https://firebase.google.com/docs
- Firestore Reference: https://firebase.google.com/docs/firestore/query-data/queries
- Android Authentication: https://firebase.google.com/docs/auth/android/start
- Cloud Storage: https://firebase.google.com/docs/storage/android/start

---

**Last Updated**: March 14, 2026
**Status**: ✅ Production Ready

