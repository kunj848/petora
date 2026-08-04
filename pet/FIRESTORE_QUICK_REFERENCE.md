# Firestore Database Quick Reference

## Collection: `users`

### Field Definitions

| Field | Type | Required | Client | Shelter | Notes |
|-------|------|----------|--------|---------|-------|
| `uid` | String | ✅ Yes | ✅ Yes | ✅ Yes | Firebase Authentication UID (Document ID) |
| `name` | String | ✅ Yes | ✅ Yes | ✅ Yes | User or Shelter Name |
| `email` | String | ✅ Yes | ✅ Yes | ✅ Yes | Email Address |
| `phone` | String | ✅ Yes | ✅ Yes | ✅ Yes | Phone Number (10+ digits) |
| `role` | String | ✅ Yes | ✅ Yes | ✅ Yes | "client" or "shelter" |
| `address` | String | ❌ No | ❌ No | ✅ Yes | Shelter Street Address |
| `city` | String | ❌ No | ❌ No | ✅ Yes | Shelter City |
| `state` | String | ❌ No | ❌ No | ✅ Yes | Shelter State |
| `zipCode` | String | ❌ No | ❌ No | ✅ Yes | Shelter ZIP Code |
| `createdAt` | Timestamp | ✅ Auto | ✅ Auto | ✅ Auto | Server-generated Timestamp |

---

## Firestore Query Examples

### Get Current User Data
```java
// Using FirebaseUser's UID
FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
String uid = currentUser.getUid();

FirestoreHelper.getInstance().getUserById(uid, new FirestoreHelper.OnUserFoundListener() {
    @Override
    public void onUserFound(User user) {
        String name = user.name;
        String role = user.role;
        // Use user data
    }
    
    @Override
    public void onUserNotFound() {
        // Handle not found
    }
    
    @Override
    public void onError(String errorMessage) {
        // Handle error
    }
});
```

### Search User by Email
```java
FirestoreHelper.getInstance().searchUserByEmail(email, new FirestoreHelper.OnUserFoundListener() {
    @Override
    public void onUserFound(User user) {
        String uid = user.uid;
        String role = user.role;
        // Use user data
    }
    
    @Override
    public void onUserNotFound() {
        // Create new user
    }
    
    @Override
    public void onError(String errorMessage) {
        Toast.makeText(context, "Error: " + errorMessage, Toast.LENGTH_SHORT).show();
    }
});
```

### Get All Shelters (Sorted by Latest)
```java
FirebaseFirestore db = FirebaseFirestore.getInstance();
db.collection("users")
    .whereEqualTo("role", "shelter")
    .orderBy("createdAt", Query.Direction.DESCENDING)
    .get()
    .addOnSuccessListener(querySnapshot -> {
        for (DocumentSnapshot document : querySnapshot.getDocuments()) {
            User shelter = document.toObject(User.class);
            // Use shelter data
        }
    })
    .addOnFailureListener(e -> {
        Log.e("TAG", "Error getting shelters: " + e.getMessage());
    });
```

### Get All Clients (Sorted by Latest)
```java
FirebaseFirestore db = FirebaseFirestore.getInstance();
db.collection("users")
    .whereEqualTo("role", "client")
    .orderBy("createdAt", Query.Direction.DESCENDING)
    .get()
    .addOnSuccessListener(querySnapshot -> {
        for (DocumentSnapshot document : querySnapshot.getDocuments()) {
            User client = document.toObject(User.class);
            // Use client data
        }
    })
    .addOnFailureListener(e -> {
        Log.e("TAG", "Error getting clients: " + e.getMessage());
    });
```

---

## Firestore Security Rules

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Users can only read/write their own data
    match /users/{uid} {
      allow read: if request.auth.uid == uid;
      allow write: if request.auth.uid == uid && request.auth.uid == uid;
      allow create: if request.auth.uid == uid;
      allow update: if request.auth.uid == uid;
      allow delete: if request.auth.uid == uid;
    }

    // Admin-only: Read all users (optional)
    match /users/{uid} {
      allow read: if get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == "admin";
    }

    // Pets collection
    match /pets/{petId} {
      allow read: if request.auth != null;
      allow create: if request.auth != null;
      allow update: if request.auth != null && (resource.data.createdBy == request.auth.uid || 
                      get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == "admin");
      allow delete: if request.auth != null && (resource.data.createdBy == request.auth.uid || 
                      get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == "admin");
    }

    // Adoptions
    match /adoptions/{adoptionId} {
      allow read: if request.auth != null && (resource.data.userId == request.auth.uid || 
                     resource.data.shelterId == request.auth.uid);
      allow create: if request.auth != null;
      allow update: if request.auth != null && (resource.data.userId == request.auth.uid || 
                      resource.data.shelterId == request.auth.uid);
    }
  }
}
```

---

## Data Migration from Realtime DB (If Applicable)

### Export Realtime Data:
1. Go to Firebase Console
2. Realtime Database → Export JSON
3. Download the JSON file

### Import to Firestore:
```javascript
// Example script to migrate data
// Firebase Admin SDK in Node.js

const admin = require('firebase-admin');
const serviceAccount = require('./serviceAccountKey.json');

admin.initializeApp({
  credential: admin.credential.cert(serviceAccount)
});

const db = admin.firestore();
const realtimeData = require('./realtime-export.json');

// Transform and migrate users
Object.entries(realtimeData.users).forEach(([oldId, userData]) => {
  // Map old data to new User model with UID
  const newUser = {
    uid: userData.authUid,  // Must have auth UID
    name: userData.name,
    email: userData.email,
    phone: userData.phone,
    role: userData.role,
    ...(userData.role === 'shelter' && {
      address: userData.address,
      city: userData.city,
      state: userData.state,
      zipCode: userData.zipCode
    }),
    createdAt: admin.firestore.Timestamp.fromDate(new Date(userData.timestamp))
  };

  db.collection('users').doc(newUser.uid).set(newUser)
    .then(() => console.log('Migrated user: ' + newUser.uid))
    .catch(err => console.error('Error migrating user:', err));
});
```

---

## Common Issues & Solutions

### Issue: "Document not found"
**Solution**: Ensure Firebase UID is being used correctly:
```java
FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
String uid = user.getUid();  // Get the correct UID
```

### Issue: "Permission denied" error
**Solution**: Check Firestore security rules. User should match the document ID:
```javascript
match /users/{uid} {
  allow read, write: if request.auth.uid == uid;
}
```

### Issue: "Timestamp is null"
**Solution**: Ensure `@ServerTimestamp` annotation is used and server timestamp is enabled in Firestore

### Issue: Shelter fields appear for client
**Solution**: Check the Radio button selected in RegisterActivity:
```java
String role = roleShelter.isChecked() ? "shelter" : "client";
```

---

## Performance Optimization Tips

1. **Index Frequently Queried Fields**
   - `role` field for filtering by user type
   - `createdAt` for sorting
   - Firestore will suggest indexes automatically

2. **Use Pagination for Large Lists**
   ```java
   .limit(20)  // Fetch 20 documents at a time
   .startAfter(lastDocument)  // For next page
   ```

3. **Enable Offline Persistence**
   ```java
   FirebaseFirestore db = FirebaseFirestore.getInstance();
   db.enableNetwork();  // Enable when online
   ```

4. **Use Composite Indexes**
   - For complex queries with multiple conditions
   - Firestore will provide index creation link in error message

---

## Testing Checklist

- [ ] User can register as client
- [ ] Client data saved with UID as document ID
- [ ] User can register as shelter
- [ ] Shelter address fields only appear when "Animal Shelter" selected
- [ ] Shelter data includes all address fields
- [ ] Timestamp is automatically set by Firestore
- [ ] User can login with registered email
- [ ] Login retrieves correct user role
- [ ] Appropriate dashboard loads based on role
- [ ] User data persists across app restarts
- [ ] Logout clears session and returns to login
- [ ] Email validation prevents invalid emails
- [ ] Password validation enforces minimum 6 characters
- [ ] Phone number validation requires 10+ digits
- [ ] Shelter address fields are required for shelter registration

---

## Useful Firebase Console Links

**After deploying to Firebase:**
1. Go to [Firebase Console](https://console.firebase.google.com)
2. Select your project "pet"
3. Navigate to Cloud Firestore
4. View users collection
5. Check security rules
6. Monitor usage and performance

---

**Document Created**: March 12, 2024  
**Last Updated**: March 12, 2024  
**Status**: ✅ Production Ready

