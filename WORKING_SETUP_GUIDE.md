# 🚀 WORKING SUPABASE SETUP - Complete Implementation

## The Problem You're Seeing

```
Image Upload Failed: Object does not exist at location
```

This happens because:
1. ✗ Credentials are placeholders ("YOUR_SUPABASE_URL")
2. ✗ Supabase project not created yet
3. ✗ Database table not created
4. ✗ Storage bucket not created

---

## Solution: Complete Step-by-Step

### STEP 1: Create Supabase Account & Project

**Go to:** https://supabase.com

1. Click "Start your project for free"
2. Sign up with email/GitHub
3. Create new organization
4. Create new project:
   - Choose PostgreSQL
   - Database password: (save this)
   - Region: (choose closest to you)
5. Wait for project to initialize (2-3 minutes)

**After creation, you'll see:**
```
Project URL: https://xxxxxxxxxxxx.supabase.co
Anon Key: eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

Save these! ⬆️

---

### STEP 2: Create Database Table

1. Go to Supabase Dashboard
2. Click "SQL Editor" (left sidebar)
3. Click "New Query"
4. Copy-paste this SQL:

```sql
-- Create Pets table
CREATE TABLE public.Pets (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  pet_name VARCHAR(255) NOT NULL,
  pet_age VARCHAR(50) NOT NULL,
  pet_type VARCHAR(100) NOT NULL,
  pet_gender VARCHAR(50) NOT NULL,
  pet_description TEXT,
  image_url TEXT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create index for faster queries
CREATE INDEX idx_pets_created_at ON public.Pets(created_at);
```

5. Click "Execute" (or Ctrl+Enter)
6. Should see: `✓ Success`

---

### STEP 3: Create Storage Bucket

1. Go to "Storage" (left sidebar)
2. Click "New Bucket"
3. Name: `pet-images`
4. Choose: `Public` (for development)
5. Click "Create Bucket"

---

### STEP 4: Update SupabaseConfig.java

Now update your credentials in the code:

```java
File: app/src/main/java/com/example/pet/config/SupabaseConfig.java

Lines 20-22: Replace with YOUR credentials

// OLD (WRONG):
private static final String SUPABASE_URL = "YOUR_SUPABASE_URL";
private static final String SUPABASE_API_KEY = "YOUR_SUPABASE_API_KEY";

// NEW (your actual values):
private static final String SUPABASE_URL = "https://xxxxxxxxxxxx.supabase.co";
private static final String SUPABASE_API_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...";
```

**Where to find these:**
1. Go to Supabase Dashboard
2. Click "Settings" (gear icon)
3. Click "API" (left menu)
4. Copy:
   - **Project URL** → SUPABASE_URL
   - **Anon Public Key** → SUPABASE_API_KEY

⚠️ **IMPORTANT:** Copy **Anon Public Key**, NOT Service Key!

---

### STEP 5: Configure Storage Permissions

1. Go to Storage → `pet-images` bucket
2. Click "Policies" (top right)
3. Click "New Policy"

For development, add these policies:

**Policy 1 - Allow public upload:**
```
Operation: INSERT
Target role: anon
Expression: true
```

**Policy 2 - Allow public read:**
```
Operation: SELECT
Target role: anon
Expression: true
```

---

### STEP 6: Build & Test

```bash
# In Android Studio Terminal:
cd C:\Users\Kunj_Khatri\AndroidStudioProjects\pet
./gradlew clean build
```

If you see build errors, screenshot them and we'll fix.

---

### STEP 7: Test in App

1. Build and run on emulator/device
2. Go to "Add Pet" tab
3. Fill all fields:
   - Pet Name: "Buddy"
   - Pet Age: "3"
   - Pet Type: "Dog"
   - Gender: "Male"
   - Description: "Friendly"
4. **Select an image from gallery**
5. Click "ADD PET"
6. Should see: **"Pet Added Successfully"**

---

### STEP 8: Verify in Supabase

After success:

**Check Database:**
1. Go to Supabase Dashboard
2. Click "Table Editor"
3. Select "Pets" table
4. Should see 1 row with your pet data ✓

**Check Storage:**
1. Go to Storage → pet-images
2. Should see folder: `pet_images/`
3. Inside: `{your_pet_id}.jpg` ✓

---

## Troubleshooting

### Error: "Invalid API Key"
- Make sure you copied **Anon Public Key** (not Service Key)
- Check for extra spaces or typos

### Error: "Bucket not found"
- Storage bucket must be named exactly: `pet-images` (lowercase)
- Make sure it's set to Public

### Error: "Table does not exist"
- Run the CREATE TABLE SQL from Step 2
- Verify execution succeeded

### Build Fails
```bash
./gradlew clean build --refresh-dependencies
```

### App crashes on upload
- Check Android logcat for error details
- Verify credentials in SupabaseConfig.java
- Make sure internet is enabled

---

## Complete Example Values

If you need a reference, here's what yours should look like (with FAKE values):

```java
// SupabaseConfig.java - Example (NOT real credentials)
private static final String SUPABASE_URL = "https://abc123def456.supabase.co";
private static final String SUPABASE_API_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImFiYzEyM2RlZjQ1NiIsInJvbGUiOiJhbm9uIiwiaWF0IjoxNjQyNjc0NzAwLCJleHAiOjE5NTkwMzA3MDB9.XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX";
```

---

## Success Checklist

After completing all steps:

- [ ] Supabase account created
- [ ] Project URL copied
- [ ] Anon Key copied
- [ ] Pets table created (SQL executed)
- [ ] pet-images bucket created
- [ ] SupabaseConfig.java updated with real values
- [ ] Storage policies configured
- [ ] App builds successfully
- [ ] Can add pet with image
- [ ] Data appears in Supabase
- [ ] Image appears in Storage

---

## Next: Testing Commands

Test database connection:
```bash
curl -X GET "https://YOUR_PROJECT.supabase.co/rest/v1/Pets" \
  -H "apikey: YOUR_ANON_KEY" \
  -H "Content-Type: application/json"
```

Should return: `[]` (empty array)

---

## Quick Links

- Supabase Dashboard: https://supabase.com/dashboard
- Project Settings → API: https://supabase.com/dashboard/project/[project-id]/settings/api
- SQL Editor: https://supabase.com/dashboard/project/[project-id]/sql/new
- Storage: https://supabase.com/dashboard/project/[project-id]/storage

---

**You're almost there! Just need to update credentials and create the Supabase project. 🚀**

