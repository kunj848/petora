# Supabase Configuration - SQL & Setup Commands

## Step 1: Create Pets Table

Run this SQL in your Supabase SQL Editor:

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
CREATE INDEX idx_pets_pet_name ON public.Pets(pet_name);
```

## Step 2: Get Your Credentials

Go to **Settings → API** in your Supabase project and copy:

- **Project URL:** `https://[project-id].supabase.co`
- **Anon Public Key:** `eyJhbGciOi...` (starts with eyJ)

Example:
```
URL: https://xyz1234567.supabase.co
KEY: eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

## Step 3: Update SupabaseConfig.java

Replace these lines in `SupabaseConfig.java`:

```java
private static final String SUPABASE_URL = "https://xyz1234567.supabase.co"; // Your Project URL
private static final String SUPABASE_API_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."; // Your Anon Key
```

## Step 4: Create Storage Bucket

### Via Supabase Console:
1. Go to **Storage** in sidebar
2. Click **New Bucket**
3. Name: `pet-images`
4. Choose **Public** (for development)
5. Click **Create Bucket**

### Via SQL (Alternative):
```sql
-- Create storage bucket
INSERT INTO storage.buckets (id, name, public)
VALUES ('pet-images', 'pet-images', true)
ON CONFLICT DO NOTHING;
```

## Step 5: Storage Policies (Development)

Run this SQL to allow public uploads:

```sql
-- Allow public access to pet-images bucket
INSERT INTO storage.s3_multipart_uploads (id, bucket_id, key)
SELECT
    gen_random_uuid(),
    id,
    'pet_images/*'
FROM storage.buckets
WHERE name = 'pet-images'
ON CONFLICT DO NOTHING;

-- Or set policies via UI:
-- Go to Storage → pet-images → Policies
-- Add new policy: Allow public SELECT
-- Add new policy: Allow public INSERT
-- Add new policy: Allow public UPDATE
```

## Step 6: Database Policies (Optional - Development)

For development, allow all access:

```sql
-- Enable RLS on Pets table
ALTER TABLE public.Pets ENABLE ROW LEVEL SECURITY;

-- Allow SELECT for everyone
CREATE POLICY "Allow public select" ON public.Pets
FOR SELECT USING (true);

-- Allow INSERT for authenticated users
CREATE POLICY "Allow authenticated insert" ON public.Pets
FOR INSERT WITH CHECK (auth.uid() IS NOT NULL);

-- Allow UPDATE for authenticated users
CREATE POLICY "Allow authenticated update" ON public.Pets
FOR UPDATE USING (auth.uid() IS NOT NULL)
WITH CHECK (auth.uid() IS NOT NULL);

-- Allow DELETE for authenticated users
CREATE POLICY "Allow authenticated delete" ON public.Pets
FOR DELETE USING (auth.uid() IS NOT NULL);
```

## Step 7: Test the Setup

### Test Database Connection:
```bash
curl -X GET "https://xyz1234567.supabase.co/rest/v1/Pets" \
  -H "apikey: eyJhbGciOi..." \
  -H "Content-Type: application/json"
```

### Test Storage:
```bash
curl -X POST "https://xyz1234567.supabase.co/storage/v1/object/pet-images/test.jpg" \
  -H "apikey: eyJhbGciOi..." \
  -d @your-image.jpg
```

## Step 8: View Data

### After app submission:

**Check Database:**
1. Go to Supabase Dashboard
2. Click **SQL Editor** or **Table Editor**
3. Select `Pets` table
4. View all uploaded pet records

**Check Images:**
1. Go to **Storage** → `pet-images` bucket
2. View uploaded images: `pet_images/{petId}.jpg`

---

## Data Insert Example

When your app calls `savePetToSupabase()`, it sends:

```json
POST /rest/v1/Pets HTTP/1.1
Host: xyz1234567.supabase.co
apikey: eyJhbGciOi...
Content-Type: application/json

{
  "id": "123e4567-e89b-12d3-a456-426614174000",
  "pet_name": "Buddy",
  "pet_age": "3",
  "pet_type": "Dog",
  "pet_gender": "Male",
  "pet_description": "Friendly and playful",
  "image_url": "https://xyz1234567.supabase.co/storage/v1/object/public/pet-images/123e4567.jpg",
  "created_at": "2024-03-14 10:30:45"
}
```

---

## Configuration Checklist

- [ ] Supabase project created
- [ ] Pets table created with all columns
- [ ] Indexes created (optional, for performance)
- [ ] pet-images bucket created
- [ ] Storage bucket set to public (development)
- [ ] Project URL copied to SupabaseConfig.java
- [ ] Anon Key copied to SupabaseConfig.java
- [ ] Database credentials working (test with curl)
- [ ] Storage credentials working (test upload)

---

## Troubleshooting

### Error: "Invalid API Key"
- Go to Settings → API
- Copy the **Anon Public Key** (not service key)
- Paste in SupabaseConfig.java

### Error: "Bucket not found"
- Go to Storage
- Click New Bucket
- Name it exactly: `pet-images`
- Set to Public

### Error: "Pets table does not exist"
- Go to SQL Editor
- Paste the CREATE TABLE command
- Execute

### Error: "Column 'pet_name' does not exist"
- Check column names match PetSupabase.java @SerializedName
- Required columns: id, pet_name, pet_age, pet_type, pet_gender, pet_description, image_url

---

## Production Checklist

- [ ] Use environment variables for credentials
- [ ] Enable RLS (Row Level Security) on tables
- [ ] Create restrictive storage policies
- [ ] Set up authentication
- [ ] Enable HTTPS only
- [ ] Set rate limits
- [ ] Monitor usage and logs
- [ ] Regular backups enabled
- [ ] Use connection pooling
- [ ] Document API endpoints

---

## Quick Links

- **Supabase Dashboard:** https://supabase.com/dashboard
- **Project Settings:** https://supabase.com/dashboard/project/[your-id]/settings/api
- **SQL Editor:** https://supabase.com/dashboard/project/[your-id]/sql/new
- **Table Editor:** https://supabase.com/dashboard/project/[your-id]/editor
- **Storage:** https://supabase.com/dashboard/project/[your-id]/storage/buckets

