# ⚡ QUICK SETUP GUIDE - PROFILE SYSTEM WITH FILTERS

## 🚀 5-MINUTE SETUP

### **Step 1: Update AndroidManifest.xml**

Add these three activities inside the `<application>` tag:

```xml
<activity
    android:name=".PetRequestActivity"
    android:exported="false"
    android:screenOrientation="portrait" />

<activity
    android:name=".PaymentHistoryActivity"
    android:exported="false"
    android:screenOrientation="portrait" />

<activity
    android:name=".AdoptionActivity"
    android:exported="false"
    android:screenOrientation="portrait" />
```

### **Step 2: Verify Firestore Collections**

Ensure these collections exist in Firebase Firestore:

1. **requests** collection
   - Sample document with fields: clientId, petId, petName, status, requestDate, notes

2. **payments** collection
   - Sample document with fields: clientId, amount, paymentMethod, status, paymentDate, description

3. **adoptions** collection
   - Sample document with fields: clientId, petId, petName, petImage, adoptionDate, status, notes

### **Step 3: Build & Run**

```bash
# Clean build
./gradlew clean build

# Run on emulator/device
./gradlew run
```

### **Step 4: Test the Flow**

1. Login as a client
2. Go to Profile
3. Click "Pet Requests" → should see filtered requests
4. Click "Payment History" → should see filtered payments
5. Click "My Adoptions" → should see filtered adoptions
6. Click back button to return

---

## 📋 WHAT EACH FILE DOES

### **Activities**
- `PetRequestActivity.java` → Shows pet adoption requests
- `PaymentHistoryActivity.java` → Shows payment history
- `AdoptionActivity.java` → Shows adopted pets

### **Adapters**
- `PetRequestAdapter.java` → Binds request data to RecyclerView
- `PaymentAdapter.java` → Binds payment data to RecyclerView
- `AdoptionAdapter.java` → Binds adoption data to RecyclerView

### **Models**
- `PetRequest.java` → Data structure for requests
- `Payment.java` → Data structure for payments
- `Adoption.java` → Data structure for adoptions

### **Layouts**
- `fragment_client_profile.xml` → Profile with activity cards
- `activity_pet_request.xml` → Pet requests list view
- `activity_payment_history.xml` → Payment history list view
- `activity_adoption.xml` → Adoptions list view
- `item_pet_request.xml` → Single request card
- `item_payment.xml` → Single payment card
- `item_adoption.xml` → Single adoption card

---

## 🔍 HOW THE FILTERING WORKS

### **Example: Client with ID "CLIENT-ABC12345"**

**When clicking "Pet Requests":**
```
Query: db.collection("requests")
         .where("clientId", "==", "CLIENT-ABC12345")
Result: Only requests for this client shown
```

**When clicking "Payment History":**
```
Query: db.collection("payments")
         .where("clientId", "==", "CLIENT-ABC12345")
         .orderBy("paymentDate", descending)
Result: Only payments for this client, newest first
```

**When clicking "My Adoptions":**
```
Query: db.collection("adoptions")
         .where("clientId", "==", "CLIENT-ABC12345")
Result: Only adoptions for this client shown
```

---

## ⚠️ IMPORTANT NOTES

1. **Firestore Security Rules**: Add rules to protect data:
   ```
   match /requests/{document=**} {
     allow read, write: if request.auth != null && 
                          request.auth.uid == resource.data.clientId;
   }
   ```

2. **Sample Data**: Make sure you have test data in Firestore collections with matching clientIds

3. **Images**: For adoptions, ensure petImage field contains valid URL for Glide

4. **Error Handling**: All activities handle empty results gracefully

5. **Null Safety**: All activities check for null clientId before querying

---

## 🧪 TEST DATA STRUCTURE

### **Test Client in users collection**
```json
{
  "email": "client@example.com",
  "name": "John Doe",
  "role": "client",
  "clientId": "CLIENT-ABC12345",
  "imageUrl": "https://..."
}
```

### **Test Request in requests collection**
```json
{
  "clientId": "CLIENT-ABC12345",
  "petId": "PET-001",
  "petName": "Buddy",
  "status": "Pending",
  "requestDate": Timestamp,
  "notes": "Would love to meet"
}
```

### **Test Payment in payments collection**
```json
{
  "clientId": "CLIENT-ABC12345",
  "amount": 99.99,
  "paymentMethod": "Credit Card",
  "status": "Completed",
  "paymentDate": Timestamp,
  "description": "Adoption fee"
}
```

### **Test Adoption in adoptions collection**
```json
{
  "clientId": "CLIENT-ABC12345",
  "petId": "PET-001",
  "petName": "Buddy",
  "petImage": "https://...",
  "adoptionDate": Timestamp,
  "status": "Active",
  "notes": "Healthy"
}
```

---

## 🎯 NAVIGATION MAP

```
LoginActivity
    ↓
ClientDashboardActivity
    ↓
ClientProfileFragment
    ├─ Card: Pet Requests
    │   └─ PetRequestActivity
    ├─ Card: Payment History
    │   └─ PaymentHistoryActivity
    └─ Card: My Adoptions
        └─ AdoptionActivity
```

---

## 📊 SUCCESS CRITERIA

- [x] Profile shows "My Activity" section
- [x] Three cards visible and clickable
- [x] Clicking cards opens correct activities
- [x] Data filtered by clientId
- [x] RecyclerView displays items
- [x] Back button returns to profile
- [x] No crashes on errors
- [x] Toast messages for issues

---

## ❓ TROUBLESHOOTING

### **Activities Don't Open**
- ✅ Check AndroidManifest.xml has activities added
- ✅ Check class names match exactly

### **RecyclerView Empty**
- ✅ Check Firestore has data with matching clientId
- ✅ Check collection names spelled correctly
- ✅ Check Firestore rules allow read access

### **Images Not Loading**
- ✅ Check petImage URL is valid
- ✅ Check Glide is properly added to build.gradle

### **Crashes on Click**
- ✅ Check clientId is not null
- ✅ Check error logs in Android Studio

---

## 📞 QUICK COMMANDS

```bash
# Clean build
gradlew clean

# Build project
gradlew build

# Run tests
gradlew test

# Check for errors
gradlew lint

# View logs
adb logcat
```

---

## ✅ YOU'RE ALL SET!

The Profile System is now complete with advanced filter options. Users can:
1. ✅ View their profile
2. ✅ See "My Activity" section
3. ✅ Click to view pet requests
4. ✅ Click to view payment history
5. ✅ Click to view adoptions
6. ✅ All data filtered by clientId
7. ✅ Navigate smoothly between screens

**Status: 🟢 READY TO USE**

