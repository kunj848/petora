# Firebase Storage Rules Fix - Pet Application

## Issue: Image Upload Failing with "Object does not exist at location"

### Root Cause
Firebase Storage has restrictive security rules that prevent image uploads and access.

### Solution: Update Firebase Storage Rules

## Step 1: Access Firebase Console

1. Go to [Firebase Console](https://console.firebase.google.com)
2. Select your project: `pet-63b7d63f`
3. Navigate to **Storage** section

## Step 2: Update Storage Security Rules

### Current Rules (Restrictive)
```
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    match /{allPaths=**} {
      allow read, write: if request.auth != null;
    }
  }
}
```

### Updated Rules (For Development/Testing) ⚠️ IMPORTANT
```
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    // Allow authenticated users to upload and download images
    match /pet_images/{allPaths=**} {
      allow read: if true;
      allow write: if request.auth != null;
    }
    
    // Allow users to manage their own data
    match /{userId}/{allPaths=**} {
      allow read, write: if request.auth.uid == userId;
    }
    
    // Public read access for pet images
    match /pet_images/{imageId} {
      allow read: if true;
      allow write: if request.auth != null && 
                      request.resource.size < 5 * 1024 * 1024 &&
                      request.resource.contentType.matches('image/.*');
    }
  }
}
```

### Production Rules (Secure) ✅
```
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    // Pet images - public read, authenticated write
    match /pet_images/{imageId} {
      allow read: if true;
      allow write: if request.auth != null &&
                      request.resource.size < 5 * 1024 * 1024 &&
                      request.resource.contentType.matches('image/.*');
      allow delete: if request.auth.uid == resource.metadata.uid;
    }
    
    // User documents
    match /users/{userId} {
      allow read, write: if request.auth.uid == userId;
    }
    
    // All other paths - deny by default
    match /{allPaths=**} {
      allow read: if false;
      allow write: if false;
    }
  }
}
```

## Step 3: Publishing Rules to Firebase

### Option A: Firebase Console UI
1. Click **Storage** in left sidebar
2. Click **Rules** tab
3. Copy and paste the updated rules
4. Click **Publish**
5. Confirm the update

### Option B: Firebase CLI
```bash
# Install Firebase CLI if not already installed
npm install -g firebase-tools

# Initialize Firebase in your project
firebase init

# Deploy storage rules
firebase deploy --only storage
```

## Step 4: Verify Firestore Rules

Also ensure Firestore has proper rules:

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Users collection
    match /users/{uid} {
      allow read, write: if request.auth.uid == uid;
      allow read: if true; // Public read for user profiles
    }
    
    // Pets collection
    match /pets/{petId} {
      allow read: if true; // Public read
      allow create: if request.auth != null;
      allow update, delete: if request.auth.uid == resource.data.createdBy;
    }
    
    // Default: deny all
    match /{document=**} {
      allow read, write: if false;
    }
  }
}
```

## Step 5: Verify Application Code

Ensure `AddPetFragment.java` has:

✅ Proper storage reference initialization:
```java
storageRef = FirebaseStorage.getInstance().getReference();
```

✅ Correct upload path:
```java
String fileName = "pet_images/" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString() + ".jpg";
```

✅ Error handling with detailed logging:
```java
.addOnFailureListener(e -> {
    Log.e(TAG, "Upload error: " + e.getMessage());
    Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
});
```

## Step 6: Test Image Upload

1. Run the app
2. Navigate to AddPetFragment
3. Select image from gallery
4. Click "ADD PET" button
5. Monitor Logcat for:
   - ✅ "📤 Starting image upload"
   - ✅ "📊 Upload progress: 100%"
   - ✅ "✅ Image uploaded successfully"
   - ✅ "✅ Image URL obtained"
   - ✅ "✅✅✅ Pet saved successfully to Firestore!"

## Step 7: Verify Firestore Data

After successful upload:

1. Go to Firebase Console
2. Navigate to **Firestore Database** > **default**
3. Check **pets** collection
4. Verify documents contain:
   - `name` (String)
   - `species` (String)
   - `petImageUrl` (String - full image URL)
   - `createdAt` (Timestamp)
   - Other pet fields

## Troubleshooting

### Error: "Object does not exist at location"
- **Cause**: Storage rules don't allow write access
- **Fix**: Update Storage Rules (see above)

### Error: "Permission denied"
- **Cause**: User not authenticated or insufficient permissions
- **Fix**: Ensure user is logged in with `FirebaseAuth.getInstance().getCurrentUser()`

### Error: "Image URL is null"
- **Cause**: Download URL generation failed
- **Fix**: Check if file was actually uploaded to Storage console

### No data in Firestore
- **Cause**: Image upload succeeded but Firestore save failed
- **Fix**: Check Firestore Rules and ensure write access

## Logcat Debugging

Look for these log patterns:

```
✅ Image uploaded successfully       → Storage upload OK
✅ Image URL obtained                 → Download URL generated
✅✅✅ Pet saved successfully         → Firestore write OK
❌ Image upload failed                → Check Storage Rules
❌ Error saving pet to Firestore     → Check Firestore Rules
```

## Quick Checklist

- [ ] Updated Firebase Storage Rules
- [ ] Published rules to Firebase Console
- [ ] Verified pet_images path is accessible
- [ ] Checked Firestore Rules for pets collection
- [ ] User is authenticated before upload
- [ ] Firebase SDK versions are up to date
- [ ] google-services.json is in app/ directory
- [ ] AndroidManifest.xml has internet permission
- [ ] No SSL/TLS certificate issues

## Important Notes

⚠️ **Development Rules** (Allow all authenticated users):
- Good for testing and development
- DO NOT use in production

✅ **Production Rules** (Restricted access):
- Allow authenticated write only
- File size limits (5MB)
- Content type validation (image/* only)
- Deny by default for other paths

🔒 **Always use production rules in live apps!**

---

**After updating rules**, the AddPetFragment will work properly:
1. ✅ Image uploads to Firebase Storage
2. ✅ Image URL is retrieved
3. ✅ Pet data saves to Firestore pets collection
4. ✅ Success message displays
5. ✅ Form resets for next entry

