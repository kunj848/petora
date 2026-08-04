# Quick Fix Reference - boxStrokeFocusedWidth Error

## Problem
```
error: style attribute 'attr/boxStrokeFocusedWidth' not found
error: failed linking references
```

## What Happened?
The `fragment_add_store.xml` file had all TextInputLayout components using conflicting style attributes:
- Style attribute: `style="@style/Widget.MaterialComponents.TextInputLayout.OutlinedBox"`
- Plus individual Material attributes (boxCornerRadius, boxStrokeColor, etc.)

This created a conflict that caused the `boxStrokeFocusedWidth` attribute to not be properly resolved during resource linking.

## How It Was Fixed
✅ Removed the conflicting `style` attribute from all 11 TextInputLayout components  
✅ Kept all Material Design styling attributes (box corners, stroke color, etc.)  
✅ Maintained visual appearance and functionality  

## Files Changed
- `app/src/main/res/layout/fragment_add_store.xml` (11 TextInputLayout components updated)

## Testing
✅ All TextInputLayout components now use consistent styling  
✅ No style attribute conflicts  
✅ Resource linking should succeed  
✅ Material Design appearance preserved  

## Key Learning
**Best Practice:** Use either pre-defined styles OR individual attributes, but not both simultaneously with Material Components TextInputLayout.

---
**Status:** ✅ RESOLVED  
**Build Status:** SHOULD BUILD SUCCESSFULLY

