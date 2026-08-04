# Supabase Architecture Diagram

## System Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                      ANDROID APP (Pet App)                      │
│                                                                 │
│  ┌────────────────────────────────────────────────────────┐   │
│  │         AddPetFragment (UI Layer)                       │   │
│  │                                                         │   │
│  │  ┌─────────────┐  ┌────────────┐  ┌──────────────┐   │   │
│  │  │ ImageView   │  │ EditText   │  │ RadioGroup   │   │   │
│  │  │ (Image)     │  │ (Pet Data) │  │ (Gender)     │   │   │
│  │  └──────┬──────┘  └────────────┘  └──────────────┘   │   │
│  │         │                                              │   │
│  │         └──────────────┬───────────────────────────┘   │   │
│  │                        │ User Input                     │   │
│  │                        ▼                                │   │
│  │              ┌─────────────────────┐                   │   │
│  │              │   uploadPet()       │                   │   │
│  │              │ - Validate fields   │                   │   │
│  │              │ - Generate petId    │                   │   │
│  │              └────────┬────────────┘                   │   │
│  └───────────────────────┼────────────────────────────────┘   │
│                          │                                      │
└──────────────────────────┼──────────────────────────────────────┘
                           │
                           ▼
         ┌─────────────────────────────────────┐
         │  SupabaseConfig (Singleton)         │
         │                                     │
         │  ┌──────────────────────────────┐  │
         │  │ getStorageClient()           │  │
         │  │ getPostgrestClient()         │  │
         │  │ getAuthClient()              │  │
         │  └──────────────────────────────┘  │
         └─────────────┬───────────┬───────────┘
                       │           │
                  ┌────┴──┐   ┌────┴──────────┐
                  ▼       ▼   ▼               ▼
         ┌──────────────┐ ┌────────────────────────┐
         │   STORAGE    │ │   POSTGREST API        │
         │              │ │   (Database)           │
         │ pet-images/  │ │                        │
         │   {petId}    │ │  Table: Pets           │
         │    .jpg      │ │  ├─ id                 │
         │              │ │  ├─ pet_name           │
         │              │ │  ├─ pet_age            │
         │              │ │  ├─ pet_type           │
         │              │ │  ├─ pet_gender         │
         │              │ │  ├─ pet_description    │
         │              │ │  ├─ image_url          │
         └──────────────┘ │  └─ created_at         │
                          └────────────────────────┘
                                   △
                                   │
                           ┌───────┴────────┐
                           │                │
                 ┌─────────────────┐  ┌──────────────┐
                 │   SUPABASE      │  │  PostgreSQL  │
                 │  (Cloud)        │  │  Database    │
                 │                 │  │              │
                 │  ├─ Storage     │  │  ├─ Pets     │
                 │  ├─ Auth        │  │  ├─ Users    │
                 │  └─ Realtime    │  │  └─ Files    │
                 └─────────────────┘  └──────────────┘
```

---

## Data Flow Diagram

```
START
  │
  ▼
User Interface
  │
  ├─ Select Image ──────┐
  ├─ Fill Pet Details   ├─────► Collect All Data
  └─ Choose Gender ─────┘
       │
       ▼
  Validate Input
  (Fields not empty?)
       │
       ├─ No ──► Show Error Toast ──► RETRY
       │
       ▼
  Check Image Access
       │
       ├─ No ──► Show Error Toast ──► RETRY
       │
       ▼
  Show Progress Dialog
       │
       ▼
  Generate UUID (petId)
       │
       ▼
  Read Image Bytes
       │
       ▼
  ┌──────────────────────────────────────┐
  │  uploadImageToSupabaseStorage()       │
  │                                      │
  │  Upload to:                          │
  │  Bucket: pet-images                  │
  │  Path: pet_images/{petId}.jpg        │
  └─────────────┬───────────────────────┘
                │
          Success?
          /       \
        Yes        No
       /            \
      ▼             ▼
  Get URL     Show Error Toast
      │            │
      ▼            ▼
  URL_OBTAINED   FAILED
      │            │
      │            ▼
      │         Dismiss Dialog
      │            │
      │            ▼
      │         Return to User Input
      │
      ▼
  ┌──────────────────────────────────────┐
  │  savePetToSupabase()                  │
  │                                      │
  │  Create PetSupabase object:           │
  │  ├─ id: {petId}                      │
  │  ├─ pet_name, pet_age, ...           │
  │  └─ image_url: {URL_OBTAINED}        │
  │                                      │
  │  INSERT INTO Pets via PostgREST API  │
  └─────────────┬───────────────────────┘
                │
          Success?
          /       \
        Yes        No
       /            \
      ▼             ▼
  Clear Form   Show Error Toast
      │             │
      ▼             ▼
  Show Success   Dismiss Dialog
  Toast            │
      │            ▼
      │         Stay on Form
      └────► END
```

---

## Component Interaction

```
┌─────────────────────────────────────────────────────────────┐
│                    APPLICATION LAYER                        │
│  ┌───────────────────────────────────────────────────────┐  │
│  │  AddPetFragment                                       │  │
│  │  - UI Components (EditText, ImageView, etc)          │  │
│  │  - Event Handlers (onClick, onActivityResult)        │  │
│  │  - Data Collection & Validation                      │  │
│  └─────────────────────┬─────────────────────────────────┘  │
└────────────────────────┼─────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────┐
│                    BUSINESS LAYER                           │
│  ┌───────────────────────────────────────────────────────┐  │
│  │  SupabaseConfig (Singleton)                          │  │
│  │  - Initialization                                    │  │
│  │  - Client Management                                │  │
│  │  - Connection Pooling                               │  │
│  └──────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────┘
                         │
          ┌──────────────┴──────────────┐
          │                             │
          ▼                             ▼
   ┌─────────────────┐        ┌─────────────────┐
   │  Storage Client │        │ PostgREST Client│
   │                 │        │                 │
   │ uploadFile()    │        │ insert()        │
   │ getFile()       │        │ select()        │
   │ deleteFile()    │        │ update()        │
   └────────┬────────┘        │ delete()        │
            │                 └────────┬────────┘
            │                          │
            ▼                          ▼
┌──────────────────────┐  ┌──────────────────────┐
│  SUPABASE STORAGE    │  │  SUPABASE DATABASE   │
│                      │  │                      │
│  pet-images/         │  │  PostgreSQL Tables   │
│    {petId}.jpg       │  │                      │
│    ...               │  │  - Pets              │
│                      │  │  - Users             │
│                      │  │  - Metadata          │
└──────────────────────┘  └──────────────────────┘
```

---

## Database Schema Diagram

```
┌────────────────────────────────────────────────────┐
│                  Pets Table                        │
├────────────────────────────────────────────────────┤
│                                                    │
│  UUID┌─────────────────┐                          │
│  id  │ 550e8400-e29b   │ ◄─── Primary Key         │
│      └─────────────────┘      (auto-generated)    │
│                                                    │
│  VARCHAR(255)┌──────────┐                         │
│  pet_name    │ "Buddy"  │                         │
│              └──────────┘                         │
│                                                    │
│  VARCHAR(50)┌─────┐                              │
│  pet_age    │ "3" │                              │
│             └─────┘                              │
│                                                    │
│  VARCHAR(100)┌───────┐                           │
│  pet_type    │ "Dog" │                           │
│              └───────┘                           │
│                                                    │
│  VARCHAR(50)┌────────┐                           │
│  pet_gender │ "Male" │                           │
│             └────────┘                           │
│                                                    │
│  TEXT┌──────────────────────────────┐            │
│  pet_│ "Friendly and playful dog"   │            │
│  desc│                              │            │
│      └──────────────────────────────┘            │
│                                                    │
│  TEXT┌──────────────────────────────────────────┐│
│  image│ https://xyz.supabase.co/storage/v1/      ││
│  _url│ object/public/pet-images/550e8400.jpg    ││
│      └──────────────────────────────────────────┘│
│                                                    │
│  TIMESTAMP┌─────────────────────────┐            │
│  created_│ 2024-03-14 10:30:45 UTC  │            │
│  at      └─────────────────────────┘             │
│                                                    │
│  TIMESTAMP┌─────────────────────────┐            │
│  updated_│ 2024-03-14 10:30:45 UTC  │            │
│  at      └─────────────────────────┘             │
│                                                    │
└────────────────────────────────────────────────────┘

┌────────────────────────────────────────────────────┐
│               Storage Structure                    │
├────────────────────────────────────────────────────┤
│                                                    │
│  Bucket: pet-images                               │
│  │                                                │
│  └─ pet_images/                                  │
│     ├─ 550e8400-e29b-12d3.jpg                   │
│     ├─ 660f9500-f30c-23e4.jpg                   │
│     ├─ 770g0600-g41d-34f5.jpg                   │
│     └─ ...                                       │
│                                                    │
└────────────────────────────────────────────────────┘
```

---

## Request/Response Flow

```
REQUEST (App → Supabase)
════════════════════════════════════════════════════

1. UPLOAD IMAGE:

POST /storage/v1/object/pet-images/pet_images/{petId}.jpg
Host: xyz.supabase.co
Headers:
  apikey: eyJhbGciOi...
  Content-Type: image/jpeg
Body: [binary image data]

────────────────────────────────────────────────────

2. INSERT PET DATA:

POST /rest/v1/Pets
Host: xyz.supabase.co
Headers:
  apikey: eyJhbGciOi...
  Content-Type: application/json
Body: {
  "id": "550e8400-e29b-12d3-a456-426614174000",
  "pet_name": "Buddy",
  "pet_age": "3",
  "pet_type": "Dog",
  "pet_gender": "Male",
  "pet_description": "Friendly and playful",
  "image_url": "https://xyz.supabase.co/storage/v1/object/public/pet-images/550e8400.jpg",
  "created_at": "2024-03-14T10:30:45Z"
}

════════════════════════════════════════════════════
RESPONSE (Supabase → App)
════════════════════════════════════════════════════

1. UPLOAD SUCCESS:

HTTP/1.1 200 OK
Body: {
  "path": "pet_images/550e8400-e29b-12d3.jpg",
  "id": "550e8400-e29b-12d3",
  "version": "abc123"
}

────────────────────────────────────────────────────

2. INSERT SUCCESS:

HTTP/1.1 201 Created
Body: [{
  "id": "550e8400-e29b-12d3-a456-426614174000",
  "pet_name": "Buddy",
  ...
}]

════════════════════════════════════════════════════
ERROR RESPONSE
════════════════════════════════════════════════════

HTTP/1.1 403 Forbidden
Body: {
  "code": "404",
  "message": "Not found",
  "details": "Bucket not found"
}

```

---

## Threading Model

```
MAIN THREAD (UI)
═══════════════════════════════════════════════════
  │
  ├─ User clicks ADD PET
  │  └─ uploadPet() called (Main thread)
  │     ├─ Validate inputs (Main thread)
  │     └─ Show Progress Dialog (Main thread)
  │
  ├─ New Thread Created ◄─────────┐
  │                               │
  ▼                               │
                                  │
BACKGROUND THREAD (Worker)        │
═══════════════════════════════════════════════════
  │
  ├─ Read image bytes
  ├─ Upload to Storage
  │  └─ Network call (blocking)
  │
  ├─ Get download URL
  │
  ├─ Create PetSupabase object
  │
  ├─ Insert to Database
  │  └─ Network call (blocking)
  │
  └─ Call runOnUiThread() ──────┐
                               │
MAIN THREAD (UI)               │
═══════════════════════════════════════════════════
                               │
        ┌──────────────────────┘
        │
        ▼
  Dismiss Progress Dialog
  Show Success Toast
  Clear Form
  UI Updated
```

---

## Configuration Flow

```
DEVELOPMENT SETUP
════════════════════════════════════════════════════

1. Developer Machine
   │
   └─ Android Studio
      │
      └─ SupabaseConfig.java
         ├─ SUPABASE_URL
         └─ SUPABASE_API_KEY
            │
            ▼
         Update credentials here ◄──┐
                                    │
2. Supabase Console              │
   │                            │
   ├─ Settings → API            │
   │  └─ Copy credentials ──────┘
   │
   ├─ SQL Editor
   │  └─ Create Pets table
   │
   └─ Storage
      └─ Create pet-images bucket
         └─ Set to Public

════════════════════════════════════════════════════
PRODUCTION SETUP
════════════════════════════════════════════════════

Environment Variables (gradle.properties)
│
├─ SUPABASE_URL=https://xyz.supabase.co
├─ SUPABASE_API_KEY=service_key_xxxx
│
└─ BuildConfig
   ├─ Private API Key (backend only)
   ├─ Restricted Bucket Access
   └─ RLS Enabled on Tables
```

---

This architecture supports:
- ✅ Image upload and retrieval
- ✅ Structured data storage
- ✅ Auto-generated REST API
- ✅ Real-time database subscriptions
- ✅ Row-level security
- ✅ User authentication
- ✅ Scalable infrastructure

