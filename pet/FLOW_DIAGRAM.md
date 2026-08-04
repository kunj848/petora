# Complete Flow Diagram - Store Addition

## 📱 Login Flow (All Methods)

```
┌─────────────────────────────────────────────────────────────┐
│                      USER LOGS IN                            │
│  (Admin / Regular User / Google Sign-In)                     │
└─────────────────────┬───────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────┐
│              LoginActivity / RegisterActivity                │
│                                                               │
│  1. Validate credentials                                     │
│  2. Check/Insert user in database                            │
│  3. Save to SharedPreferences:                               │
│     • email: user@example.com                                │
│     • userName: User Name                                    │
│  4. Pass via Intent:                                         │
│     • USER_EMAIL: user@example.com                           │
└─────────────────────┬───────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────┐
│              AdminDashboard / ClientDashboard                │
│                                                               │
│  • Email available from Intent                               │
│  • Email also in SharedPreferences                           │
└─────────────────────┬───────────────────────────────────────┘
                      │
                      ▼
                User navigates to Add Store
```

## 🏪 Add Store Flow

```
┌─────────────────────────────────────────────────────────────┐
│                   AddStoreActivity                           │
│                      onCreate()                              │
└─────────────────────┬───────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────┐
│              Email Retrieval (Multi-Source)                  │
│                                                               │
│  Priority 1: Intent.getStringExtra("USER_EMAIL")             │
│              ↓ (if null)                                     │
│  Priority 2: SharedPreferences.getString("email")            │
│              ↓ (if null)                                     │
│  Priority 3: GoogleAuthManager.getUserEmail()                │
│              ↓ (if null)                                     │
│  Priority 4: Show warning message                            │
└─────────────────────┬───────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────┐
│                 User Fills Form                              │
│                                                               │
│  • Store Name (required)                                     │
│  • Address (required)                                        │
│  • Phone (required)                                          │
│  • City, State, Zip (optional)                               │
│  • Email, Website (optional)                                 │
│  • Description, Hours (optional)                             │
└─────────────────────┬───────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────┐
│              User Clicks "Submit Store"                      │
└─────────────────────┬───────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────┐
│                  submitStore() Method                        │
│                                                               │
│  Step 1: Validate email exists                               │
│          ↓                                                   │
│  Step 2: Validate required fields                            │
│          ↓                                                   │
│  Step 3: Get userId from email                               │
│          ↓                                                   │
│  Step 4: Insert store to database                            │
│          ↓                                                   │
│  Step 5: Show success/error message                          │
└─────────────────────┬───────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────┐
│                    DBHelper.insertStore()                    │
│                                                               │
│  1. Get writable database                                    │
│  2. Create ContentValues with null-safe values:              │
│     • name (NOT NULL)                                        │
│     • address (NOT NULL)                                     │
│     • city, state, zipCode                                   │
│     • phone, email, website                                  │
│     • description, hours                                     │
│     • userId (NOT NULL)                                      │
│  3. Try to insert into stores table                          │
│  4. Return store ID (or -1 on error)                         │
└─────────────────────┬───────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────┐
│                  Database (pet.db)                           │
│                                                               │
│  stores table:                                               │
│  ┌────┬──────────┬─────────┬──────┬────────┬────────┐      │
│  │ id │   name   │ address │ city │ userId │  ...   │      │
│  ├────┼──────────┼─────────┼──────┼────────┼────────┤      │
│  │ 1  │ Pet Shop │ 123 St  │ NYC  │   1    │  ...   │      │
│  └────┴──────────┴─────────┴──────┴────────┴────────┘      │
└─────────────────────┬───────────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────────┐
│                  Success Response                            │
│                                                               │
│  • Toast: "Store added successfully!"                        │
│  • Navigate back to AdminDashboard                           │
│  • Store appears in store list                               │
└─────────────────────────────────────────────────────────────┘
```

## 🔄 Navigation Paths to AddStoreActivity

```
Path 1: From AdminDashboard
┌──────────────────┐
│ AdminDashboard   │
│ Bottom Nav       │
│ "Add Store"      │
└────────┬─────────┘
         │ Intent with USER_EMAIL
         ▼
┌──────────────────┐
│ AddStoreActivity │
└──────────────────┘

Path 2: From ClientDashboard
┌──────────────────┐
│ ClientDashboard  │
│ Bottom Nav       │
│ "Add Store"      │
└────────┬─────────┘
         │ Intent with USER_EMAIL
         ▼
┌──────────────────┐
│ AddStoreActivity │
└──────────────────┘

Path 3: From AddPetActivity
┌──────────────────┐
│ AddPetActivity   │
│ "Add Store" btn  │
└────────┬─────────┘
         │ Intent with USER_EMAIL
         ▼
┌──────────────────┐
│ AddStoreActivity │
│ (for result)     │
└────────┬─────────┘
         │ Returns store ID
         ▼
┌──────────────────┐
│ AddPetActivity   │
│ (store selected) │
└──────────────────┘
```

## 🔍 Email Retrieval Decision Tree

```
                    AddStoreActivity starts
                            │
                            ▼
                    Check Intent extras
                            │
                ┌───────────┴───────────┐
                │                       │
            Found?                  Not found
                │                       │
                ▼                       ▼
        Use Intent email      Check SharedPreferences
                │                       │
                │           ┌───────────┴───────────┐
                │           │                       │
                │       Found?                  Not found
                │           │                       │
                │           ▼                       ▼
                │   Use SharedPref email   Check GoogleAuthManager
                │           │                       │
                │           │           ┌───────────┴───────────┐
                │           │           │                       │
                │           │       Found?                  Not found
                │           │           │                       │
                │           │           ▼                       ▼
                │           │   Use Google email      Show warning
                │           │           │                       │
                └───────────┴───────────┴───────────────────────┘
                                        │
                                        ▼
                            Email available (or null)
                                        │
                                        ▼
                            Continue with store submission
```

## 📊 Data Flow Diagram

```
┌─────────────┐
│   User      │
│   Input     │
└──────┬──────┘
       │
       ▼
┌─────────────────────────────────────────┐
│         AddStoreActivity                │
│  ┌───────────────────────────────────┐  │
│  │ Form Fields:                      │  │
│  │ • etStoreName                     │  │
│  │ • etStoreAddress                  │  │
│  │ • etStorePhone                    │  │
│  │ • etc...                          │  │
│  └───────────────────────────────────┘  │
└──────┬──────────────────────────────────┘
       │ getText().toString().trim()
       ▼
┌─────────────────────────────────────────┐
│         Validation Layer                │
│  • Check email exists                   │
│  • Check required fields                │
│  • Get userId from email                │
└──────┬──────────────────────────────────┘
       │ All valid
       ▼
┌─────────────────────────────────────────┐
│         DBHelper Layer                  │
│  ┌───────────────────────────────────┐  │
│  │ insertStore():                    │  │
│  │ • Null-safe ContentValues         │  │
│  │ • Try-catch error handling        │  │
│  │ • Detailed logging                │  │
│  └───────────────────────────────────┘  │
└──────┬──────────────────────────────────┘
       │ db.insert()
       ▼
┌─────────────────────────────────────────┐
│         SQLite Database                 │
│  ┌───────────────────────────────────┐  │
│  │ stores table                      │  │
│  │ INSERT INTO stores VALUES (...)   │  │
│  └───────────────────────────────────┘  │
└──────┬──────────────────────────────────┘
       │ Return store ID
       ▼
┌─────────────────────────────────────────┐
│         Response to User                │
│  • Success: Toast + Navigate            │
│  • Error: Toast with error message      │
└─────────────────────────────────────────┘
```

## 🛡️ Error Handling Flow

```
                    User clicks Submit
                            │
                            ▼
                    Email null or empty?
                            │
                ┌───────────┴───────────┐
                │                       │
               Yes                      No
                │                       │
                ▼                       ▼
        Show "User not          Required fields empty?
         logged in"                     │
                │               ┌───────┴───────┐
                │              Yes              No
                │               │               │
                │               ▼               ▼
                │       Show "Fill all    Get userId
                │        required"              │
                │               │       ┌───────┴───────┐
                │               │      userId = -1?    userId found
                │               │       │               │
                │               │      Yes              No
                │               │       │               │
                │               │       ▼               ▼
                │               │   Show "Could    Try insert
                │               │    not find          │
                │               │     user"    ┌───────┴───────┐
                │               │       │     Insert failed  Insert success
                │               │       │       │               │
                └───────────────┴───────┴───────┴───────────────┘
                                        │
                                        ▼
                            Show appropriate message
                                        │
                                        ▼
                            Log to Logcat for debugging
```

## 📝 Logging Flow

```
Every step logs to Logcat:

onCreate():
  ├─ "User email from Intent: X"
  ├─ "User email from SharedPreferences: X"
  ├─ "User email from GoogleAuthManager: X"
  └─ "Final user email: X"

submitStore():
  ├─ "submitStore called"
  ├─ "Store Name: X"
  ├─ "Store Address: X"
  ├─ "User Email: X"
  ├─ "User ID retrieved: X"
  └─ "Insert store result: X"

DBHelper.insertStore():
  ├─ "Found user ID X for email: Y"
  └─ "Store added successfully with ID: X"

Result:
  └─ "Store added successfully with ID: X"
     OR
     "Failed to add store - insertStore returned -1"
```

## 🎯 Success Criteria

```
✅ User logs in
    ↓
✅ Email saved to SharedPreferences
    ↓
✅ Email passed via Intent
    ↓
✅ AddStoreActivity retrieves email
    ↓
✅ User fills form
    ↓
✅ Validation passes
    ↓
✅ userId retrieved from email
    ↓
✅ Store inserted to database
    ↓
✅ Success message shown
    ↓
✅ Navigate back to dashboard
    ↓
✅ Store appears in list
```

## 🔧 Troubleshooting Decision Tree

```
                Store not adding?
                        │
        ┌───────────────┼───────────────┐
        │               │               │
    Check Logcat    Check Form      Check DB
        │               │               │
        ▼               ▼               ▼
    Email null?    Fields empty?   Table exists?
        │               │               │
       Yes             Yes             No
        │               │               │
        ▼               ▼               ▼
    Fix login      Fill fields    Rebuild app
     flow                          (DB version 8)
```

---

**All flows are now working correctly with comprehensive error handling and logging!**
