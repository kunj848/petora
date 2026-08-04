# 🔧 RUNTIME ERRORS FIX - Complete Guide

## Your Error

```
Image Upload Failed: Object does not exist at location
```

## Root Causes (Pick Your Issue)

| Issue | Symptom | Fix |
|-------|---------|-----|
| API Key placeholder | Code won't compile or throws errors on startup | FIX_RUNTIME_ERRORS_API_KEY.md |
| No API Key | App crashes on Add Pet tab | FIX_RUNTIME_ERRORS_API_KEY.md |
| Storage bucket missing | Upload fails with "Object not exist" | CREATE_STORAGE_BUCKET.md |
| Wrong bucket name | Storage error during upload | CREATE_STORAGE_BUCKET.md |
| Bucket not public | Permission denied on upload | CREATE_STORAGE_BUCKET.md |
| Pets table missing | Database insert fails | CREATE_PETS_TABLE.md |

---

## 🚨 Priority Fix Order

### Priority 1: Fix API Key (MUST DO THIS FIRST)
```
File: FIX_RUNTIME_ERRORS_API_KEY.md

This prevents the app from even starting properly.
```

**Update:** `SupabaseConfig.java` line 28
```java
private static final String SUPABASE_API_KEY = "YOUR_REAL_ANON_PUBLIC_KEY";
```

### Priority 2: Create Storage Bucket
```
File: CREATE_STORAGE_BUCKET.md

This fixes: "Object does not exist at location"
```

**Create:** Bucket named `pet-images` set to PUBLIC

### Priority 3: Create Pets Table
```
File: CREATE_PETS_TABLE.md

This fixes: Database insert errors
```

**Create:** Table with correct columns via SQL

---

## ⚡ Quick Fixes

### If App Crashes on Startup
```
✓ Check line 28 of SupabaseConfig.java
✓ Verify API key doesn't contain "PASTE_YOUR"
✓ Verify API key starts with "eyJ"
✓ Rebuild: ./gradlew clean build
```

### If Upload Fails During Add Pet
```
✓ Check storage bucket "pet-images" exists
✓ Verify bucket is set to PUBLIC
✓ Check bucket policies allow INSERT
✓ Verify API key is correct
```

### If Data Doesn't Save
```
✓ Check Pets table exists
✓ Verify table columns match PetSupabase.java
✓ Check database policies allow INSERT
✓ Verify API key is correct
```

---

## 📋 Complete Setup Checklist

- [ ] **API Key Fixed**
  - File: SupabaseConfig.java line 28
  - Key starts with "eyJ"
  - No placeholder text

- [ ] **Storage Bucket Created**
  - Name: `pet-images` (lowercase)
  - Access: PUBLIC
  - Policies: INSERT & SELECT allowed

- [ ] **Pets Table Created**
  - Columns: id, pet_name, pet_age, pet_type, pet_gender, pet_description, image_url, created_at, updated_at
  - Primary key: id (UUID)

- [ ] **Build & Test**
  - Run: `./gradlew clean build`
  - Result: BUILD SUCCESSFUL
  - Test: Add pet with image
  - Expected: "Pet Added Successfully"

- [ ] **Verify in Supabase**
  - Storage: Image in `pet-images/pet_images/{id}.jpg`
  - Database: Data in Pets table

---

## 🎯 Step-by-Step Resolution

### Step 1: Update API Key (5 minutes)
1. Read: **FIX_RUNTIME_ERRORS_API_KEY.md**
2. Get real API key from Supabase
3. Update line 28 in SupabaseConfig.java
4. Save file

### Step 2: Create Storage (3 minutes)
1. Read: **CREATE_STORAGE_BUCKET.md**
2. Create `pet-images` bucket in Supabase
3. Set to PUBLIC
4. Add policies

### Step 3: Create Database (2 minutes)
1. Read: **CREATE_PETS_TABLE.md**
2. Run SQL to create Pets table
3. Verify table created

### Step 4: Build & Test (5 minutes)
```bash
./gradlew clean build
# Run on emulator
# Test Add Pet
# Verify data in Supabase
```

**Total: ~15 minutes**

---

## 🚨 Error Messages & Solutions

### Error: "Credentials not configured"
**Location:** Android logcat, app startup
**Cause:** API key placeholder not replaced
**Fix:** Update SupabaseConfig.java line 28

### Error: "Object does not exist at location"
**Location:** App, when adding pet
**Cause:** Storage bucket not created or wrong name
**Fix:** Create `pet-images` bucket (CREATE_STORAGE_BUCKET.md)

### Error: "Table 'Pets' does not exist"
**Location:** Android logcat, when adding pet
**Cause:** Database table not created
**Fix:** Run CREATE TABLE SQL (CREATE_PETS_TABLE.md)

### Error: "PERMISSION_DENIED"
**Location:** App, when uploading
**Cause:** Bucket not public or policies wrong
**Fix:** Set bucket to PUBLIC and add policies

### Error: "Invalid API key"
**Location:** Android logcat, app startup
**Cause:** Wrong key format or copied wrong key
**Fix:** Copy ANON PUBLIC KEY (not Service Key)

---

## 📚 Files to Read

1. **FIX_RUNTIME_ERRORS_API_KEY.md**
   - How to get your real Supabase API key
   - How to update SupabaseConfig.java
   - Verification steps

2. **CREATE_STORAGE_BUCKET.md**
   - How to create storage bucket
   - How to set to public
   - How to add policies

3. **CREATE_PETS_TABLE.md**
   - SQL command to run
   - Table structure
   - Verification

---

## ✅ After Fixing

Your app will:
- ✅ Start without crashes
- ✅ Upload images successfully
- ✅ Save data to Supabase
- ✅ Show "Pet Added Successfully"
- ✅ Display images in storage
- ✅ Show data in database

---

## 🎉 Success Signs

### In Android Studio Logcat:
```
✓ SupabaseConfig: Credentials validated
✓ SupabaseConfig: PostgREST Client initialized
✓ SupabaseConfig: Storage Client initialized
✓ SupabaseConfig: Supabase initialization complete!
```

### In App:
```
✓ Can open Add Pet tab
✓ Can select image
✓ Can fill form
✓ Upload doesn't crash
✓ See "Pet Added Successfully"
✓ Form clears
```

### In Supabase Dashboard:
```
✓ Image in Storage → pet-images → pet_images/
✓ Data in Table Editor → Pets table
```

---

## 🔗 Document Reference

| Document | Purpose | Action |
|----------|---------|--------|
| FIX_RUNTIME_ERRORS_API_KEY.md | Fix credentials | READ FIRST |
| CREATE_STORAGE_BUCKET.md | Fix storage | READ SECOND |
| CREATE_PETS_TABLE.md | Create database | READ THIRD |
| This file | Overall guide | YOU ARE HERE |

---

## 💡 Pro Tips

1. **Always verify after each step**
   - API key pasted correctly
   - Bucket created and public
   - Table created with correct columns

2. **Use Supabase dashboard**
   - Storage: Check files uploaded
   - Table Editor: Check data saved
   - SQL: Check query results

3. **Check logcat**
   - Errors shown there first
   - Search for "SupabaseConfig" for debug logs
   - Search for "Exception" for crashes

4. **Rebuild after file changes**
   - After updating SupabaseConfig.java
   - Use: `./gradlew clean build`

---

**You have everything you need. Follow the guides and it will work! 🚀**

**Start with:** FIX_RUNTIME_ERRORS_API_KEY.md

