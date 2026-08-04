# 🧪 TESTING & DEPLOYMENT GUIDE

## ✅ PRE-DEPLOYMENT CHECKLIST

### Part 1: Supabase Setup (ONE-TIME)

- [ ] **Create Pets Table**
  - Go to: https://supabase.com/dashboard/project/dwtywqnjclrrqwgardpg/sql
  - Copy SQL from: `SUPABASE_DATABASE_SCHEMA.sql`
  - Run the query
  - Verify: Table appears in Database Editor

- [ ] **Create Storage Bucket**
  - Go to: https://supabase.com/dashboard/project/dwtywqnjclrrqwgardpg/storage
  - Click "New Bucket"
  - Name: `pet-images`
  - Public: ✓ YES
  - Create bucket
  - Verify: Bucket appears in storage list

- [ ] **Verify RLS Policies**
  - Go to: https://supabase.com/dashboard/project/dwtywqnjclrrqwgardpg/auth/policies
  - Check Pets table policies
  - Verify: All 4 policies enabled (read, insert, update, delete)

- [ ] **Check API Key**
  - Go to: https://supabase.com/dashboard/project/dwtywqnjclrrqwgardpg/settings/api
  - Copy ANON PUBLIC KEY
  - Verify in: SupabaseConfig.java matches

---

## 🧪 UNIT TESTING

### Test 1: Form Validation

**Steps**:
1. Open Add Pet Fragment
2. Click "Add Pet" without filling any fields
3. Expected: Toast "❌ Please fill all fields and select an image"
4. Result: ✅ PASS / ❌ FAIL

**Debug**:
```
Logcat: Form validation failed
Check: AddPetFragment.uploadPet() line ~80
```

---

### Test 2: Image Selection

**Steps**:
1. Click image area
2. Select image from gallery
3. Verify: Image appears in ImageView

**Expected Output**:
```
[D/AddPetFragment]: ✓ Image selected: content://media/...
```

**Result**: ✅ PASS / ❌ FAIL

---

### Test 3: Successful Pet Upload

**Steps**:
1. Fill all form fields:
   - Name: "Max"
   - Age: "1 year"
   - Type: "Dog"
   - Gender: "Male"
   - Description: "Very friendly"
2. Select image
3. Click "Add Pet"
4. Wait for completion

**Expected Behavior**:
```
1. Progress dialog: "Uploading image to storage..."
2. Progress dialog: "Storing pet data to database..."
3. Toast: "✓ Pet Stored Successfully"
4. Toast: "📊 Pets database stored data"
5. Form clears
6. Fragment ready for next pet
```

**Logcat Output**:
```
[D/AddPetFragment]: ✓ Image selected: content://...
[D/AddPetFragment]: 📝 Form validated. Starting upload process...
[D/SupabaseHelper]: 📤 Uploading image to: https://dwtywqnjclrrqwgardpg.supabase.co/storage/...
[D/SupabaseHelper]: ✓ Image uploaded: https://firebasestorage.googleapis.com/...
[D/SupabaseHelper]: 💾 Saving pet to database...
[D/SupabaseHelper]: ✓ Pet data saved successfully
[D/AddPetFragment]: ✓ Upload process completed successfully
```

**Result**: ✅ PASS / ❌ FAIL

---

### Test 4: Verify Data in Supabase

**Steps**:
1. Go to: https://supabase.com/dashboard/project/dwtywqnjclrrqwgardpg/editor
2. Click "Pets" table
3. Check for new record

**Expected**:
```
Row with:
├─ id: Auto-generated number
├─ petName: "Max"
├─ petAge: "1 year"
├─ petType: "Dog"
├─ petGender: "Male"
├─ petDescription: "Very friendly"
├─ imageUrl: "https://dwtywqnjclrrqwgardpg.supabase.co/storage/..."
└─ createdAt: Timestamp
```

**Result**: ✅ PASS / ❌ FAIL

---

### Test 5: Verify Image in Storage

**Steps**:
1. Go to: https://supabase.com/dashboard/project/dwtywqnjclrrqwgardpg/storage
2. Open "pet-images" bucket
3. Check for image file

**Expected**:
```
File: pet_[timestamp].jpg
Size: > 0 bytes (actual image size)
```

**Result**: ✅ PASS / ❌ FAIL

---

### Test 6: Download URL Accessibility

**Steps**:
1. Copy imageUrl from Pets table
2. Open URL in browser
3. Image should display

**Expected**: Image visible in browser

**Result**: ✅ PASS / ❌ FAIL

---

### Test 7: Error Handling - Missing Image

**Steps**:
1. Fill all fields
2. Don't select image
3. Click "Add Pet"

**Expected**: Toast "❌ Please fill all fields and select an image"

**Result**: ✅ PASS / ❌ FAIL

---

### Test 8: Error Handling - Network Error

**Steps**:
1. Turn off internet
2. Try to add pet
3. Turn internet back on

**Expected**: Error message displayed, no crash

**Result**: ✅ PASS / ❌ FAIL

---

## 📊 INTEGRATION TESTING

### Test 9: Multiple Pets

**Steps**:
1. Add Pet 1: "Buddy" (Dog)
2. Add Pet 2: "Luna" (Cat)
3. Add Pet 3: "Tweety" (Bird)
4. Check Supabase

**Expected**: 3 records in Pets table with all data

**Result**: ✅ PASS / ❌ FAIL

---

### Test 10: Large Image Upload

**Steps**:
1. Select large image (>5MB)
2. Add pet

**Expected**: Upload completes successfully

**Result**: ✅ PASS / ❌ FAIL

---

## 🐛 DEBUGGING GUIDE

### Enable Logcat Filter

In Android Studio:
1. View → Tool Windows → Logcat
2. Filter: `AddPetFragment|SupabaseHelper`
3. Level: Debug (D)

### Common Log Patterns

**Success Pattern**:
```
✓ Image selected
✓ Form validated
📤 Uploading image
✓ Image uploaded
💾 Saving pet
✓ Pet data saved
✓ Upload completed
```

**Error Pattern**:
```
❌ Image upload failed
❌ Database error
❌ Connection timeout
```

---

## 📱 TESTING ON DEVICE/EMULATOR

### Setup Emulator

```powershell
# List available emulators
emulator -list-avds

# Start emulator
emulator -avd Pixel_4_API_30

# Build and run
./gradlew installDebug
adb shell am start -n com.example.pet/.SplashActivity
```

### Testing Steps

1. **App Launch**
   - App should open without crash
   - Splash screen displays
   - Navigate to Add Pet

2. **UI Responsiveness**
   - Form fields respond to input
   - Spinner/dropdowns work
   - Image selector opens gallery

3. **Upload Process**
   - Progress dialog shows
   - Messages update
   - Completion shows success

4. **Data Verification**
   - Check Supabase dashboard
   - Verify record exists
   - Verify image URL valid

---

## 📋 DEPLOYMENT CHECKLIST

### Before Release

- [ ] All unit tests pass ✅
- [ ] All integration tests pass ✅
- [ ] Database schema created ✅
- [ ] Storage bucket created ✅
- [ ] RLS policies verified ✅
- [ ] API key verified ✅
- [ ] Build successful (0 errors) ✅
- [ ] No debug logs in production ✅
- [ ] Error handling complete ✅
- [ ] User feedback clear ✅

### Production Deployment

- [ ] Build signed APK
- [ ] Test on real device
- [ ] Upload to Play Store
- [ ] Monitor Supabase dashboard
- [ ] Check API usage
- [ ] Monitor storage space
- [ ] Check error logs

---

## 🚀 DEPLOYMENT STEPS

### Step 1: Build Release APK

```bash
cd C:\Users\Kunj_Khatri\AndroidStudioProjects\pet

# Build signed release
./gradlew assembleRelease

# Or in Android Studio:
# Build → Generate Signed APK → Release
```

### Step 2: Test on Real Device

```bash
# Connect device via USB
adb devices

# Install APK
adb install -r app/build/outputs/apk/release/app-release.apk

# Or drag APK to device
```

### Step 3: Final Testing

1. Open app on device
2. Test Add Pet functionality
3. Verify data in Supabase
4. Verify image accessible

### Step 4: Submit to Play Store

1. Go to: https://play.google.com/console
2. Create app
3. Fill details
4. Upload APK
5. Wait for review
6. Publish

---

## 📊 MONITORING AFTER DEPLOYMENT

### Daily Checks

```
✓ Check Supabase dashboard
✓ Verify new pets added
✓ Check storage space
✓ Monitor API usage
✓ Check for errors
```

### Weekly Checks

```
✓ Total pets count
✓ Storage space remaining
✓ API performance
✓ User feedback
✓ Error trends
```

### Monthly Checks

```
✓ Storage optimization
✓ Database cleanup
✓ API performance review
✓ Security audit
✓ Feature requests
```

---

## 🔍 TROUBLESHOOTING DURING TESTING

### Issue: "Image Upload Failed: 403 Forbidden"

**Cause**: API key issue or bucket permission

**Solution**:
```
1. Go to Supabase Settings → API
2. Copy fresh ANON PUBLIC KEY
3. Update SupabaseConfig.java
4. Check bucket is PUBLIC
5. Verify RLS policies
```

### Issue: "Database Error: Invalid API key"

**Cause**: Wrong API key format

**Solution**:
```
1. Verify API key length (should be ~200+ chars)
2. Check no extra spaces
3. Copy directly from Supabase (no manual typing)
4. Verify SUPABASE_URL is correct
```

### Issue: "Failed to read image"

**Cause**: Image selection issue

**Solution**:
```
1. Check READ_MEDIA_IMAGES permission
2. Test with different images
3. Check image file size
4. Verify image format (JPEG, PNG)
```

### Issue: "Connection timeout"

**Cause**: Network or Supabase down

**Solution**:
```
1. Check internet connection
2. Verify Supabase status
3. Try again after 30 seconds
4. Check firewall rules
5. Verify HTTPS endpoints
```

### Issue: "No rows returned"

**Cause**: Data not saved to database

**Solution**:
```
1. Check database URL in SupabaseConfig
2. Verify table name is "Pets" (case-sensitive)
3. Check RLS policies allow INSERT
4. Verify API key has write permissions
5. Check network connectivity
```

---

## 📞 SUPPORT MATRIX

| Issue | Check | Fix |
|-------|-------|-----|
| Build Error | Gradle cache | `./gradlew clean build` |
| Runtime Crash | Logcat | Check error logs |
| Upload Fails | Network | Check connectivity |
| Data Not Saved | API key | Verify credentials |
| Image Not Found | Storage bucket | Create bucket |
| Permissions | Manifest | Check AndroidManifest.xml |

---

## ✨ FINAL VERIFICATION

Before going live:

```
✅ Build Status:    SUCCESSFUL
✅ Test Results:    ALL PASS
✅ Database:        CONFIGURED
✅ Storage:         CONFIGURED
✅ Credentials:     VERIFIED
✅ Error Handling:  COMPLETE
✅ Documentation:   COMPLETE
✅ Ready for:       PRODUCTION
```

---

## 📅 Timeline

```
Day 1: Setup (1-2 hours)
├─ Create database tables
├─ Create storage bucket
└─ Verify configuration

Day 2: Testing (2-3 hours)
├─ Unit tests
├─ Integration tests
└─ Device testing

Day 3: Deployment (1-2 hours)
├─ Build release APK
├─ Test on device
└─ Deploy to Play Store
```

---

**Ready to proceed to testing phase?** ✅ YES / ❌ NO

Please follow this guide step-by-step and report any issues encountered.

