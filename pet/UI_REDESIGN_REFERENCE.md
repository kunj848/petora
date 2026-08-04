# 📖 UI Redesign Quick Reference Guide

## 🎯 Color Reference

### Primary Colors
- **Primary**: `@color/primary` = `#22C55E`
- **Primary Dark**: `@color/primary_dark` = `#15803D`
- **Primary Variant**: `@color/primary_variant` = `#16A34A`

### Secondary & Accent
- **Secondary**: `@color/secondary` = `#F59E0B`
- **Tertiary**: `@color/tertiary` = `#06B6D4`

### Background & Surface
- **Background**: `@color/background` = `#F8FAFC`
- **Surface**: `@color/surface` = `#FFFFFF`
- **Surface Variant**: `@color/surface_variant` = `#F1F5F9`

### Text Colors
- **Text Primary**: `@color/text_primary` = `#0F172A`
- **Text Secondary**: `@color/text_secondary` = `#64748B`
- **Text Tertiary**: `@color/text_tertiary` = `#94A3B8`

### Status Colors
- **Success**: `@color/success` = `#22C55E`
- **Warning**: `@color/warning` = `#F59E0B`
- **Error**: `@color/error` = `#EF4444`
- **Info**: `@color/info` = `#3B82F6`

### Borders & Dividers
- **Border Light**: `@color/border_light` = `#E2E8F0`
- **Divider**: `@color/divider` = `#F1F5F9`

---

## 📐 Layout Dimensions

### Standard Spacing
```xml
<!-- Outer Margins -->
android:layout_margin="16dp"
android:layout_marginHorizontal="16dp"
android:layout_marginVertical="12dp"

<!-- Inner Padding -->
android:padding="16dp"
android:paddingHorizontal="16dp"
android:paddingVertical="12dp"

<!-- Between Elements -->
android:layout_marginTop="12dp"
android:layout_marginBottom="8dp"
```

### Component Heights
```xml
<!-- Buttons -->
android:layout_height="48dp"

<!-- Text Input Fields -->
android:layout_height="56dp"

<!-- Cards -->
android:layout_height="wrap_content"

<!-- Images -->
android:layout_height="100dp"
```

### Rounded Corners
```xml
<!-- Buttons -->
app:cornerRadius="18dp"

<!-- Input Fields -->
android:layout_height="56dp" <!-- Built-in 16dp -->

<!-- Cards -->
app:cardCornerRadius="18dp"

<!-- Images -->
app:shapeAppearanceOverlay="@style/ShapeAppearance.Material3.Corner.Medium"
```

---

## 🎨 Style References

### Button Styles
```xml
<!-- Primary Button (Green) -->
<com.google.android.material.button.MaterialButton
    style="@style/Widget.App.Button.Primary"
    android:layout_height="48dp"
    android:text="Action" />

<!-- Secondary Button (Outlined Green) -->
<com.google.android.material.button.MaterialButton
    style="@style/Widget.App.Button.Secondary"
    android:layout_height="48dp"
    android:text="Alternative" />

<!-- Tertiary Button (Tonal Green) -->
<com.google.android.material.button.MaterialButton
    style="@style/Widget.App.Button.Tertiary"
    android:layout_height="48dp"
    android:text="Secondary Action" />
```

### Input Field Styles
```xml
<!-- Outlined TextInputLayout -->
<com.google.android.material.textfield.TextInputLayout
    style="@style/Widget.App.TextInputLayout.OutlinedBox"
    android:layout_height="56dp"
    android:hint="Hint Text"
    app:startIconDrawable="@drawable/ic_icon"
    app:startIconTint="@color/primary">
    <com.google.android.material.textfield.TextInputEditText
        android:id="@+id/etField"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:textColor="@color/text_primary"
        android:textSize="16sp" />
</com.google.android.material.textfield.TextInputLayout>
```

### Card Styles
```xml
<!-- Material Card -->
<com.google.android.material.card.MaterialCardView
    style="@style/Widget.App.Card"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    app:cardCornerRadius="18dp"
    app:cardElevation="4dp"
    app:strokeColor="@color/border_light"
    app:strokeWidth="1dp">
    <!-- Content -->
</com.google.android.material.card.MaterialCardView>
```

### Text Appearance Styles
```xml
<!-- Display (32sp, bold) -->
android:textAppearance="@style/TextAppearance.App.Display"

<!-- Headline (28sp, bold) -->
android:textAppearance="@style/TextAppearance.App.Headline"

<!-- Title (18sp, bold) -->
android:textAppearance="@style/TextAppearance.App.Title"

<!-- Subtitle (16sp, medium) -->
android:textAppearance="@style/TextAppearance.App.Subtitle"

<!-- Body Large (16sp) -->
android:textAppearance="@style/TextAppearance.App.BodyLarge"

<!-- Body Medium (14sp) -->
android:textAppearance="@style/TextAppearance.App.BodyMedium"

<!-- Body Small (12sp) -->
android:textAppearance="@style/TextAppearance.App.BodySmall"

<!-- Label (14sp, bold) -->
android:textAppearance="@style/TextAppearance.App.Label"
```

---

## 🔧 Common Patterns

### **Premium Card with Title and Subtitle**
```xml
<com.google.android.material.card.MaterialCardView
    style="@style/Widget.App.Card"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_margin="16dp">
    
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="16dp">
        
        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Title"
            android:textSize="18sp"
            android:textStyle="bold"
            android:textColor="@color/text_primary" />
        
        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Subtitle"
            android:textSize="14sp"
            android:textColor="@color/text_secondary"
            android:layout_marginTop="6dp" />
    </LinearLayout>
</com.google.android.material.card.MaterialCardView>
```

### **Form Section with Input Fields**
```xml
<!-- Section Title -->
<TextView
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:text="Section Title"
    android:textSize="16sp"
    android:textStyle="bold"
    android:textColor="@color/text_primary"
    android:layout_marginTop="20dp"
    android:layout_marginBottom="12dp" />

<!-- Input Field -->
<com.google.android.material.textfield.TextInputLayout
    style="@style/Widget.App.TextInputLayout.OutlinedBox"
    android:layout_width="match_parent"
    android:layout_height="56dp"
    android:layout_marginBottom="12dp"
    android:hint="Field Label"
    app:startIconDrawable="@drawable/ic_icon"
    app:startIconTint="@color/primary">
    <com.google.android.material.textfield.TextInputEditText
        android:id="@+id/etField"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:inputType="text"
        android:textColor="@color/text_primary"
        android:textSize="16sp" />
</com.google.android.material.textfield.TextInputLayout>
```

### **Pet Card Layout**
```xml
<com.google.android.material.card.MaterialCardView
    style="@style/Widget.App.Card"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_margin="12dp"
    app:cardCornerRadius="18dp"
    app:cardElevation="4dp">
    
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:padding="16dp"
        android:spacing="12dp">
        
        <!-- Pet Image -->
        <com.google.android.material.imageview.ShapeableImageView
            android:layout_width="100dp"
            android:layout_height="100dp"
            android:scaleType="centerCrop"
            app:shapeAppearanceOverlay="@style/ShapeAppearance.Material3.Corner.Medium" />
        
        <!-- Pet Details -->
        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:orientation="vertical">
            
            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:textSize="16sp"
                android:textStyle="bold"
                android:textColor="@color/text_primary" />
            
            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:textSize="13sp"
                android:textColor="@color/text_secondary"
                android:layout_marginTop="4dp" />
        </LinearLayout>
    </LinearLayout>
</com.google.android.material.card.MaterialCardView>
```

---

## 🎯 When Adding New Screens

### **Follow This Template:**

1. **Background**
   ```xml
   android:background="@color/background"
   ```

2. **Scrollable Content**
   ```xml
   <androidx.core.widget.NestedScrollView
       android:layout_width="match_parent"
       android:layout_height="match_parent"
       android:background="@color/background">
   ```

3. **Main Container**
   ```xml
   <LinearLayout
       android:layout_width="match_parent"
       android:layout_height="wrap_content"
       android:orientation="vertical"
       android:padding="16dp"
       android:paddingBottom="40dp">
   ```

4. **Card Content**
   ```xml
   <com.google.android.material.card.MaterialCardView
       style="@style/Widget.App.Card"
       android:layout_width="match_parent"
       android:layout_height="wrap_content"
       android:layout_margin="16dp">
   ```

5. **Input Fields**
   ```xml
   <com.google.android.material.textfield.TextInputLayout
       style="@style/Widget.App.TextInputLayout.OutlinedBox"
       android:layout_height="56dp"
       android:hint="Label">
   ```

6. **Buttons**
   ```xml
   <com.google.android.material.button.MaterialButton
       style="@style/Widget.App.Button.Primary"
       android:layout_height="48dp"
       android:text="Action" />
   ```

---

## 📋 Updated Files Reference

| File | Changes | Purpose |
|------|---------|---------|
| `values/colors.xml` | Complete redesign | Color system |
| `values/styles.xml` | Complete redesign | Component styles |
| `layout/activity_register.xml` | Redesign | User registration |
| `layout/activity_login.xml` | Redesign | User login |
| `layout/activity_splash_screen.xml` | Redesign | App splash |
| `layout/activity_add_pet.xml` | Redesign | Pet listing form |
| `layout/item_pet_card.xml` | Redesign | Pet card item |
| `layout/client_show_card.xml` | Redesign | Client view card |
| `layout/item_adoption_request_production.xml` | Redesign | Adoption form |
| `layout/fragment_client_home.xml` | Redesign | Home screen |

---

## ✅ Best Practices for Future Updates

1. **Use App Colors**: Always use `@color/primary`, `@color/text_primary`, etc.
2. **Use App Styles**: Apply `@style/Widget.App.*` styles instead of custom attributes
3. **Consistent Spacing**: Use 12dp, 16dp, 20dp for margins/padding
4. **Card Design**: All major sections should be in `@style/Widget.App.Card`
5. **Input Fields**: Use 56dp height and `Widget.App.TextInputLayout.OutlinedBox`
6. **Buttons**: Use 48dp height and appropriate button styles
7. **Icon Tinting**: Use `app:startIconTint="@color/primary"`
8. **Text Appearance**: Apply proper `TextAppearance.App.*` styles

---

**Last Updated**: March 25, 2026
**Design System**: Material Design 3
**Status**: Production Ready ✅

