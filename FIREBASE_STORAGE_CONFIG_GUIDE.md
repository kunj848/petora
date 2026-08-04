# 🔥 Firebase Storage Rules Configuration

## Required Storage Rules

To allow pets images to load properly, ensure your Firebase Storage rules are configured correctly.

### ✅ Recommended Rules

Replace the rules in Firebase Console → Storage → Rules with:

```
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    // Allow all authenticated users to read images
    match /{allPaths=**} {
      allow read: if request.auth != null;
      allow write: if request.auth != null;
    }
  }
}
```

### 📋 Steps to Configure

1. **Open Firebase Console**
   - Go to: https://console.firebase.google.com
   - Select your project

2. **Navigate to Storage**
   - Click "Storage" in left sidebar
   - Click "Rules" tab

3. **Replace Rules**
   - Clear existing rules
   - Paste the recommended rules above
   - Click "Publish"

4. **Verify**
   - Status should show: ✅ "Rules are working as expected"

---

## Firestore Structure Verification

### ✅ Expected Pets Collection Structure

```
Firestore Database
└── Pets (Collection)
    ├── doc_id_1 (Document)
    │   ├── name: "Rocky" (String)
    │   ├── breed: "German Shepherd" (String)
    │   ├── age: "2 Years" (String)
    │   ├── imageUrl: "https://firebasestorage.googleapis.com/..." (String)
    │   └── timestamp: 1712188800000 (Timestamp/Number)
    │
    ├── doc_id_2 (Document)
    │   ├── name: "Buddy"
    │   ├── breed: "Golden Retriever"
    │   ├── age: "1 Year"
    │   ├── imageUrl: "https://firebasestorage.googleapis.com/..."
    │   └── timestamp: 1712188900000
    │
    └── ... (more documents)
```

### How to Check

1. **Open Firebase Console**
   - Go to: https://console.firebase.google.com
   - Select your project

2. **Navigate to Firestore**
   - Click "Firestore Database" in left sidebar

3. **Verify Collection**
   - You should see `Pets` collection
   - Expand it to see documents
   - Each document should have `imageUrl` field

4. **Copy & Test URL**
   - Click on document
   - Find `imageUrl` field
   - Copy the URL value
   - Paste in browser to verify it's accessible

---

## Image URL Format

Firebase Storage URLs follow this pattern:

```
https://firebasestorage.googleapis.com/v0/b/{PROJECT_ID}.appspot.com/o/{PATH}?alt=media&token={TOKEN}
```

### Example:
```
https://firebasestorage.googleapis.com/v0/b/pet-adoption-app.appspot.com/o/pets%2Frocky_001.jpg?alt=media&token=abc123xyz789
```

---

## Uploading Images to Firebase Storage

If you need to upload pet images programmatically:

### Code Example:

```java
// Upload image to Firebase Storage
private void uploadPetImage(Uri imageUri, String petId) {
    FirebaseStorage storage = FirebaseStorage.getInstance();
    StorageReference storageRef = storage.getReference().child("pets/" + petId + ".jpg");
    
    storageRef.putFile(imageUri)
        .addOnSuccessListener(taskSnapshot -> {
            // Get download URL
            storageRef.getDownloadUrl()
                .addOnSuccessListener(uri -> {
                    String imageUrl = uri.toString();
                    
                    // Save imageUrl to Firestore
                    saveImageUrlToFirestore(petId, imageUrl);
                });
        })
        .addOnFailureListener(e -> {
            Log.e("FirebaseStorage", "Upload failed", e);
        });
}

private void saveImageUrlToFirestore(String petId, String imageUrl) {
    FirebaseFirestore db = FirebaseFirestore.getInstance();
    db.collection("Pets").document(petId)
        .update("imageUrl", imageUrl)
        .addOnSuccessListener(aVoid -> {
            Log.d("Firestore", "Image URL saved successfully");
        })
        .addOnFailureListener(e -> {
            Log.e("Firestore", "Failed to save image URL", e);
        });
}
```

---

## Debugging Storage Issues

### 1. **Check Firestore Document**

```bash
# In Firebase Console Firestore:
1. Click Pets collection
2. Click a document
3. Look for "imageUrl" field
4. Copy the URL value
```

### 2. **Test URL in Browser**

- Paste the URL in your browser address bar
- If image downloads/displays → Firebase rules are correct
- If 403 Forbidden → Check Firebase Storage rules
- If 404 Not Found → Image file doesn't exist in Storage

### 3. **Check Logcat**

```
# In Android Studio:
1. Open Logcat
2. Filter: AdminHomeFragment
3. Look for: "Loading image for pet: ..."
4. Verify URL is correct and accessible
```

### 4. **Enable Firebase Storage Logs**

```java
// In your Activity/Fragment:
FirebaseStorage.getInstance().setMaxDownloadRetryTimeMillis(600000);

// For detailed logging:
Log.d("FirebaseStorage", "URL: " + imageUrl);
```

---

## Common Issues & Solutions

### Issue: "403 Forbidden" Error

**Cause:** Firebase Storage rules don't allow read access

**Solution:**
```json
// Update your Storage rules:
match /{allPaths=**} {
  allow read: if request.auth != null;  // ← Add this line
  allow write: if request.auth != null;
}
```

### Issue: "404 Not Found" Error

**Cause:** Image file doesn't exist in Firebase Storage

**Solution:**
1. Verify image file path in Storage console
2. Check if `imageUrl` in Firestore matches actual storage path
3. Re-upload the image with correct path

### Issue: Images Load Sometimes, Not Always

**Cause:** Network connectivity or Glide cache issues

**Solution:**
```java
// Clear Glide cache periodically:
Glide.get(context).clearMemory();  // Clear memory cache
```

---

## Testing Checklist

- [ ] Firebase Storage rules allow read access
- [ ] Firestore Pets collection exists
- [ ] Each pet document has `imageUrl` field
- [ ] URLs are valid and accessible from browser
- [ ] Internet permission enabled in AndroidManifest.xml
- [ ] Glide dependency installed (4.16.0)
- [ ] App can connect to Firebase (check internet connection)

---

## Reference Links

- **Firebase Storage Console:** https://console.firebase.google.com/u/0/project/_/storage
- **Firestore Console:** https://console.firebase.google.com/u/0/project/_/firestore
- **Glide Library:** https://github.com/bumptech/glide
- **Firebase Storage Documentation:** https://firebase.google.com/docs/storage

---

Last Updated: April 3, 2026

