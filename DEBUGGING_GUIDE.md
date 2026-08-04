# 🔧 Debugging & Troubleshooting Guide

## Log Filtering in Android Studio

### 1. Open Logcat
- View → Tool Windows → Logcat
- Or use: Ctrl + 6

### 2. Filter by Tag
In the Logcat search box, type:
```
tag:RegisterActivity OR tag:FirestoreHelper
```

### 3. Success Indicators

Look for these messages:

```
✅ Firebase Auth and Firestore initialized
✅ Form validation passed  
✅ Firebase Auth successful
User UID: abc123...
Creating Client user: Your Name
Saving user to Firestore: users/abc123...
📝 Attempting to save user: abc123... (Role: client)
✅ User saved successfully: abc123...
```

---

## Firebase Console Debugging

### Check Firestore Data
1. Firebase Console → Your Project
2. Firestore Database → Data tab
3. Click "users" collection
4. Look for documents with your registration email

### Check Firebase Logs
1. Firestore Database → Logs tab
2. Filter by "write" operations
3. Look for `failed` requests
4. Check error messages

### Check Authentication
1. Authentication tab
2. Look for your test user email
3. Verify "Email/Password" is enabled

---

## Common Issues & Solutions

### Issue 1: "PERMISSION_DENIED"

**Error in Logcat:**
```
E/FirestoreHelper: ❌ Error saving user: PERMISSION_DENIED
```

**Cause:** Security rules don't allow write access

**Solution:**
1. Firebase Console → Firestore → Rules
2. Verify rules are published (green checkmark)
3. Ensure rules include: `allow create: if request.auth.uid == userId;`
4. Wait 30 seconds for rules to propagate
5. Rebuild app

---

### Issue 2: "CONFIGURATION_NOT_FOUND"

**Error in Logcat:**
```
An internal error has occurred. [CONFIGURATION_NOT_FOUND]
```

**Cause:** Missing or invalid configuration

**Solutions:**
- [ ] Run `./gradlew clean build`
- [ ] Clear app data (Settings → Apps → Clear Data)
- [ ] Restart emulator/device
- [ ] Delete `./app/build` folder and rebuild
- [ ] Check google-services.json exists in `app/` folder

---

### Issue 3: "Network Error"

**Error in Logcat:**
```
Error saving user: Unable to reach the Cloud Firestore backend
```

**Cause:** No internet connection or firewall blocking

**Solutions:**
- [ ] Check device/emulator has internet
- [ ] Check WiFi/data is enabled
- [ ] Check no VPN is blocking traffic
- [ ] Verify on different network

---

### Issue 4: "EMAIL_ALREADY_IN_USE"

**Error in Logcat:**
```
ERROR_EMAIL_ALREADY_IN_USE
```

**Cause:** Email address already registered

**Solution:**
- Use a different email address for testing
- Or delete the user from Firebase Authentication

---

### Issue 5: Form Validation Errors

**Error shown on screen:**
```
Password must be at least 6 characters
Name must be at least 3 characters
Invalid email format
```

**Cause:** Form fields don't meet validation requirements

**Solutions:**

| Field | Requirements |
|-------|--------------|
| Name | Minimum 3 characters |
| Email | Valid email format |
| Phone | Minimum 10 digits |
| Password | Minimum 6 characters |
| Passwords | Must match exactly |

---

## Testing Checklist

- [ ] Device/Emulator has internet connection
- [ ] Google Play Services updated to latest
- [ ] gradle-services.json in correct location
- [ ] Firebase project created in console
- [ ] Firestore Database created
- [ ] Authentication enabled for Email/Password
- [ ] Security rules published
- [ ] App rebuilt after code changes
- [ ] App data cleared before testing
- [ ] Using valid email format (xxx@example.com)

---

## Quick Debug Steps

### Step 1: Check Firebase Initialization
```
Logcat search: "Firebase Auth and Firestore initialized"
```

Should show: ✅ (green checkmark)

### Step 2: Check Form Validation
```
Logcat search: "Form validation passed"
```

Should show: ✅ (green checkmark)

### Step 3: Check Firebase Auth
```
Logcat search: "Firebase Auth successful"
```

Should show: ✅ and display User UID

### Step 4: Check Firestore Save
```
Logcat search: "User saved successfully"
```

Should show: ✅ with user details

### Step 5: Verify in Firebase Console
```
Firestore Database → Data tab → users collection
```

Should show: Document with your user data

---

## Advanced Debugging

### Enable Firebase Debug Logging

Add this to MainActivity or RegisterActivity onCreate():

```java
FirebaseFirestore.getInstance().setLoggingEnabled(true);
```

This will show detailed Firebase operations in Logcat.

---

### Capture Full Error Details

In RegisterActivity, change error handling to capture full stacktrace:

```java
private void handleAuthError(Exception exception) {
    // ... existing code ...
    Log.e(TAG, "Full exception:", exception);  // This logs the complete stacktrace
    Log.e(TAG, "Exception cause:", exception.getCause());
}
```

---

## Performance Tips

### Reduce Firebase Initialization Time
- Move Firebase initialization to Application.onCreate()
- Or use lazy initialization pattern

### Optimize Firestore Calls
- Batch multiple writes together
- Use transactions for multiple operations
- Index fields for faster queries

---

## Real Device vs Emulator

### Emulator Considerations
- Slower network access
- May require VPN configuration for Firebase
- Clear emulator cache if issues persist

### Real Device Considerations
- Ensure Google Play Services installed and updated
- Check device has internet connection
- Verify time/date is correct (affects auth tokens)

---

## Still Stuck?

### Gather This Information:
1. Full error message from Logcat
2. User credentials being used (without actual passwords)
3. Screenshot of Firestore Rules
4. Screenshot of Authentication settings in Firebase Console
5. Timestamp when error occurred

### Then Check:
1. **QUICK_FIX_GUIDE.md** for fastest solution
2. **REGISTRATION_FIX_GUIDE.md** for detailed steps
3. **FIRESTORE_SECURITY_RULES.md** for rules configuration
4. [Firebase Documentation](https://firebase.google.com/docs)

---

## Reference

**Logcat Tags Used:**
- `RegisterActivity` - Registration screen logic
- `FirestoreHelper` - Database operations
- `FirebaseAuth` - Authentication operations
- `Firestore` - Firestore SDK operations

---

**Last Updated:** March 13, 2026
**Version:** 1.0

