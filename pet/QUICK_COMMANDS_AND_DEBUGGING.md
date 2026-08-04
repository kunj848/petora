# 🧪 QUICK COMMANDS & SCRIPTS
## For Testing the Adoption Request System

---

## 🔧 BUILD & RUN COMMANDS

### Build the Project
```bash
cd C:\Users\Kunj_Khatri\AndroidStudioProjects\pet
./gradlew.bat build
```

### Build Debug APK
```bash
./gradlew.bat assembleDebug
```

### Run Tests
```bash
./gradlew.bat test
```

### View Build Info
```bash
./gradlew.bat --version
```

---

## 🔍 FIREBASE CONSOLE CHECKS

### 1. Check Firestore Collections
**URL:** https://console.firebase.google.com

**Navigate to:**
1. Select your project
2. Firestore Database
3. Collections tab
4. Look for:
   - `Pets` collection (existing)
   - `AdoptionRequests` collection (new requests appear here)

### 2. Check AdoptionRequests Collection Structure
```
AdoptionRequests/
├── [document_id_1]
│   ├── petId: "pet_123"
│   ├── petName: "Buddy"
│   ├── shelterEmail: "bosamiyakunj936@gmail.com"
│   ├── shelterName: "Happy Paws"
│   ├── userId: "user_uid_123"
│   ├── status: "pending|approved|rejected"
│   └── timestamp: 1703000000000
│
└── [document_id_2]
    ├── [similar structure]
```

### 3. Watch Real-Time Updates
- Open Firebase Console
- Navigate to AdoptionRequests collection
- While testing on emulator, watch documents update in real-time

---

## 📱 EMULATOR/DEVICE SETUP

### Android Studio Emulator
```
1. Open Android Studio
2. Tools → Device Manager
3. Create virtual device (Android 8.0+)
4. Launch emulator
5. Wait for boot (first time: 2-3 minutes)
```

### Connect Real Device
```
1. Enable USB Debugging on device
   → Settings → About Phone → Tap Build Number 7 times
   → Developer Options → USB Debugging
2. Connect via USB cable
3. Android Studio will detect device
```

---

## 🚀 RUN THE APP

### From Android Studio
```
1. Open project in Android Studio
2. Click Run button (green triangle)
3. Select emulator/device
4. Click OK
```

### From Command Line
```bash
./gradlew.bat installDebug
```

---

## 🧪 TEST EXECUTION CHECKLIST

### Pre-Test Setup
```bash
# Clean build
./gradlew.bat clean build

# If successful, continue to testing
```

### Test 1: Client Creates Request
```
1. Launch app
2. Log in as CLIENT user
3. Navigate to "Available Pets"
4. Find pet with green "Adopt" button
5. Click "Adopt"
✓ Verify: Toast appears: "Your request sent to shelter"
✓ Verify: Firebase Console shows new document
```

### Test 2: Shelter Views Requests
```
1. Log out
2. Log in as SHELTER user
3. Go to "Adoption Requests"
✓ Verify: Request appears in list
✓ Verify: Shows Pet Name, User ID, Status (PENDING)
✓ Verify: Status badge is ORANGE
```

### Test 3: Approve Request
```
1. In Shelter app, click "Approve" button
✓ Verify: Toast: "Request approved"
✓ Verify: Status changes to "APPROVED"
✓ Verify: Badge changes to GREEN
✓ Verify: Firebase document updated
```

### Test 4: Reject Request
```
1. In Shelter app, click "Reject" button
✓ Verify: Toast: "Request rejected"
✓ Verify: Status changes to "REJECTED"
✓ Verify: Badge changes to RED
✓ Verify: Firebase document updated
```

---

## 🔎 LOGCAT DEBUGGING

### Android Studio Logcat
```
1. Bottom of Android Studio window: Logcat tab
2. Filter: "PetAdapter"
   → Shows: Adoption request logs
3. Filter: "ShelterAdoptionAdapter"
   → Shows: Shelter adapter logs
4. Filter: "Firestore"
   → Shows: Database operations
```

### Common Log Patterns
```
✓ Success logs:
   [D] PetAdapter: Adoption request created: abc123def456

✓ Error logs:
   [E] PetAdapter: Pet or petId is null

✓ Info logs:
   [I] ShelterRequestsFragment: Loaded 5 requests
```

---

## 📊 PERFORMANCE MONITORING

### Check Build Time
```bash
./gradlew.bat build -i
```
(Shows task-by-task breakdown)

### Monitor App Performance
- Android Studio → Profiler tab
- Monitor: Memory, CPU, Network usage
- Verify: Smooth operation without stuttering

---

## 🔒 SECURITY VERIFICATION

### Test 1: Shelter Isolation
```bash
# Terminal steps:
1. Create 2 test accounts:
   - Account A: shelter-a@email.com
   - Account B: shelter-b@email.com

2. Create pets for Account A:
   - shelterEmail: shelter-a@email.com

3. Create pets for Account B:
   - shelterEmail: shelter-b@email.com

4. Log in as Account A
   → Verify: Only sees Account A's requests

5. Log in as Account B
   → Verify: Only sees Account B's requests
   → Cannot see Account A's requests
```

### Test 2: Authentication Requirement
```
1. Log out
2. Go to "Available Pets"
3. Click "Adopt"
✓ Verify: Toast: "Please log in first"
✓ Verify: No request created
```

---

## 🐛 DEBUGGING TECHNIQUES

### Print Statements
```java
// In PetAdapter.java
Log.d(TAG, "Pet ID: " + pet.getPetId());
Log.e(TAG, "Error: " + e.getMessage());
```

### Breakpoints
```
1. Click on line number in code
2. Red dot appears
3. Run app
4. Stops at breakpoint
5. Inspect variables in Variables pane
```

### Watch Firestore in Real-Time
```
1. Open Firebase Console
2. Firestore Database → AdoptionRequests
3. Keep open in browser
4. Run app and click buttons
5. Watch collection update live
```

---

## 📝 SAMPLE TEST LOG

### Expected Output During Testing
```
============================================
TEST: Client Creates Adoption Request
============================================

[D] ShowPetsFragment: Fetched 3 pets
[D] PetAdapter: Displaying pet: Buddy
[D] PetAdapter: User tapped Adopt button
[D] PetAdapter: Validating user...
[D] PetAdapter: User authenticated: user_123
[D] PetAdapter: Pet ID: pet_001
[D] PetAdapter: Shelter email: bosamiyakunj936@gmail.com
[D] PetAdapter: Creating adoption request...
[D] PetAdapter: Adoption request created: doc_abc123
[I] Toast: "Your request sent to shelter"

============================================
TEST: Shelter Views Requests
============================================

[D] ShelterRequestsFragment: Shelter email: bosamiyakunj936@gmail.com
[D] ShelterRequestsFragment: Loading requests...
[D] ShelterRequestsFragment: Added request: Buddy
[I] ShelterAdoptionAdapter: Loaded 1 request
[D] ShelterAdoptionAdapter: Bound request at position 0

============================================
TEST: Shelter Approves Request
============================================

[D] ShelterAdoptionAdapter: User clicked Approve
[D] ShelterAdoptionAdapter: Updating status to: approved
[D] ShelterAdoptionAdapter: Status updated successfully
[I] Toast: "Request approved"
[D] ShelterAdoptionAdapter: Notified adapter of change
```

---

## ⚠️ COMMON ISSUES & QUICK FIXES

### Issue: "Please log in first" toast appears
**Fix:** 
1. Verify user is logged in
2. Check Firebase Auth is initialized
3. Restart app

### Issue: Request not appearing in Firestore
**Fix:**
1. Check network connection
2. Check Firestore rules allow write
3. Verify shelter email is not null
4. Check logs for errors

### Issue: Shelter can't see requests
**Fix:**
1. Verify shelter email matches request's shelterEmail
2. Check Firebase Auth returns correct email
3. Verify query is executing
4. Check Firestore rules allow read

### Issue: Real-time updates not working
**Fix:**
1. Check internet connection
2. Refresh the requests manually
3. Restart app
4. Check Firestore connection

### Issue: App crashes
**Fix:**
1. Check Logcat for stack trace
2. Look for NullPointerException
3. Verify all validations in place
4. Review crash prevention code

---

## 📞 QUICK SUPPORT COMMANDS

### View All Logs
```bash
adb logcat
```

### View Specific App Logs
```bash
adb logcat | grep "Petora\|PetAdapter\|ShelterAdapter"
```

### Clear App Data
```bash
adb shell pm clear com.example.pet
```

### Install App
```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

### Uninstall App
```bash
adb uninstall com.example.pet
```

---

## 🎯 SUCCESS CRITERIA

When all tests pass, you'll see:
```
✅ Toast: "Your request sent to shelter"
✅ Firebase: Document appears in AdoptionRequests
✅ Shelter app: Request visible in real-time
✅ Approve button: Status changes to "approved" (green)
✅ Reject button: Status changes to "rejected" (red)
✅ Multi-shelter: Shelter A sees only Shelter A's requests
✅ No crashes: App remains stable throughout
```

---

## 📚 REFERENCES

**For detailed procedures, see:**
- QUICK_TEST_GUIDE.md - Step-by-step test scenarios
- FINAL_ADOPTION_SYSTEM_IMPLEMENTATION.md - Technical details
- Inline code comments - Specific implementations

---

**Last Updated:** March 22, 2026  
**Version:** 1.0 (Production)  
**Status:** ✅ READY

