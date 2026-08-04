# 🎯 PROFILE SYSTEM - QUICK REFERENCE GUIDE

## 📱 How It Works

### **Step 1: User Logs In**
```java
// LoginActivity.java
navigateToDashboard(role, email);
```
- Email is passed to ClientDashboardActivity or ShelterDashboardActivity via Intent

### **Step 2: Dashboard Receives Email**
```java
// ClientDashboardActivity.java
userEmail = getIntent().getStringExtra("userEmail");

// Pass to Fragment via Bundle
Bundle args = new Bundle();
args.putString("userEmail", userEmail);
fragment.setArguments(args);
```

### **Step 3: User Clicks Profile Icon**
```java
// Bottom Navigation Menu
if (itemId == R.id.nav_profile) {
    fragment = new ClientProfileFragment();  // or ShelterProfileFragment
    loadFragment(fragment);
}
```

### **Step 4: Fragment Loads Profile Data**
```java
// ClientProfileFragment.java
String userEmail = getArguments().getString("userEmail");

db.collection("users")
    .whereEqualTo("email", userEmail)
    .get()
    .addOnSuccessListener(queryDocumentSnapshots -> {
        // Extract and display data
    });
```

---

## 🔍 CLIENT PROFILE DISPLAY

### Input
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "role": "client",
  "clientId": "CLIENT-ABC12345"
}
```

### Output (UI)
```
My Profile
━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Name: John Doe
Email: john@example.com
Role: Client
Unique ID: Client ID: CLIENT-ABC12345
━━━━━━━━━━━━━━━━━━━━━━━━━━━━
[  LOGOUT  ]
```

---

## 🏠 SHELTER PROFILE DISPLAY

### Input
```json
{
  "name": "Happy Shelter",
  "email": "shelter@example.com",
  "role": "shelter",
  "shelterId": "SHELTER-XYZ98765"
}
```

### Output (UI)
```
                🐾
            [Shelter Image]
        
Happy Shelter
shelter@example.com

[   LOGOUT   ]
```

---

## ⚠️ ERROR SCENARIOS & HANDLING

### Scenario 1: Email is NULL
```
❌ ERROR: User email is null
✅ HANDLED: showError("User email is missing")
✅ RESULT: Toast displayed, fragment doesn't crash
```

### Scenario 2: No Firestore Document Found
```
❌ ERROR: No document found for email
✅ HANDLED: showError("Profile not found")
✅ RESULT: Toast displayed, graceful handling
```

### Scenario 3: Firestore Query Fails
```
❌ ERROR: Network disconnection
✅ HANDLED: addOnFailureListener() catches error
✅ RESULT: showError("Failed to load profile: ...")
```

### Scenario 4: Missing Field in Firestore
```
❌ ERROR: clientId field doesn't exist
✅ HANDLED: if (clientId != null) { ... } else { ... }
✅ RESULT: Shows "Client ID: Not assigned"
```

---

## 🛠️ CODE SNIPPETS

### Retrieve Email from Bundle (in Fragment)
```java
if (getArguments() != null) {
    userEmail = getArguments().getString("userEmail");
}
```

### Fallback to Firebase Auth
```java
if (userEmail == null || userEmail.isEmpty()) {
    if (mAuth.getCurrentUser() != null) {
        userEmail = mAuth.getCurrentUser().getEmail();
    }
}
```

### Safe Firestore Query
```java
db.collection("users")
    .whereEqualTo("email", userEmail)
    .get()
    .addOnSuccessListener(queryDocumentSnapshots -> {
        if (!queryDocumentSnapshots.isEmpty()) {
            for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                String name = document.getString("name");
                // Use with null checks
            }
        }
    })
    .addOnFailureListener(e -> {
        Log.e(TAG, "Error", e);
        showError("Failed to load");
    });
```

### Display Role-Based ID
```java
String role = document.getString("role");
String clientId = document.getString("clientId");
String shelterId = document.getString("shelterId");

if ("client".equalsIgnoreCase(role)) {
    idText.setText("Client ID: " + (clientId != null ? clientId : "Not assigned"));
} else if ("shelter".equalsIgnoreCase(role)) {
    idText.setText("Shelter ID: " + (shelterId != null ? shelterId : "Not assigned"));
}
```

### Logout
```java
private void logout() {
    mAuth.signOut();
    Intent intent = new Intent(getActivity(), LoginActivity.class);
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
    startActivity(intent);
    if (getActivity() != null) {
        getActivity().finish();
    }
}
```

---

## 📊 TESTING COMMANDS

### Test Client Profile
```bash
# 1. Open app
# 2. Login with client email: client@example.com
# 3. Verify ClientDashboardActivity opens
# 4. Click Profile icon
# 5. Verify:
#    - Name: (from Firestore)
#    - Email: client@example.com
#    - Role: Client
#    - ID: Client ID: CLIENT-XXXXXXXX
```

### Test Shelter Profile
```bash
# 1. Open app
# 2. Login with shelter email: shelter@example.com
# 3. Verify ShelterDashboardActivity opens
# 4. Click Profile icon
# 5. Verify:
#    - Name: (from Firestore)
#    - Email: shelter@example.com
#    - Role: Shelter
#    - ID: Shelter ID: SHELTER-XXXXXXXX
```

### Test Error Handling
```bash
# 1. Turn off internet
# 2. Click Profile
# 3. Verify Toast: "Failed to load profile"
# 4. Turn on internet
# 5. Data should load
```

---

## 🔗 FILE LOCATIONS

| File | Location | Status |
|------|----------|--------|
| ClientProfileFragment.java | `app/src/main/java/com/example/pet/fragments/` | ✅ Updated |
| ShelterProfileFragment.java | `app/src/main/java/com/example/pet/fragments/` | ✅ Updated |
| ClientDashboardActivity.java | `app/src/main/java/com/example/pet/` | ✅ No changes needed |
| ShelterDashboardActivity.java | `app/src/main/java/com/example/pet/` | ✅ Updated |
| fragment_client_profile.xml | `app/src/main/res/layout/` | ✅ Updated |
| fragment_shelter_profile.xml | `app/src/main/res/layout/` | ✅ No changes needed |

---

## 🎓 LEARNING RESOURCES

### Fragment Best Practices
- Use Bundle for data passing (not static fields)
- Implement proper fragment lifecycle
- Use FragmentManager.beginTransaction().replace()

### Firestore Best Practices
- Use whereEqualTo() for filtered queries
- Always add error handlers
- Check for empty results
- Use try-catch for data parsing

### Android Patterns
- Email validation before querying
- Null safety checks
- Proper logging for debugging
- Toast for user feedback

---

## 🚀 PRODUCTION CHECKLIST

- [x] Fragment-based architecture implemented
- [x] Email passing via Bundle (safe)
- [x] Firestore queries working correctly
- [x] Role-based ID display functional
- [x] Error handling in place
- [x] Null safety checks added
- [x] Logout functionality working
- [x] Bottom navigation integration complete
- [x] Code follows Android best practices
- [x] Logging for debugging included

---

## 📞 SUPPORT MATRIX

| Issue | Solution |
|-------|----------|
| Profile doesn't load | Check email is being passed to Fragment |
| Wrong user data | Verify Firestore query has email filter |
| Null pointer crash | Check null safety in onCreateView() |
| ID shows "Not assigned" | Verify clientId/shelterId exists in Firestore |
| Logout doesn't work | Verify Firebase Auth is initialized |
| Fragment doesn't appear | Check R.id.fragment_container exists in layout |

---

## 💡 NEXT STEPS (FUTURE ENHANCEMENTS)

- [ ] Add profile image upload (Firebase Storage)
- [ ] Add edit profile functionality
- [ ] Add change password feature
- [ ] Add profile animation effects
- [ ] Add dark mode support
- [ ] Add profile statistics dashboard
- [ ] Add notification preferences
- [ ] Add two-factor authentication

---

## 📝 VERSION HISTORY

| Version | Date | Changes |
|---------|------|---------|
| 1.0 | 2024-04 | Initial Profile System Implementation |

---

**Status**: ✅ COMPLETE & READY TO USE

For detailed information, see: `PROFILE_SYSTEM_IMPLEMENTATION_COMPLETE.md`

