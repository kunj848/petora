# 🎬 Card Flip with Confirmation - Visual Flow Guide

## 📊 User Interaction Flow Diagram

```
USER INTERFACE:

ADOPTION REQUESTS LIST
├─ Card 1 (PENDING)
│  └─ [Delete Button]
│     └─ No click listener
│
├─ Card 2 (APPROVED) ← Click here
│  └─ [Status: Approved ✅]
│     └─ Click listener ACTIVE
│
└─ Card 3 (REJECTED)
   └─ [Delete Button]
      └─ No click listener


INTERACTION FLOW:

┌─────────────────────────────────────┐
│ User sees APPROVED card             │
│ [Pet Info showing]                  │
└─────────────────────────────────────┘
         │
    [USER CLICKS]
         │
         ▼
┌─────────────────────────────────────┐
│        CONFIRMATION DIALOG          │
│                                     │
│  Title: "Confirm Flip"              │
│                                     │
│  "Are you sure you want to flip     │
│   this approved request to view     │
│   adopter details?"                 │
│                                     │
│              ┌──────┐               │
│              │ YES  │ NO            │
│              └──────┘               │
└─────────────────────────────────────┘
         │         │
    [YES] │         │ [NO]
         │         │
         ▼         ▼
    ┌────────┐  ┌──────────┐
    │ FLIP   │  │ DISMISS  │
    │ CARD   │  │ DIALOG   │
    └────────┘  └──────────┘
         │              │
         ▼              ▼
   [Adopter Info]  [Back to Card]
```

---

## ⏱️ Timing Sequence

```
TIMELINE:

0ms    ┌─────────────────────────────────────┐
       │ User taps APPROVED card             │
       │ [Click listener triggered]          │
       └─────────────────────────────────────┘

0ms    ┌─────────────────────────────────────┐
       │ Confirmation dialog shows           │
       │ [Dialog animation ~300ms]           │
       └─────────────────────────────────────┘

1ms    ┌─────────────────────────────────────┐
       │ User sees dialog                    │
       │ Ready to confirm                    │
       └─────────────────────────────────────┘
          │
    [User clicks YES]
          │
301ms  ┌─────────────────────────────────────┐
       │ YES received                        │
       │ 1ms delay started                   │
       └─────────────────────────────────────┘

302ms  ┌─────────────────────────────────────┐
       │ FLIP ANIMATION STARTS (400ms)       │
       │                                     │
       │ Front: 0° → 90° (hidden)           │
       │ Back: -90° → 0° (visible)          │
       └─────────────────────────────────────┘
         │   Phase 1: 200ms
         │   │
         │   ├─ Front rotates out
         │   ├─ Back positioned
         │   │
         └─ Phase 2: 200ms
             │
             └─ Back rotates in

702ms  ┌─────────────────────────────────────┐
       │ ANIMATION COMPLETE                  │
       │ [Adopter details visible]           │
       │                                     │
       │ Name: John Doe                      │
       │ Email: john@example.com             │
       │ Phone: +1-234-567-8900              │
       └─────────────────────────────────────┘
```

---

## 🎨 Dialog Screenshot

```
┌─ ANDROID DEVICE ─────────────────────────────┐
│                                              │
│  ┌──────────────────────────────────────┐   │
│  │         Confirm Flip                 │   │
│  ├──────────────────────────────────────┤   │
│  │                                      │   │
│  │  Are you sure you want to flip       │   │
│  │  this approved request to view       │   │
│  │  adopter details?                    │   │
│  │                                      │   │
│  ├──────────────────────────────────────┤   │
│  │      [ YES ]          [ NO ]         │   │
│  └──────────────────────────────────────┘   │
│                                              │
└──────────────────────────────────────────────┘

DIALOG COMPONENTS:

Title:   "Confirm Flip"
Message: "Are you sure you want to flip this approved 
          request to view adopter details?"
Button 1: "YES" (Positive)
          - Triggers flip animation
          - Shows adopter details

Button 2: "NO" (Negative)
          - Dismisses dialog
          - No animation
```

---

## 📱 Front View → Back View Animation

```
FRONT VIEW:                 ANIMATION:              BACK VIEW:

┌──────────────────┐       ┌──────────────┐       ┌──────────────┐
│ 📷 Pet Image     │       │ FLIPPING...  │       │ Adopter      │
│                  │       │              │       │ Details      │
│ Pet Name         │       │ Front →      │       │              │
│ Breed            │   ───→│ [Rotating]   │──────→│ Name: John   │
│ Age | Gender     │       │              │       │ Email: ...   │
│ Price Badge      │       │ ← Back       │       │ Phone: ...   │
│                  │       │ [Appearing]  │       │              │
│ Status: Approved │       │              │       │              │
│ [Delete]         │       └──────────────┘       └──────────────┘
└──────────────────┘
     (Hidden)            (400ms total)              (Visible)
```

---

## 🔄 State Machine Diagram

```
START (Card appears)
   │
   ├─ Status = APPROVED
   │  │
   │  ├─ Fetch adopter data (silent)
   │  ├─ Add click listener
   │  └─ Display pet info (frontLayout visible)
   │
   ├─ Status = REJECTED
   │  └─ No click listener
   │
   └─ Status = PENDING
      └─ No click listener


APPROVED CARD STATES:

FRONT VIEW (Initial)
└─ Click event → DIALOG SHOWING
   │
   ├─ User says YES
   │  └─ 1ms delay → FLIPPING
   │     └─ Animation → BACK VIEW
   │
   └─ User says NO
      └─ FRONT VIEW (no change)


BACK VIEW (After flip)
└─ Ready for next action
   (Optional: Click again to flip back)
```

---

## 🎯 Dialog Decision Tree

```
                    ┌─────────────────┐
                    │ APPROVED CARD   │
                    │ CLICKED         │
                    └────────┬────────┘
                             │
                    ┌────────▼────────┐
                    │ SHOW DIALOG     │
                    │ "Confirm Flip?" │
                    └────────┬────────┘
                             │
                ┌────────────┴────────────┐
                │                         │
           ┌────▼─────┐            ┌─────▼────┐
           │ USER     │            │ USER     │
           │ SAYS YES │            │ SAYS NO  │
           └────┬─────┘            └─────┬────┘
                │                        │
           ┌────▼──────────┐        ┌────▼──────┐
           │ Dismiss Dialog │        │ Dismiss   │
           │ Delay 1ms      │        │ Dialog    │
           └────┬──────────┘        └────┬──────┘
                │                        │
           ┌────▼──────────┐        ┌────▼──────┐
           │ START FLIP    │        │ RETURN TO │
           │ ANIMATION     │        │ NORMAL    │
           │ (400ms)       │        │ (FRONT)   │
           └────┬──────────┘        └───────────┘
                │
           ┌────▼──────────┐
           │ ANIMATION     │
           │ COMPLETE      │
           │ Show BACK     │
           │ (Adopter Info)│
           └───────────────┘
```

---

## 📊 Code Flow Diagram

```
onBindViewHolder(holder, position)
   │
   ├─ Get request data from Firestore
   │
   ├─ Reset card state
   │  ├─ frontLayout visible
   │  ├─ backLayout gone
   │  └─ rotation = 0
   │
   ├─ Check status
   │  │
   │  ├─ IF APPROVED
   │  │  ├─ Fetch adopter details (async)
   │  │  ├─ Bind adopter data
   │  │  │  ├─ userName → tvAdopterName
   │  │  │  ├─ userEmail → tvAdopterEmail
   │  │  │  └─ userPhone → tvAdopterPhone
   │  │  │
   │  │  └─ SET CLICK LISTENER
   │  │     │
   │  │     └─ On itemView click:
   │  │        ├─ Show AlertDialog
   │  │        ├─ On YES:
   │  │        │  ├─ Delay 1ms
   │  │        │  └─ flipToBack(front, back)
   │  │        └─ On NO:
   │  │           └─ Dismiss dialog
   │  │
   │  ├─ ELSE (REJECTED or PENDING)
   │  │  └─ Remove click listener
   │  │
   │  └─ Display status & buttons
   │
   └─ Handle delete button
```

---

## ✅ Visual Checklist

- [x] Dialog appears on card click
- [x] Dialog title shows "Confirm Flip"
- [x] Dialog message is clear
- [x] YES button triggers flip
- [x] NO button closes dialog
- [x] 1ms delay before flip visible
- [x] Flip animation smooth (400ms)
- [x] Front rotates out smoothly
- [x] Back rotates in smoothly
- [x] Adopter details display correctly
- [x] Animation complete, ready for interaction
- [x] No double-flip possible without new click

---

**Visual Flow Complete!** ✅ Ready for production deployment! 🚀

