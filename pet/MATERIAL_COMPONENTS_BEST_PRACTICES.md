# Material Components Best Practices Guide

## ❌ What Caused the Error

Using unsupported attributes in Material Components styles:
```xml
<!-- ❌ WRONG - boxStrokeFocusedWidth doesn't exist -->
<style name="Widget.Pet.TextInputLayout" parent="Widget.MaterialComponents.TextInputLayout.OutlinedBox">
    <item name="boxStrokeFocusedWidth">3dp</item>  <!-- NOT SUPPORTED -->
</style>
```

## ✅ Correct Approach

Use only supported Material Components attributes:
```xml
<!-- ✅ CORRECT - All supported attributes -->
<style name="Widget.Pet.TextInputLayout" parent="Widget.MaterialComponents.TextInputLayout.OutlinedBox">
    <item name="boxStrokeColor">@color/text_dark_blue</item>
    <item name="hintTextColor">@color/text_dark_blue</item>
    <item name="boxCornerRadiusTopStart">12dp</item>
    <item name="boxCornerRadiusTopEnd">12dp</item>
    <item name="boxCornerRadiusBottomStart">12dp</item>
    <item name="boxCornerRadiusBottomEnd">12dp</item>
    <item name="boxStrokeWidth">2dp</item>
</style>
```

## 📚 Supported TextInputLayout Attributes

| Attribute | Type | Purpose |
|-----------|------|---------|
| `boxStrokeColor` | color | Border color |
| `boxStrokeWidth` | dimension | Border thickness |
| `boxCornerRadius*` | dimension | Corner radius for all corners |
| `boxCornerRadiusTopStart` | dimension | Top-left corner |
| `boxCornerRadiusTopEnd` | dimension | Top-right corner |
| `boxCornerRadiusBottomStart` | dimension | Bottom-left corner |
| `boxCornerRadiusBottomEnd` | dimension | Bottom-right corner |
| `hintTextColor` | color | Hint text color |
| `errorTextColor` | color | Error state text color |
| `counterTextColor` | color | Character counter color |

## ⚠️ Unsupported/Removed Attributes

These attributes should NOT be used:
- ❌ `boxStrokeFocusedWidth` - NOT SUPPORTED
- ❌ Custom focus stroke width - Use animation instead

## 🔍 How to Find and Prevent This Error

1. **Check style definitions** - Only use attributes from official Material Components
2. **Use Android Studio** - It will highlight unsupported attributes with warnings
3. **Check build output** - Look for "attribute not found" errors
4. **Reference docs** - Check Material Components library documentation

## 🛠️ Debugging Steps

If you encounter "attribute not found" error:

1. Identify the problematic attribute from the error message
2. Open the styles file mentioned in the error
3. Remove the unsupported attribute
4. Clean and rebuild: `gradlew clean build`
5. Verify resource linking succeeds

## 📖 Resources

- [Material Components Android Documentation](https://material.io/develop/android)
- [TextInputLayout Reference](https://material.io/develop/android/components/text-input-layout)
- [Material Design Guidelines](https://material.io/design)

## 💡 Key Takeaway

**Only use attributes that are documented in the Material Components library for the version you're using.**

When in doubt, check:
1. Official Material Components documentation
2. Android Studio's autocomplete suggestions
3. Build error messages (they tell you what's missing)

---

**Prevention:** Always verify attributes exist before using them in styles.

