# DRAW.IO DFD LEVEL 1 DIAGRAMS - CONVERSION & EXPORT GUIDE
## Pet Adoption & Management System - All 4 Processes

**Created**: March 26, 2026
**Status**: ✅ Ready for Import & Export to JPG

---

# 📦 FILES CREATED (Draw.io XML Format)

| File Name | Process | Description | Status |
|-----------|---------|-------------|--------|
| **DRAWIO_P1_AUTHENTICATION.xml** | Process 1.0 | User Registration/Login Flow | ✅ Ready |
| **DRAWIO_P2_PET_DISCOVERY.xml** | Process 2.0 | Pet Search & Filter Flow | ✅ Ready |
| **DRAWIO_P3_ADOPTION_REQUEST.xml** | Process 3.0 | Request Submission & Approval | ✅ Ready |
| **DRAWIO_P4_NOTIFICATION.xml** | Process 4.0 | FCM Notification System | ✅ Ready |

---

# 🎯 PROCESS DETAILS

## PROCESS 1.0: AUTHENTICATION & USER MANAGEMENT
**File**: `DRAWIO_P1_AUTHENTICATION.xml`

**Flowchart Elements**:
```
START (Green Oval)
  ↓
Validate Input (Blue Rectangle)
  ↓
Valid? (Orange Diamond)
  ├─ NO → Error (Red)
  └─ YES ↓
Check Email Exists (Blue Rectangle)
  ↓
Email in DB? (Orange Diamond)
  ├─ YES → Error (Red)
  └─ NO ↓
Firebase Auth (Blue Rectangle)
  ↓
Success? (Orange Diamond)
  ├─ NO → Error (Red)
  └─ YES ↓
Create Firestore Document (Blue Rectangle)
  ↓
END: Navigate to Login (Green Oval)
```

**Key Decision Points**: 3 (Valid?, Email Exists?, Success?)
**Error Paths**: 3 (Input error, Duplicate email, Auth error)

---

## PROCESS 2.0: PET DISCOVERY & SEARCH
**File**: `DRAWIO_P2_PET_DISCOVERY.xml`

**Flowchart Elements**:
```
START (Green Oval)
  ↓
Build Query (Blue Rectangle)
  ↓
Execute Firestore Query (Blue Rectangle)
  ↓
Results Found? (Orange Diamond)
  ├─ NO → Empty State (Red)
  └─ YES ↓
Fetch Images (Purple Rectangle - Storage)
  ↓
Apply Pagination (Blue Rectangle)
  ↓
Format & Display (Blue Rectangle)
  ↓
END: Pet Cards Shown (Green Oval)
  ↓
User Taps Pet
  ↓
FINAL: Detail View (Green Oval)
```

**Key Components**: 
- Firebase Query
- Firebase Storage (Images)
- Pagination Logic
- Display Formatting

---

## PROCESS 3.0: ADOPTION REQUEST SUBMISSION & APPROVAL
**File**: `DRAWIO_P3_ADOPTION_REQUEST.xml`

**Two Phases**:

### PHASE 1: SUBMISSION
```
START (Green Oval)
  ↓
Load Form (Blue Rectangle)
  ↓
Adopter Fills Form (Blue Rectangle)
  ↓
Form Valid? (Orange Diamond)
  ├─ NO → Error (Red)
  └─ YES ↓
Create Request Document (Blue Rectangle)
  ↓
Write to Firestore (Blue Rectangle)
  ↓
Trigger FCM (Purple Rectangle)
  ↓
END: Show Success (Green Oval)
```

### PHASE 2: REVIEW & APPROVAL
```
Shelter Receives Notification (Orange Rectangle)
  ↓
Reviews Details (Blue Rectangle)
  ↓
Decision? (Orange Diamond)
  ├─ APPROVE → Update Status (Green)
  └─ REJECT → Update Status (Red)
  ↓
Trigger FCM to Adopter (Purple Rectangle)
```

**Key Databases**:
- Firestore: adoptionRequests, pets
- Notifications: history log

---

## PROCESS 4.0: NOTIFICATION SYSTEM (FCM)
**File**: `DRAWIO_P4_NOTIFICATION.xml`

**Flowchart Elements**:
```
EVENT TRIGGERED (Green Oval)
  ↓
Cloud Function (Purple Rectangle)
  ↓
Extract Data (Blue Rectangle)
  ↓
Determine Type (Blue Rectangle)
  ↓
Build Payload (Blue Rectangle)
  ↓
Get FCM Tokens (Blue Rectangle)
  ↓
Has Tokens? (Orange Diamond)
  ├─ NO → Log & Retry (Red)
  └─ YES ↓
Send via FCM (Purple Rectangle)
  ↓
FCM to Device (Orange Rectangle)
  ↓
Device Online? (Orange Diamond)
  ├─ YES → Delivered (Green)
  └─ NO → Queued (Yellow)
  ↓
Log to History (Blue Rectangle)
```

**Firebase Services**:
- Cloud Functions
- Cloud Messaging (FCM)
- Firestore (for logging)

---

# 🚀 HOW TO EXPORT TO JPG

## Step 1: Open draw.io
```
Go to: https://www.draw.io
Click "Start" or login with Google/GitHub
```

## Step 2: Import XML File
```
1. File → Open → Device
2. Browse to: C:\Users\Kunj_Khatri\AndroidStudioProjects\final_project\pet\
3. Select: DRAWIO_P1_AUTHENTICATION.xml (or any other file)
4. Click: Open
5. Wait for diagram to load (20-30 seconds)
```

## Step 3: Verify Diagram
```
Check:
☑ All elements visible (circles, rectangles, diamonds)
☑ All arrows/connections present
☑ Text readable
☑ Colors distinct:
   - Green = Start/End
   - Blue = Process
   - Orange = Decision
   - Red = Error
   - Purple = Special (Cloud Functions, FCM)
```

## Step 4: Export as JPG
```
Menu: File → Export As → JPG

Settings:
├─ Zoom: 150% (for clarity)
├─ Quality: 100%
├─ Background: WHITE (checked)
├─ Transparent: UNCHECKED
└─ Size: Auto

Then:
→ Click "Export"
→ Choose filename: P1_AUTHENTICATION.jpg
→ Save to project folder
```

## Step 5: Repeat for Other Diagrams
```
Repeat steps 2-4 for:
- DRAWIO_P2_PET_DISCOVERY.xml
- DRAWIO_P3_ADOPTION_REQUEST.xml
- DRAWIO_P4_NOTIFICATION.xml

JPG files will be:
- P2_PET_DISCOVERY.jpg
- P3_ADOPTION_REQUEST.jpg
- P4_NOTIFICATION.jpg
```

---

# 📊 EXPECTED JPG OUTPUT

Each JPG will contain:

### P1_AUTHENTICATION.jpg
- **Size**: ~600 px width × 1300 px height
- **Colors**: Green (start/end), Blue (process), Orange (decision), Red (error)
- **Elements**: 10+ process steps, 3 decision points, 3 error paths
- **Content**: Full user registration/login flow

### P2_PET_DISCOVERY.jpg
- **Size**: ~600 px width × 1400 px height
- **Colors**: Multi-color with Purple for Firebase Storage
- **Elements**: 8+ process steps, 1 decision point, 1 error path
- **Content**: Pet search, query, image loading, pagination, display

### P3_ADOPTION_REQUEST.jpg
- **Size**: ~600 px width × 1600 px height
- **Colors**: Two-phase diagram (Submission + Approval)
- **Elements**: 12+ process steps, 3 decision points
- **Content**: Form submission, validation, Firestore write, FCM trigger, shelter review

### P4_NOTIFICATION.jpg
- **Size**: ~600 px width × 1500 px height
- **Colors**: Purple dominant (for FCM), Blue (processing), Orange (Firebase)
- **Elements**: 10+ process steps, 3 decision points, 2 end states
- **Content**: Event trigger, Cloud Function, FCM payload, delivery logic, logging

---

# 🎨 COLOR LEGEND (Used in All Diagrams)

| Color | Meaning | Example |
|-------|---------|---------|
| 🟢 **GREEN** | Start/End/Success | START, END, SUCCESS |
| 🔵 **BLUE** | Process/Data Operation | Validate, Query, Store |
| 🟠 **ORANGE** | Decision Point | Valid?, Has Tokens? |
| 🔴 **RED** | Error/Failure | Error Message, Failed |
| 🟣 **PURPLE** | Cloud/External Service | Firebase, FCM, Cloud Function |

---

# 💾 SAVING JPG FILES

After exporting, save JPG files here:
```
C:\Users\Kunj_Khatri\AndroidStudioProjects\final_project\pet\

├── P1_AUTHENTICATION.jpg           (Process 1.0)
├── P2_PET_DISCOVERY.jpg            (Process 2.0)
├── P3_ADOPTION_REQUEST.jpg         (Process 3.0)
└── P4_NOTIFICATION.jpg             (Process 4.0)
```

---

# 📄 USING JPG IN DOCUMENTS

## In Microsoft Word:
```
1. Position cursor in document
2. Insert → Pictures → This Device
3. Select JPG file
4. Right-click → Size & Properties
5. Set size to 5-6 inches width
6. Add caption: "Figure X: Process Y.Z Description"
```

## In PowerPoint:
```
1. Create new slide
2. Insert → Pictures → This Device
3. Select JPG file
4. Adjust size to fit slide (usually 70-80% of slide)
5. Add title above diagram
6. Add text description below
```

## In PDF Documents:
```
1. Open document creation software
2. Insert → Image → Select JPG
3. Position on page
4. Add caption and reference
5. Export entire document as PDF
```

---

# ✅ EXPORT QUALITY CHECKLIST

After exporting each JPG, verify:

### General Quality
- ☑ File size reasonable (150-500 KB)
- ☑ Image not blurry
- ☑ All text readable
- ☑ Colors distinct
- ☑ No missing elements

### Specific Elements
- ☑ All shapes present (ovals, rectangles, diamonds)
- ☑ All arrows/connections visible
- ☑ All labels readable
- ☑ Color coding correct
- ☑ Process flow logical

### Layout
- ☑ Elements not overlapping
- ☑ Vertical flow clear
- ☑ Decision branches clear
- ☑ Error paths visible
- ☑ Legend visible (if included)

---

# 🔧 CUSTOMIZATION TIPS

If you want to edit diagrams in draw.io:

### Change Text:
```
1. Double-click element
2. Edit text
3. Press Escape
4. Re-export
```

### Change Colors:
```
1. Right-click element
2. Select: Format
3. Change Fill Color
4. Apply to similar elements
5. Re-export
```

### Resize Elements:
```
1. Click element
2. Drag corners
3. Hold Shift for proportional resize
4. Re-export
```

### Add/Remove Elements:
```
1. Drag from toolbar to canvas
2. Or delete selected elements
3. Connect with arrows
4. Re-export
```

---

# 🌐 QUICK LINKS

- **Draw.io Online**: https://www.draw.io/
- **Draw.io Desktop**: https://github.com/jgraph/drawio-desktop
- **Export Guide**: https://www.diagrams.net/doc/faq/export-formats
- **Shapes Guide**: https://www.diagrams.net/doc/faq/shapes

---

# 🎯 NEXT STEPS

1. **Go to**: https://www.draw.io/
2. **Import**: DRAWIO_P1_AUTHENTICATION.xml
3. **Verify**: Diagram loads correctly
4. **Export**: As JPG with 150% zoom
5. **Save**: As P1_AUTHENTICATION.jpg
6. **Repeat**: For P2, P3, P4 files
7. **Use**: In Word/PowerPoint documents

---

# 📋 FILE MANIFEST

**Total Files**: 4 XML files (draw.io format)
**Total Size**: ~30 KB (combined)
**Export Size**: ~600-800 KB total (4 JPGs)
**Zoom Setting**: 150% recommended for quality
**Export Format**: JPG (JPEG) - Universal, compressed

---

# ✨ SUMMARY

You now have:
✅ 4 professional DFD Level 1 process diagrams
✅ In draw.io XML format (ready to import)
✅ Easy export to JPG format
✅ Step-by-step conversion guide
✅ Quality checklist
✅ Customization tips

**Status**: 100% Ready to Export! 🎉

Open draw.io NOW and start converting! 🚀

---

**Files Location**: 
`C:\Users\Kunj_Khatri\AndroidStudioProjects\final_project\pet\`

**All 4 XML files ready for import:**
1. DRAWIO_P1_AUTHENTICATION.xml
2. DRAWIO_P2_PET_DISCOVERY.xml
3. DRAWIO_P3_ADOPTION_REQUEST.xml
4. DRAWIO_P4_NOTIFICATION.xml


