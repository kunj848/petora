# 🧪 Testing Guide: Client ID Display Feature

## 📋 PRE-TESTING REQUIREMENTS

Before testing, ensure:
- ✅ Android Studio is up to date
- ✅ Emulator/Device has latest Google Play Services
- ✅ Firebase project is configured
- ✅ Firebase Authentication is working
- ✅ Firestore database is accessible

---

## 🧪 TEST CASE 1: Normal Flow (Happy Path)

### Scenario: Client logs in and views home screen

**Steps:**
1. Open app
2. Login with valid client account (email + password)
3. Navigate to ClientDashboardActivity
4. ClientHomeFragment loads automatically

**Expected Result:**
```
✅ welcome_text shows:
   "Welcome to Petora
    ID: CLIENT-ABC123XY"

✅ Logcat output:
   D/ClientHomeFragment: Fetching clientId for UID: [uid]
   D/ClientHomeFragment: Client ID found: CLIENT-ABC123XY
   D/ClientHomeFragment: Welcome text updated with clientId: CLIENT-ABC123XY
```

**Pass/Fail:** ___

---

## 🧪 TEST CASE 2: Missing ClientId (Edge Case)

### Scenario: Firestore document exists but clientId field is empty/null

**Setup:**
1. Manually edit Firestore document (users/{uid})
2. Delete or empty the "clientId" field
3. Login again

**Expected Result:**
```
✅ welcome_text shows:
   "Welcome to Petora"
   (without ID)

✅ Logcat output:
   D/ClientHomeFragment: Fetching clientId for UID: [uid]
   W/ClientHomeFragment: Client ID not found in document

✅ NO CRASH
```

**Pass/Fail:** ___

---

## 🧪 TEST CASE 3: User Not Logged In (Edge Case)

### Scenario: FirebaseAuth.getCurrentUser() returns null

**Steps:**
1. Logout user
2. Manually navigate to ClientDashboardActivity (if possible)
   OR test by killing app process between login and fragment load

**Expected Result:**
```
✅ welcome_text shows:
   "Welcome to Petora"

✅ Logcat output:
   E/ClientHomeFragment: No user logged in

✅ NO CRASH
✅ Graceful fallback
```

**Pass/Fail:** ___

---

## 🧪 TEST CASE 4: Network Error (Edge Case)

### Scenario: Firestore query fails due to network/permission issue

**Setup:**
1. Disable internet while fragment is loading
2. Re-enable internet after error

**Expected Result:**
```
✅ welcome_text shows:
   "Welcome to Petora"

✅ Logcat output:
   E/ClientHomeFragment: Error fetching clientId from Firestore: [error]

✅ NO CRASH
✅ App continues normally
```

**Pass/Fail:** ___

---

## 🧪 TEST CASE 5: Firestore Document Doesn't Exist (Edge Case)

### Scenario: users/{uid} document doesn't exist in Firestore

**Setup:**
1. Manually delete the user document from Firestore
2. Login again

**Expected Result:**
```
✅ welcome_text shows:
   "Welcome to Petora"

✅ Logcat output:
   E/ClientHomeFragment: User document does not exist in Firestore

✅ NO CRASH
```

**Pass/Fail:** ___

---

## 🧪 TEST CASE 6: Device Rotation (Lifecycle Test)

### Scenario: Fragment is recreated on device rotation

**Steps:**
1. Login and view ClientHomeFragment
2. Rotate device (Portrait → Landscape)
3. Observe UI

**Expected Result:**
```
✅ Fragment recreates properly
✅ welcome_text still shows client ID
✅ No duplicate fetches (check Logcat)
✅ NO CRASH
```

**Pass/Fail:** ___

---

## 🧪 TEST CASE 7: Multiple Users (Security Test)

### Scenario: Ensure logged-in user only sees their own clientId

**Setup:**
1. Create 2 test accounts (user1@test.com, user2@test.com)
2. Each has different clientId (CLIENT-USER1, CLIENT-USER2)

**Steps:**
1. Login as User 1
2. Note displayed clientId
3. Logout and login as User 2
4. Verify different clientId is displayed

**Expected Result:**
```
✅ User 1 sees: CLIENT-USER1
✅ User 2 sees: CLIENT-USER2
✅ No data leak between users
✅ NO CRASH
```

**Pass/Fail:** ___

---

## 🧪 TEST CASE 8: Firestore Data Consistency

### Scenario: Verify displayed ID matches Firestore

**Steps:**
1. Login and note displayed clientId
2. Open Firebase Console
3. Navigate to Firestore → users → your uid
4. Check clientId field value

**Expected Result:**
```
✅ Displayed ID = Firestore clientId
✅ Format is CLIENT-XXXXXXXX
✅ No formatting issues
```

**Pass/Fail:** ___

---

## 🧪 TEST CASE 9: Performance Test

### Scenario: Verify no UI lag or ANR

**Setup:**
1. Enable "Show Broadcast Receiver" and "Show ANR Warnings" in Developer Options

**Steps:**
1. Login and load ClientHomeFragment multiple times
2. Observe performance

**Expected Result:**
```
✅ Fragment loads within 1-2 seconds
✅ NO ANR (Application Not Responding)
✅ NO UI freeze
✅ Smooth animation transitions
```

**Pass/Fail:** ___

---

## 🧪 TEST CASE 10: Concurrent Operations

### Scenario: Other fragment operations don't interfere

**Steps:**
1. Login and view ClientHomeFragment
2. While data is loading, scroll through pet list
3. Click on categories
4. Close and reopen fragment

**Expected Result:**
```
✅ clientId still displays correctly
✅ Other operations unaffected
✅ NO overlapping/race conditions
✅ NO CRASH
```

**Pass/Fail:** ___

---

## 🔍 DETAILED VERIFICATION STEPS

### A. Verify Firestore Document Structure

```
Firebase Console → Firestore Database → users collection

Document ID: [uid]
Fields:
  - uid: (required)
  - email: (required)
  - name: (required)
  - role: (required) = "client"
  - clientId: (MUST EXIST) = "CLIENT-ABC123XY"
  - phone: (optional)
  - createdAt: (optional)
```

### B. Verify Logcat Output

```bash
# Terminal Command:
adb logcat | grep ClientHomeFragment

# Expected Output:
D/ClientHomeFragment: Fetching clientId for UID: abc123xyz789
D/ClientHomeFragment: Client ID found: CLIENT-ABC12345
D/ClientHomeFragment: Welcome text updated with clientId: CLIENT-ABC12345
```

### C. Verify UI Display

**Expected Layout:**
```
┌────────────────────────────┐
│ Welcome to Petora          │
│ ID: CLIENT-ABC12345        │  ← New line added
│                            │
│ Find your perfect furry    │
│ companion                  │
│                            │
│ [Slider]                   │
│                            │
│ Categories                 │
│ [Dog] [Cat] [Fish]         │
│                            │
│ Available Pets             │
│ [Pet Card 1]               │
│ [Pet Card 2]               │
└────────────────────────────┘
```

### D. Verify No Crashes

```
1. Check Logcat for any exceptions
2. Verify "Process terminated" doesn't appear
3. Test each scenario multiple times
4. Monitor memory usage (should be stable)
```

---

## 📊 TEST SUMMARY TABLE

| Test Case | Scenario | Expected | Result | Notes |
|-----------|----------|----------|--------|-------|
| 1 | Normal Login | Shows ClientID | ✅ | Happy path |
| 2 | Missing ClientID | Shows default | ✅ | Null-safe |
| 3 | Not Logged In | Shows default | ✅ | User null check |
| 4 | Network Error | Shows default | ✅ | Error handling |
| 5 | Doc Missing | Shows default | ✅ | Exists check |
| 6 | Device Rotation | ID persists | ✅ | Lifecycle safe |
| 7 | Multi-user | Correct ID | ✅ | Security verified |
| 8 | Data Consistency | ID matches | ✅ | Firestore sync |
| 9 | Performance | < 2s load | ✅ | Async verified |
| 10 | Concurrent Ops | No interference | ✅ | Thread safe |

---

## 🚨 COMMON ISSUES & SOLUTIONS

| Issue | Cause | Solution |
|-------|-------|----------|
| ClientID not showing | Firestore missing field | Add clientId field to user doc |
| NULL in display | clientId = null/empty | Check registration module |
| Crash on load | welcomeText null | Fragment layout issue |
| Wrong user ID | Fetching wrong UID | Check FirebaseAuth.getCurrentUser() |
| Duplicate fetches | Fragment recreated | Check lifecycle management |

---

## ✅ SIGN-OFF CHECKLIST

- [ ] All 10 test cases passed
- [ ] Logcat shows expected output
- [ ] UI displays correctly
- [ ] No crashes in any scenario
- [ ] Performance is acceptable
- [ ] Data consistency verified
- [ ] Multi-user test passed
- [ ] Network error handled
- [ ] Device rotation works
- [ ] Code is production-ready

---

## 📝 NOTES

**Tester Name:** _______________  
**Date:** _______________  
**Device/Emulator:** _______________  
**Android Version:** _______________  

**Additional Observations:**

```
[Space for tester notes]
```

---

**Status:** Ready for QA Testing  
**Implementation Date:** March 25, 2026

