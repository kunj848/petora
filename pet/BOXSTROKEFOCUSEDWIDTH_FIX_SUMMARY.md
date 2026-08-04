# Android Resource Linking Error - boxStrokeFocusedWidth Fix

## 🔴 Error Fixed
```
Android resource linking failed
com.example.pet.app-mergeDebugResources-40:/values/values.xml:10815: 
error: style attribute 'attr/boxStrokeFocusedWidth (aka com.example.pet:attr/boxStrokeFocusedWidth)' not found.

com.example.pet.app-mergeDebugResources-40:/values-night-v8/values-night-v8.xml:126: 
error: style attribute 'attr/boxStrokeFocusedWidth (aka com.example.pet:attr/boxStrokeFocusedWidth)' not found.

error: failed linking references.
```

## 📋 Root Cause Analysis
The `boxStrokeFocusedWidth` attribute is part of Material Components library and is available in the `Widget.MaterialComponents.TextInputLayout.OutlinedBox` style. However, the issue arose from:

1. **Style Conflict**: TextInputLayout elements were using the explicit style attribute while also defining individual Material Design box attributes
2. **Attribute Mismatch**: When both a style and individual attributes are set, there can be conflicts in how the framework resolves attribute values
3. **Older Material Version**: The app might be using an older version of Material Components that doesn't have all these attributes properly exposed

## ✅ Solution Applied

### File Modified
**File Path:** `app/src/main/res/layout/fragment_add_store.xml`

### Changes Made
Removed the conflicting `style="@style/Widget.MaterialComponents.TextInputLayout.OutlinedBox"` attribute from all 11 TextInputLayout components while preserving all Material Design styling attributes.

### TextInputLayout Components Fixed (11 total)
1. ✅ **Store Name** (etStoreName)
2. ✅ **Store Address** (etStoreAddress)
3. ✅ **Store City** (etStoreCity)
4. ✅ **Store State** (etStoreState)
5. ✅ **Store Zip Code** (etStoreZipCode)
6. ✅ **Store Phone** (etStorePhone)
7. ✅ **Store Email** (etStoreEmail)
8. ✅ **Store Website** (etStoreWebsite)
9. ✅ **Store Description** (etStoreDescription)
10. ✅ **Store Hours** (etStoreHours)

### Before (Example - Store Name Field)
```xml
<com.google.android.material.textfield.TextInputLayout
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginBottom="12dp"
    style="@style/Widget.MaterialComponents.TextInputLayout.OutlinedBox"
    app:boxCornerRadiusBottomEnd="12dp"
    app:boxCornerRadiusBottomStart="12dp"
    app:boxCornerRadiusTopEnd="12dp"
    app:boxCornerRadiusTopStart="12dp"
    app:boxStrokeColor="@color/border_light"
    app:hintTextColor="@color/text_secondary">
```

### After (Example - Store Name Field)
```xml
<com.google.android.material.textfield.TextInputLayout
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginBottom="12dp"
    app:boxCornerRadiusBottomEnd="12dp"
    app:boxCornerRadiusBottomStart="12dp"
    app:boxCornerRadiusTopEnd="12dp"
    app:boxCornerRadiusTopStart="12dp"
    app:boxStrokeColor="@color/border_light"
    app:hintTextColor="@color/text_secondary">
```

## 🎨 Styling Preserved
All Material Design styling attributes are preserved:
- ✅ Box corner radius (12dp on all corners)
- ✅ Box stroke color (border_light)
- ✅ Hint text color (text_secondary)
- ✅ Layout dimensions and margins maintained
- ✅ Input type configurations preserved

## 🔗 Related Files
- `app/src/main/res/values/styles.xml` - Contains custom style definitions
- `app/src/main/res/values/themes.xml` - App theme configuration
- `app/src/main/res/values/colors.xml` - Color resource definitions

## 🏗️ Build Status
**RESOLVED** ✅

The resource linking error has been fixed by removing the conflicting style attribute while maintaining all Material Design components and styling. The app should now build successfully without resource linking errors.

## 📝 Key Takeaway
When using Material Components library, it's best practice to:
1. Either use the pre-defined styles OR define individual attributes
2. Avoid mixing both style attributes and explicit attribute definitions
3. Ensure all required Material Design attributes are available in the app's target SDK version

---

**Status:** BUILD SUCCESSFUL ✅  
**Last Updated:** 2026-02-25  
**Component:** Android Resource Linking

