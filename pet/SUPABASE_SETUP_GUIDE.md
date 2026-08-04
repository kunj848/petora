# Supabase Integration Setup Guide

## Overview
Your Pet App has been converted to use Supabase instead of Firebase. This guide walks you through the setup process.

---

## Step 1: Create Supabase Account

1. Go to [https://supabase.com](https://supabase.com)
2. Click "Start your project for free"
3. Sign up with GitHub or email
4. Create a new organization and project

---

## Step 2: Create Database and Tables

### Create AddPetDetails Database (Optional - Already in default)
- Supabase automatically creates a `public` schema in the default database
- You can organize tables under the `public` schema

### Create Pets Table

Run the following SQL in the Supabase SQL Editor (SQL > New Query):

```sql
-- Create Pets table in AddPetDetails database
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

-- Enable RLS (Row Level Security) - Optional for development
-- ALTER TABLE public.Pets ENABLE ROW LEVEL SECURITY;
```

---

## Step 3: Create Storage Bucket

1. Go to Supabase Dashboard → Storage
2. Click "New Bucket"
3. Bucket name: `pet-images`
4. Access level: Public (for development)
5. Create the bucket

---

## Step 4: Get Supabase Credentials

1. Go to Supabase Dashboard → Settings → API
2. Copy:
   - **Project URL** (e.g., `https://xyz.supabase.co`)
   - **Anon Public Key** (API Key)
3. Open `SupabaseConfig.java` and replace:
   ```java
   private static final String SUPABASE_URL = "YOUR_SUPABASE_URL";
   private static final String SUPABASE_API_KEY = "YOUR_SUPABASE_API_KEY";
   ```

---

## Step 5: Set Storage Bucket Rules

1. Go to Storage → `pet-images` bucket
2. Click "Policies"
3. Create policy for public access (development):
   - **Operations:** SELECT
   - **Target roles:** anon, authenticated
   - **Policy:** `true` (allow all)

For INSERT and UPDATE:
   - **Operations:** INSERT, UPDATE
   - **Target roles:** authenticated
   - **Policy:** `true` (for development)

---

## Step 6: Update build.gradle

The dependencies have already been updated. Run:

```bash
./gradlew clean build
```

---

## Step 7: Test the App

1. Build and run the app
2. Register/login a user
3. Go to "Add Pet" fragment
4. Fill in all fields
5. Select an image
6. Click "ADD PET"
7. Check Supabase:
   - **Storage:** Images appear in `pet-images/` bucket
   - **Database:** Pet data appears in `Pets` table

---

## Data Structure

### Pets Table Columns
| Column | Type | Description |
|--------|------|-------------|
| id | UUID | Unique pet ID (auto-generated) |
| pet_name | VARCHAR(255) | Pet name |
| pet_age | VARCHAR(50) | Pet age |
| pet_type | VARCHAR(100) | Pet type (Dog, Cat, Bird, Other) |
| pet_gender | VARCHAR(50) | Pet gender (Male, Female) |
| pet_description | TEXT | Pet description |
| image_url | TEXT | URL of pet image in Storage |
| created_at | TIMESTAMP | Record creation timestamp |
| updated_at | TIMESTAMP | Last update timestamp |

---

## Project Structure

```
pet/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── com/example/pet/
│   │   │   │       ├── config/
│   │   │   │       │   └── SupabaseConfig.java (NEW)
│   │   │   │       ├── models/
│   │   │   │       │   └── PetSupabase.java (NEW)
│   │   │   │       └── fragments/
│   │   │   │           └── AddPetFragment.java (UPDATED)
│   │   │   └── res/
│   │   │       └── layout/
│   │   │           └── fragment_add_pet.xml
│   │   └── ...
│   └── build.gradle.kts (UPDATED)
└── ...
```

---

## Firebase Removal

The following Firebase dependencies have been removed from `build.gradle.kts`:
- `com.google.firebase:firebase-firestore`
- `com.google.firebase:firebase-storage`
- `com.google.firebase:firebase-auth` (if using Supabase Auth instead)

---

## Troubleshooting

### Issue: "Supabase URL not set"
- **Solution:** Update `SUPABASE_URL` and `SUPABASE_API_KEY` in `SupabaseConfig.java`

### Issue: "Image upload failed"
- Check storage bucket policies are set to allow public uploads
- Verify bucket name is `pet-images` in `SupabaseConfig.java`

### Issue: "Database error"
- Check `Pets` table exists in Supabase SQL Editor
- Verify table column names match the PetSupabase model

### Issue: "Build errors"
- Run `./gradlew clean build --refresh-dependencies`
- Check Gradle sync completes successfully

---

## Production Notes

For production, follow these best practices:

1. **RLS (Row Level Security):** Enable RLS policies for security
2. **API Keys:** Use service role key for backend operations only
3. **Storage:** Use signed URLs instead of public access
4. **Authentication:** Integrate Supabase Auth for user management
5. **Environment Variables:** Store credentials in BuildConfig or encrypted storage

---

## Additional Resources

- [Supabase Documentation](https://supabase.com/docs)
- [Supabase PostgreSQL Docs](https://supabase.com/docs/guides/database/overview)
- [Supabase Storage](https://supabase.com/docs/guides/storage)
- [Supabase Auth](https://supabase.com/docs/guides/auth)

