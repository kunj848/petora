# 📊 Create Pets Table in Database

## The Issue

If you see error:
```
Table 'Pets' does not exist
```

OR data doesn't save to database, you need to create the table.

---

## ✅ Create Table - Step by Step

### Step 1: Go to Supabase SQL Editor
```
1. Open: https://supabase.com/dashboard
2. Login
3. Open project: dwtywqnjclrrqwgardpg
4. Left sidebar: Click "SQL Editor"
```

### Step 2: Create New Query
```
1. Click "New Query"
2. You'll see blank editor
```

### Step 3: Copy & Paste This SQL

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

-- Create index for faster queries (optional but recommended)
CREATE INDEX idx_pets_created_at ON public.Pets(created_at);
CREATE INDEX idx_pets_pet_name ON public.Pets(pet_name);
```

### Step 4: Execute Query
```
1. Click "Execute" button (or press Ctrl+Enter)
2. Wait for response
3. Should see: "Success"
```

---

## ✅ Verify Table Created

### Method 1: Using Table Editor
```
1. Left sidebar: Click "Table Editor"
2. Look for "Pets" in the list
3. Click on it
4. Should see columns:
   - id
   - pet_name
   - pet_age
   - pet_type
   - pet_gender
   - pet_description
   - image_url
   - created_at
   - updated_at
```

### Method 2: Using SQL Query
```sql
-- Run this query to list all tables
SELECT table_name FROM information_schema.tables 
WHERE table_schema = 'public';

-- Should show: Pets table
```

---

## 📋 Table Structure

```
Table: Pets

Column              | Type         | Notes
--------------------|-------------|------------------
id                 | UUID        | Auto-generated primary key
pet_name           | VARCHAR(255)| Pet name (required)
pet_age            | VARCHAR(50) | Pet age (required)
pet_type           | VARCHAR(100)| Dog, Cat, Bird, Other (required)
pet_gender         | VARCHAR(50) | Male, Female (required)
pet_description    | TEXT        | Pet description (optional)
image_url          | TEXT        | URL to image (optional)
created_at         | TIMESTAMP   | Auto-filled on insert
updated_at         | TIMESTAMP   | Auto-filled on insert
```

---

## 🔐 Set Up Row Level Security (Optional)

For development, allow all. For production, add policies.

### Allow Anyone to Insert (Development):
```sql
ALTER TABLE public.Pets ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Allow public insert" ON public.Pets
FOR INSERT
WITH CHECK (true);

CREATE POLICY "Allow public select" ON public.Pets
FOR SELECT
USING (true);

CREATE POLICY "Allow public update" ON public.Pets
FOR UPDATE
USING (true);

CREATE POLICY "Allow public delete" ON public.Pets
FOR DELETE
USING (true);
```

---

## ✅ Test Query

Run this to verify table works:

```sql
-- Insert test pet
INSERT INTO public.Pets (
  pet_name,
  pet_age,
  pet_type,
  pet_gender,
  pet_description,
  image_url
) VALUES (
  'Test Dog',
  '3',
  'Dog',
  'Male',
  'This is a test pet',
  'https://example.com/test.jpg'
);

-- Select all pets
SELECT * FROM public.Pets;
```

Should show your test pet in results.

---

## 🐛 Troubleshooting

### Error: "Relation 'Pets' already exists"
```
The table already exists.
Just continue - it's fine.
```

### Error: "Syntax error"
```
Make sure you copied the SQL exactly.
Check for typos.
Copy and paste again from above.
```

### Error: "Permission denied"
```
Your user might not have permissions.
Go to project settings and check roles.
```

### Table shows empty after insert
```
Refresh the page.
Or run: SELECT * FROM public.Pets; again
```

---

## 🎯 Verification Checklist

After creating table:

- [ ] Pets table appears in Table Editor
- [ ] Table has all 9 columns
- [ ] Column types match the table above
- [ ] You can insert test data
- [ ] You can read test data
- [ ] created_at auto-fills
- [ ] id is UUID format

---

## 🧪 Final Test in App

After creating table:

1. Update SupabaseConfig.java with real API key
2. Build: `./gradlew clean build`
3. Run app
4. Go to Add Pet tab
5. Fill form
6. Select image
7. Click ADD PET
8. Expected: "Pet Added Successfully"

---

## ✅ Success Signs

### In Supabase Dashboard:
```
✓ Pets table exists
✓ Can see columns
✓ Can see data after app submit
```

### In App:
```
✓ No "Table does not exist" error
✓ "Pet Added Successfully" shows
✓ Form clears
```

### In SQL Query:
```sql
SELECT COUNT(*) FROM public.Pets;
-- Should show: 1 or higher
```

---

**After creating table, rebuild and test! 🚀**

