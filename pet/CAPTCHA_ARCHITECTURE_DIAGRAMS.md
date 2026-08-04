# CAPTCHA Implementation - Architecture & Flow Diagrams

## 🏗️ System Architecture

```
┌─────────────────────────────────────────────────────────┐
│                  RegisterActivity                        │
│                                                          │
│  ┌──────────────────────────────────────────────────┐   │
│  │  onCreate()                                      │   │
│  │  • Initialize CaptchaManager                     │   │
│  │  • Bind UI views                                 │   │
│  │  • Display initial CAPTCHA code                  │   │
│  │  • Setup event listeners                         │   │
│  └──────────────────────────────────────────────────┘   │
│                                                          │
│  ┌─────────────────────────────────────────────────┐   │
│  │  Refresh Button Listener                        │   │
│  │  └─> generateCaptcha()                          │   │
│  │  └─> displayCaptchaCode()                       │   │
│  │  └─> clearInput()                               │   │
│  │  └─> showToast()                                │   │
│  └─────────────────────────────────────────────────┘   │
│                                                          │
│  ┌─────────────────────────────────────────────────┐   │
│  │  Input TextWatcher                              │   │
│  │  └─> onTextChanged()                            │   │
│  │      └─> verifyCaptcha()                        │   │
│  │          └─> updateCheckbox()                   │   │
│  │          └─> showError/clear()                  │   │
│  └─────────────────────────────────────────────────┘   │
│                                                          │
│  ┌─────────────────────────────────────────────────┐   │
│  │  Register Button Listener                       │   │
│  │  └─> validateForm()                             │   │
│  │      └─> Check CAPTCHA verified                 │   │
│  │      └─> registerUser() or showError()          │   │
│  └─────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────┘
         │
         │
         v
┌─────────────────────────────────────────────────────────┐
│              CaptchaManager                              │
│                                                          │
│  Properties:                                            │
│  • captchaCode : String                                 │
│  • isCaptchaVerified : Boolean                          │
│  • attemptCount : int                                   │
│  • MAX_ATTEMPTS : int = 3                               │
│                                                          │
│  Methods:                                               │
│  • generateCaptcha()         ← Generate random code    │
│  • getCaptchaCode()          ← Get current code        │
│  • verifyCaptcha(userInput)  ← Verify input            │
│  • isCaptchaVerified()       ← Check status            │
│  • getRemainingAttempts()    ← Get attempts left       │
│  • isMaxAttemptsExceeded()   ← Check if locked         │
│  • resetCaptchaStatus()      ← Reset status            │
└─────────────────────────────────────────────────────────┘
         │
         │
         v
┌─────────────────────────────────────────────────────────┐
│              UI Components                               │
│                                                          │
│  • captchaCodeDisplay (TextView)   ← Shows code        │
│  • captchaInput (EditText)         ← User input        │
│  • captchaRefresh (Button)         ← Refresh button    │
│  • captchaCheckbox (CheckBox)      ← Status indicator  │
│                                                          │
│  Drawables:                                             │
│  • captcha_display_bg.xml          ← Display styling   │
│  • btn_captcha_refresh.xml         ← Button styling    │
└─────────────────────────────────────────────────────────┘
```

---

## 📊 Data Flow Diagram

```
USER INPUT FLOW:
─────────────────

User Opens Register Screen
           │
           v
captchaManager.generateCaptcha()
           │
           ├─ Create random code (5-6 chars)
           ├─ Store in captchaCode variable
           └─ Set isCaptchaVerified = false
           │
           v
displayCaptchaCode()
           │
           ├─ Get captchaCode from manager
           └─ Update captchaCodeDisplay TextView
           │
           v
User Sees Code (e.g., "ABCDE")
           │
           v
User Types in captchaInput EditText
           │
           v
TextWatcher.onTextChanged() triggered
           │
           ├─ Get input text
           ├─ Call captchaManager.verifyCaptcha(input)
           │
           v
verifyCaptcha() Logic:
           │
           ├─ input.trim().equalsIgnoreCase(captchaCode)
           │
           ├─ YES ─> Set isCaptchaVerified = true
           │         Update checkbox.setChecked(true)
           │         Clear error message
           │
           └─ NO ──> Set isCaptchaVerified = false
                     Show error message
                     If length matches: "CAPTCHA does not match"


REFRESH BUTTON FLOW:
───────────────────

User Clicks Refresh Button
           │
           v
captchaRefresh.setOnClickListener() triggered
           │
           ├─ captchaManager.generateCaptcha()
           ├─ displayCaptchaCode()
           ├─ captchaInput.setText("")
           ├─ captchaCheckbox.setChecked(false)
           └─ Toast.makeText("New CAPTCHA generated")


FORM SUBMISSION FLOW:
─────────────────────

User Clicks Register Button
           │
           v
validateForm()
           │
           ├─ Validate name (not empty)
           ├─ Validate email (valid format)
           ├─ Validate phone (10+ digits)
           ├─ Validate password (6+ chars)
           ├─ Validate passwords match
           │
           ├─ CAPTCHA CHECK:
           │  ├─ if (!captchaCheckbox.isChecked())
           │  │  └─ Show error "Complete CAPTCHA"
           │  │  └─ Return false
           │  │
           │  └─ if (!captchaManager.isCaptchaVerified())
           │     └─ Show error "Complete CAPTCHA"
           │     └─ Return false
           │
           ├─ Validate agreeTerms is checked
           │
           ├─ Return true if ALL checks pass
           │
           v
registerUser() / registerGoogleUser()
           │
           v
db.insertUser() or proceed to DashboardActivity
```

---

## 🔄 State Machine Diagram

```
                    ┌──────────────────┐
                    │    INITIAL       │
                    │   State          │
                    └────────┬─────────┘
                             │
                     (Activity starts)
                             │
                             v
    ┌────────────────────────────────────────────┐
    │       CAPTCHA_GENERATED                    │
    │  Code displayed, waiting for user          │
    └────────────────────────────────────────────┘
             │                      │
             │                      │
    (user types)           (user clicks refresh)
             │                      │
             v                      v
    ┌──────────────┐         ┌──────────────┐
    │  VERIFYING   │         │  REFRESHING  │
    │  Real-time   │         │  Generate    │
    │  check       │         │  new code    │
    │              │         │              │
    └──────────────┘         └──────────────┘
             │                      │
    ┌────────┴───────┐              │
    │                │              │
   YES               NO             │
    │                │              │
    v                v              v
┌─────────┐   ┌─────────┐    ┌─────────┐
│VERIFIED │   │MISMATCH │    │GENERATED│
│Checkbox │   │Error    │    │New code │
│checked  │   │shown    │    │updated  │
│Can sub- │   │User can │    │input    │
│mit form │   │retry or │    │cleared  │
│         │   │refresh  │    │         │
└────┬────┘   └────┬────┘    └────┬────┘
     │             │              │
     │             │              │
     └─────────────┴──────────────┘
               │
          (user re-enters code)
               │
               v
      ┌─────────────────┐
      │ FORM_SUBMISSION │
      │ Register button │
      │     clicked     │
      └────────┬────────┘
               │
         (validateForm)
               │
         ┌─────┴─────┐
         │           │
        YES          NO
         │           │
         v           v
    ┌────────┐   ┌──────────┐
    │SUCCESS │   │ INVALID  │
    │User    │   │Show error│
    │regis-  │   │message   │
    │tered  │   │Focus field│
    │        │   │          │
    └────────┘   └──────────┘
                      │
                      v
                 Return to
                 CAPTCHA_GENERATED
```

---

## 🎯 Class Interaction Diagram

```
                    ┌─────────────────────┐
                    │ RegisterActivity    │
                    │                     │
                    │ - onCreate()        │
                    │ - handleListeners() │
                    │ - validateForm()    │
                    │ - registerUser()    │
                    └──────────┬──────────┘
                               │
                               │ uses
                               v
                    ┌─────────────────────┐
                    │  CaptchaManager     │
                    │                     │
                    │ - generateCaptcha() │
                    │ - verifyCaptcha()   │
                    │ - getCaptchaCode()  │
                    │ - isCaptchaVerified│
                    └─────────────────────┘


                    ┌─────────────────────┐
                    │  DBHelper           │
                    │                     │
                    │ - insertUser()      │
                    │ - checkUser()       │
                    └─────────────────────┘
                    (used for registration)


                    ┌─────────────────────┐
                    │ GoogleAuthManager   │
                    │                     │
                    │ - getSignInIntent() │
                    │ - handleSignInResult│
                    │ - isLoggedIn()      │
                    └─────────────────────┘
                    (used for Google Sign-In)


┌────────────────────────────────────────────┐
│            UI Components                   │
│ ┌────────────────────────────────────────┐ │
│ │ TextView captchaCodeDisplay            │ │
│ │ EditText captchaInput                  │ │
│ │ Button captchaRefresh                  │ │
│ │ CheckBox captchaCheckbox               │ │
│ │ Button registerBtn                     │ │
│ │ ... (other form fields)                │ │
│ └────────────────────────────────────────┘ │
└────────────────────────────────────────────┘
```

---

## 🔐 Verification Logic Flow

```
User Input: "abcde"
     │
     v
captchaManager.verifyCaptcha("abcde")
     │
     ├─ Check if input is null or empty
     │  └─ NO: Continue
     │
     ├─ Check if input == "GOOGLE_AUTH"
     │  └─ NO: Continue (Google Sign-In bypass)
     │
     ├─ Trim and convert to uppercase
     │  └─ Result: "ABCDE"
     │
     ├─ Compare with stored captchaCode: "ABCDE"
     │  │
     │  ├─ equalsIgnoreCase match?
     │  │  │
     │  │  ├─ YES ──> isCaptchaVerified = true
     │  │  │           attemptCount = 0
     │  │  │           return true
     │  │  │
     │  │  └─ NO ───> attemptCount++
     │  │             return false
     │
     v
TextWatcher Updates UI:
     │
     ├─ if (verifyCaptcha returned true)
     │  └─ captchaCheckbox.setChecked(true)
     │     Clear error message
     │
     └─ if (verifyCaptcha returned false)
        └─ Show error message
           Keep checkbox unchecked
```

---

## 📱 UI Layout Hierarchy

```
ScrollView (Root)
    │
    └─ LinearLayout (Vertical)
        │
        ├─ LinearLayout registerContainer
        │  │
        │  ├─ TextView (Title: "Create Account")
        │  ├─ TextView (Subtitle)
        │  ├─ View (Divider)
        │  │
        │  ├─ EditText name
        │  ├─ EditText email
        │  ├─ EditText phone
        │  ├─ EditText password
        │  ├─ EditText confirmPassword
        │  │
        │  ├─ LinearLayout (CAPTCHA Section)
        │  │  │
        │  │  ├─ LinearLayout (Code + Refresh)
        │  │  │  │
        │  │  │  ├─ FrameLayout
        │  │  │  │  └─ TextView captchaCodeDisplay
        │  │  │  │
        │  │  │  └─ Button captchaRefresh
        │  │  │
        │  │  ├─ EditText captchaInput
        │  │  │
        │  │  └─ CheckBox captchaCheckbox (hidden)
        │  │
        │  ├─ LinearLayout (Terms)
        │  │  ├─ CheckBox agreeTerms
        │  │  └─ TextView (Text)
        │  │
        │  ├─ Button registerBtn
        │  │
        │  ├─ LinearLayout (Divider + OR)
        │  │
        │  ├─ LinearLayout googleSignInBtn
        │  │  ├─ ImageView (Google icon)
        │  │  └─ TextView ("Sign up with Google")
        │  │
        │  ├─ ProgressBar googleSignInProgress
        │  │
        │  └─ TextView loginLink
```

---

## 🔄 Sequence Diagram

```
User          RegisterActivity      CaptchaManager      Database
 │                  │                    │                 │
 ├─ Open Screen──────>                   │                 │
 │                  │                    │                 │
 │                  ├─ onCreate()────────>                 │
 │                  │                    │                 │
 │                  │<─ generateCaptcha()│                 │
 │                  │  Returns: "ABCDE"  │                 │
 │                  │                    │                 │
 │                  ├─ displayCaptchaCode()                │
 │                  │  Updates TextView                    │
 │                  │                    │                 │
 │<─ See Code ───────                    │                 │
 │  "ABCDE"         │                    │                 │
 │                  │                    │                 │
 ├─ Type "abcde"───→│                    │                 │
 │                  │                    │                 │
 │                  ├─ onTextChanged()──→│                 │
 │                  │   input: "abcde"   │                 │
 │                  │                    │                 │
 │                  │<─ verifyCaptcha()──│                 │
 │                  │  Returns: true     │                 │
 │                  │                    │                 │
 │                  ├─ Checkbox.check()  │                 │
 │                  │                    │                 │
 │<─ See Check ─────                     │                 │
 │                  │                    │                 │
 ├─ Click Register─→│                    │                 │
 │                  │                    │                 │
 │                  ├─ validateForm()    │                 │
 │                  │  ├─ Check name     │                 │
 │                  │  ├─ Check email    │                 │
 │                  │  ├─ Check CAPTCHA─→│                 │
 │                  │  │ All valid       │                 │
 │                  │  └─ Return true    │                 │
 │                  │                    │                 │
 │                  ├─ registerUser()───────────────────────>
 │                  │                    │   insertUser()  │
 │                  │                    │                 │
 │                  │                    │<─ Success ──────│
 │                  │                    │                 │
 │<─ Registered ────                     │                 │
 │
```

---

## 🎨 Component Dependency Graph

```
RegisterActivity
    ├── CaptchaManager
    │   └── Random (Java)
    │
    ├── GoogleAuthManager
    │   └── GoogleSignIn API
    │
    ├── DBHelper
    │   └── SQLite Database
    │
    ├── UI Components
    │   ├── EditText (Android)
    │   ├── TextView (Android)
    │   ├── Button (Android)
    │   ├── CheckBox (Android)
    │   ├── ScrollView (Android)
    │   ├── LinearLayout (Android)
    │   └── FrameLayout (Android)
    │
    └── Resources
        ├── Drawable (captcha_display_bg.xml)
        ├── Drawable (btn_captcha_refresh.xml)
        └── Layout (activity_register.xml)
```

---

**These diagrams provide a comprehensive view of the CAPTCHA implementation architecture!**

