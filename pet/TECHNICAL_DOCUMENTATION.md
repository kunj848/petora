# Technical Documentation - Google Sign-In & CAPTCHA Implementation

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────┐
│                      Pet Adoption App                        │
├─────────────────────────────────────────────────────────────┤
│                                                              │
│  ┌──────────────────┐     ┌──────────────────┐             │
│  │  RegisterActivity │     │   LoginActivity   │             │
│  ├──────────────────┤     ├──────────────────┤             │
│  │ • Google SignIn  │     │ • Google SignIn  │             │
│  │ • CAPTCHA Verify │     │ • Auto Redirect  │             │
│  │ • Form Validate  │     │ • Auto Login     │             │
│  └────────┬─────────┘     └────────┬─────────┘             │
│           │                        │                        │
│           └──────────┬─────────────┘                        │
│                      ▼                                       │
│          ┌───────────────────────┐                          │
│          │  DashboardActivity    │                          │
│          ├───────────────────────┤                          │
│          │ • Welcome Message     │                          │
│          │ • Logout Menu         │                          │
│          │ • Session Management  │                          │
│          └───────────┬───────────┘                          │
│                      │                                       │
│          ┌───────────┴───────────┐                          │
│          ▼                       ▼                           │
│  ┌─────────────────┐    ┌─────────────────┐               │
│  │GoogleAuthManager│    │ CaptchaManager  │               │
│  ├─────────────────┤    ├─────────────────┤               │
│  │ • Sign In       │    │ • Generate Code │               │
│  │ • Sign Out      │    │ • Verify Code   │               │
│  │ • Token Storage │    │ • Reset Status  │               │
│  └────────┬────────┘    └────────┬────────┘               │
│           │                      │                         │
│    ┌──────┴──────────────────────┴──────┐                 │
│    ▼                                    ▼                  │
│ ┌──────────────────┐         ┌──────────────────┐        │
│ │ SharedPreferences│         │  DBHelper        │        │
│ │ (Encrypted)      │         │  (SQLite)        │        │
│ └──────────────────┘         └──────────────────┘        │
│                                                            │
│  ┌────────────────────────────────────────────┐          │
│  │     Google Play Services                    │          │
│  │  (Google Sign-In Authentication)            │          │
│  └────────────────────────────────────────────┘          │
│                                                            │
└─────────────────────────────────────────────────────────────┘
```

## Class Diagrams

### GoogleAuthManager.java
```java
public class GoogleAuthManager {
    // Constants
    - GOOGLE_CLIENT_ID: String
    - GOOGLE_SIGN_IN_CODE: int
    
    // Fields
    - googleSignInClient: GoogleSignInClient
    - sharedPreferences: SharedPreferences
    - isInitialized: boolean
    
    // Constructor
    + GoogleAuthManager(Context)
    
    // Public Methods
    + isInitialized(): boolean
    + getSignInIntent(): Intent
    + getSignInCode(): int
    + handleSignInResult(Intent): GoogleSignInAccount
    + isLoggedIn(): boolean
    + signOut(Activity): void
    + disconnect(Activity): void
    + getUserName(): String
    + getUserEmail(): String
    + getCurrentUser(): GoogleSignInAccount
    
    // Private Methods
    - initializeGoogleSignIn(): void
    - initializeSharedPreferences(): void
    - saveUserData(GoogleSignInAccount): void
    - clearUserData(): void
}
```

### CaptchaManager.java
```java
public class CaptchaManager {
    // Fields
    - captchaCode: String
    - isCaptchaVerified: boolean
    
    // Constructor
    + CaptchaManager()
    
    // Public Methods
    + generateCaptcha(): void
    + getCaptchaCode(): String
    + verifyCaptcha(String): boolean
    + isCaptchaVerified(): boolean
    + resetCaptchaStatus(): void
    + validateWithServer(String, String): boolean
}
```

## Data Flow Diagrams

### Google Sign-In Flow
```
User → Click "Sign with Google"
       ↓
GoogleAuthManager.getSignInIntent()
       ↓
Google Authentication Dialog
       ↓
User Authenticates with Google
       ↓
handleSignInResult(Intent)
       ↓
GoogleSignInAccount received
       ↓
saveUserData(account)
       ↓
Store in EncryptedSharedPreferences
       ↓
Auto-register or redirect to Dashboard
```

### CAPTCHA Verification Flow
```
CaptchaManager.generateCaptcha()
       ↓
Random 5-6 char code generated
       ↓
Display on UI with checkbox
       ↓
User clicks checkbox to verify
       ↓
CaptchaManager.verifyCaptcha()
       ↓
Checkbox becomes disabled (read-only)
       ↓
Form can be submitted
```

### Registration Flow
```
User fills form
       ↓
Validates:
  ├─ Name (not empty)
  ├─ Email (valid format)
  ├─ Phone (≥10 digits)
  ├─ Password (≥6 chars)
  ├─ Password match
  ├─ CAPTCHA verified ⭐
  └─ Terms agreed
       ↓
Call db.insertUser()
       ↓
Success → Login screen
Failure → Show error
```

### Login Flow
```
User enters credentials
       ↓
Validates:
  ├─ Email (not empty, valid)
  └─ Password (not empty, ≥6 chars)
       ↓
db.checkUser(email, password)
       ↓
Valid → Redirect to Dashboard
Invalid → Show error
       ↓
Check if Google logged in
If yes → Auto-redirect to Dashboard
```

### Logout Flow
```
User clicks menu → Logout
       ↓
GoogleAuthManager.signOut()
       ↓
googleSignInClient.signOut()
       ↓
clearUserData()
       ↓
SharedPreferences cleared
       ↓
Redirect to LoginActivity
```

## File Structure Details

### Activity Files

**RegisterActivity.java** (226 lines)
- Initialization of Google Auth Manager & CAPTCHA Manager
- UI component binding
- Animation setup
- CAPTCHA refresh button handler
- Google Sign-In button handler
- Traditional registration handler
- Form validation logic
- Google user auto-fill logic

**LoginActivity.java** (154 lines)
- Initialization of Google Auth Manager
- Auto-redirect if already logged in
- UI animations
- Traditional login handler
- Google Sign-In button handler
- Account creation for first-time Google users
- Form validation

**DashboardActivity.java** (76 lines)
- Toolbar setup
- Welcome message display
- Menu inflation
- Logout handler
- Back button prevention
- Google user data display

### Auth Manager Files

**GoogleAuthManager.java** (212 lines)
Key features:
- Initialization checks
- Encrypted SharedPreferences
- Google Play Services integration
- Account data persistence
- Session management
- Error handling

**CaptchaManager.java** (76 lines)
Key features:
- Random code generation
- Code validation
- Status tracking
- Reset capability
- Server-side validation placeholder

### Layout Files

**activity_register.xml** (306 lines)
Components:
- ScrollView wrapper
- Card container with elevation
- Title and subtitle
- Input fields (name, email, phone, password)
- CAPTCHA verification section with refresh
- Terms checkbox
- Register button
- Google Sign-In button
- Login link

**activity_login.xml** (175 lines)
Components:
- ScrollView wrapper
- Card container
- Title and subtitle
- Email input
- Password input
- Login button
- Google Sign-In button
- Register link

**activity_dashboard.xml** (105 lines)
Components:
- Toolbar
- ScrollView
- Welcome section
- Features section
- Menu integration points

### Resource Files

**menu/menu_dashboard.xml**
```xml
├── Logout (orderInCategory: 100)
└── Profile (orderInCategory: 100)
```

**drawable/btn_google_bg.xml**
- Red color (#DB4437)
- 8dp corner radius
- Google brand color

**drawable/ic_google.xml**
- Vector drawable
- Google "G" logo
- White color
- 24dp size

### AndroidManifest.xml Changes

**Permissions:**
```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
```

**Metadata:**
```xml
<meta-data
    android:name="com.google.android.gms.version"
    android:value="@integer/google_play_services_version" />
```

## Gradle Configuration

### build.gradle.kts
```gradle
dependencies {
    // Core
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    
    // UI
    implementation("androidx.core:core-splashscreen:1.0.1")
    implementation("com.airbnb.android:lottie:6.3.0")
    implementation("com.google.android.material:material:1.11.0")
    
    // Google Sign-In
    implementation("com.google.android.gms:play-services-auth:21.1.1")
    implementation("com.google.android.gms:play-services-identity:18.1.0")
    
    // Networking
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    
    // Security
    implementation("androidx.security:security-crypto:1.1.0-alpha06")
}
```

## API Methods Reference

### GoogleAuthManager API

```java
// Initialization
GoogleAuthManager(Context context)
boolean isInitialized()

// Sign In
Intent getSignInIntent()
int getSignInCode()
GoogleSignInAccount handleSignInResult(Intent data)

// User Data
String getUserId()
String getUserName()
String getUserEmail()
String getUserPhotoUrl()
GoogleSignInAccount getCurrentUser()

// Session
boolean isLoggedIn()
void signOut(Activity activity)
void disconnect(Activity activity)

// Private
void saveUserData(GoogleSignInAccount account)
void clearUserData()
void initializeGoogleSignIn()
void initializeSharedPreferences()
```

### CaptchaManager API

```java
// Initialization
CaptchaManager()

// Generation
void generateCaptcha()
String getCaptchaCode()

// Verification
boolean verifyCaptcha(String userInput)
boolean isCaptchaVerified()
void resetCaptchaStatus()

// Server (placeholder)
static boolean validateWithServer(String token, String ip)
```

## Error Handling

### GoogleAuthManager Errors
- Missing Client ID → Warning log, graceful degradation
- EncryptedSharedPreferences failure → Fallback to regular SharedPreferences
- Sign-In exception → Caught and logged, null returned
- GoogleSignInClient null → Checked before use

### CaptchaManager Errors
- Null input → Returns false
- Case-insensitive comparison → Handles user mistakes

### RegisterActivity Errors
- Missing fields → Shows field-specific errors
- CAPTCHA not verified → Toast message
- Registration failure → "Email already exists" message
- Google Sign-In not initialized → Setup instruction message

### LoginActivity Errors
- Invalid credentials → Toast message
- Missing fields → Field-specific errors
- Google Sign-In not initialized → Setup instruction message

## Security Implementation

### Encryption
```java
MasterKey masterKey = new MasterKey.Builder(context)
    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
    .build();

EncryptedSharedPreferences.create(
    context,
    "google_auth_prefs",
    masterKey,
    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
)
```

### Input Validation
```
Email: android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
Phone: length >= 10
Password: length >= 6
Password Match: original.equals(confirm)
```

### Token Storage
- Encrypted in SharedPreferences
- Auto-cleared on logout
- Device-level security

## Performance Considerations

### Optimization
- Lazy initialization of managers
- Single instance per activity
- Efficient SharedPreferences access
- Card elevation for smooth rendering
- Animation duration: 800-1000ms

### Memory Usage
- Minimal runtime overhead
- Proper resource cleanup on logout
- No memory leaks in listeners
- Activity lifecycle management

## Testing Strategy

### Unit Tests
- CaptchaManager code generation
- CAPTCHA verification logic
- Input validation functions

### Integration Tests
- Google Sign-In flow
- Database operations
- Session persistence

### UI Tests
- Button clickability
- Form validation display
- Navigation between activities
- Menu functionality

### Manual Tests
- Traditional registration
- Google Sign-In
- CAPTCHA interaction
- Logout functionality
- Dashboard display

## Deployment Checklist

- [ ] Google Client ID configured
- [ ] gradle build successful
- [ ] No compilation warnings
- [ ] All activities launch
- [ ] Traditional auth works
- [ ] CAPTCHA functional
- [ ] Dashboard displays
- [ ] Logout works
- [ ] Google auth configured (optional)
- [ ] Testing complete
- [ ] Code review done
- [ ] Ready for production

---

**Document Version:** 1.0
**Last Updated:** February 2026

