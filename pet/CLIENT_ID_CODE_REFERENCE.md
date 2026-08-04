# 💻 Code Implementation Reference

## File Modified: ClientHomeFragment.java

### Location
```
app/src/main/java/com/example/pet/fragments/ClientHomeFragment.java
```

---

## 📦 IMPORTS ADDED

```java
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
```

**Lines:** Added to existing import statements (around line 38)

---

## 🔧 METHOD 1: fetchAndDisplayClientId()

**Purpose:** Fetch logged-in user's clientId from Firestore

**Full Code:**
```java
private void fetchAndDisplayClientId() {
    // Get currently logged-in user
    FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

    // Check if user is logged in
    if (user == null) {
        Log.e(TAG, "No user logged in");
        return;
    }

    String uid = user.getUid();
    Log.d(TAG, "Fetching clientId for UID: " + uid);

    // Fetch user document from Firestore
    db.collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener(doc -> {
                if (doc.exists()) {
                    String clientId = doc.getString("clientId");
                    String userName = doc.getString("name");

                    if (clientId != null && !clientId.isEmpty()) {
                        Log.d(TAG, "Client ID found: " + clientId);
                        updateWelcomeUI(userName, clientId);
                    } else {
                        Log.w(TAG, "Client ID not found in document");
                        updateWelcomeUI(userName, null);
                    }
                } else {
                    Log.e(TAG, "User document does not exist in Firestore");
                }
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error fetching clientId from Firestore", e);
            });
}
```

**Key Points:**
- ✅ Non-blocking async call
- ✅ Null-safe user check
- ✅ Comprehensive error handling
- ✅ Logs all states (found, missing, error)

---

## 🔧 METHOD 2: updateWelcomeUI()

**Purpose:** Update welcome_text TextView with clientId

**Full Code:**
```java
private void updateWelcomeUI(String userName, String clientId) {
    if (welcomeText == null) {
        return;
    }

    // Build welcome message with client ID if available
    if (clientId != null && !clientId.isEmpty()) {
        welcomeText.setText("Welcome to Petora\nID: " + clientId);
        Log.d(TAG, "Welcome text updated with clientId: " + clientId);
    } else {
        welcomeText.setText("Welcome to Petora");
        Log.d(TAG, "Welcome text updated without clientId");
    }
}
```

**Key Points:**
- ✅ Null-safe welcomeText check
- ✅ Null-safe clientId check
- ✅ Graceful fallback (shows "Welcome to Petora")
- ✅ Debug logging

---

## 🔗 INTEGRATION IN onCreateView()

**Location:** After `setupRealTimePetListener()` and before `return view;`

**Code to Add:**
```java
        // Fetch and display logged-in client ID
        fetchAndDisplayClientId();

        return view;
    }
```

**Before (Original Code):**
```java
        if (tvSeeAllPets != null) {
            tvSeeAllPets.setOnClickListener(v -> {
                FragmentTransaction transaction = getParentFragmentManager().beginTransaction();
                transaction.replace(R.id.fragment_container, new ShowPetsFragment());
                transaction.addToBackStack(null);
                transaction.commit();
            });
        }

        return view;
    }
```

**After (With New Call):**
```java
        if (tvSeeAllPets != null) {
            tvSeeAllPets.setOnClickListener(v -> {
                FragmentTransaction transaction = getParentFragmentManager().beginTransaction();
                transaction.replace(R.id.fragment_container, new ShowPetsFragment());
                transaction.addToBackStack(null);
                transaction.commit();
            });
        }

        // Fetch and display logged-in client ID
        fetchAndDisplayClientId();

        return view;
    }
```

---

## 📊 FIRESTORE QUERY BREAKDOWN

```java
// Step 1: Get Firestore instance
db = FirebaseFirestore.getInstance();  // Already initialized in onCreate

// Step 2: Build reference
db.collection("users")                  // Target collection

// Step 3: Get specific document
.document(uid)                          // Document ID = user's UID

// Step 4: Execute query
.get()                                  // Synchronous read

// Step 5: Handle success
.addOnSuccessListener(doc -> {
    // doc is DocumentSnapshot
    // Check if document exists
    if (doc.exists()) {
        // Extract clientId field
        String clientId = doc.getString("clientId");
        
        // Use it
        updateWelcomeUI(userName, clientId);
    }
})

// Step 6: Handle failure
.addOnFailureListener(e -> {
    // Log error
    Log.e(TAG, "Error fetching clientId from Firestore", e);
});
```

---

## 🔐 SECURITY CHECKS IMPLEMENTED

### 1. Authentication Check
```java
FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
if (user == null) {
    Log.e(TAG, "No user logged in");
    return;  // Exit early if not authenticated
}
```

### 2. Firestore Document Existence Check
```java
if (doc.exists()) {
    // Safe to read fields
} else {
    Log.e(TAG, "User document does not exist in Firestore");
    // Handle gracefully
}
```

### 3. Null Field Check
```java
String clientId = doc.getString("clientId");
if (clientId != null && !clientId.isEmpty()) {
    // Safe to use
} else {
    // Fallback behavior
}
```

### 4. UI Component Null Check
```java
if (welcomeText == null) {
    return;  // Fragment may be detached
}
```

---

## 📈 PERFORMANCE CHARACTERISTICS

| Metric | Value | Note |
|--------|-------|------|
| Query Type | Single Document Get | Optimal for single user |
| Latency | ~100-500ms | Depends on network |
| Blocking | NO | Async callback-based |
| Thread | Main Thread | UI updates safe |
| Cache | Firestore cache | Faster on repeat |

---

## 🧪 UNIT TEST TEMPLATE

```java
@Test
public void testFetchClientId_Success() {
    // Setup
    FirebaseUser mockUser = mock(FirebaseUser.class);
    when(mockUser.getUid()).thenReturn("test-uid-123");
    
    // Mock Firestore
    DocumentSnapshot mockDoc = mock(DocumentSnapshot.class);
    when(mockDoc.exists()).thenReturn(true);
    when(mockDoc.getString("clientId")).thenReturn("CLIENT-TEST123");
    
    // Execute
    fragment.fetchAndDisplayClientId();
    
    // Verify
    verify(mockUser).getUid();
    assertEquals("Welcome to Petora\nID: CLIENT-TEST123", 
                 welcomeText.getText().toString());
}

@Test
public void testFetchClientId_Missing() {
    // Setup
    DocumentSnapshot mockDoc = mock(DocumentSnapshot.class);
    when(mockDoc.exists()).thenReturn(true);
    when(mockDoc.getString("clientId")).thenReturn(null);
    
    // Execute
    fragment.fetchAndDisplayClientId();
    
    // Verify
    assertEquals("Welcome to Petora", 
                 welcomeText.getText().toString());
}
```

---

## 🔍 DEBUGGING WITH LOGCAT

### Enable Debug Logging:
```bash
adb logcat | grep ClientHomeFragment
```

### Expected Output Sequence:
```
D/ClientHomeFragment: Fetching clientId for UID: abc123xyz789
D/ClientHomeFragment: Client ID found: CLIENT-ABC123XY
D/ClientHomeFragment: Welcome text updated with clientId: CLIENT-ABC123XY
```

### If Error:
```
E/ClientHomeFragment: Error fetching clientId from Firestore: [error details]
W/ClientHomeFragment: Client ID not found in document
E/ClientHomeFragment: No user logged in
```

---

## 📝 FIRESTORE DOCUMENT EXAMPLE

**Collection:** `users`  
**Document ID:** `abc123xyz789` (Firebase Auth UID)

```json
{
  "uid": "abc123xyz789",
  "name": "John Doe",
  "email": "john@example.com",
  "phone": "+1 (555) 123-4567",
  "role": "client",
  "clientId": "CLIENT-ABC123XY",
  "address": "123 Pet Street",
  "city": "San Francisco",
  "state": "CA",
  "zipCode": "94105",
  "createdAt": {
    "_seconds": 1679729400,
    "_nanoseconds": 0
  },
  "isActive": true,
  "profileImageUrl": "https://..."
}
```

---

## 🔄 CALL SEQUENCE DIAGRAM

```
┌─────────────────────────────────────────────┐
│ onCreateView()                              │
│  - Initialize UI components                 │
│  - Setup slider, categories, pets           │
│  - Setup real-time listeners                │
│  ↓                                           │
│  fetchAndDisplayClientId() ◄────────────┐   │
└─────────────────────────────────────────┤───┘
                                          │
                                    [Async]
                                          │
        ┌─────────────────────────────────┘
        │
        ↓
┌──────────────────────────────┐
│ FirebaseAuth.getCurrentUser()│
│  Returns: FirebaseUser       │
│  Null check ✓                │
└──────────────────┬───────────┘
                   │
                   ↓
        ┌──────────────────────┐
        │ Get User UID         │
        │ "abc123xyz789"       │
        └──────────┬───────────┘
                   │
                   ↓
    ┌──────────────────────────────────┐
    │ Firestore Query                  │
    │ db.collection("users")           │
    │   .document(uid)                 │
    │   .get()                         │
    └──────────┬───────────────────────┘
               │
               ↓ [Success]
    ┌─────────────────────────────┐
    │ DocumentSnapshot received   │
    │ Check exists()              │
    │ exists = true ✓             │
    └──────────┬──────────────────┘
               │
               ↓
    ┌──────────────────────────┐
    │ Get clientId             │
    │ "CLIENT-ABC123XY"        │
    │ Null check ✓             │
    └──────────┬───────────────┘
               │
               ↓
    ┌──────────────────────────┐
    │ updateWelcomeUI()        │
    │ welcomeText.setText()    │
    │ "Welcome to Petora"      │
    │ "ID: CLIENT-ABC123XY"    │
    └──────────────────────────┘
```

---

## ✨ SUMMARY

| Component | Details |
|-----------|---------|
| **Files Modified** | 1 (ClientHomeFragment.java) |
| **Methods Added** | 2 (fetchAndDisplayClientId, updateWelcomeUI) |
| **Imports Added** | 2 (FirebaseAuth, FirebaseUser) |
| **Lines Added** | ~70 |
| **Breaking Changes** | NONE |
| **Backward Compatible** | YES |
| **Production Ready** | YES |

---

**Last Updated:** March 25, 2026  
**Status:** ✅ COMPLETE

