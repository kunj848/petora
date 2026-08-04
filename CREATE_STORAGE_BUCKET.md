# 📦 Create Storage Bucket (FIX: "Object does not exist" Error)

## The Error

```
Image Upload Failed: Object does not exist at location
```

This also happens if the storage bucket is not set up correctly!

---

## ✅ Checklist - Do You Have These?

- [ ] Supabase account created
- [ ] Project created (dwtywqnjclrrqwgardpg)
- [ ] API Key pasted in SupabaseConfig.java
- [ ] **Storage bucket "pet-images" created** ← YOU MIGHT BE MISSING THIS
- [ ] Storage bucket set to PUBLIC

---

## 🎯 Create Storage Bucket

### Step 1: Go to Supabase Storage
```
1. Open: https://supabase.com/dashboard
2. Login
3. Open project: dwtywqnjclrrqwgardpg
4. Left sidebar: Click "Storage"
```

### Step 2: Create New Bucket
```
1. Click "New Bucket" (button at top)
2. Bucket name: pet-images (lowercase, no spaces!)
3. Access level: PUBLIC (important for development)
4. Click "Create Bucket"
```

### Step 3: Verify

After creation, you should see:
```
Storage Buckets
├─ pet-images (PUBLIC)
```

---

## 🔐 Set Storage Policies

### For Development Only (Allow Public Upload):

1. Click on `pet-images` bucket
2. Click **"Policies"** tab (top right)
3. Click **"New Policy"**

**Policy 1 - Allow Upload:**
```
Operation: INSERT
Target roles: anon, authenticated
Expression: true
```

**Policy 2 - Allow Read:**
```
Operation: SELECT
Target roles: anon, authenticated  
Expression: true
```

---

## ✅ Verify Setup

After all steps, you should have:

```
✓ SupabaseConfig.java:
  - SUPABASE_URL = "https://dwtywqnjclrrqwgardpg.supabase.co"
  - SUPABASE_API_KEY = "eyJ..." (real key, not placeholder)

✓ Storage Bucket:
  - Name: "pet-images"
  - Access: PUBLIC
  - Policies: INSERT & SELECT allowed

✓ Pets Table:
  - Name: "Pets"
  - Columns: id, pet_name, pet_age, pet_type, pet_gender, pet_description, image_url, created_at
```

---

## 🧪 Test

1. Build: `./gradlew clean build`
2. Run app
3. Add pet with image
4. Check result:
   - ✓ "Pet Added Successfully" message
   - ✓ Check Storage → pet-images → pet_images/ (should have image)
   - ✓ Check Table Editor → Pets (should have data)

---

**If still getting error, check:**
1. Bucket is named exactly `pet-images` (lowercase)
2. Bucket is set to PUBLIC
3. Policies allow INSERT
4. API key is real (not placeholder)

