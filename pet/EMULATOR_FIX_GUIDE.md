# ✅ EMULATOR SETUP FIX - STEP BY STEP GUIDE

## Problem: Emulator Not Launching

Your Android emulator is not set up or configured. Follow these steps to fix it.

---

## Solution 1: Using Android Studio GUI (Easiest)

### Step 1: Open Android Studio
1. Click Start menu → Android Studio
2. Wait for Android Studio to fully load

### Step 2: Create Virtual Device
1. Click **Tools** → **Device Manager** (or **AVD Manager**)
2. Click **Create Device**
3. Select a device (e.g., "Pixel 5") → **Next**
4. Select API Level (e.g., **API 34**) → **Next**
5. Verify settings → **Finish**

### Step 3: Launch Emulator
1. In Device Manager, find your created device
2. Click the **Play button** (▶️) to launch
3. Wait 30-60 seconds for emulator to start

### Step 4: Install Your App
```bash
cd C:\Users\Kunj_Khatri\AndroidStudioProjects\pet
.\gradlew installDebug
```

---

## Solution 2: Using Command Line

### Step 1: List Available System Images
```powershell
$env:ANDROID_HOME = "$env:LocalAppData\Android\Sdk"
& "$env:ANDROID_HOME\cmdline-tools\latest\bin\sdkmanager.bat" --list
```

### Step 2: Install System Image (if needed)
```powershell
& "$env:ANDROID_HOME\cmdline-tools\latest\bin\sdkmanager.bat" "system-images;android-34;google_apis;x86_64"
```

### Step 3: Create Emulator
```powershell
$env:ANDROID_HOME = "$env:LocalAppData\Android\Sdk"
& "$env:ANDROID_HOME\cmdline-tools\latest\bin\avdmanager.bat" create avd -n "MyEmulator" -k "system-images;android-34;google_apis;x86_64"
```

### Step 4: Launch Emulator
```powershell
$env:ANDROID_HOME = "$env:LocalAppData\Android\Sdk"
& "$env:ANDROID_HOME\emulator\emulator.exe" -avd MyEmulator &
```

### Step 5: Install App (wait 30 seconds for emulator to fully boot)
```powershell
cd C:\Users\Kunj_Khatri\AndroidStudioProjects\pet
.\gradlew installDebug
```

---

## Solution 3: Quick Fix (Automatic)

Run this PowerShell script:

```powershell
# Set Android Home
$env:ANDROID_HOME = "$env:LocalAppData\Android\Sdk"
$sdkPath = "$env:ANDROID_HOME\cmdline-tools\latest\bin"

# Create emulator if it doesn't exist
Write-Host "Creating emulator..."
& "$sdkPath\avdmanager.bat" create avd -n "pet_emulator" -k "system-images;android-34;google_apis;x86_64" -f 2>$null

# Launch emulator
Write-Host "Launching emulator..."
& "$env:ANDROID_HOME\emulator\emulator.exe" -avd pet_emulator &

# Wait for emulator to boot
Write-Host "Waiting 45 seconds for emulator to boot..."
Start-Sleep -Seconds 45

# Install app
cd C:\Users\Kunj_Khatri\AndroidStudioProjects\pet
Write-Host "Installing app..."
.\gradlew installDebug
```

---

## Common Errors & Fixes

### Error: "sdkmanager.bat not found"
**Fix:** Install Android SDK Platform-tools
1. Open Android Studio
2. Go to **Tools** → **SDK Manager**
3. Check "Android SDK Command-line Tools"
4. Click **Apply** → **OK**

### Error: "Emulator crashed"
**Fix:** Disable Hardware Acceleration
1. Launch emulator with: 
```
emulator -avd MyEmulator -accel off
```

### Error: "Insufficient disk space"
**Fix:** Delete unused system images
```powershell
$env:ANDROID_HOME = "$env:LocalAppData\Android\Sdk"
Remove-Item "$env:ANDROID_HOME\system-images\android-*\*" -Recurse -Force
```

### Error: "Port 5037 in use"
**Fix:** Kill ADB process
```powershell
Get-Process adb -ErrorAction SilentlyContinue | Stop-Process -Force
```

---

## Recommended Quick Steps

### Option A: Using Android Studio (Recommended)
```
1. Open Android Studio
2. Tools → Device Manager
3. Create Device → Select Pixel 5 + API 34 → Finish
4. Click Play button
5. Run: .\gradlew installDebug
```

### Option B: Command Line (Faster)
```powershell
# Set environment
$env:ANDROID_HOME = "$env:LocalAppData\Android\Sdk"

# Launch emulator
& "$env:ANDROID_HOME\emulator\emulator.exe" -avd Pixel_5_API_34 &

# Wait and install
Start-Sleep -Seconds 45
cd C:\Users\Kunj_Khatri\AndroidStudioProjects\pet
.\gradlew installDebug
```

---

## After App Installs

Once you see "BUILD SUCCESSFUL" and app installs:

1. **Wait for emulator to finish loading** (watch the home screen)
2. **Tap on your app icon** to open it
3. **Test Registration:**
   - Click "Create Account"
   - Select "User/Client" or "Animal Shelter"
   - Fill form
   - Click "Create Account"
   - See success message: "Registration Successful! Please log in."

---

## Verify It's Working

### Check Emulator is Running:
```powershell
Get-Process emulator -ErrorAction SilentlyContinue
```

### Check App is Installed:
```powershell
$env:ANDROID_HOME = "$env:LocalAppData\Android\Sdk"
& "$env:ANDROID_HOME\platform-tools\adb.exe" devices
```

Should show your emulator in the list.

### Check App Installation:
```powershell
$env:ANDROID_HOME = "$env:LocalAppData\Android\Sdk"
& "$env:ANDROID_HOME\platform-tools\adb.exe" shell pm list packages | findstr pet
```

---

## Still Having Issues?

### Check Android SDK Installation:
```powershell
$sdkPath = "$env:LocalAppData\Android\Sdk"
Get-ChildItem $sdkPath -Recurse -Filter "emulator.exe" | Select-Object FullName
```

### Reinstall Android SDK Tools:
1. Open Android Studio
2. **Tools** → **SDK Manager**
3. **SDK Tools** tab
4. Check these boxes:
   - ✅ Android SDK Build-Tools
   - ✅ Android Emulator
   - ✅ Android SDK Platform-tools
5. Click **Apply** → **OK**
6. Wait for installation to complete

---

## Next: Run Your App

After emulator is running:
```powershell
cd C:\Users\Kunj_Khatri\AndroidStudioProjects\pet
.\gradlew installDebug
```

Then open your app on the emulator and test the registration!

---

**Need Help?** Let me know the exact error message you see!

