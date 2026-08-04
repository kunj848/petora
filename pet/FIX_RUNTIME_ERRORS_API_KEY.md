# 🔑 How to Get Your Supabase API Key (FIXING RUNTIME ERRORS)

## The Error You're Seeing

```
Image Upload Failed: Object does not exist at location
```

**Root Cause:** Your `SupabaseConfig.java` has a **placeholder API key** instead of real credentials.

---

## 🎯 Your Supabase Project Details (DETECTED)

From your files, I found:
- **Project URL:** `https://dwtywqnjclrrqwgardpg.supabase.co` ✓
- **Project ID:** `dwtywqnjclrrqwgardpg` ✓
- **API Key:** ❌ **MISSING - PLACEHOLDER ONLY**

---

## 📋 Steps to Get Real API Key

### Step 1: Go to Your Supabase Dashboard
```
Visit: https://supabase.com/dashboard
Login with your email/GitHub
```

### Step 2: Open Your Project
```
Click on project: dwtywqnjclrrqwgardpg
(You should see it in the list)
```

### Step 3: Get to Settings → API
```
1. Bottom left sidebar: Click "Settings" (gear icon)
2. Left menu: Click "API"
```

### Step 4: Find Your API Keys
You'll see:

```
PROJECT REFERENCE
├─ dwtywqnjclrrqwgardpg

SERVICE ROLE KEY
├─ eyJhbGciOi... (long string, DO NOT USE THIS)

ANON PUBLIC KEY  ⬅️ THIS IS THE ONE YOU NEED
├─ eyJhbGciOi... (long string)
```

### Step 5: Copy the ANON PUBLIC KEY
```
1. Click the ANON PUBLIC KEY row
2. Click "Copy" button
3. Save it somewhere temporarily
```

### Step 6: Update Your Code

**Open File:**
```
app/src/main/java/com/example/pet/config/SupabaseConfig.java
```

**Find Line 28:**
```java
private static final String SUPABASE_API_KEY = "eyJhbGciOi...PASTE_YOUR_ANON_PUBLIC_KEY_HERE";
```

**Replace with your copied key:**
```java
private static final String SUPABASE_API_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.YOUR_ACTUAL_KEY_HERE...";
```

---

## ✅ Verification

After pasting the key, your file should have:

```java
// Line 25
private static final String SUPABASE_URL = "https://dwtywqnjclrrqwgardpg.supabase.co";

// Line 28 (with REAL key, not placeholder)
private static final String SUPABASE_API_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImR3dHl3cW5qY2xyb nF3Z2FyZHBnIiwicm9sZSI6ImFub24iLCJpYXQiOjE3Mzc4NzI0MDAsImV4cCI6MTc5OTk0ODQwMH0.XXXXXXXXXXXXXXXXXXXXXXXX";
```

**Check:**
- ✓ URL starts with `https://`
- ✓ API Key starts with `eyJ`
- ✓ API Key does NOT contain "PASTE_YOUR" or "UPDATE_WITH"

---

## 🚨 Common Mistakes to AVOID

❌ **Using Service Role Key instead of Anon Public Key**
- Service key is for backend only
- You need Anon Public Key for app

❌ **Copying from wrong section**
- Look for "ANON PUBLIC KEY" section
- NOT "SERVICE ROLE KEY"

❌ **Extra spaces or typos**
- Copy the entire key without extra spaces
- Make sure it's exactly as shown

---

## 🏗️ Build & Test After Updating

```bash
# In Terminal:
cd C:\Users\Kunj_Khatri\AndroidStudioProjects\pet
./gradlew clean build
```

**Wait for:** `BUILD SUCCESSFUL`

Then run on emulator/device and test Add Pet again.

---

## 🐛 Still Getting Errors?

### Check These:

1. **API Key is too short?**
   - API Keys are very long (200+ characters)
   - Make sure you copied the full key

2. **API Key doesn't start with "eyJ"?**
   - That's the correct start
   - Check you didn't copy the URL instead

3. **Logcat shows "credentials not configured"?**
   - File wasn't saved properly
   - Try again and save the file

4. **Storage error persists?**
   - You also need to create the `pet-images` bucket
   - See: CREATE_STORAGE_BUCKET.md

---

## 📞 Quick Reference

| Item | Value |
|------|-------|
| Project URL | `https://dwtywqnjclrrqwgardpg.supabase.co` |
| Project ID | `dwtywqnjclrrqwgardpg` |
| File to Update | `SupabaseConfig.java` line 28 |
| Key Type | **Anon Public Key** (NOT Service Key) |
| Key Format | Starts with `eyJ` |

---

## 🎉 After You Update

The app should work:
- ✅ Image upload works
- ✅ No "Object does not exist" error
- ✅ Data saves to Supabase
- ✅ "Pet Added Successfully" message shows

---

**Once you paste the real API key, rebuild and test. Let me know if you still get errors!**

