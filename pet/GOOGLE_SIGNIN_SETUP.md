# Pet Adoption App - Google Sign-In & CAPTCHA Implementation Guide

## Overview
This guide explains how to set up and use the Google Sign-In and CAPTCHA verification features in your Pet Adoption Android app.

## Features Implemented

### 1. Google Sign-In Integration
- **SignUp with Google**: Users can create an account using their Google account
- **Login with Google**: Users can log in with their Google credentials
- **Logout**: Users can log out, which clears their session and returns to the login screen
- **Secure Token Storage**: Google tokens are stored securely using EncryptedSharedPreferences

### 2. CAPTCHA Verification
- **Client-side CAPTCHA**: Random 5-6 character alphanumeric codes
- **Refresh CAPTCHA**: Users can refresh the CAPTCHA code
- **Auto-verification for Google Users**: Google users automatically pass CAPTCHA

### 3. Enhanced Security
- Encrypted SharedPreferences for storing user data
- Secure password handling
- Input validation for all forms

## Setup Instructions

### Step 1: Configure Google API Project

1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Create a new project or select existing one
3. Enable the Google+ API:
   - Navigate to "APIs & Services" > "Library"
   - Search for "Google+ API"
   - Click "Enable"

4. Create OAuth 2.0 Credentials:
   - Go to "APIs & Services" > "Credentials"
   - Click "Create Credentials" > "OAuth client ID"
   - Choose "Android" as application type
   - You'll need your app's SHA-1 fingerprint:
   
   ```bash
   # Get SHA-1 fingerprint from your keystore
   keytool -list -v -keystore ~/.android/debug.keystore
   # Password: android
   ```

5. Add the following to your credentials:
   - Package name: `com.example.pet`
   - SHA-1 fingerprint: [Your app's SHA-1]

6. Copy your Google Client ID

### Step 2: Update GoogleAuthManager.java

In `app/src/main/java/com/example/pet/auth/GoogleAuthManager.java`, replace the placeholder:

```java
.requestIdToken("YOUR_GOOGLE_CLIENT_ID") // Replace with your actual Google Client ID
```

With your actual Client ID from Step 1.

### Step 3: Add Google Services Configuration

Create a `google-services.json` file in the `app/` directory:

```json
{
  "type": "service_account",
  "project_id": "your-project-id",
  "private_key_id": "your-key-id",
  "private_key": "your-private-key",
  "client_email": "your-email@appspot.gserviceaccount.com",
  "client_id": "your-client-id",
  "auth_uri": "https://accounts.google.com/o/oauth2/auth",
  "token_uri": "https://oauth2.googleapis.com/token",
  "auth_provider_x509_cert_url": "https://www.googleapis.com/oauth2/v1/certs",
  "client_x509_cert_url": "your-cert-url"
}
```

### Step 4: Build and Deploy

```bash
cd C:\Users\Kunj_Khatri\Downloads\Pet
.\gradlew.bat clean build
.\gradlew.bat installDebug
```

## File Structure

```
app/src/main/
├── java/com/example/pet/
│   ├── RegisterActivity.java          # Registration with CAPTCHA & Google Sign-In
│   ├── LoginActivity.java             # Login with CAPTCHA & Google Sign-In
│   ├── DashboardActivity.java         # Main dashboard with logout
│   ├── MainActivity.java              # Original main activity
│   ├── SplashActivity.java            # Splash screen
│   ├── auth/
│   │   ├── GoogleAuthManager.java     # Google Sign-In management
│   │   └── CaptchaManager.java        # CAPTCHA verification logic
│   └── database/
│       └── DBHelper.java              # Database operations
├── res/
│   ├── layout/
│   │   ├── activity_register.xml      # Registration UI with Google button
│   │   ├── activity_login.xml         # Login UI with Google button
│   │   ├── activity_dashboard.xml     # Dashboard with logout menu
│   │   ├── activity_main.xml          # Main activity layout
│   │   └── activity_splash_screen.xml # Splash screen
│   ├── drawable/
│   │   ├── btn_google_bg.xml          # Google button background
│   │   ├── ic_google.xml              # Google icon
│   │   ├── btn_modern_bg.xml          # Regular button background
│   │   ├── card_bg.xml                # Card background
│   │   └── edittext_modern_bg.xml     # EditText background
│   └── menu/
│       └── menu_dashboard.xml         # Dashboard menu (logout option)
├── AndroidManifest.xml                # Updated with permissions
└── build.gradle.kts                   # Updated dependencies
```

## Key Classes and Methods

### GoogleAuthManager.java
- `getSignInIntent()`: Returns the Google Sign-In Intent
- `handleSignInResult(Intent data)`: Processes Sign-In result
- `isLoggedIn()`: Check if user is logged in
- `signOut(Activity activity)`: Sign out the user
- `getUserName()`, `getUserEmail()`: Get stored user data

### CaptchaManager.java
- `generateCaptcha()`: Generate new CAPTCHA code
- `verifyCaptcha(String userInput)`: Verify user input
- `isCaptchaVerified()`: Check verification status

### RegisterActivity.java
- Handles both traditional registration and Google Sign-In
- Validates form with CAPTCHA check
- Pre-fills form with Google account data

### LoginActivity.java
- Handles both traditional login and Google Sign-In
- Checks if user is already logged in with Google
- Auto-redirects to dashboard if already authenticated

### DashboardActivity.java
- Displays personalized welcome message
- Menu with logout option
- Shows user data from Google or database

## API Integration Points

### Current Implementation
- Local CAPTCHA verification (client-side only)
- Google Sign-In with ID token validation
- Encrypted local storage using SharedPreferences

### Future Enhancements
- Server-side CAPTCHA validation using reCAPTCHA v3
- Firebase Authentication integration
- Multi-factor authentication (MFA)
- Biometric login support

## Dependencies Added

```gradle
// Google Play Services
implementation("com.google.android.gms:play-services-auth:21.1.1")
implementation("com.google.android.gms:play-services-identity:18.1.0")

// Retrofit (for future server calls)
implementation("com.squareup.retrofit2:retrofit:2.11.0")
implementation("com.squareup.retrofit2:converter-gson:2.11.0")

// Security
implementation("androidx.security:security-crypto:1.1.0-alpha06")
```

## Testing

### Test Google Sign-In
1. Run the app on an emulator or device with Google Play Services
2. Go to Register or Login screen
3. Click "Sign up with Google" or "Sign in with Google"
4. Complete Google authentication
5. Verify user data is saved and displayed

### Test CAPTCHA
1. Go to Register screen
2. Enter all required fields
3. Leave CAPTCHA unchecked - registration should fail
4. Click CAPTCHA refresh icon to get new code
5. Check the checkbox to verify CAPTCHA
6. Complete registration

### Test Logout
1. Login to the app
2. Click the menu (three dots) in the top right
3. Select "Logout"
4. Verify return to login screen

## Troubleshooting

### Google Sign-In not working
- Verify SHA-1 fingerprint matches in Google Cloud Console
- Ensure `google-services.json` is in correct location
- Check that Google Play Services are installed on device/emulator
- Verify internet connectivity

### CAPTCHA not showing
- Check that checkbox ID matches in XML and Java
- Verify checkbox is being enabled/disabled correctly
- Check for layout inflation errors

### Build Errors
- Clean build cache: `gradlew clean`
- Sync Gradle: `gradlew build --refresh-dependencies`
- Check Java version compatibility (Java 11+)
- Verify all imports are correct

## Security Notes

1. **Client ID**: Keep your Google Client ID confidential
2. **Database**: Ensure user passwords are hashed (use BCrypt in production)
3. **Tokens**: Never log user tokens or sensitive data
4. **HTTPS**: Always use HTTPS for server communication
5. **Encryption**: Use EncryptedSharedPreferences for sensitive data

## License
This implementation follows Android best practices and Google's authentication guidelines.

## Support
For issues or questions:
1. Check the troubleshooting section
2. Review logcat output for errors
3. Verify all configuration steps are complete
4. Check Google Cloud Console for API permissions

