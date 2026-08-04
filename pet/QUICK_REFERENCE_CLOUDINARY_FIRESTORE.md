# Quick Reference - Cloudinary + Firestore Integration

## 🚀 Quick Start Guide

### Essential Files Location
```
app/src/main/
├── java/com/example/pet/
│   ├── AddPetActivity.java ..................... Main Activity
│   ├── config/CloudinaryManager.java ........... Image Upload Manager
│   ├── models/PetModel.java ................... Data Model
│   └── database/FirestoreHelper.java .......... Database Helper
└── res/layout/
    └── activity_add_pet.xml ................... UI Layout
```

### Key Configuration Values

| Property | Value |
|----------|-------|
| **Cloudinary Cloud Name** | `dcltmwvfl` |
| **Cloudinary API Key** | `141713565692961` |
| **Firebase Project ID** | `pet-63b7d63f` |
| **Firebase Database** | Default |
| **Firestore Collection** | `Pet_Details` |
| **Upload Folder** | `pet_uploads` |

## 🔧 Code Snippets

### Initialize Cloudinary
```java
// In AddPetActivity.onCreate()
CloudinaryManager.init(this);
cloudinaryManager = CloudinaryManager.getInstance();
```

### Upload Image to Cloudinary
```java
cloudinaryManager.uploadImage(
    imageUri,
    "pet_" + System.currentTimeMillis(),
    uploadCallback,
    errorCallback
);
```

### Save Pet to Firestore
```java
Map<String, Object> petData = new HashMap<>();
petData.put("petName", petName);
petData.put("petAge", petAge);
petData.put("petType", petType);
petData.put("petGender", petGender);
petData.put("petDescription", petDescription);
petData.put("petImageUrl", imageUrl);
petData.put("timestamp", new Date());

db.collection("Pet_Details")
    .add(petData)
    .addOnSuccessListener(documentReference -> {
        Toast.makeText(context, "Pet added successfully", Toast.LENGTH_SHORT).show();
    })
    .addOnFailureListener(e -> {
        Toast.makeText(context, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
    });
```

## 📋 User Workflow

```
1. User opens AddPetActivity
   ↓
2. User clicks "Select Pet Image"
   ↓
3. Gallery opens → User selects image
   ↓
4. Image preview appears in ImageView
   ↓
5. User fills in pet details:
   - Pet Name (EditText)
   - Pet Age (EditText - numeric)
   - Pet Type (Spinner)
   - Pet Gender (RadioGroup)
   - Pet Description (EditText - multiline)
   ↓
6. User clicks "Add Pet"
   ↓
7. Validation checks all fields
   ↓
8. Progress dialog shows "Uploading pet image..."
   ↓
9. Image uploads to Cloudinary
   ↓
10. Secure URL received
    ↓
11. Progress dialog shows "Saving pet details..."
    ↓
12. Pet data + URL saved to Firestore Pet_Details
    ↓
13. Success toast: "Pet added successfully"
    ↓
14. Form clears for next entry
```

## 📊 Firebase Firestore Document Structure

```
Collection: Pet_Details
Document ID: Auto-generated (e.g., 7xY8Kz9...)

{
    petName: "Tommy",
    petAge: "2",
    petType: "Dog",
    petGender: "Male",
    petDescription: "Friendly and playful golden retriever",
    petImageUrl: "https://res.cloudinary.com/dcltmwvfl/image/upload/v123456789/pet_uploads/pet_1710417045000.jpg",
    timestamp: Timestamp(seconds=1710417045, nanoseconds=123000000)
}
```

## ✅ Validation Rules

| Field | Rule | Error Message |
|-------|------|---------------|
| Pet Name | Required, non-empty | "Please enter pet name" |
| Pet Age | Required, numeric | "Please enter pet age" |
| Pet Description | Required, non-empty | "Please enter pet description" |
| Pet Image | Required | "Please select a pet image" |
| Pet Type | Auto-selected (first item) | N/A |
| Pet Gender | Auto-selected (Male) | N/A |

## 🎯 Important Methods

### CloudinaryManager
```java
// Initialize (call once)
CloudinaryManager.init(Context context)

// Upload image
uploadImage(Uri imageUri, String fileName, UploadCallback callback, ErrorCallback errorCallback)

// Generate URL
generateSecureUrl(String publicId)

// Get cloud name
String cloudName = getCloudName()
```

### AddPetActivity
```java
// Select image from gallery
selectImageFromGallery()

// Validate all fields
validateFields() -> boolean

// Upload pet data
validateAndUploadPet()

// Clear form
clearForm()
```

## 🔗 API Response Format - Cloudinary

```json
{
    "public_id": "pet_uploads/pet_1710417045000",
    "format": "jpg",
    "version": 1710417045,
    "width": 1024,
    "height": 768,
    "bytes": 245632,
    "type": "upload",
    "url": "http://res.cloudinary.com/dcltmwvfl/image/upload/v1710417045/pet_uploads/pet_1710417045000.jpg",
    "secure_url": "https://res.cloudinary.com/dcltmwvfl/image/upload/v1710417045/pet_uploads/pet_1710417045000.jpg"
}
```

## 🧪 Testing Commands

### Check if Pet was added to Firestore
```javascript
// In Firebase Console Console tab
db.collection("Pet_Details").get().then(snapshot => {
    snapshot.forEach(doc => {
        console.log(doc.id, "=>", doc.data());
    });
});
```

### Verify Cloudinary Upload
1. Go to: https://cloudinary.com/console/c-1234567890123456/media_library
2. Navigate to: Media Library → pet_uploads folder
3. Verify image is present

## 🚨 Error Handling

### Common Error Cases
```java
// Case 1: Image not selected
if (imageUri == null) {
    showToast("Please select a pet image");
    return false;
}

// Case 2: Cloudinary upload failed
@Override
public void onError(String requestId, ErrorInfo error) {
    Log.e(TAG, "Upload error: " + error.getDescription());
    showToast("Image Upload Failed");
}

// Case 3: Firestore save failed
.addOnFailureListener(e -> {
    Log.e(TAG, "Error saving pet: " + e.getMessage());
    showToast("Failed to save pet details");
});
```

## 📱 Required Permissions (Already in AndroidManifest.xml)

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" android:maxSdkVersion="32" />
<uses-permission android:name="android.permission.READ_MEDIA_IMAGES" />
```

## 🔄 Complete Integration Checklist

- [x] CloudinaryManager.java - Image upload management
- [x] PetModel.java - Data model with all fields
- [x] FirestoreHelper.java - Firestore operations
- [x] AddPetActivity.java - Main activity with complete workflow
- [x] activity_add_pet.xml - Updated UI layout with all fields
- [x] build.gradle.kts - Added Cloudinary and image picker dependencies
- [x] edittext_border.xml - Custom drawable for EditText styling
- [x] AndroidManifest.xml - Contains AddPetActivity registration

## 📞 Support Information

**Cloudinary Credentials**:
- Cloud Name: dcltmwvfl
- API Key: 141713565692961
- Dashboard: https://cloudinary.com/console

**Firebase Project**:
- Project ID: pet-63b7d63f
- Database URL: https://console.firebase.google.com
- Collection: Pet_Details

## 🎓 Best Practices

1. **Always validate input before processing**
   ```java
   if (!validateFields()) return;
   ```

2. **Show progress indicators during long operations**
   ```java
   showProgressDialog("Uploading...");
   ```

3. **Handle errors gracefully**
   ```java
   .addOnFailureListener(e -> showToast(e.getMessage()));
   ```

4. **Log important events for debugging**
   ```java
   Log.d(TAG, "Pet upload completed: " + documentId);
   ```

5. **Clear sensitive data after operations**
   ```java
   clearForm(); // After successful submission
   ```

---

**Last Updated**: March 2024
**Version**: 1.0

