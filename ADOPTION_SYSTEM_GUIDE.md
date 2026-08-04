# Pet Adoption Request System - Implementation Guide

## Overview
Complete production-ready Pet Adoption Request System for Android using Firebase Firestore.

## Modules
- **Client Module**: User can browse pets and send adoption requests
- **Shelter Module**: Shelters can view and approve/reject adoption requests
- **Admin Module**: Admin dashboard (not modified)

## Architecture

### Database Structure (Firestore)

#### Collection: `AdoptionRequests`
```
{
  requestId: string (auto-generated)
  petId: string (reference to pet)
  petName: string
  clientId: string (user UID)
  clientEmail: string
  shelterId: string (shelter UID or email)
  status: string (PENDING, APPROVED, REJECTED)
  timestamp: timestamp (server-generated)
}
```

#### Collection: `AdoptionForms`
```
{
  requestId: string (matches adoption request)
  clientId: string
  petId: string
  petName: string
  shelterId: string
  fullName: string
  phone: string
  address: string
  city: string
  state: string
  zipCode: string
  occupation: string
  familyMembers: string
  petExperience: string
  formStatus: string (SUBMITTED)
  timestamp: timestamp
}
```

## Core Classes

### 1. AdoptionRequestManager (helpers/AdoptionRequestManager.java)
**Purpose**: Centralized manager for all Firestore operations related to adoption requests

**Key Methods**:
- `checkExistingRequest()`: Check if user has pending request for a pet
- `createAdoptionRequest()`: Create new adoption request
- `getClientRequestStatus()`: Get request status for client
- `getShelterRequests()`: Get all requests for a shelter
- `updateRequestStatus()`: Update request status (PENDING→APPROVED/REJECTED)
- `getRequestById()`: Get specific request details
- `approveRequest()`: Approve adoption request
- `rejectRequest()`: Reject adoption request

**Status Constants**:
```java
STATUS_PENDING = "PENDING"
STATUS_APPROVED = "APPROVED"
STATUS_REJECTED = "REJECTED"
```

### 2. AdoptionValidator (helpers/AdoptionValidator.java)
**Purpose**: Validate adoption request and form data

**Methods**:
- `validateRequest()`: Validate adoption request fields
- `validateAdoptionForm()`: Validate form submission data
- `isValidPhone()`: Validate phone format
- `isValidEmail()`: Validate email format

## Activities & Fragments

### 1. PetDetailsActivity
**File**: `PetDetailsActivity.java`

**Functionality**:
- Display pet details with full information
- Show "Adopt Me" button (fixed at bottom)
- Check for existing requests
- Prevent duplicate requests
- Real-time status updates
- Dynamic button states: "Adopt Me" → "Request Pending" → "Approved ✔" / "Rejected ❌"
- Show adoption approved dialog and open adoption form

**Key Features**:
```java
- Uses AdoptionRequestManager
- Real-time Firestore listeners
- Null-safe data handling
- Status badge display
- Intent data passing (petId, shelterId, petName)
```

**Button States**:
1. **"Adopt Me"** (Default) - No request sent
2. **"Request Pending"** (Disabled) - Request in PENDING status
3. **"Approved ✔"** (Enabled) - Request approved, click to open form
4. **"Rejected ❌"** (Disabled) - Request rejected

### 2. AdoptionClientPetActivity
**File**: `AdoptionClientPetActivity.java`

**Functionality**:
- Client-side adoption view with pet details
- Send adoption request
- Monitor request status in real-time
- Open adoption form when approved
- Show processing/rejection messages

**Key Features**:
```java
- Real-time Firestore listener
- Duplicate request prevention
- Approval dialog with form navigation
- Status color coding (orange=pending, green=approved, red=rejected)
```

### 3. AdoptionFormActivity
**File**: `AdoptionFormActivity.java`

**Functionality**:
- Opens ONLY when adoption request is APPROVED
- Collects client information:
  - Full Name (required)
  - Phone Number (required, min 10 digits)
  - Address (required)
  - City (required)
  - State (required)
  - Zip Code (required)
  - Occupation (optional)
  - Family Members (optional)
  - Pet Experience (optional)

**Form Submission**:
- Validates all required fields
- Saves to `AdoptionForms` collection
- Updates adoption request with `formSubmitted: true`
- Shows success message
- Finishes activity

### 4. ShelterAdoptionFragment
**File**: `fragments/ShelterAdoptionFragment.java`

**Functionality**:
- Display all adoption requests for shelter
- Real-time updates with Firestore listeners
- Long-click menu for actions
- Approve/Reject requests
- Empty state message

**Features**:
```java
- Query by shelterId
- RecyclerView with AdoptionRequestAdapter
- Alert dialog for approve/reject action
- Real-time status updates
- Progress bar during loading
```

### 5. AdoptionRequestAdapter
**File**: `adapters/AdoptionRequestAdapter.java`

**Functionality**:
- Display adoption request cards in RecyclerView
- Show pet name, client info, status, timestamp
- Status color coding
- Long-click listener for actions

**Card Layout**:
```
[Pet Name]
[Pet ID: xxx]
[Client Email]
[Client ID: xxx]
[Status Badge] [Timestamp]
```

## UI Layouts

### 1. activity_pet_details.xml
- CoordinatorLayout with AppBarLayout
- Collapsing toolbar with pet image
- Nested scroll view for details
- Fixed bottom button "Adopt Me"
- Status badge (conditional visibility)

### 2. activity_adoption_client_pet.xml
- Pet image banner
- Pet details (breed, age, gender, size, etc.)
- Adoption request button
- Status badge with color coding

### 3. activity_adoption_form.xml
- Scrollable form with TextInputLayout
- Input fields for personal info
- Submit and Cancel buttons
- Input validation

### 4. shelter_adoption_fragment.xml
- Title header
- RecyclerView for adoption requests
- Progress bar (conditional)
- Empty state message

### 5. adoption_request_card.xml
- Pet name and ID
- Client email and ID
- Status badge with color
- Timestamp
- Material card design

## Data Flow

### Adoption Request Flow
```
1. Client browses pets
2. Client clicks "Adopt Me" button on PetDetailsActivity
3. Check if user is logged in
   ├─ NO: Show toast "Please login first"
   └─ YES: Continue
4. Check for existing request
   ├─ EXISTS: Update UI with existing status
   └─ NEW: Create adoption request
5. Request saved to Firestore: AdoptionRequests/{requestId}
   ├─ status: PENDING
   ├─ clientId, clientEmail
   ├─ petId, petName
   ├─ shelterId
   └─ timestamp: server-generated
6. Button disabled, shows "Request Pending"
7. Real-time listener monitors status
```

### Approval Flow
```
1. Shelter sees adoption request in ShelterAdoptionFragment
2. Shelter long-clicks request
3. Alert dialog shows approve/reject options
4. Shelter clicks "Approve"
5. Firestore status updated: APPROVED
6. Client gets real-time update
7. Button becomes "Approved ✔"
8. Dialog offers to open adoption form
9. Client fills form and submits
10. Form data saved to AdoptionForms collection
```

### Rejection Flow
```
1. Shelter long-clicks request
2. Shelter clicks "Reject"
3. Firestore status updated: REJECTED
4. Client gets real-time update
5. Button becomes "Rejected ❌"
6. Status message shows rejection
```

## Color Scheme

```xml
<!-- Status Colors (values/colors.xml) -->
<color name="status_pending">#FB8C00</color>    <!-- Orange -->
<color name="status_approved">#43A047</color>   <!-- Green -->
<color name="status_rejected">#E53935</color>   <!-- Red -->
```

## Error Handling

### Firebase Failures
```java
- Check authentication before creating request
- Handle null data from Firestore
- Show meaningful error messages
- Enable retry on button
- Validate phone number format
- Validate email format
```

### UI Safety
```java
- Null-check all findViewById results
- Null-safe intent extras
- Try-catch for image decoding
- Proper listener cleanup in onDestroy()
- Disable buttons during operations
```

## Real-Time Updates

### Client-Side Listener
```java
db.collection("AdoptionRequests")
  .whereEqualTo("clientId", clientId)
  .whereEqualTo("petId", petId)
  .addSnapshotListener((value, error) -> {
    // Update UI with status
    // Trigger dialogs if approved
  });
```

### Shelter-Side Listener
```java
db.collection("AdoptionRequests")
  .whereEqualTo("shelterId", shelterId)
  .orderBy("timestamp", Query.Direction.DESCENDING)
  .addSnapshotListener((value, error) -> {
    // Update RecyclerView
    // Show notifications
  });
```

## Validation Rules

### Adoption Request
- ✓ User must be authenticated
- ✓ petId cannot be empty
- ✓ shelterId cannot be empty
- ✓ Prevent duplicate requests (one per pet per client)

### Adoption Form
- ✓ Full Name: Required, non-empty
- ✓ Phone: Required, minimum 10 digits
- ✓ Address: Required, non-empty
- ✓ City: Required, non-empty
- ✓ State: Required, non-empty
- ✓ Zip Code: Required, non-empty
- ✓ Other fields: Optional

## Intent Data Passing

### PetDetailsActivity → AdoptionFormActivity
```java
intent.putExtra("requestId", requestId)
intent.putExtra("clientId", clientId)
intent.putExtra("petId", petId)
intent.putExtra("petName", petName)
intent.putExtra("shelterId", shelterId)
```

## Troubleshooting

### Common Issues

**1. "requestId is null"**
- Solution: Ensure adoption request is created first
- Check Firestore has document with correct ID

**2. "Pet information incomplete"**
- Solution: Ensure petId and shelterId are passed correctly
- Check Pet model has shelterId field

**3. "Duplicate requests sent"**
- Solution: Check for existing requests before creating
- Use `checkExistingRequest()` method

**4. Real-time updates not working**
- Solution: Ensure listener is set up in onCreate
- Check Firestore security rules allow reading
- Verify user is authenticated

**5. Button not responding**
- Solution: Check if button view is null
- Verify button has click listener set
- Check if button is enabled/disabled properly

## Testing Checklist

- [ ] Create adoption request for pet
- [ ] Verify "Request Pending" button state
- [ ] Verify real-time status update
- [ ] Approve request from shelter
- [ ] Verify "Approved ✔" button state
- [ ] Open adoption form
- [ ] Fill and submit form
- [ ] Verify form data in Firestore
- [ ] Reject request and verify rejection message
- [ ] Try duplicate request (should prevent)
- [ ] Try request without login (should show message)
- [ ] Test all validation rules in form
- [ ] Verify phone number validation (min 10 digits)
- [ ] Test Firestore listeners in background
- [ ] Verify listener cleanup on activity destroy

## File List

**Created**:
- `helpers/AdoptionRequestManager.java`
- `helpers/AdoptionValidator.java`

**Updated**:
- `PetDetailsActivity.java`
- `AdoptionClientPetActivity.java`
- `AdoptionFormActivity.java`
- `fragments/ShelterAdoptionFragment.java`
- `adapters/AdoptionRequestAdapter.java`
- `models/Pet.java` (added shelterId)
- `activity_pet_details.xml`
- `activity_adoption_client_pet.xml`
- `activity_adoption_form.xml`
- `shelter_adoption_fragment.xml`
- `adoption_request_card.xml`

## Security Notes

- Do NOT modify Admin module
- Do NOT change Firebase Authentication
- Do NOT modify Firestore security rules
- All user data is validated before saving
- Real-time listeners are properly removed to prevent memory leaks

## Performance Considerations

- Firestore listeners are removed in onDestroy()
- Pagination can be added for large request lists
- Image decoding uses Base64 (optimize for production)
- Index queries on (shelterId, timestamp) for efficiency

## Future Enhancements

- SMS/Email notifications for request status
- Push notifications for shelter
- Request history/archive
- Rating system after adoption
- Multiple image support
- Request cancellation by client
- Bulk operations for shelter
- Analytics dashboard

