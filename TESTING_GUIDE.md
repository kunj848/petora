# 🧪 TESTING GUIDE - FEES FIX VERIFICATION

## ✅ QUICK TEST CHECKLIST

### Test 1: Card Flip Animation
- [ ] Open app and navigate to adoption requests list
- [ ] Tap on any adoption request card (front side)
- [ ] **Expected:** Card flips to back side smoothly
- [ ] Tap back side again
- [ ] **Expected:** Card flips back to front side

### Test 2: Fees Display (PRIMARY FIX)
- [ ] Flip card to back side
- [ ] Look for "Fees:" field
- [ ] **Expected:** Shows "₹ [amount]" (e.g., "₹ 5000")
- [ ] **NOT Expected:** "Not Available" or blank

### Test 3: Pet Details Loading
- [ ] Flip card and wait for data to load
- [ ] **Expected:** Shows "Loading..." initially
- [ ] **Expected:** After ~1-2 seconds, shows actual data
- [ ] Verify these fields populate:
  - [ ] Pet Name
  - [ ] Breed
  - [ ] Age
  - [ ] Gender
  - [ ] **Fees** ✅

### Test 4: Pet Image Display
- [ ] Check if pet image loads on back side
- [ ] **Expected:** Shows actual pet photo from Firestore
- [ ] **Alternative:** Shows placeholder if no image URL

### Test 5: Error Handling
- [ ] Simulate error: Turn off internet → Flip card
- [ ] **Expected:** Shows "Error" for all fields (graceful)
- [ ] Turn on internet again
- [ ] Flip another card
- [ ] **Expected:** Works correctly again

### Test 6: Data Accuracy
- [ ] Pick a known pet (e.g., "Buddy")
- [ ] Flip card to back
- [ ] **Verify:** Pet details match Firestore data
- [ ] **Verify:** Fees amount is correct

### Test 7: Fast Scrolling
- [ ] Scroll through adoption requests list rapidly
- [ ] Flip cards while scrolling
- [ ] **Expected:** No crashes or glitches
- [ ] **Expected:** UI remains responsive

### Test 8: Multiple Cards
- [ ] Flip different adoption request cards
- [ ] **Expected:** Each shows correct pet details
- [ ] **Expected:** No data mixing between cards

---

## 🔍 DETAILED TEST SCENARIOS

### Scenario 1: Happy Path (All data available)
```
Adoption Request
├─ petId: "pet_001"
└─ Firestore Pets
   └─ Document: "pet_001"
      ├─ name: "Buddy" ✅
      ├─ breed: "Golden Retriever" ✅
      ├─ age: "3 years" ✅
      ├─ gender: "Male" ✅
      ├─ fees: "5000" ✅
      └─ imageUrl: "https://..." ✅

RESULT: ✅ All fields display correctly
Fees shows: "₹ 5000"
```

### Scenario 2: Fallback Path (petId not found)
```
Adoption Request
├─ petId: "pet_invalid"
└─ No matching document
   
BUT petName exists: "Buddy"
└─ Query by name: WHERE name == "Buddy"
   └─ Document found: "pet_001"
      ├─ name: "Buddy" ✅
      ├─ fees: "5000" ✅
      
RESULT: ✅ Fallback works
Fees shows: "₹ 5000"
```

### Scenario 3: Missing Fees Field
```
Firestore Pets Document
├─ name: "Buddy" ✅
├─ breed: "Golden Retriever" ✅
├─ fees: null or missing ❌

RESULT: ⚠️ Shows default
Fees shows: "₹ 0"
```

### Scenario 4: Network Error
```
Firestore Query
├─ Error: No internet connection
│
RESULT: ❌ Error handled gracefully
All fields show: "Error"
(App doesn't crash)
```

### Scenario 5: No Pet Found
```
Firestore Query
├─ petId: "invalid_pet"
├─ Fallback name query: No results
│
RESULT: Shows unavailable
All fields show: "Not Available"
```

---

## 📱 UI STATE VERIFICATION

### Front Side (Before Flip)
```
✅ Pet image visible
✅ Pet name displayed
✅ Breed + Age shown
✅ Status badge visible
✅ Delete button present
✅ No "Fees" field visible (correct)
```

### Back Side (After Flip)
```
✅ Front layout hidden
✅ Back layout visible
✅ Adopter section shown
✅ Pet details section shown
  ├─ Pet image present
  ├─ Name field: ✅
  ├─ Breed field: ✅
  ├─ Age field: ✅
  ├─ Gender field: ✅
  └─ Fees field: ✅ MAIN FIX
✅ All readable text visible
```

---

## 🔧 FIRESTORE DATA VERIFICATION

### Required Data Structure
```json
{
  "name": "Buddy",
  "breed": "Golden Retriever",
  "age": "3 years",
  "gender": "Male",
  "fees": "5000",
  "imageUrl": "https://example.com/image.jpg"
}
```

### Verify These Fields Exist
- [ ] "name" field present
- [ ] "breed" field present
- [ ] "age" field present
- [ ] "gender" field present
- [ ] **"fees" field present** ← IMPORTANT
- [ ] "imageUrl" field present
- [ ] No typos in field names

### Test Data
Use this to test:
```
Pet Name: "Buddy"
Breed: "Golden Retriever"
Age: "3 years"
Gender: "Male"
Fees: "5000"
ImageURL: "https://firebasestorage.googleapis.com/..."
```

---

## 🐛 KNOWN ISSUES & EXPECTED BEHAVIOR

### Issue: Fees Shows "Loading..." Forever
```
Cause: Firestore connection issue
Fix: 
1. Check internet connection
2. Verify Firestore is accessible
3. Check security rules allow reads
4. Verify petId matches document ID
Expected: Should resolve after ~2 seconds
```

### Issue: Fees Shows "Not Available"
```
Cause: "fees" field missing in Firestore
Fix:
1. Check Pets collection
2. Verify document has "fees" field
3. Add missing field if needed
Expected: Shows "₹ 0" if field empty
```

### Issue: Image Not Loading
```
Cause: imageUrl missing or invalid
Expected: Shows placeholder (ok)
Note: Fees should still display
```

### Issue: Card Not Flipping
```
Cause: Layout IDs missing
Fix:
1. Check XML: frontLayout ID
2. Check XML: backLayout ID
3. Verify IDs match in code
Expected: Smooth 0.3s flip animation
```

### Issue: App Crashes on Flip
```
Cause: Null ViewHolder reference
Fix:
1. Check all findViewById() calls
2. Verify XML layout has all IDs
3. Check layout inflation
Expected: Graceful error or "Error" text
```

---

## ✨ PERFORMANCE TESTING

### Load Time
- [ ] Time to load back side data
- [ ] **Expected:** < 2 seconds for typical internet
- [ ] **Acceptable:** < 3 seconds on slow network

### Memory Usage
- [ ] Monitor memory while flipping multiple cards
- [ ] **Expected:** No memory leaks
- [ ] **Expected:** Stable memory usage

### CPU Usage
- [ ] Monitor CPU during rapid flipping
- [ ] **Expected:** Minimal CPU spike
- [ ] **Expected:** Returns to baseline quickly

### Network Calls
- [ ] Count Firestore queries
- [ ] **Expected:** 1 query per flip (not multiple)
- [ ] **Expected:** Efficient document access

---

## 📊 TEST RESULTS TEMPLATE

Use this to document your test:

```
Test Date: _______________
Tester Name: _______________
Device: _______________
Android Version: _______________

TEST RESULTS:
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

1. Card Flip Animation
   Status: [ ] PASS [ ] FAIL [ ] N/A
   Notes: _______________________

2. Fees Display
   Status: [ ] PASS [ ] FAIL [ ] N/A
   Displayed Value: _______________
   Expected Value: _______________
   Notes: _______________________

3. Pet Details Loading
   Status: [ ] PASS [ ] FAIL [ ] N/A
   Load Time: _____ seconds
   Notes: _______________________

4. Pet Image Display
   Status: [ ] PASS [ ] FAIL [ ] N/A
   Notes: _______________________

5. Error Handling
   Status: [ ] PASS [ ] FAIL [ ] N/A
   Error Message: _______________
   Notes: _______________________

6. Data Accuracy
   Status: [ ] PASS [ ] FAIL [ ] N/A
   Notes: _______________________

7. Fast Scrolling
   Status: [ ] PASS [ ] FAIL [ ] N/A
   Notes: _______________________

8. Multiple Cards
   Status: [ ] PASS [ ] FAIL [ ] N/A
   Notes: _______________________

OVERALL STATUS: [ ] ALL PASS [ ] SOME FAIL

Critical Issues: _______________
Minor Issues: _______________
Recommendations: _______________

Tester Signature: _______________
```

---

## 🚀 DEPLOYMENT VERIFICATION

### Before Going Live
- [ ] All 8 test scenarios pass
- [ ] No crashes observed
- [ ] Fees display correctly
- [ ] Pet data accurate
- [ ] Error handling works
- [ ] Performance acceptable
- [ ] No memory leaks
- [ ] Code reviewed

### Post-Deployment
- [ ] Monitor crash logs
- [ ] Track Firestore errors
- [ ] Verify user feedback
- [ ] Check fees accuracy
- [ ] Monitor performance metrics

---

## 📞 TROUBLESHOOTING

If tests fail, check:

1. **Firestore Connection**
   - Is internet working?
   - Can you access other Firebase features?
   - Are security rules correct?

2. **Data Integrity**
   - Do all pets have "fees" field?
   - Are petIds matching between collections?
   - Is data properly formatted?

3. **XML Layout**
   - All view IDs present?
   - frontLayout exists?
   - backLayout exists?
   - All back-side TextViews exist?

4. **Code Logic**
   - breakpoints in logcat
   - Add Log.d() statements
   - Check Firestore console

---

## ✅ SIGN-OFF

**Testing Complete:** [ ] Yes [ ] No  
**All Tests Passed:** [ ] Yes [ ] No  
**Ready for Production:** [ ] Yes [ ] No  

**Tested By:** _______________  
**Date:** _______________  
**Comments:** _______________

---

**Happy Testing! 🧪✨**

Remember: The main fix is that Fees now shows correctly from Firestore Pets collection!

