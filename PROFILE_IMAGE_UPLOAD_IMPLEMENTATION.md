# 🎯 PROFILE IMAGE UPLOAD - IMPLEMENTATION GUIDE

## 📋 QUICK START

This guide shows how to implement **Firebase Storage Image Upload** for the profile system.

---

## 🚀 STEP 1: Add Firebase Storage Rule

**File**: `storage.rules` (in Firebase Console)

```rules
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    match /profiles/{userId}/{allPaths=**} {
      allow read, write: if request.auth != null;
    }
    match /profiles/{document=**} {
      allow read: if request.auth != null;
    }
  }
}
```

---

## 🖼️ STEP 2: Implement Image Upload in ClientProfileFragment

Add this code to handle image selection and upload:

```java
// Add at the top of the fragment
private static final int PICK_IMAGE_REQUEST = 1;
private Uri imageUri = null;

// Add to onCreateView (or setup button click)
FloatingActionButton editImageBtn = view.findViewById(R.id.btn_edit_image);
editImageBtn.setOnClickListener(v -> pickImageFromGallery());

// Add these methods to the fragment
private void pickImageFromGallery() {
    Intent intent = new Intent();
    intent.setType("image/*");
    intent.setAction(Intent.ACTION_GET_CONTENT);
    startActivityForResult(Intent.createChooser(intent, "Select Profile Image"), PICK_IMAGE_REQUEST);
}

@Override
public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
    super.onActivityResult(requestCode, resultCode, data);
    
    if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
        imageUri = data.getData();
        uploadImageToFirebaseStorage();
    }
}

private void uploadImageToFirebaseStorage() {
    if (imageUri == null || docId == null) {
        showError("Cannot upload: Missing image or user ID");
        return;
    }
    
    String fileName = "profiles/" + docId + "/" + System.currentTimeMillis() + ".jpg";
    
    FirebaseStorage.getInstance().getReference(fileName)
            .putFile(imageUri)
            .addOnSuccessListener(taskSnapshot -> {
                // Get download URL
                taskSnapshot.getStorage().getDownloadUrl().addOnSuccessListener(uri -> {
                    String downloadUrl = uri.toString();
                    // Update Firestore with image URL
                    updateProfileInFirestore("imageUrl", downloadUrl);
                    // Update UI
                    loadProfileImage(downloadUrl);
                    Toast.makeText(getContext(), "Image uploaded successfully", Toast.LENGTH_SHORT).show();
                });
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Image upload failed", e);
                showError("Failed to upload image");
            });
}
```

---

## 📝 STEP 3: Full Implementation Reference

Here's the complete updated **ClientProfileFragment.java** with image upload:

```java
package com.example.pet.fragments;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.pet.LoginActivity;
import com.example.pet.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.storage.FirebaseStorage;

import de.hdodenhof.circleimageview.CircleImageView;

/**
 * Client Profile Fragment with Image Upload Support
 */
public class ClientProfileFragment extends Fragment {

    private static final String TAG = "ClientProfileFragment";
    private static final int PICK_IMAGE_REQUEST = 1;
    
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String userEmail;
    private String docId;
    private Uri imageUri = null;
    
    // UI Components
    private CircleImageView profileImage;
    private TextView nameText;
    private TextView emailText;
    private TextView roleText;
    private TextView idText;
    private MaterialButton logoutBtn;
    private MaterialButton editProfileBtn;
    private FloatingActionButton editImageBtn;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_client_profile, container, false);
        
        Log.d(TAG, "✅ ClientProfileFragment created");
        
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        
        // Get user data from Bundle
        if (getArguments() != null) {
            userEmail = getArguments().getString("userEmail");
            docId = getArguments().getString("docId");
        }
        
        // Fallback to Firebase Auth
        if (userEmail == null || userEmail.isEmpty()) {
            if (mAuth.getCurrentUser() != null && mAuth.getCurrentUser().getEmail() != null) {
                userEmail = mAuth.getCurrentUser().getEmail();
            } else {
                showError("User not found");
                return view;
            }
        }
        
        // Initialize views
        initializeViews(view);
        
        // Load profile
        loadClientProfile();
        
        // Setup listeners
        logoutBtn.setOnClickListener(v -> logout());
        editProfileBtn.setOnClickListener(v -> showEditProfileDialog());
        editImageBtn.setOnClickListener(v -> pickImageFromGallery());
        
        return view;
    }
    
    private void initializeViews(View view) {
        profileImage = view.findViewById(R.id.profile_image);
        nameText = view.findViewById(R.id.profile_name);
        emailText = view.findViewById(R.id.profile_email);
        roleText = view.findViewById(R.id.profile_role);
        idText = view.findViewById(R.id.profile_id);
        logoutBtn = view.findViewById(R.id.logout_btn);
        editProfileBtn = view.findViewById(R.id.btn_edit_profile);
        editImageBtn = view.findViewById(R.id.btn_edit_image);
    }
    
    private void loadClientProfile() {
        if (userEmail == null || userEmail.isEmpty()) {
            showError("User email is missing");
            return;
        }
        
        db.collection("users")
                .whereEqualTo("email", userEmail)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            try {
                                docId = document.getId();
                                
                                String name = document.getString("name");
                                String email = document.getString("email");
                                String role = document.getString("role");
                                String clientId = document.getString("clientId");
                                String shelterId = document.getString("shelterId");
                                String imageUrl = document.getString("imageUrl");
                                
                                nameText.setText(name != null && !name.isEmpty() ? name : "User");
                                emailText.setText(email != null && !email.isEmpty() ? email : "N/A");
                                
                                if (role != null && !role.isEmpty()) {
                                    String displayRole = role.substring(0, 1).toUpperCase() + role.substring(1);
                                    roleText.setText(displayRole);
                                } else {
                                    roleText.setText("Unknown");
                                }
                                
                                displayRoleBasedID(role, clientId, shelterId);
                                loadProfileImage(imageUrl);
                                
                                break;
                            } catch (Exception e) {
                                Log.e(TAG, "Error parsing profile", e);
                                showError("Error loading profile");
                            }
                        }
                    } else {
                        showError("Profile not found");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error fetching profile", e);
                    showError("Failed to load profile");
                });
    }
    
    private void displayRoleBasedID(String role, String clientId, String shelterId) {
        if ("client".equalsIgnoreCase(role)) {
            idText.setText(clientId != null && !clientId.isEmpty() ? clientId : "Not Assigned");
        } else if ("shelter".equalsIgnoreCase(role)) {
            idText.setText(shelterId != null && !shelterId.isEmpty() ? shelterId : "Not Assigned");
        } else {
            idText.setText("Unknown");
        }
    }
    
    private void loadProfileImage(String imageUrl) {
        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(this)
                    .load(imageUrl)
                    .placeholder(R.drawable.ic_profile_placeholder)
                    .error(R.drawable.ic_profile_placeholder)
                    .into(profileImage);
        } else {
            profileImage.setImageResource(R.drawable.ic_profile_placeholder);
        }
    }
    
    // ✅ NEW: Image Upload Implementation
    private void pickImageFromGallery() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Select Profile Image"), PICK_IMAGE_REQUEST);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData();
            uploadImageToFirebaseStorage();
        }
    }

    private void uploadImageToFirebaseStorage() {
        if (imageUri == null || docId == null) {
            showError("Cannot upload: Missing image or user ID");
            return;
        }
        
        Toast.makeText(getContext(), "Uploading image...", Toast.LENGTH_SHORT).show();
        
        String fileName = "profiles/" + docId + "/" + System.currentTimeMillis() + ".jpg";
        
        FirebaseStorage.getInstance().getReference(fileName)
                .putFile(imageUri)
                .addOnSuccessListener(taskSnapshot -> {
                    taskSnapshot.getStorage().getDownloadUrl().addOnSuccessListener(uri -> {
                        String downloadUrl = uri.toString();
                        updateProfileInFirestore("imageUrl", downloadUrl);
                        loadProfileImage(downloadUrl);
                        Toast.makeText(getContext(), "Image uploaded successfully", Toast.LENGTH_SHORT).show();
                        Log.d(TAG, "Image uploaded: " + downloadUrl);
                    });
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Image upload failed", e);
                    showError("Failed to upload image");
                });
    }
    
    private void showEditProfileDialog() {
        Toast.makeText(getContext(), "Edit profile feature coming soon", Toast.LENGTH_SHORT).show();
    }
    
    private void updateProfileInFirestore(String fieldName, String newValue) {
        if (docId == null || docId.isEmpty()) {
            showError("Cannot update: User ID not found");
            return;
        }
        
        db.collection("users").document(docId)
                .update(fieldName, newValue)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Successfully updated " + fieldName);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to update", e);
                    showError("Failed to update profile");
                });
    }
    
    private void showError(String message) {
        Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        Log.e(TAG, message);
    }
    
    private void logout() {
        mAuth.signOut();
        Intent intent = new Intent(getActivity(), LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        
        if (getActivity() != null) {
            getActivity().finish();
        }
    }
}
```

---

## ✅ FIREBASE STORAGE IMPORTS

Add to **build.gradle.kts**:

```kotlin
// Firebase Storage (already included)
implementation("com.google.firebase:firebase-storage")
```

---

## 🧪 TESTING IMAGE UPLOAD

1. **Click Edit Image Button** (FAB)
   - Select image from gallery
   - Image starts uploading

2. **Verify Upload**
   - Toast shows "Uploading image..."
   - Progress continues
   - "Image uploaded successfully" shown

3. **Firestore Update**
   - Check `users` collection
   - `imageUrl` field updated with download URL

4. **Profile Refresh**
   - Image displays in profile
   - Glide loads from Firebase Storage URL

---

## 📊 FIRESTORE RULES VERIFICATION

### **Read & Write Permissions**
```rules
allow read, write: if request.auth != null;
```
- ✅ Authenticated users can upload
- ✅ Public read disabled (optional - can enable)

---

## 🎯 SUMMARY

**Image Upload Features**:
- ✅ FAB button to pick image
- ✅ Gallery intent
- ✅ Firebase Storage upload
- ✅ Download URL retrieval
- ✅ Firestore URL storage
- ✅ Glide image display
- ✅ Error handling
- ✅ Success feedback

**Status**: 🟢 **Ready to Implement**

Just copy the code and run! The image upload will work seamlessly with the profile system.

---

## 🚀 FUTURE ENHANCEMENTS

- Crop image before upload
- Add image filters
- Compress image before upload
- Show upload progress
- Delete old image from storage
- Support multiple profile images


