# Code Examples & Usage Guide

## 1. Initialize Cloudinary (Application Class)

### In PetApplication.java onCreate():
```java
@Override
public void onCreate() {
    super.onCreate();
    Log.d(TAG, "🚀 PetApplication onCreate called");

    try {
        // Initialize Firebase
        FirebaseApp.initializeApp(this);
        Log.d(TAG, "✅ Firebase initialized successfully");

        // Initialize Firestore
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.setLoggingEnabled(true);
        Log.d(TAG, "✅ Firestore initialized successfully");

        // Initialize Firebase Authentication
        FirebaseAuth auth = FirebaseAuth.getInstance();
        Log.d(TAG, "✅ Firebase Authentication initialized successfully");

        // Initialize Cloudinary for image uploads
        CloudinaryManager.init(this);
        Log.d(TAG, "✅ Cloudinary initialized successfully");

        // Test Firestore connection
        testFirestoreConnection();

    } catch (Exception e) {
        Log.e(TAG, "❌ Firebase/Cloudinary initialization failed: " + e.getMessage(), e);
    }
}
```

## 2. Upload Image to Cloudinary

### Using CloudinaryManager:
```java
// Create instance
CloudinaryManager cloudinaryManager = new CloudinaryManager(this);

// Upload image
cloudinaryManager.uploadImage(imageUri, new CloudinaryManager.OnImageUploadListener() {
    @Override
    public void onSuccess(String secureUrl) {
        Log.d(TAG, "Image uploaded successfully!");
        Log.d(TAG, "Secure URL: " + secureUrl);
        
        // Now save to Firestore with this URL
        savePetToFirestore(petName, petAge, petType, petGender, petDescription, secureUrl);
    }

    @Override
    public void onFailure(String errorMessage) {
        Log.e(TAG, "Upload failed: " + errorMessage);
        Toast.makeText(AddPetActivity.this, "Image Upload Failed", Toast.LENGTH_LONG).show();
        progressDialog.dismiss();
    }
});
```

## 3. Save Pet Data to Firestore

### Using FirestoreHelper:
```java
// Create Firestore helper
FirestoreHelper firestoreHelper = new FirestoreHelper();

// Save pet with Cloudinary URL
firestoreHelper.savePetWithCloudinaryUrl(
    petName,           // "Tommy"
    petAge,            // "2"
    petType,           // "Dog"
    petGender,         // "Male"
    petDescription,    // "Friendly and playful"
    cloudinaryImageUrl, // "https://res.cloudinary.com/..."
    new FirestoreHelper.Callback() {
        @Override
        public void onResponse(boolean success, String message) {
            Log.d(TAG, "Firestore callback: success=" + success + ", message=" + message);
            
            if (success) {
                Log.d(TAG, "Pet saved successfully!");
                Toast.makeText(AddPetActivity.this, "Pet added successfully", Toast.LENGTH_SHORT).show();
                progressDialog.dismiss();
                
                // Clear form or navigate
                clearForm();
                navigateToNextScreen();
            } else {
                Log.e(TAG, "Failed to save pet: " + message);
                Toast.makeText(AddPetActivity.this, "Failed to save pet", Toast.LENGTH_LONG).show();
                progressDialog.dismiss();
            }
        }
    }
);
```

## 4. Complete Pet Addition Flow

### Full method from AddPetActivity:
```java
private void validateAndUploadPet() {
    Log.d(TAG, "Starting pet validation");

    // Get all values from UI
    String petName = etPetName.getText().toString().trim();
    String petAge = etPetAge.getText().toString().trim();
    String petType = spinnerPetType.getSelectedItem().toString();
    int selectedGenderId = rgPetGender.getCheckedRadioButtonId();
    String petGender = selectedGenderId != -1 ? 
        ((RadioButton) findViewById(selectedGenderId)).getText().toString() : "";
    String petDescription = etPetDescription.getText().toString().trim();

    // Validate all fields
    if (petName.isEmpty()) {
        Toast.makeText(this, "Please enter pet name", Toast.LENGTH_SHORT).show();
        etPetName.requestFocus();
        return;
    }

    if (petAge.isEmpty()) {
        Toast.makeText(this, "Please enter pet age", Toast.LENGTH_SHORT).show();
        etPetAge.requestFocus();
        return;
    }

    if (petType.isEmpty()) {
        Toast.makeText(this, "Please select pet type", Toast.LENGTH_SHORT).show();
        return;
    }

    if (petGender.isEmpty()) {
        Toast.makeText(this, "Please select pet gender", Toast.LENGTH_SHORT).show();
        return;
    }

    if (petDescription.isEmpty()) {
        Toast.makeText(this, "Please enter pet description", Toast.LENGTH_SHORT).show();
        etPetDescription.requestFocus();
        return;
    }

    if (imageUri == null) {
        Toast.makeText(this, "Please select a pet image", Toast.LENGTH_SHORT).show();
        return;
    }

    Log.d(TAG, "Validation passed. Starting image upload to Cloudinary");

    // All fields validated, start upload process
    uploadPetImageToCloudinary(petName, petAge, petType, petGender, petDescription);
}

private void uploadPetImageToCloudinary(String petName, String petAge, String petType, 
                                       String petGender, String petDescription) {
    // Show progress dialog
    progressDialog.setMessage("Uploading image to Cloudinary...");
    progressDialog.show();

    Log.d(TAG, "Uploading image to Cloudinary for: " + petName);

    // Upload image using CloudinaryManager
    cloudinaryManager.uploadImage(imageUri, new CloudinaryManager.OnImageUploadListener() {
        @Override
        public void onSuccess(String secureUrl) {
            Log.d(TAG, "Cloudinary upload successful! URL: " + secureUrl);
            
            // Image uploaded successfully, now save to Firestore
            savePetToFirestore(petName, petAge, petType, petGender, petDescription, secureUrl);
        }

        @Override
        public void onFailure(String errorMessage) {
            Log.e(TAG, "Cloudinary upload failed: " + errorMessage);
            
            progressDialog.dismiss();
            Toast.makeText(AddPetActivity.this, "Image Upload Failed: " + errorMessage, 
                Toast.LENGTH_LONG).show();
        }
    });
}

private void savePetToFirestore(String petName, String petAge, String petType, 
                               String petGender, String petDescription, String petImageUrl) {
    Log.d(TAG, "Saving pet to Firestore with Cloudinary URL");
    
    progressDialog.setMessage("Saving pet to database...");

    // Use FirestoreHelper to save pet with Cloudinary URL
    firestoreHelper.savePetWithCloudinaryUrl(petName, petAge, petType, petGender, 
        petDescription, petImageUrl, new FirestoreHelper.Callback() {
        @Override
        public void onResponse(boolean success, String message) {
            Log.d(TAG, "Firestore callback: success=" + success + ", message=" + message);
            
            progressDialog.dismiss();

            if (success) {
                Log.d(TAG, "Pet saved successfully!");
                Toast.makeText(AddPetActivity.this, "Pet added successfully", 
                    Toast.LENGTH_SHORT).show();

                // Clear form
                clearForm();

                // Navigate to next screen
                navigateToNextScreen();
            } else {
                Log.e(TAG, "Failed to save pet: " + message);
                Toast.makeText(AddPetActivity.this, "Failed to save pet: " + message, 
                    Toast.LENGTH_LONG).show();
            }
        }
    });
}
```

## 5. Image Gallery Selection

### Open Gallery Intent:
```java
private void openImageGallery() {
    Intent intent = new Intent();
    intent.setType("image/*");
    intent.setAction(Intent.ACTION_GET_CONTENT);
    startActivityForResult(Intent.createChooser(intent, "Select Pet Image"), PICK_IMAGE_REQUEST);
    Log.d(TAG, "Gallery intent started");
}

@Override
protected void onActivityResult(int requestCode, int resultCode, Intent data) {
    super.onActivityResult(requestCode, resultCode, data);
    
    if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
        imageUri = data.getData();
        ivPetImage.setImageURI(imageUri);
        Log.d(TAG, "Image selected: " + imageUri.toString());
        Toast.makeText(this, "Image selected", Toast.LENGTH_SHORT).show();
    }
}
```

## 6. Working with PetModel

### Create Pet Object:
```java
// Create pet model
PetModel pet = new PetModel(
    "Tommy",                                          // petName
    "2",                                              // petAge
    "Dog",                                            // petType
    "Male",                                           // gender
    "Friendly and playful",                           // description
    "https://res.cloudinary.com/.../tommy.jpg"      // imageUrl
);

// Convert to HashMap for Firestore
Map<String, Object> petMap = new HashMap<>();
petMap.put("petName", pet.getPetName());
petMap.put("petAge", pet.getPetAge());
petMap.put("petType", pet.getPetType());
petMap.put("petGender", pet.getGender());
petMap.put("petDescription", pet.getDescription());
petMap.put("petImageUrl", pet.getImageUrl());
petMap.put("timestamp", FieldValue.serverTimestamp());

// Save to Firestore
FirebaseFirestore.getInstance().collection("Pet_Details")
    .add(petMap)
    .addOnSuccessListener(...)
    .addOnFailureListener(...);
```

## 7. Retrieve Pet from Firestore

### Query Pet_Details collection:
```java
FirebaseFirestore.getInstance().collection("Pet_Details")
    .get()
    .addOnSuccessListener(queryDocumentSnapshots -> {
        List<PetModel> pets = new ArrayList<>();
        
        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
            PetModel pet = document.toObject(PetModel.class);
            pets.add(pet);
            
            Log.d(TAG, "Pet: " + pet.getPetName());
            Log.d(TAG, "Image URL: " + pet.getImageUrl());
        }
    })
    .addOnFailureListener(e -> {
        Log.e(TAG, "Error getting pets: " + e.getMessage());
    });
```

## 8. Display Pet Image with Glide

### Display Cloudinary URL:
```java
// Add to build.gradle.kts:
// implementation(libs.glide)
// annotationProcessor(libs.glide.compiler)

// In Activity/Fragment:
Glide.with(context)
    .load(petImageUrl)  // Cloudinary URL
    .diskCacheStrategy(DiskCacheStrategy.ALL)
    .placeholder(R.drawable.ic_loading)
    .error(R.drawable.ic_error)
    .into(imageView);
```

## 9. Error Handling Examples

### Handle Cloudinary Upload Failure:
```java
cloudinaryManager.uploadImage(imageUri, new CloudinaryManager.OnImageUploadListener() {
    @Override
    public void onSuccess(String secureUrl) {
        // Success handling
    }

    @Override
    public void onFailure(String errorMessage) {
        progressDialog.dismiss();
        
        if (errorMessage.contains("network")) {
            Toast.makeText(context, "Network error. Check internet connection", Toast.LENGTH_LONG).show();
        } else if (errorMessage.contains("unauthorized")) {
            Toast.makeText(context, "Cloudinary authorization failed", Toast.LENGTH_LONG).show();
        } else if (errorMessage.contains("size")) {
            Toast.makeText(context, "Image too large. Choose smaller image", Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(context, "Upload failed: " + errorMessage, Toast.LENGTH_LONG).show();
        }
        
        Log.e(TAG, "Upload error: " + errorMessage);
    }
});
```

### Handle Firestore Save Failure:
```java
firestoreHelper.savePetWithCloudinaryUrl(
    petName, petAge, petType, petGender, petDescription, cloudinaryUrl,
    new FirestoreHelper.Callback() {
        @Override
        public void onResponse(boolean success, String message) {
            progressDialog.dismiss();
            
            if (success) {
                Toast.makeText(context, "Pet added successfully", Toast.LENGTH_SHORT).show();
            } else {
                if (message.contains("permission")) {
                    Toast.makeText(context, "Permission denied. Check Firestore rules", Toast.LENGTH_LONG).show();
                } else if (message.contains("network")) {
                    Toast.makeText(context, "Network error. Check internet connection", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(context, "Error: " + message, Toast.LENGTH_LONG).show();
                }
                
                Log.e(TAG, "Firestore error: " + message);
            }
        }
    }
);
```

## 10. Logging Examples

### Add Logging Throughout:
```java
// In CloudinaryManager
Log.d(TAG, "Cloudinary initialized successfully");
Log.d(TAG, "Starting image upload to Cloudinary: " + imageUri.toString());
Log.d(TAG, "Upload progress: " + progress + "%");
Log.d(TAG, "Upload successful! URL: " + secureUrl);
Log.e(TAG, "Upload failed: " + errorMsg);

// In AddPetActivity
Log.d(TAG, "AddPetActivity created");
Log.d(TAG, "Image selection clicked");
Log.d(TAG, "Validation passed");
Log.d(TAG, "Pet saved successfully!");

// In FirestoreHelper
Log.d(TAG, "Pet saved with ID: " + documentReference.getId());
Log.e(TAG, "Error saving pet: " + e.getMessage());
```

### View Logs:
```bash
# Terminal
adb logcat | grep "AddPetActivity\|CloudinaryManager\|FirestoreHelper"

# Logcat filter
Filter: AddPetActivity OR CloudinaryManager OR FirestoreHelper
```

## 11. Configuration Verification

### Check Cloudinary Configuration:
```java
// In PetApplication or Activity
if (CloudinaryManager.isInitialized()) {
    Log.d(TAG, "✅ Cloudinary is initialized");
} else {
    Log.e(TAG, "❌ Cloudinary is NOT initialized");
}

// Check Firebase
FirebaseFirestore db = FirebaseFirestore.getInstance();
Log.d(TAG, "✅ Firestore instance: " + db);

// Check FirebaseAuth
FirebaseAuth auth = FirebaseAuth.getInstance();
Log.d(TAG, "✅ FirebaseAuth instance: " + auth);
```

## 12. Testing Checklist Code

### Unit Test Example:
```java
@RunWith(AndroidJUnit4.class)
public class PetUploadTest {
    
    private CloudinaryManager cloudinaryManager;
    private FirestoreHelper firestoreHelper;
    
    @Before
    public void setUp() {
        cloudinaryManager = new CloudinaryManager(InstrumentationRegistry.getInstrumentation().getTargetContext());
        firestoreHelper = new FirestoreHelper();
    }
    
    @Test
    public void testImageUpload() {
        // Test image upload to Cloudinary
        Uri testImageUri = Uri.parse("content://media/external/images/media/123");
        
        cloudinaryManager.uploadImage(testImageUri, new CloudinaryManager.OnImageUploadListener() {
            @Override
            public void onSuccess(String secureUrl) {
                assertNotNull(secureUrl);
                assertTrue(secureUrl.contains("https://res.cloudinary.com"));
            }
            
            @Override
            public void onFailure(String errorMessage) {
                fail("Upload failed: " + errorMessage);
            }
        });
    }
    
    @Test
    public void testFirestoreSave() {
        // Test pet save to Firestore
        firestoreHelper.savePetWithCloudinaryUrl(
            "TestPet", "2", "Dog", "Male", "Test pet",
            "https://res.cloudinary.com/dcltmwvfl/image/upload/test.jpg",
            new FirestoreHelper.Callback() {
                @Override
                public void onResponse(boolean success, String message) {
                    assertTrue(success);
                }
            }
        );
    }
}
```

## Quick Reference: Method Signatures

### CloudinaryManager
```java
public static void init(Context context)
public void uploadImage(Uri imageUri, OnImageUploadListener listener)
public void uploadImageFromFile(String filePath, OnImageUploadListener listener)
public static boolean isInitialized()
public static String buildSecureUrl(String publicId, String format)
```

### FirestoreHelper
```java
public void savePetWithCloudinaryUrl(String petName, String petAge, String petType, 
                                     String petGender, String petDescription, 
                                     String petImageUrl, Callback callback)

public void savePetWithIdToCollection(String documentId, String petName, String petAge, 
                                      String petType, String petGender, String petDescription, 
                                      String petImageUrl, Callback callback)
```

### AddPetActivity
```java
private void initializeUI()
private void initializeManagers()
private void setupListeners()
private void configureSpinner()
private void openImageGallery()
private void validateAndUploadPet()
private void uploadPetImageToCloudinary(...)
private void savePetToFirestore(...)
private void clearForm()
private void navigateToNextScreen()
```

---
**Version:** 1.0
**Status:** Complete and Ready
**Last Updated:** March 2026

