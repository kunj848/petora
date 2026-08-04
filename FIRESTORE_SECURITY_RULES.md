# Firestore Security Rules Setup

## ⚠️ IMPORTANT - Required Configuration

The `[CONFIGURATION_NOT_FOUND]` error occurs when Firestore security rules are not properly configured. You MUST set the following rules in your Firebase Console.

### Steps to Configure:

1. Go to **Firebase Console** → Your Project
2. Navigate to **Firestore Database** → **Rules** tab
3. Replace the existing rules with the ones below
4. Click **Publish**

## Security Rules for Development/Testing

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    
    // Users collection rules
    match /users/{userId} {
      // Allow users to read their own profile
      allow read: if request.auth.uid == userId;
      
      // Allow users to write their own profile during registration
      allow create: if request.auth.uid == userId;
      
      // Allow users to update their own profile
      allow update: if request.auth.uid == userId;
      
      // Allow users to delete their own profile
      allow delete: if request.auth.uid == userId;
    }

    // Pets collection rules
    match /pets/{petId} {
      allow read: if request.auth != null;
      allow create: if request.auth != null;
      allow update: if request.auth != null;
      allow delete: if request.auth != null;
    }

    // Adoptions collection rules
    match /adoptions/{adoptionId} {
      allow read: if request.auth != null;
      allow create: if request.auth != null;
      allow update: if request.auth != null;
    }

    // Default deny all other access
    match /{document=**} {
      allow read, write: if false;
    }
  }
}
```

## Security Rules for Production

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    
    // Users collection - strict rules
    match /users/{userId} {
      // Only read own data
      allow read: if request.auth.uid == userId;
      
      // Can only create own user during registration
      allow create: if request.auth.uid == userId && 
                       request.resource.data.uid == userId;
      
      // Can only update own user
      allow update: if request.auth.uid == userId;
      
      // Can delete own account
      allow delete: if request.auth.uid == userId;
    }

    // Pets collection
    match /pets/{petId} {
      allow read: if request.auth != null;
      allow create: if request.auth != null && 
                       request.resource.data.ownerId == request.auth.uid;
      allow update: if request.auth != null &&
                       resource.data.ownerId == request.auth.uid;
      allow delete: if request.auth != null &&
                       resource.data.ownerId == request.auth.uid;
    }

    // Deny everything else
    match /{document=**} {
      allow read, write: if false;
    }
  }
}
```

## Testing the Rules

After setting the rules:

1. Build and run your app
2. Try to register a new account
3. Check the Firebase Console → Firestore → Data to verify the user was saved
4. Check the Logs in Firebase Console for any errors

## Troubleshooting

### If you see "CONFIGURATION_NOT_FOUND":
- ✅ Ensure rules are published (green checkmark)
- ✅ Wait a few seconds for rules to propagate
- ✅ Rebuild the app (`Build > Clean Project` then `Build > Rebuild Project`)
- ✅ Clear app data: Settings → Apps → Pet App → Clear Data

### If registration still fails:
- Check Firebase Console → Logs → for error details
- Verify Firebase is properly initialized
- Check that google-services.json is in `app/` folder
- Ensure your Google Play Services and Firebase BOM versions are compatible

## References
- [Firebase Firestore Security Rules](https://firebase.google.com/docs/firestore/security/get-started)
- [Cloud Firestore Best Practices](https://firebase.google.com/docs/firestore/best-practices)

