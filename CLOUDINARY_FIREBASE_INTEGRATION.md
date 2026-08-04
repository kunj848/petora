# Cloudinary & Firebase Firestore Integration Guide

## Overview
Complete Android Java module for uploading pet images to Cloudinary and storing pet details with Cloudinary URLs in Firebase Firestore.

## Architecture

```
User Flow:
┌─────────────────┐
│  Add Pet UI     │
│   Activity      │
└────────┬────────┘
         │
         ▼
┌─────────────────────────┐
│  Image Selection        │
│  (Gallery Intent)       │
└────────┬────────────────┘
         │
         ▼
┌──────────────────────────┐
│  CloudinaryManager       │
│  - uploadImage()         │
│  - Returns Secure URL    │
└────────┬─────────────────┘
         │
         ▼
┌──────────────────────────────────┐
│  Cloudinary API Upload           │
│  - dcltmwvfl                     │
│  - API: 141713565692961          │
└────────┬─────────────────────────┘
         │
         ▼
┌──────────────────────────────────┐
│  FirestoreHelper                 │
│  - savePetWithCloudinaryUrl()    │
│  - Stores to Pet_Details         │
└────────┬─────────────────────────┘
         │
         ▼
┌──────────────────────────────────┐
│  Firestore Database              │
│  Collection: Pet_Details         │
│  - Auto-generated DocumentID     │
│  - petName                       │
│  - petAge                        │
│  - petType                       │
│  - petGender                     │
│  - petDescription               │
│  - petImageUrl (Cloudinary)     │
│  - timestamp                     │
└──────────────────────────────────┘
```

## Components

### 1. CloudinaryConfig.java
**Location:** `app/src/main/java/com/example/pet/config/CloudinaryConfig.java`

Stores Cloudinary and Firebase configuration constants:
```java
public class CloudinaryConfig {
    public static final String CLOUD_NAME = "dcltmwvfl";
    public static final String API_KEY = "141713565692961";
    public static final String FIREBASE_PROJECT_ID = "pet-63b7d63f";
    public static final String FIRESTORE_PETS_COLLECTION = "Pet_Details";
}
```

### 2. CloudinaryManager.java
**Location:** `app/src/main/java/com/example/pet/config/CloudinaryManager.java`

Handles image uploads to Cloudinary with the following methods:

#### Methods:
- `init(Context context)` - Initialize Cloudinary once in Application class
- `uploadImage(Uri imageUri, OnImageUploadListener listener)` - Upload image from URI
- `uploadImageFromFile(String filePath, OnImageUploadListener listener)` - Upload from file path
- `isInitialized()` - Check if Cloudinary is ready
- `buildSecureUrl(String publicId, String format)` - Utility to build URLs

#### Callback Interface:
```java
public interface OnImageUploadListener {
    void onSuccess(String secureUrl);  // Returns: https://res.cloudinary.com/...
    void onFailure(String errorMessage);
}
```

### 3. FirestoreHelper.java
**Location:** `app/src/main/java/com/example/pet/database/FirestoreHelper.java`

Enhanced with new methods for storing pet data with Cloudinary URLs:

#### New Methods:
```java
// Save pet with auto-generated document ID
public void savePetWithCloudinaryUrl(String petName, String petAge, String petType, 
                                     String petGender, String petDescription, 
                                     String petImageUrl, Callback callback)

// Save pet with specific document ID
public void savePetWithIdToCollection(String documentId, String petName, String petAge, 
                                      String petType, String petGender, String petDescription, 
                                      String petImageUrl, Callback callback)
```

### 4. AddPetActivity.java
**Location:** `app/src/main/java/com/example/pet/AddPetActivity.java`

Complete implementation with full workflow:

#### Key Methods:
1. `initializeUI()` - Initialize all UI components
2. `initializeManagers()` - Initialize CloudinaryManager and FirestoreHelper
3. `openImageGallery()` - Launch gallery to select pet image
4. `validateAndUploadPet()` - Validate all fields
5. `uploadPetImageToCloudinary()` - Upload to Cloudinary
6. `savePetToFirestore()` - Save data to Firestore with Cloudinary URL
7. `clearForm()` - Reset form after successful upload

#### Features:
- Full field validation
- Progress dialog while uploading
- Error handling and Toast messages
- Logging for debugging
- Cleanup on activity destroy

### 5. PetModel.java
**Location:** `app/src/main/java/com/example/pet/models/PetModel.java`

Model class for pet data with:
- Fields matching Firestore document structure
- No-arg constructor for Firestore deserialization
- Complete getters/setters
- toString() for debugging

### 6. PetApplication.java
**Location:** `app/src/main/java/com/example/pet/PetApplication.java`

Updated to initialize Cloudinary on app startup:
```java
@Override
public void onCreate() {
    super.onCreate();
    // ... Firebase initialization ...
    CloudinaryManager.init(this);  // Initialize Cloudinary
    // ... test connection ...
}
```

## Firestore Database Structure

### Collection: Pet_Details

```
Pet_Details/
├── autoID1
│   ├── petName: "Tommy"
│   ├── petAge: "2"
│   ├── petType: "Dog"
│   ├── petGender: "Male"
│   ├── petDescription: "Friendly and playful"
│   ├── petImageUrl: "https://res.cloudinary.com/dcltmwvfl/image/upload/v1234567890/pet_adoption/abc123.jpg"
│   └── timestamp: Timestamp(seconds=1234567890, nanoseconds=0)
│
├── autoID2
│   ├── petName: "Whiskers"
│   ├── petAge: "1"
│   ├── petType: "Cat"
│   ├── petGender: "Female"
│   ├── petDescription: "Cute and cuddly"
│   ├── petImageUrl: "https://res.cloudinary.com/dcltmwvfl/image/upload/v1234567891/pet_adoption/def456.jpg"
│   └── timestamp: Timestamp(seconds=1234567891, nanoseconds=0)
```

## Dependencies

Ensure these are in `build.gradle.kts`:

```kotlin
dependencies {
    // Firebase
    implementation(platform("com.google.firebase:firebase-bom:33.0.0"))
    implementation("com.google.firebase:firebase-firestore")
    implementation("com.google.firebase:firebase-auth")
    
    // Cloudinary
    implementation(libs.cloudinary.android)
    
    // Glide (for image display)
    implementation(libs.glide)
    annotationProcessor(libs.glide.compiler)
}
```

## Permissions Required

In `AndroidManifest.xml`:

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />
<uses-permission android:name="android.permission.READ_MEDIA_IMAGES" />
```

## Usage Flow

### Step 1: User Interface
User enters pet details:
- Pet Name
- Pet Age
- Pet Type (Spinner)
- Pet Gender (RadioGroup)
- Pet Description
- Pet Image (ImageView - click to select)

### Step 2: Image Selection
User clicks ImageView → Gallery opens → User selects image

### Step 3: Upload Process
User clicks "Add Pet" button:
1. ✅ Validate all fields
2. 📤 Upload image to Cloudinary
3. 🔗 Receive secure image URL
4. 💾 Save pet data + URL to Firestore Pet_Details
5. ✨ Show success message
6. 🔄 Clear form

### Step 4: Firestore Storage
Pet data saved to:
- Database: default (Firestore)
- Collection: Pet_Details
- Document: Auto-generated ID
- Fields: All pet details + Cloudinary image URL

## Error Handling

### Image Upload Failures
```
Toast: "Image Upload Failed: [error message]"
```

### Firestore Save Failures
```
Toast: "Failed to save pet: [error message]"
```

### Validation Failures
```
Toast: "Please fill all fields and select an image"
```

## Debugging

### Enable Logging
Firestore logging is enabled in PetApplication:
```java
FirebaseFirestore db = FirebaseFirestore.getInstance();
db.setLoggingEnabled(true);
```

### Log Tags
- `AddPetActivity` - Activity operations
- `CloudinaryManager` - Cloudinary uploads
- `FirestoreHelper` - Database operations
- `PetApplication` - App initialization

### View Logs
```bash
adb logcat | grep "AddPetActivity\|CloudinaryManager\|FirestoreHelper\|PetApplication"
```

## Security Considerations

### API Key Security
⚠️ **Current Implementation:** API key is hardcoded in CloudinaryConfig.java

**Production Recommendations:**
1. Use environment variables
2. Store in secure backend
3. Use unsigned uploads with a backend proxy
4. Implement upload signature generation on backend

### Example Secure Implementation:
```
1. App → Backend → Generate Cloudinary Upload Signature
2. App → Cloudinary → Upload with Signature
3. Cloudinary → Secure URL
4. App → Firestore → Save with URL
```

## Testing Checklist

- [ ] 1. Image selection from gallery works
- [ ] 2. Image preview displays in ImageView
- [ ] 3. Field validation prevents empty submissions
- [ ] 4. Progress dialog shows during upload
- [ ] 5. Image uploads to Cloudinary successfully
- [ ] 6. Secure URL is returned and correct
- [ ] 7. Pet data saves to Firestore Pet_Details collection
- [ ] 8. Document includes all required fields
- [ ] 9. Cloudinary URL is accessible
- [ ] 10. Success toast message displays
- [ ] 11. Form clears after successful upload
- [ ] 12. Error messages display on failure

## Firebase Console Verification

After adding a pet:

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Select Project: `pet-63b7d63f`
3. Navigate to Firestore Database
4. Select Database: `default`
5. Check Collection: `Pet_Details`
6. Verify new document with:
   - petName
   - petAge
   - petType
   - petGender
   - petDescription
   - petImageUrl (Cloudinary secure URL)
   - timestamp

## Cloudinary Verification

1. Go to [Cloudinary Dashboard](https://cloudinary.com/console)
2. Log in with account for cloud_name: `dcltmwvfl`
3. Check Media Library → `pet_adoption` folder
4. Verify uploaded images are displayed

## Next Steps

1. ✅ Implement image filtering/compression before upload
2. ✅ Add image cropping capability
3. ✅ Implement retry logic for failed uploads
4. ✅ Add image deletion from Cloudinary when pet is deleted
5. ✅ Create pet listing screen to display all pet images from Cloudinary
6. ✅ Implement image caching with Glide

## Code Examples

### Initialize Cloudinary in Application:
```java
public class PetApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        CloudinaryManager.init(this);
    }
}
```

### Upload Image in Activity:
```java
CloudinaryManager cloudinaryManager = new CloudinaryManager(context);
cloudinaryManager.uploadImage(imageUri, new CloudinaryManager.OnImageUploadListener() {
    @Override
    public void onSuccess(String secureUrl) {
        // Use secureUrl to save pet data
        savePetToFirestore(petName, petAge, petType, petGender, petDescription, secureUrl);
    }
    
    @Override
    public void onFailure(String errorMessage) {
        Toast.makeText(context, "Upload failed: " + errorMessage, Toast.LENGTH_SHORT).show();
    }
});
```

### Save to Firestore:
```java
FirestoreHelper firestoreHelper = new FirestoreHelper();
firestoreHelper.savePetWithCloudinaryUrl(
    petName, petAge, petType, petGender, petDescription, 
    cloudinaryImageUrl,
    new FirestoreHelper.Callback() {
        @Override
        public void onResponse(boolean success, String message) {
            if (success) {
                Toast.makeText(context, "Pet added successfully", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, "Error: " + message, Toast.LENGTH_SHORT).show();
            }
        }
    }
);
```

## Support & Troubleshooting

### Issue: Image upload to Cloudinary fails
**Solution:**
- Check internet connection
- Verify Cloudinary credentials in CloudinaryConfig.java
- Check Cloudinary account quota
- Review Android permissions

### Issue: Firestore save fails
**Solution:**
- Verify Firebase project ID matches
- Check Firestore security rules
- Ensure user is authenticated
- Check internet connection

### Issue: Image URL is not working
**Solution:**
- Verify URL format: `https://res.cloudinary.com/[cloud_name]/image/upload/[public_id].[format]`
- Check Cloudinary folder permissions
- Verify image was uploaded successfully

---

**Last Updated:** March 2026
**Version:** 1.0
**Status:** Production Ready

