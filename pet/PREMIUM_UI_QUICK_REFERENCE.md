# 🎨 PREMIUM UI SYSTEM - QUICK REFERENCE

## 🎯 APPLY TO NEW LAYOUTS

### 1. Activity Background
```xml
android:background="@color/premium_bg_light"
```

### 2. Cards
```xml
<com.google.android.material.card.MaterialCardView
    style="@style/CardPremium"
    android:layout_width="match_parent"
    android:layout_height="wrap_content">
```

### 3. Primary Buttons
```xml
<com.google.android.material.button.MaterialButton
    style="@style/ButtonPremiumPrimary"
    android:layout_width="match_parent"
    android:layout_height="@dimen/btn_height_lg"
    android:text="Action"/>
```

### 4. Text Inputs
```xml
<com.google.android.material.textfield.TextInputLayout
    style="@style/TextInputPremium"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:hint="Hint text">
    
    <com.google.android.material.textfield.TextInputEditText
        android:id="@+id/input"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"/>
</com.google.android.material.textfield.TextInputLayout>
```

### 5. Headings
```xml
<TextView
    style="@style/TextHeadlineLarge"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:text="Heading"/>
```

### 6. Body Text
```xml
<TextView
    style="@style/TextBodyMedium"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:text="Description text"/>
```

### 7. Spacing
```xml
android:layout_margin="@dimen/spacing_lg"        <!-- 16dp -->
android:padding="@dimen/spacing_md"              <!-- 12dp -->
android:layout_marginTop="@dimen/spacing_xxl"    <!-- 24dp -->
android:paddingHorizontal="@dimen/spacing_lg"    <!-- 16dp -->
```

### 8. Dividers
```xml
<View
    android:layout_width="match_parent"
    android:layout_height="@dimen/stroke_light"  <!-- 0.5dp -->
    android:background="@color/premium_divider_light"/>
```

### 9. Bottom Navigation
```xml
<com.google.android.material.bottomnavigation.BottomNavigationView
    style="@style/BottomNavigationPremium"
    android:layout_width="match_parent"
    android:layout_height="@dimen/bottom_nav_height"/>
```

### 10. Progress Bar
```xml
<ProgressBar
    style="@style/ProgressBarPremium"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:progress="50"/>
```

---

## 🎬 ADD ANIMATIONS TO CODE

### Activity Transition
```kotlin
overridePendingTransition(R.anim.activity_open_enter_premium, 
                          R.anim.activity_open_exit_premium)
```

### Pulse Animation (Loading/Pending)
```kotlin
val animation = AnimationUtils.loadAnimation(this, R.anim.pulse_premium)
view.startAnimation(animation)
```

### Shake Animation (Error)
```kotlin
val animation = AnimationUtils.loadAnimation(this, R.anim.shake_premium)
editText.startAnimation(animation)
```

### Scale Animation (Success)
```kotlin
val animation = AnimationUtils.loadAnimation(this, R.anim.scale_in_premium)
successView.startAnimation(animation)
```

### Slide Up Animation (Modal)
```kotlin
val animation = AnimationUtils.loadAnimation(this, R.anim.slide_up_premium)
bottomSheet.startAnimation(animation)
```

---

## 🌗 THEME COLORS IN CODE

```kotlin
// Get colors programmatically
val primaryColor = ContextCompat.getColor(this, R.color.premium_primary)
val textPrimary = ContextCompat.getColor(this, R.color.premium_text_primary)
val statusSuccess = ContextCompat.getColor(this, R.color.premium_status_success)
val statusError = ContextCompat.getColor(this, R.color.premium_status_error)
val statusPending = ContextCompat.getColor(this, R.color.premium_status_pending)
```

---

## 📐 COMMON DIMENSIONS

```xml
<!-- Spacing -->
@dimen/spacing_sm     = 8dp
@dimen/spacing_md     = 12dp
@dimen/spacing_lg     = 16dp
@dimen/spacing_xl     = 20dp
@dimen/spacing_xxl    = 24dp

<!-- Corners -->
@dimen/radius_md      = 12dp
@dimen/radius_lg      = 16dp
@dimen/radius_xxl     = 24dp

<!-- Heights -->
@dimen/btn_height_md  = 44dp
@dimen/btn_height_lg  = 52dp
@dimen/input_height   = 48dp

<!-- Icons -->
@dimen/icon_md        = 24dp
@dimen/icon_lg        = 32dp

<!-- Images -->
@dimen/image_md       = 120dp
@dimen/image_lg       = 160dp
```

---

## ✅ CHECKLIST FOR NEW SCREENS

- [ ] Set background to `@color/premium_bg_light`
- [ ] Use `@style/CardPremium` for cards
- [ ] Use button styles for all buttons
- [ ] Use typography styles for all text
- [ ] Replace hardcoded dimensions with dimen resources
- [ ] Use `@color/premium_*` colors only
- [ ] Add animations for user feedback
- [ ] Test in dark mode
- [ ] Check touch targets ≥ 48dp
- [ ] Preview on multiple screen sizes

---

## 🎨 COLOR USAGE GUIDE

| Use Case | Color |
|----------|-------|
| Primary action | `premium_primary` |
| Secondary action | `premium_accent_blue` |
| Success status | `premium_status_success` |
| Error status | `premium_status_error` |
| Pending status | `premium_status_pending` |
| Primary text | `premium_text_primary` |
| Secondary text | `premium_text_secondary` |
| Hint/disabled | `premium_text_hint` |
| Background | `premium_bg_light` |
| Cards | `premium_surface_light` |
| Borders | `premium_border_light` |

---

## 🚀 APPLY TO MANIFEST

```xml
<activity
    android:name=".YourActivity"
    android:theme="@style/ThemePremiumLight">
</activity>
```

---

## 📱 TEXT STYLES AT A GLANCE

```
TextDisplayLarge   → Large headlines (32sp)
TextHeadlineLarge  → Screen titles (20sp)
TextTitleLarge     → Card titles (18sp)
TextBodyLarge      → Long content (16sp)
TextBodyMedium     → Body text (14sp)
TextBodySmall      → Small descriptions (12sp)
TextLabelLarge     → Buttons (14sp)
TextLabelSmall     → Captions (10sp)
```

---

## 💡 PRO TIPS

1. **Always use dimen resources** - Never hardcode dp/sp values
2. **Always use color resources** - Theme switching is automatic
3. **Always use text styles** - Maintains typographic hierarchy
4. **Test dark mode** - Toggle in developer settings
5. **Use constraints** - ConstraintLayout is responsive
6. **Add animations** - Delight users with smooth transitions
7. **Keep it simple** - Minimal design is premium design

---

**Happy designing! 🎨✨**

Your app is now App Store quality! 🚀

