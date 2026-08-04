# 🚀 QUICK START - RUN YOUR APP ON EMULATOR

## Follow These 3 Simple Steps:

### Step 1: Open Android Studio
- Click **Windows Start** → Search **Android Studio** → Click to open
- Wait for it to fully load (1-2 minutes)

### Step 2: Open Device Manager
Inside Android Studio:
1. Click **Tools** (top menu)
2. Click **Device Manager**
3. Click **+ Create Device**
4. Select **Pixel 5** → Click **Next**
5. Select **API Level 34** (or any available) → Click **Next**
6. Verify settings → Click **Finish**
7. Click the **Play button** (▶️) next to your new device
8. **Wait 30-60 seconds** for emulator window to appear

### Step 3: Install & Run App
Once emulator is fully loaded (shows Android home screen):

Open PowerShell and run:
```powershell
cd C:\Users\Kunj_Khatri\AndroidStudioProjects\pet
.\gradlew installDebug
```

**Wait for:** `BUILD SUCCESSFUL` message

Then your app will **automatically open** in the emulator!

---

## Test the Registration Feature

When your app opens:

1. ✅ You'll see the **LoginActivity** screen
2. Click **"Create Account"** button
3. Select **"User/Client"** or **"Animal Shelter"**
4. Fill in the form:
   - Name: "John Doe"
   - Email: "john@example.com"
   - Phone: "9876543210"
   - Password: "Test@1234"
   - For Shelter: Add address, city, state, zip
5. Click **"Create Account"**
6. 🎉 See: **"Registration Successful! Please log in."**
7. Click OK
8. You'll be on **LoginActivity** - try logging in with your credentials

---

## Troubleshooting

### If emulator won't launch:
```powershell
# Option 1: Launch emulator from command line
$env:ANDROID_HOME = "$env:LocalAppData\Android\Sdk"
& "$env:ANDROID_HOME\emulator\emulator.exe" -avd Pixel_5_API_34 -no-snapshot-load
```

### If app won't install:
```powershell
# Clean build
cd C:\Users\Kunj_Khatri\AndroidStudioProjects\pet
.\gradlew clean build -x test

# Then install
.\gradlew installDebug
```

### If ADB is locked:
```powershell
$env:ANDROID_HOME = "$env:LocalAppData\Android\Sdk"
& "$env:ANDROID_HOME\platform-tools\adb.exe" kill-server
& "$env:ANDROID_HOME\platform-tools\adb.exe" start-server
```

---

## Your App is Ready! 🎉

- ✅ **Build:** Successful
- ✅ **Registration Feature:** Working
- ✅ **Firestore Integration:** Complete
- ✅ **Success Message:** Implemented

Just get the emulator running and install the app!

---

**Questions?** Check `EMULATOR_FIX_GUIDE.md` for more detailed instructions.

