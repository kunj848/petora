# Android Emulator Setup & Running the App

## Step 1: Create Android Virtual Device (AVD)

### Using Android Studio UI:
1. Open **Android Studio**
2. Click **Device Manager** (left sidebar or Tools → Device Manager)
3. Click **Create Device**
4. Select **Pixel 6** or **Pixel 6 Pro** (recommended)
5. Click **Next**
6. Select **API 34** or **API 33** (recommended: API 34+)
7. Click **Next** → **Finish**

### Using Terminal (Alternative):
```powershell
# List available AVD configurations
cd C:\Users\Kunj_Khatri\AppData\Local\Android\Sdk\cmdline-tools\latest\bin
.\sdkmanager --list_avds

# Create new AVD (if not already created)
.\avdmanager create avd -n "Pixel6_API34" -k "system-images;android-34;google_apis;x86_64"
```

## Step 2: Start the Emulator

### Option A: Using Android Studio
1. Go to **Device Manager**
2. Find your created device (e.g., "Pixel 6 API 34")
3. Click the **Play button** (▶)
4. Wait for emulator to fully load (2-3 minutes)

### Option B: Using Terminal
```powershell
# Navigate to Android SDK
cd C:\Users\Kunj_Khatri\AppData\Local\Android\Sdk\emulator

# List available emulators
.\emulator -list-avds

# Start emulator
.\emulator -avd Pixel6_API34
```

### ✅ Emulator is Ready When:
- Emulator window shows home screen
- Lock screen animation completes
- Device name appears in `adb devices` list

## Step 3: Build the Application

### Terminal Build:
```powershell
# Navigate to project directory
cd C:\Users\Kunj_Khatri\AndroidStudioProjects\pet

# Clean and build
.\gradlew clean build

# Expected output: BUILD SUCCESSFUL
```

### Or using Android Studio:
- Click **Build** → **Make Project**
- Check build status at bottom right

## Step 4: Install & Run on Emulator

### Method 1: Using Android Studio (Recommended)
1. Open project: `C:\Users\Kunj_Khatri\AndroidStudioProjects\pet`
2. Ensure emulator is running
3. Click **Run** → **Run 'app'** (or press Shift+F10)
4. Select the running emulator
5. Click **OK**

### Method 2: Using Terminal
```powershell
cd C:\Users\Kunj_Khatri\AndroidStudioProjects\pet

# Install APK on emulator
.\gradlew installDebug

# Launch the app
adb shell am start -n com.example.pet/.SplashActivity
```

### Method 3: Direct APK Installation
```powershell
# Build APK
.\gradlew assembleDebug

# Find APK location
$apkPath = ".\app\build\outputs\apk\debug\app-debug.apk"

# Install
adb install -r $apkPath

# Run
adb shell am start -n com.example.pet/.SplashActivity
```

## Step 5: Verify App is Running

### Check Logcat Output:
```powershell
# View all logs
adb logcat

# Filter for app logs
adb logcat | findstr "LoginActivity"

# Filter for Firebase logs
adb logcat | findstr "FirebaseHelper"
```

### Expected Logs on Startup:
```
D/LoginActivity: Activity launched
D/FirebaseHelper: Firebase initialized
I/Choreographer: Skipped 60 frames! The application may be doing too much work on its main thread
```

## Step 6: Test Login

### Test Credentials:

**Client Login:**
- Email: `client@petora.com`
- Password: `client123`

**Shelter Login:**
- Email: `shelter@petora.com`
- Password: `shelter123`

**Admin Login:**
- Email: `admin@petora.com`
- Password: `admin123`

### Steps:
1. Wait for SplashActivity (3 seconds)
2. App loads LoginActivity
3. Enter email and password
4. Click "Login" button
5. Expected: Toast message "Login Successful! Welcome [Name]"
6. Auto-navigates to respective dashboard

## Step 7: Troubleshooting

### Issue: App Not Appearing in Emulator
```powershell
# Check if emulator is listed
adb devices

# If not listed, restart adb
adb kill-server
adb start-server
adb devices
```

### Issue: "Application Installation Failed"
```powershell
# Clear app data and reinstall
adb uninstall com.example.pet
.\gradlew installDebug
```

### Issue: Emulator Too Slow
```powershell
# Use x86 or x86_64 architecture instead of ARM64
# Recreate AVD with: system-images;android-34;google_apis;x86_64

# Increase emulator RAM in AVD settings
# Device Manager → Edit → Advanced Settings → RAM: 4GB+
```

### Issue: Firebase Connection Error in Emulator
- Emulators might need internet access
- Ensure "Use Android Studio proxy settings" is enabled
- Or add proxy settings in emulator advanced settings

### Issue: "Login Successful" but App Crashes
- Check that dashboard activities exist (AdminDashboardActivity, Animal_ShelterActivity, etc.)
- Review Logcat for full error trace
- Verify all activities are registered in AndroidManifest.xml

## Step 8: View Firebase Data

### Add Test Users to Firebase:
1. Open Firebase Console: https://console.firebase.google.com/
2. Select project: **pet-adoption-f472c**
3. Go to **Realtime Database**
4. Click **Users** node
5. Click **Add child**
6. Add user data:

```json
{
  "id": "user123",
  "name": "Test User",
  "email": "test@example.com",
  "phone": "1234567890",
  "password": "test123456",
  "role": "client",
  "address": "",
  "city": "",
  "state": "",
  "zipCode": ""
}
```

## Step 9: Debug with Android Studio

### Set Breakpoint:
1. Open LoginActivity.java
2. Click on line number (e.g., line 118 in `loginUser()` method)
3. Click **Debug 'app'** (Shift+F9)
4. Emulator pauses at breakpoint
5. Inspect variables in Debug panel

### View Network Calls:
1. Android Studio → View → Tool Windows → Logcat
2. Filter: `Firebase` or `http`
3. See all database queries and responses

## Common Commands Reference

```powershell
# List all running devices/emulators
adb devices

# Clear app cache
adb shell pm clear com.example.pet

# Uninstall app
adb uninstall com.example.pet

# View system logs
adb logcat -c  # Clear logcat
adb logcat     # View logs in real-time

# Open app settings
adb shell am start -a android.settings.APPLICATION_SETTINGS

# Take screenshot
adb shell screencap -p /sdcard/screenshot.png
adb pull /sdcard/screenshot.png

# Restart emulator
adb reboot

# Enable developer options (usually already enabled)
adb shell getprop ro.debuggable
```

## Performance Tips

1. **Use x86/x86_64 architecture** - Faster than ARM
2. **Allocate enough RAM** - At least 4GB for emulator
3. **Use SSD storage** - Faster disk I/O
4. **Close unnecessary apps** - Save system resources
5. **Disable animations** - Settings → Developer options → Animation scale: 0x
6. **Use Snapshots** - Save state, faster boot time

## Expected Build Output

```
Starting a Gradle Daemon, 1 busy Daemon could not be reused, use --status for details

> Task :app:mergeDebugResources UP-TO-DATE
> Task :app:processDebugResources UP-TO-DATE
> Task :app:compileDebugJavaWithJavac
> Task :app:dexBuilderDebug
> Task :app:mergeDebugJniLibFolders UP-TO-DATE
> Task :app:mergeProjectDexDebug
> Task :app:mergeDebugNativeLibs UP-TO-DATE
> Task :app:stripDebugDebugSymbols UP-TO-DATE
> Task :app:validateSigningDebug UP-TO-DATE
> Task :app:packageDebug
> Task :app:assembleDebug

BUILD SUCCESSFUL in 38s
35 actionable tasks: 4 executed, 31 up-to-date
```

## Next Steps

✅ Emulator running
✅ App installed
✅ Login testing complete

Then proceed to:
1. Test registration flow
2. Test all user roles (Admin, Shelter, Client)
3. Verify dashboard navigation
4. Test logout functionality
5. Check Firebase data synchronization

---

**Emulator Status**: Ready
**Last Updated**: March 10, 2026
**Build Version**: 1.0 Debug

