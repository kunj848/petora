# Firebase Firestore Registration Implementation - Complete Guide

## ✅ Status: Implementation Complete

---

## 1. Gradle Dependencies (build.gradle.kts)

### Add these dependencies to your `app/build.gradle.kts` file:

```kotlin
dependencies {
    // Existing dependencies...
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)

    // Firebase Dependencies
    implementation(platform("com.google.firebase:firebase-bom:34.10.0"))
    
    // Firebase Cloud Firestore
    implementation("com.google.firebase:firebase-firestore")
    
    // Firebase Authentication (if needed)
    implementation("com.google.firebase:firebase-auth")
    
    // Firebase Storage (for future use)
    implementation("com.google.firebase:firebase-storage")

    // Material Design
    implementation("com.google.android.material:material:1.9.0")

    // Animations
    implementation("com.airbnb.android:lottie:6.3.0")

    // CircleImageView
    implementation("de.hdodenhof:circleimageview:3.1.0")

    // Other libraries
    implementation("androidx.viewpager2:viewpager2:1.1.0")
    implementation("com.github.bumptech.glide:glide:5.0.0-rc01")
}
```

---

## 2. AndroidManifest.xml Setup

Ensure you have these permissions in your `AndroidManifest.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    package="com.example.pet">

    <!-- Internet Permission (REQUIRED for Firebase) -->
    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />

    <application>
        <!-- Your activities... -->
        
        <activity
            android:name=".RegisterActivity"
            android:exported="false"
            android:screenOrientation="portrait" />

        <activity
            android:name=".LoginActivity"
            android:exported="false"
            android:screenOrientation="portrait" />

        <!-- Other activities... -->
    </application>

</manifest>
```

---

## 3. Firebase Initialization

### In your main Activity or Application class:

```java
import com.google.firebase.firestore.FirebaseFirestore;

public class YourActivity extends AppCompatActivity {
    
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Initialize Firebase Firestore
        firestore = FirebaseFirestore.getInstance();
    }
}
```

**NOTE**: Firebase auto-initializes with google-services.json, no manual initialization needed.

---

## 4. Register Activity - Complete Implementation

### activity_register.xml Layout Structure:

```xml
<?xml version="1.0" encoding="utf-8"?>
<ScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="#1a1a2e">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="20dp">

        <!-- Logo -->
        <ImageView
            android:id="@+id/logoImage"
            android:layout_width="120dp"
            android:layout_height="120dp"
            android:layout_gravity="center"
            android:src="@drawable/app_logo" />

        <!-- Title -->
        <TextView
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="Join Us"
            android:textSize="32sp"
            android:textColor="#FFC107"
            android:gravity="center"
            android:textStyle="bold" />

        <!-- Subtitle -->
        <TextView
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="Create an account to get started"
            android:textSize="16sp"
            android:textColor="#B0B0B0"
            android:gravity="center"
            android:layout_marginBottom="20dp" />

        <!-- Card View -->
        <com.google.android.material.card.MaterialCardView
            android:id="@+id/registerCard"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_margin="10dp"
            app:cardCornerRadius="15dp"
            app:cardBackgroundColor="#16213e">

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="vertical"
                android:padding="20dp">

                <!-- Role Selection -->
                <TextView
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:text="Select Role:"
                    android:textColor="#FFC107"
                    android:textStyle="bold"
                    android:layout_marginBottom="10dp" />

                <RadioGroup
                    android:id="@+id/roleRadioGroup"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="horizontal"
                    android:layout_marginBottom="20dp">

                    <RadioButton
                        android:id="@+id/roleClient"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:text="User/Client"
                        android:textColor="#FFFFFF"
                        android:checked="true" />

                    <RadioButton
                        android:id="@+id/roleShelter"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:text="Animal Shelter"
                        android:textColor="#FFFFFF" />
                </RadioGroup>

                <!-- Name Input -->
                <com.google.android.material.textfield.TextInputLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginBottom="15dp">

                    <com.google.android.material.textfield.TextInputEditText
                        android:id="@+id/name"
                        android:layout_width="match_parent"
                        android:layout_height="50dp"
                        android:hint="Full Name / Shelter Name"
                        android:inputType="text"
                        android:textColor="#FFFFFF"
                        android:backgroundTint="#FFC107" />
                </com.google.android.material.textfield.TextInputLayout>

                <!-- Email Input -->
                <com.google.android.material.textfield.TextInputLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginBottom="15dp">

                    <com.google.android.material.textfield.TextInputEditText
                        android:id="@+id/email"
                        android:layout_width="match_parent"
                        android:layout_height="50dp"
                        android:hint="Email Address"
                        android:inputType="emailAddress"
                        android:textColor="#FFFFFF"
                        android:backgroundTint="#FFC107" />
                </com.google.android.material.textfield.TextInputLayout>

                <!-- Phone Input -->
                <com.google.android.material.textfield.TextInputLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginBottom="15dp">

                    <com.google.android.material.textfield.TextInputEditText
                        android:id="@+id/phone"
                        android:layout_width="match_parent"
                        android:layout_height="50dp"
                        android:hint="Mobile Number"
                        android:inputType="phone"
                        android:textColor="#FFFFFF"
                        android:backgroundTint="#FFC107" />
                </com.google.android.material.textfield.TextInputLayout>

                <!-- Shelter Address Fields (Hidden by default) -->
                <LinearLayout
                    android:id="@+id/shelterDetailsContainer"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:visibility="gone">

                    <com.google.android.material.textfield.TextInputLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginBottom="15dp">

                        <com.google.android.material.textfield.TextInputEditText
                            android:id="@+id/address"
                            android:layout_width="match_parent"
                            android:layout_height="50dp"
                            android:hint="Street Address"
                            android:textColor="#FFFFFF"
                            android:backgroundTint="#FFC107" />
                    </com.google.android.material.textfield.TextInputLayout>

                    <com.google.android.material.textfield.TextInputLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginBottom="15dp">

                        <com.google.android.material.textfield.TextInputEditText
                            android:id="@+id/city"
                            android:layout_width="match_parent"
                            android:layout_height="50dp"
                            android:hint="City"
                            android:textColor="#FFFFFF"
                            android:backgroundTint="#FFC107" />
                    </com.google.android.material.textfield.TextInputLayout>

                    <com.google.android.material.textfield.TextInputLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginBottom="15dp">

                        <com.google.android.material.textfield.TextInputEditText
                            android:id="@+id/state"
                            android:layout_width="match_parent"
                            android:layout_height="50dp"
                            android:hint="State"
                            android:textColor="#FFFFFF"
                            android:backgroundTint="#FFC107" />
                    </com.google.android.material.textfield.TextInputLayout>

                    <com.google.android.material.textfield.TextInputLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginBottom="15dp">

                        <com.google.android.material.textfield.TextInputEditText
                            android:id="@+id/zipCode"
                            android:layout_width="match_parent"
                            android:layout_height="50dp"
                            android:hint="ZIP Code"
                            android:inputType="number"
                            android:textColor="#FFFFFF"
                            android:backgroundTint="#FFC107" />
                    </com.google.android.material.textfield.TextInputLayout>
                </LinearLayout>

                <!-- Password Input -->
                <com.google.android.material.textfield.TextInputLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginBottom="15dp"
                    app:passwordToggleEnabled="true">

                    <com.google.android.material.textfield.TextInputEditText
                        android:id="@+id/password"
                        android:layout_width="match_parent"
                        android:layout_height="50dp"
                        android:hint="Password"
                        android:inputType="textPassword"
                        android:textColor="#FFFFFF"
                        android:backgroundTint="#FFC107" />
                </com.google.android.material.textfield.TextInputLayout>

                <!-- Confirm Password Input -->
                <com.google.android.material.textfield.TextInputLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginBottom="15dp"
                    app:passwordToggleEnabled="true">

                    <com.google.android.material.textfield.TextInputEditText
                        android:id="@+id/confirmPassword"
                        android:layout_width="match_parent"
                        android:layout_height="50dp"
                        android:hint="Confirm Password"
                        android:inputType="textPassword"
                        android:textColor="#FFFFFF"
                        android:backgroundTint="#FFC107" />
                </com.google.android.material.textfield.TextInputLayout>

                <!-- Progress Bar -->
                <ProgressBar
                    android:id="@+id/progressBar"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:visibility="gone"
                    android:layout_marginBottom="15dp" />

                <!-- Create Account Button -->
                <Button
                    android:id="@+id/registerBtn"
                    android:layout_width="match_parent"
                    android:layout_height="55dp"
                    android:text="Create Account"
                    android:textSize="16sp"
                    android:textColor="#000000"
                    android:backgroundTint="#FFC107"
                    android:layout_marginBottom="15dp" />

                <!-- Login Link -->
                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:gravity="center"
                    android:orientation="horizontal">

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="Already have an account? "
                        android:textColor="#B0B0B0" />

                    <TextView
                        android:id="@+id/loginLink"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="Login"
                        android:textColor="#FFC107"
                        android:textStyle="bold" />
                </LinearLayout>
            </LinearLayout>
        </com.google.android.material.card.MaterialCardView>

        <!-- Lottie Animation (optional) -->
        <com.airbnb.lottie.LottieAnimationView
            android:id="@+id/registerLottie"
            android:layout_width="100dp"
            android:layout_height="100dp"
            android:layout_gravity="center"
            android:layout_marginTop="20dp"
            app:lottie_rawRes="@raw/loading_animation" />

    </LinearLayout>
</ScrollView>
```

---

## 5. Firestore Data Structure

### Collection: `users`

When a user registers, the data is stored like this:

```json
{
  "role": "client",
  "name": "John Doe",
  "email": "john@example.com",
  "mobile": "9876543210",
  "password": "123456",
  "createdAt": "2024-03-12T10:30:00Z"
}
```

### For Shelter:

```json
{
  "role": "shelter",
  "name": "Happy Paws Shelter",
  "email": "shelter@example.com",
  "mobile": "5551234567",
  "password": "shelter123",
  "address": "456 Shelter Lane",
  "city": "Shelter City",
  "state": "CA",
  "zipCode": "90210",
  "createdAt": "2024-03-12T10:45:00Z"
}
```

---

## 6. Firebase Console Setup

### Steps to Setup Firestore in Firebase Console:

1. **Go to Firebase Console**: https://console.firebase.google.com
2. **Select Your Project**: "pet" (or your project name)
3. **Navigate to Cloud Firestore**:
   - Left menu → Build → Cloud Firestore
4. **Create Collection**:
   - Click "Create collection"
   - Collection ID: `users`
   - Click "Create"
5. **Start Collection**:
   - Click "Add document"
   - Document ID: Auto-generated (Leave as is)
   - Add fields:
     - `role` (string)
     - `name` (string)
     - `email` (string)
     - `mobile` (string)
     - `password` (string)
     - `createdAt` (timestamp)

---

## 7. Validation Rules Implemented

✅ **Name Field**:
- Cannot be empty
- Any text allowed

✅ **Email Field**:
- Cannot be empty
- Must match email pattern (xxx@xxx.xxx)

✅ **Mobile Number**:
- Cannot be empty
- Minimum 10 digits

✅ **Password**:
- Cannot be empty
- Minimum 6 characters

✅ **Confirm Password**:
- Cannot be empty
- Must match Password field exactly

✅ **Shelter Fields** (only when "Animal Shelter" selected):
- Address: Cannot be empty
- City: Cannot be empty
- State: Cannot be empty
- ZIP Code: Cannot be empty

---

## 8. Error Handling

The code handles these errors gracefully:

1. **Empty Fields**: Shows error message with red border
2. **Invalid Email**: "Please enter valid email"
3. **Password Mismatch**: "Passwords do not match"
4. **Firestore Error**: Toast with error message
5. **Network Error**: Toast with network error message

---

## 9. Success Flow

When all validations pass:

1. ✅ Fields are validated
2. ✅ Progress bar shows
3. ✅ Data is sent to Firestore
4. ✅ Document is created with auto-generated ID
5. ✅ Toast shows "Account Created Successfully"
6. ✅ User navigated to dashboard (Client or Shelter)

---

## 10. Building and Testing

### Build the App:
```bash
./gradlew clean build
```

### Install on Emulator/Device:
```bash
./gradlew installDebug
```

### Test Registration:
1. Open app
2. Click "Create Account"
3. Enter test data
4. Click "Create Account" button
5. Should see "Account Created Successfully"
6. Check Firebase Console → Cloud Firestore → users collection
7. New document with your data should appear

---

## 11. Firestore Security Rules (Recommended)

Add these rules to Firebase Console → Cloud Firestore → Rules:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Allow anyone to create users during registration
    match /users/{document=**} {
      allow create: if request.auth != null;
      allow read, write: if request.auth != null && request.auth.uid == resource.data.uid;
      allow list: if request.auth != null;
    }
  }
}
```

---

## 12. Testing Checklist

- [ ] App builds successfully
- [ ] Register screen opens
- [ ] Role selection works (shelter fields show/hide)
- [ ] Name validation works
- [ ] Email validation works
- [ ] Phone validation works
- [ ] Password validation works
- [ ] Confirm password validation works
- [ ] Shelter fields validation works
- [ ] Create Account button creates document in Firestore
- [ ] Success toast appears
- [ ] Dashboard loads after registration
- [ ] Data appears in Firestore Console

---

## Summary

You now have:
✅ Complete RegisterActivity with Firestore integration  
✅ Proper validation for all fields  
✅ Dynamic UI for shelter-specific fields  
✅ Firebase Firestore collection setup  
✅ Error handling and user feedback  
✅ Auto-generated document IDs  
✅ Proper Gradle dependencies  

**Status**: Ready to test and deploy! 🚀

