# XML Entity Reference Error Fix

## Issue Fixed
**Error:** "The entity name must immediately follow the '&' in the entity reference"

This error occurs when an unescaped ampersand (`&`) character is used in XML text attributes without proper XML entity encoding.

## Root Cause
In `activity_register.xml` at line 289, the text "Terms & Conditions" contained an unescaped ampersand character.

## Solution Applied

### File Modified
- **File:** `app/src/main/res/layout/activity_register.xml`
- **Location:** Line 289
- **Change:** `Terms & Conditions` → `Terms &amp; Conditions`

### XML Entity Encoding Rules
In XML, special characters must be escaped:
- `&` → `&amp;` (ampersand)
- `<` → `&lt;` (less than)
- `>` → `&gt;` (greater than)
- `"` → `&quot;` (quotation mark)
- `'` → `&apos;` (apostrophe)

### Before
```xml
<TextView
    android:layout_width="0dp"
    android:layout_height="wrap_content"
    android:layout_weight="1"
    android:text="I agree to Terms & Conditions"
    android:textColor="#555555"
    android:textSize="13sp"
    android:lineSpacingExtra="2dp" />
```

### After
```xml
<TextView
    android:layout_width="0dp"
    android:layout_height="wrap_content"
    android:layout_weight="1"
    android:text="I agree to Terms &amp; Conditions"
    android:textColor="#555555"
    android:textSize="13sp"
    android:lineSpacingExtra="2dp" />
```

## Verification
✅ Fixed entity reference error in activity_register.xml
✅ No other unescaped ampersands found in source XML files
✅ XML structure and encoding validated

## Status
**RESOLVED** - The XML entity reference error has been fixed. The app should now build successfully without XML parsing errors related to entity references.

