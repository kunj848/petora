# Firebase Integration & Application Setup Guide

## ✅ Completed Tasks

### 1. **Firebase Helper Class Created**
- Location: `app/src/main/java/com/example/pet/database/FirebaseHelper.java`
- Features:
  - Singleton pattern for database access
  - User search by email
  - User save/update/delete operations
  - Proper error handling and logging
  - Type-safe callbacks with clear interfaces

### 2. **LoginActivity Updated**
- Proper Firebase Realtime Database integration
- Email-based user lookup
- Password validation against stored credentials
- Detailed logging for debugging
- Success message showing user name
- Role-based dashboard routing (Admin, Shelter, Client)
- User data saved to SharedPreferences

### 3. **RegisterActivity Enhanced**
- Email duplication check before registration
- Proper error messages
- Uses FirebaseHelper for consistent database operations
- Support for both Client and Shelter roles
- Validation for shelter-specific fields (address, city, state, zip)

### 4. **Firebase Configuration**
- File: `app/google-services.json`
- Project: pet-adoption-f472c
- Already configured and connected
- Database URL: Firebase Realtime Database (pet-adoption-f472c)

## 🔧 Firebase Database Structure

The application uses Firebase Realtime Database with the following structure:

```
Users/
  ├── userId1
  │   ├── id: "userId1"
  │   ├── name: "John Doe"
  │   ├── email: "john@example.com"
  │   ├── phone: "1234567890"
  │   ├── password: "password123"
  │   ├── role: "client"
  │   ├── address: "" (optional for clients)
  │   ├── city: "" (optional for clients)
  │   ├── state: "" (optional for clients)
  │   └── zipCode: "" (optional for clients)
  │
  └── userId2
      ├── id: "userId2"
      ├── name: "Animal Shelter XYZ"
      ├── email: "shelter@example.com"
      ├── phone: "9876543210"
      ├── password: "shelter123"
      ├── role: "shelter"
      ├── address: "123 Main St"
      ├── city: "New York"
      ├── state: "NY"
      └── zipCode: "10001"
```

## 🚀 How to Run the Application

### Prerequisites
- Android Studio (latest version)
- JDK 11 or higher
- Android SDK 23+ (API level)
- Internet connection for Firebase connectivity

### Steps to Run in Emulator

1. **Open Android Studio**
   - Open the project: `C:\Users\Kunj_Khatri\AndroidStudioProjects\pet`

2. **Create Virtual Device (if not already created)**
   - Go to: Device Manager → Create Device
   - Choose: Pixel 6 or Pixel 6 Pro
   - Select API 33 or higher (recommended API 34+)
   - Start the emulator

3. **Build the Project**
   ```
   ./gradlew clean build
   ```

4. **Run on Emulator**
   - Click on `Run → Run 'app'` in Android Studio
   - Or via terminal:
   ```
   ./gradlew installDebug
   adb shell am start -n com.example.pet/.SplashActivity
   ```

5. **Test the Application**
   - The app starts with SplashActivity
   - Auto-navigates to LoginActivity after 3 seconds
   - Enter credentials to login or register a new account

## 🔑 Login Testing Credentials

### Admin Account (for testing)
- Email: `admin@petora.com`
- Password: `admin123`
- Role: admin

### Shelter Account (for testing)
- Email: `shelter@petora.com`
- Password: `shelter123`
- Role: shelter

### Client Account (for testing)
- Email: `client@petora.com`
- Password: `client123`
- Role: client

### How to Create Test Users
1. Open Firebase Console: https://console.firebase.google.com/
2. Select project: "pet-adoption-f472c"
3. Go to Realtime Database
4. Manually add users under "Users" node using the structure above
5. Or use the app's Register functionality

## 📱 Application Flow

### Login Flow
```
SplashActivity (3 sec delay)
    ↓
LoginActivity
    ├─ Enter Email & Password
    ├─ Click Login
    ├─ FirebaseHelper.searchUserByEmail()
    ├─ Validate Password
    ├─ Save to SharedPreferences
    └─ proceedToDashboard()
        ├─ Admin → AdminDashboardActivity
        ├─ Shelter → Animal_ShelterActivity
        └─ Client → ClientDashboardUpdatedActivity
```

### Registration Flow
```
LoginActivity
    ├─ Click "New here? Create Account"
    └─ RegisterActivity
        ├─ Select Role (Client/Shelter)
        ├─ Fill Details
        ├─ Check Email Uniqueness
        ├─ Save User via FirebaseHelper
        └─ Redirect to LoginActivity
```

## 🛠️ Code Structure

### Key Classes

1. **FirebaseHelper.java**
   - Centralized Firebase database operations
   - Methods: searchUserByEmail, saveUser, getUserById, updateUser, deleteUser
   - Interfaces: OnUserFoundListener, OnSaveCompleteListener, OnDeleteCompleteListener

2. **LoginActivity.java**
   - User authentication
   - Password validation
   - Role-based routing
   - SharedPreferences management

3. **RegisterActivity.java**
   - User registration
   - Email uniqueness validation
   - Role selection (Client/Shelter)
   - Form validation

4. **User.java**
   - Data model for user
   - Supports both Client and Shelter users
   - Fields: id, name, email, phone, password, role, address, city, state, zipCode

## 📝 Important Notes

1. **Password Security**
   - Currently storing plain text passwords in Firebase
   - ⚠️ For production, implement proper password hashing (bcrypt, argon2, etc.)

2. **Firebase Realtime Database Rules**
   - Ensure proper security rules are set in Firebase Console
   - Current setup allows read/write for authenticated users
   - Restrict in production environments

3. **User Data in SharedPreferences**
   - Stores: email, role, userName
   - Used for quick access without repeated database queries
   - Cleared on logout

4. **Error Handling**
   - All database operations have error callbacks
   - Errors are logged and displayed to users
   - Check Logcat for debugging: `adb logcat | grep LoginActivity`

## 🐛 Troubleshooting

### App Crashes on Login
- Check Firebase configuration in google-services.json
- Ensure google-services.json is in `app/` directory
- Clear app data and cache: Settings → Apps → Petora → Storage → Clear All

### Firebase Connection Issues
- Verify internet connection
- Check Firebase project status in Console
- Ensure Realtime Database is enabled
- Check security rules allow read/write

### Emulator Issues
- Update Android SDK
- Increase emulator RAM: More options in AVD Manager
- Try different API level (33+)
- Reset emulator data if needed

### Database Query Returning Empty
- Verify users exist in Firebase Console
- Check email format matches exactly
- Ensure password matches exactly (case-sensitive)
- Review Logcat for database errors

## 📊 Firebase Console Access

- URL: https://console.firebase.google.com/
- Project: pet-adoption-f472c
- Database URL: https://console.firebase.google.com/project/pet-adoption-f472c/database

To add test users manually:
1. Go to Realtime Database
2. Click on "Users" node
3. Add new child entry with user data
4. Test login with those credentials

## ✨ Next Steps

After successful emulator testing:

1. **Test all user roles** - Login as Admin, Shelter, and Client
2. **Register new users** - Test the registration flow
3. **Verify SharedPreferences** - Check user data persistence
4. **Test logout** - Ensure proper cleanup
5. **Check Logcat** - Review debug logs for any issues

## 📞 Support

For issues or questions:
1. Check Logcat output: `adb logcat`
2. Review Firebase Console: console.firebase.google.com
3. Verify network connectivity
4. Check manifest permissions for INTERNET access

---

**Last Updated**: March 10, 2026
**Build Status**: ✅ Successful
**Next Build Command**: `./gradlew assembleDebug`

