# Complete Code Reference & Method Documentation

## 📚 Class Hierarchy

```
AddPetActivity (Main Activity)
├── CloudinaryManager (Image Upload)
├── FirebaseFirestore (Database)
├── PetModel (Data Model)
└── UI Components (Views from Layout)
```

## 🔧 AddPetActivity - Complete Method Reference

### Class Declaration
```java
public class AddPetActivity extends AppCompatActivity
```

### Constants
```java
private static final String TAG = "AddPetActivity";
private static final int REQUEST_CODE_GALLERY = 1;
```

### Instance Variables

**UI Components**:
```java
private ImageView ivPetImage;                    // Pet image preview
private EditText etPetName;                      // Pet name input
private EditText etPetAge;                       // Pet age input
private EditText etPetDescription;               // Pet description input
private Spinner spinnerPetType;                  // Pet type selector
private RadioGroup rgPetGender;                  // Gender selector
private Button btnSelectImage;                   // Select image button
private Button btnAddPet;                        // Submit button
private ProgressDialog progressDialog;           // Loading indicator
```

**Data Variables**:
```java
private Uri imageUri;                           // Selected image URI
private String selectedGender = "Male";         // Default gender
```

**Firebase**:
```java
private FirebaseFirestore db;                   // Firestore instance
private CloudinaryManager cloudinaryManager;    // Cloudinary manager
```

### Lifecycle Methods

#### onCreate(Bundle savedInstanceState)
```java
@Override
protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_add_pet);
    
    // Initialize Cloudinary
    CloudinaryManager.init(this);
    cloudinaryManager = CloudinaryManager.getInstance();
    
    // Initialize Firebase
    db = FirebaseFirestore.getInstance();
    
    // Setup UI
    initializeViews();
    setupListeners();
    setupPetTypeSpinner();
    setupGenderRadioGroup();
}
```

**Purpose**: Initialize activity, set up Cloudinary, Firebase, UI components

#### onActivityResult(int requestCode, int resultCode, Intent data)
```java
@Override
protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
    super.onActivityResult(requestCode, resultCode, data);
    
    if (requestCode == REQUEST_CODE_GALLERY && resultCode == RESULT_OK && data != null) {
        imageUri = data.getData();
        if (imageUri != null) {
            ivPetImage.setImageURI(imageUri);
            Log.d(TAG, "Image selected: " + imageUri);
        }
    }
}
```

**Purpose**: Handle image selection from gallery

#### onDestroy()
```java
@Override
protected void onDestroy() {
    super.onDestroy();
    dismissProgressDialog();
}
```

**Purpose**: Clean up resources when activity is destroyed

### Initialization Methods

#### initializeViews()
```java
private void initializeViews() {
    ivPetImage = findViewById(R.id.petImage);
    etPetName = findViewById(R.id.etPetName);
    etPetAge = findViewById(R.id.etPetAge);
    etPetDescription = findViewById(R.id.etPetDescription);
    spinnerPetType = findViewById(R.id.spPetType);
    rgPetGender = findViewById(R.id.rgPetGender);
    btnSelectImage = findViewById(R.id.btnSelectImage);
    btnAddPet = findViewById(R.id.btnAddPet);
}
```

**Purpose**: Initialize all UI component references

#### setupListeners()
```java
private void setupListeners() {
    ivPetImage.setOnClickListener(v -> selectImageFromGallery());
    btnSelectImage.setOnClickListener(v -> selectImageFromGallery());
    btnAddPet.setOnClickListener(v -> validateAndUploadPet());
}
```

**Purpose**: Set up event listeners for buttons and views

#### setupPetTypeSpinner()
```java
private void setupPetTypeSpinner() {
    String[] petTypes = {"Dog", "Cat", "Bird", "Rabbit", "Hamster", "Other"};
    ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_dropdown_item, petTypes);
    spinnerPetType.setAdapter(adapter);
}
```

**Purpose**: Populate spinner with pet type options

#### setupGenderRadioGroup()
```java
private void setupGenderRadioGroup() {
    rgPetGender.setOnCheckedChangeListener((group, checkedId) -> {
        if (checkedId == R.id.rbMale) {
            selectedGender = "Male";
        } else if (checkedId == R.id.rbFemale) {
            selectedGender = "Female";
        }
    });
    selectedGender = "Male";
}
```

**Purpose**: Set up gender selection listener and default value

### Gallery Methods

#### selectImageFromGallery()
```java
private void selectImageFromGallery() {
    Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
    intent.setType("image/*");
    startActivityForResult(intent, REQUEST_CODE_GALLERY);
    Log.d(TAG, "Gallery opened for image selection");
}
```

**Purpose**: Open system gallery to select image

**Return**: None (result in onActivityResult)

### Validation Methods

#### validateFields() → boolean
```java
private boolean validateFields() {
    String petName = etPetName.getText().toString().trim();
    String petAge = etPetAge.getText().toString().trim();
    String petDescription = etPetDescription.getText().toString().trim();

    if (petName.isEmpty()) {
        showToast("Please enter pet name");
        return false;
    }
    if (petAge.isEmpty()) {
        showToast("Please enter pet age");
        return false;
    }
    if (petDescription.isEmpty()) {
        showToast("Please enter pet description");
        return false;
    }
    if (imageUri == null) {
        showToast("Please select a pet image");
        return false;
    }
    return true;
}
```

**Purpose**: Validate all required fields

**Parameters**: None

**Returns**: 
- `true` if all validations pass
- `false` if any validation fails

**Validations**:
- Pet name not empty
- Pet age not empty
- Pet description not empty
- Image selected (not null)

### Upload Methods

#### validateAndUploadPet()
```java
private void validateAndUploadPet() {
    if (!validateFields()) {
        return;
    }
    showProgressDialog("Uploading pet image...");
    uploadImageToCloudinary();
}
```

**Purpose**: Validate fields and start upload process

**Flow**:
1. Validate all fields
2. Show progress dialog
3. Start Cloudinary upload

#### uploadImageToCloudinary()
```java
private void uploadImageToCloudinary() {
    String fileName = "pet_" + System.currentTimeMillis();
    Log.d(TAG, "Starting Cloudinary upload: " + fileName);

    cloudinaryManager.uploadImage(
        imageUri,
        fileName,
        new UploadCallback() {
            @Override public void onStart(String requestId) { ... }
            @Override public void onProgress(String requestId, long bytes, long totalBytes) { ... }
            @Override public void onSuccess(String requestId, Map resultData) { ... }
            @Override public void onError(String requestId, ErrorInfo error) { ... }
            @Override public void onReschedule(String requestId, ErrorInfo error) { ... }
        },
        error -> {
            Log.e(TAG, "Upload error: " + error);
            dismissProgressDialog();
            showToast("Image Upload Failed");
        }
    );
}
```

**Purpose**: Upload image to Cloudinary

**Callbacks**:
- `onStart()`: Log upload start
- `onProgress()`: Log progress percentage
- `onSuccess()`: Handle successful upload
- `onError()`: Handle upload error
- `onReschedule()`: Log rescheduling
- Error callback: Handle generic errors

#### handleUploadSuccess(Map resultData)
```java
private void handleUploadSuccess(Map resultData) {
    try {
        String publicId = (String) resultData.get("public_id");
        String format = (String) resultData.get("format");
        Object version = resultData.get("version");

        String secureUrl = String.format(
            "https://res.cloudinary.com/%s/image/upload/v%s/%s.%s",
            cloudinaryManager.getCloudName(),
            version,
            publicId,
            format
        );

        Log.d(TAG, "Secure URL generated: " + secureUrl);
        savePetToFirestore(secureUrl);
    } catch (Exception e) {
        Log.e(TAG, "Error processing upload response: " + e.getMessage(), e);
        dismissProgressDialog();
        showToast("Error processing image upload");
    }
}
```

**Purpose**: Extract image URL from Cloudinary response and save to Firestore

**Parameters**:
- `resultData`: Map containing upload response

**URL Format**: 
```
https://res.cloudinary.com/{cloudName}/image/upload/v{version}/{publicId}.{format}
```

### Firestore Methods

#### savePetToFirestore(String imageUrl)
```java
private void savePetToFirestore(String imageUrl) {
    try {
        updateProgressDialog("Saving pet details...");

        String petName = etPetName.getText().toString().trim();
        String petAge = etPetAge.getText().toString().trim();
        String petType = spinnerPetType.getSelectedItem().toString();
        String petDescription = etPetDescription.getText().toString().trim();

        Map<String, Object> petData = new HashMap<>();
        petData.put("petName", petName);
        petData.put("petAge", petAge);
        petData.put("petType", petType);
        petData.put("petGender", selectedGender);
        petData.put("petDescription", petDescription);
        petData.put("petImageUrl", imageUrl);
        petData.put("timestamp", new Date());

        db.collection("Pet_Details")
            .add(petData)
            .addOnSuccessListener(documentReference -> {
                Log.d(TAG, "Pet saved successfully! Document ID: " + documentReference.getId());
                dismissProgressDialog();
                showToast("Pet added successfully");
                clearForm();
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error saving pet: " + e.getMessage(), e);
                dismissProgressDialog();
                showToast("Failed to save pet details: " + e.getMessage());
            });
    } catch (Exception e) {
        Log.e(TAG, "Exception in savePetToFirestore: " + e.getMessage(), e);
        dismissProgressDialog();
        showToast("Error saving pet data");
    }
}
```

**Purpose**: Save pet data with Cloudinary image URL to Firestore

**Parameters**:
- `imageUrl`: Secure HTTPS URL from Cloudinary

**Database Collection**: `Pet_Details`

**Fields Stored**:
- `petName`: String
- `petAge`: String
- `petType`: String
- `petGender`: String
- `petDescription`: String
- `petImageUrl`: String (HTTPS)
- `timestamp`: Date (server-side)

### Utility Methods

#### clearForm()
```java
private void clearForm() {
    etPetName.setText("");
    etPetAge.setText("");
    etPetDescription.setText("");
    spinnerPetType.setSelection(0);
    rgPetGender.check(R.id.rbMale);
    ivPetImage.setImageResource(android.R.drawable.ic_menu_gallery);
    imageUri = null;
}
```

**Purpose**: Reset form to initial state

#### showProgressDialog(String message)
```java
private void showProgressDialog(String message) {
    progressDialog = new ProgressDialog(this);
    progressDialog.setMessage(message);
    progressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
    progressDialog.setCancelable(false);
    progressDialog.show();
}
```

**Purpose**: Show loading progress dialog

**Parameters**:
- `message`: Dialog message text

#### updateProgressDialog(String message)
```java
private void updateProgressDialog(String message) {
    if (progressDialog != null && progressDialog.isShowing()) {
        progressDialog.setMessage(message);
    }
}
```

**Purpose**: Update progress dialog message

**Parameters**:
- `message`: New message text

#### dismissProgressDialog()
```java
private void dismissProgressDialog() {
    if (progressDialog != null && progressDialog.isShowing()) {
        progressDialog.dismiss();
    }
}
```

**Purpose**: Hide and dismiss progress dialog

#### showToast(String message)
```java
private void showToast(String message) {
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
}
```

**Purpose**: Show short toast message

**Parameters**:
- `message`: Toast message text

## 🔗 CloudinaryManager Interface

### Key Methods

#### init(Context context)
```java
public static void init(Context context)
```

**Purpose**: Initialize Cloudinary (call once in onCreate)

#### getInstance()
```java
public static synchronized CloudinaryManager getInstance()
```

**Purpose**: Get singleton instance

#### uploadImage(Uri, String, UploadCallback, ErrorCallback)
```java
public void uploadImage(Uri imageUri, String fileName, 
                       UploadCallback uploadCallback, 
                       ErrorCallback errorCallback)
```

**Purpose**: Upload image to Cloudinary

#### generateSecureUrl(String publicId)
```java
public String generateSecureUrl(String publicId)
```

**Purpose**: Generate HTTPS URL

#### getCloudName()
```java
public String getCloudName()
```

**Purpose**: Get cloud name (dcltmwvfl)

## 📦 FirebaseFirestore Methods

### Collection: Pet_Details

#### Add Document (Auto ID)
```java
db.collection("Pet_Details").add(petData)
```

**Returns**: DocumentReference with auto-generated ID

#### Document Structure
```json
{
    "petName": "Tommy",
    "petAge": "2",
    "petType": "Dog",
    "petGender": "Male",
    "petDescription": "Friendly dog",
    "petImageUrl": "https://res.cloudinary.com/...",
    "timestamp": {seconds: 1710417045, nanoseconds: 123000000}
}
```

## 🎯 Data Flow Diagram

```
User Input
    ↓
validateFields()
    ↓ (valid)
showProgressDialog("Uploading pet image...")
    ↓
uploadImageToCloudinary()
    ├─ Upload to Cloudinary
    ├─ Receive response
    └─> onSuccess()
        ↓
        handleUploadSuccess()
        ├─ Extract publicId, format, version
        ├─ Generate secure URL
        └─> savePetToFirestore()
            ↓
            updateProgressDialog("Saving pet details...")
            ↓
            db.collection("Pet_Details").add()
            ├─ Success
            │  ├─ dismissProgressDialog()
            │  ├─ showToast("Pet added successfully")
            │  └─ clearForm()
            └─ Failure
               ├─ dismissProgressDialog()
               └─ showToast("Error: " + message)
```

---

**Last Updated**: March 2026
**Version**: 1.0
**Reference**: Complete Cloudinary + Firestore Integration

