# Testing & Debugging Guide

## 🧪 Unit Testing Checklist

### Pre-Upload Validation
```
Test Case 1: Empty Pet Name
├── Leave pet name empty
├── Fill other fields
├── Click "Add Pet"
└── Expected: Toast "Please enter pet name" ✓

Test Case 2: Empty Pet Age
├── Fill pet name
├── Leave pet age empty
├── Fill other fields
├── Click "Add Pet"
└── Expected: Toast "Please enter pet age" ✓

Test Case 3: Empty Description
├── Fill pet name & age
├── Leave description empty
├── Fill other fields
├── Click "Add Pet"
└── Expected: Toast "Please enter pet description" ✓

Test Case 4: No Image Selected
├── Fill all fields
├── Don't select image
├── Click "Add Pet"
└── Expected: Toast "Please select a pet image" ✓
```

### Image Selection
```
Test Case 5: Select Image from Gallery
├── Click "Select Pet Image" button
├── Gallery app opens
├── Select an image
├── Return to app
└── Expected: 
    ├── Image preview shows in ImageView ✓
    ├── Log message: "Image selected: [uri]" ✓

Test Case 6: Click ImageView to Open Gallery
├── Click ImageView directly
├── Gallery app opens
├── Select an image
└── Expected: Same as Test Case 5 ✓
```

### Cloudinary Upload
```
Test Case 7: Successful Image Upload
├── Select valid image (JPG/PNG, < 5MB)
├── Fill all pet details
├── Click "Add Pet"
└── Expected:
    ├── Progress dialog shows "Uploading pet image..." ✓
    ├── Upload completes
    ├── Progress dialog shows "Saving pet details..." ✓
    ├── Log: "Image upload successful!" ✓
    ├── Log: "Secure URL generated: https://..." ✓

Test Case 8: Large Image Upload
├── Select large image (>10MB)
├── Click "Add Pet"
└── Expected:
    ├── Upload completes with longer wait time ✓
    ├── Success or timeout error ✓

Test Case 9: Network Disconnected
├── Disconnect WiFi/Mobile data
├── Try to upload image
└── Expected: Error message "Image Upload Failed" ✓
```

### Firestore Storage
```
Test Case 10: Pet Data Saved to Firestore
├── Successfully upload image
├── Go to Firebase Console
├── Check Firestore → Pet_Details collection
└── Expected:
    ├── New document created ✓
    ├── Document has all required fields ✓
    ├── petImageUrl contains HTTPS URL ✓
    ├── Timestamp is current ✓

Test Case 11: Multiple Pets Added
├── Add first pet (all details)
├── After success, form clears
├── Add second pet (different details)
├── Check Firebase
└── Expected:
    ├── Both documents visible ✓
    ├── Different document IDs ✓
    ├── Different petImageUrl values ✓
```

### Form Clearing
```
Test Case 12: Form Reset After Upload
├── Add pet successfully
├── Check all fields are empty
└── Expected:
    ├── etPetName is empty ✓
    ├── etPetAge is empty ✓
    ├── etPetDescription is empty ✓
    ├── Spinner set to first item ✓
    ├── RadioGroup checked to "Male" ✓
    ├── ImageView shows default image ✓
```

## 📊 Integration Testing

### End-to-End Workflow
```
Scenario: Complete Pet Addition
┌─────────────────────────────────────────┐
│ 1. Launch App                            │
│    └─> AddPetActivity opens              │
├─────────────────────────────────────────┤
│ 2. Click "Select Pet Image"              │
│    └─> Gallery opens                     │
├─────────────────────────────────────────┤
│ 3. Select image                          │
│    └─> Return to app with preview        │
├─────────────────────────────────────────┤
│ 4. Enter Details:                        │
│    • Name: "Buddy"                       │
│    • Age: "3"                            │
│    • Type: "Dog"                         │
│    • Gender: "Male"                      │
│    • Description: "Golden Retriever"     │
├─────────────────────────────────────────┤
│ 5. Click "Add Pet"                       │
│    ├─> Validate fields                   │
│    ├─> Show progress dialog              │
│    ├─> Upload to Cloudinary              │
│    ├─> Get secure URL                    │
│    ├─> Save to Firestore                 │
│    ├─> Show success toast                │
│    └─> Clear form                        │
├─────────────────────────────────────────┤
│ 6. Verify in Firebase                    │
│    ├─> Firestore: Pet_Details            │
│    ├─> Document contains all fields      │
│    ├─> Image URL is valid                │
│    └─> Can view image in browser         │
└─────────────────────────────────────────┘
```

## 🔍 Log Debugging

### Enable Debug Logging
```java
// All logs are prefixed with TAG = "AddPetActivity"

// Expected Log Output on Successful Upload:
D/AddPetActivity: AddPetActivity initialized successfully
D/AddPetActivity: Gallery opened for image selection
D/AddPetActivity: Image selected: content://media/external/images/media/123
D/AddPetActivity: Starting Cloudinary upload: pet_1710417045000
D/AddPetActivity: Upload started: req_abc123
D/AddPetActivity: Upload progress: 25%
D/AddPetActivity: Upload progress: 50%
D/AddPetActivity: Upload progress: 100%
D/AddPetActivity: Image upload successful!
D/AddPetActivity: Secure URL generated: https://res.cloudinary.com/dcltmwvfl/image/upload/v1710417045/pet_uploads/pet_1710417045000.jpg
D/AddPetActivity: Pet saved successfully! Document ID: 7xY8Kz9P0a1b2c3
```

### View Logs in Android Studio
```
1. Open Android Studio
2. Go to View → Tool Windows → Logcat (or Alt+6)
3. Set filter: "AddPetActivity"
4. Monitor real-time logs while testing
```

## 🐛 Common Errors & Solutions

### Error 1: R cannot be resolved
```
Error: Cannot resolve symbol 'R'
Solution:
  • Build → Clean Project
  • Build → Rebuild Project
  • File → Invalidate Caches → Restart
```

### Error 2: CloudinaryManager not initialized
```
Error: Cloud Name is not configured
Solution:
  • Ensure CloudinaryManager.init(this) is called in onCreate()
  • Check CloudinaryConfig has correct credentials
```

### Error 3: No Internet Connection
```
Error: Image Upload Failed / Network error
Solution:
  • Check WiFi/mobile data connection
  • Check device network permissions
  • Test with another app (Chrome, etc.)
```

### Error 4: Firestore Permission Denied
```
Error: PERMISSION_DENIED: Missing or insufficient permissions
Solution:
  • Go to Firebase Console
  • Check Firestore Rules allow writes
  • For testing, use:
    match /Pet_Details/{document=**} {
      allow read, write: if true;
    }
```

### Error 5: Image Cannot Be Uploaded (Large File)
```
Error: Request entity too large / Upload failed
Solution:
  • Reduce image size
  • Compress image before upload
  • Check max file size (Cloudinary default: 100MB)
```

## 📈 Performance Testing

### Test Upload Speed
```
Test Case: Measure Upload Time

1. Select 2MB image
2. Start timer
3. Click "Add Pet"
4. Measure time to "Uploading..." to complete
5. Expected: 2-5 seconds (depends on internet)

Results:
├── WiFi 5GHz: ~2-3 seconds
├── WiFi 2.4GHz: ~3-5 seconds
├── 4G LTE: ~4-8 seconds
└── 3G: ~10-20 seconds
```

### Test Database Query Time
```
Test Case: Firestore Response Time

1. Add pet (measure from "Saving details..." to success toast)
2. Expected: 1-2 seconds
3. If > 3 seconds: check internet connection
```

## 🎯 Regression Testing

### After Each Code Change
```
✓ Rebuild project
✓ Run all test cases again
✓ Check no new errors in logcat
✓ Verify Firebase still has previous data
✓ Add new test pet and verify
```

## 📱 Device Testing

### Test on Multiple Devices
```
Device Requirements:
├── Min SDK: 23 (Android 6.0)
├── Target SDK: 36 (Android 15)
└── Supported: Android 6.0+

Test Devices:
├── Emulator (API 30-33)
├── Physical device (Android 11+)
└── Various screen sizes (4.5" to 6.7")
```

### Test Different Screen Sizes
```
Test Case: Layout on different screens

Screen Size    Orientation    Expected Behavior
────────────────────────────────────────────────
4.5" (Small)   Portrait       All elements visible
5.5" (Normal)  Portrait       All elements visible
6.7" (Large)   Portrait       All elements visible
All            Landscape      ScrollView for overflow
```

## ✅ Final Sign-Off Checklist

Before marking as complete:

### Code Quality
- [ ] No compilation errors
- [ ] No warnings in build
- [ ] All imports resolved
- [ ] Proper error handling
- [ ] Log messages added

### Functionality
- [ ] Image selection works
- [ ] All validations work
- [ ] Cloudinary upload successful
- [ ] Firestore storage successful
- [ ] Form clearing works
- [ ] Toast messages display

### UI/UX
- [ ] Layout looks good
- [ ] Buttons are responsive
- [ ] Progress dialog appears
- [ ] No crashes on interaction
- [ ] Proper user feedback

### Data Integrity
- [ ] All fields stored in Firestore
- [ ] Image URL is valid HTTPS
- [ ] Timestamp is accurate
- [ ] Document ID auto-generated
- [ ] Multiple pets can be added

### Performance
- [ ] Upload completes in <10 seconds
- [ ] No memory leaks
- [ ] No ANR (Application Not Responding)
- [ ] Smooth UI interactions

---

**Status**: All Test Cases Ready
**Last Updated**: March 2026

