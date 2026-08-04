# 🎨 SAMPLE PREMIUM REDESIGNED LAYOUTS

This file contains sample XML layouts showing the premium color redesign in action. Use these as templates for your remaining layouts.

---

## 1️⃣ PREMIUM TOOLBAR TEMPLATE

```xml
<?xml version="1.0" encoding="utf-8"?>
<com.google.android.material.appbarLayout.AppBarLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:background="@color/primary_brown"
    app:elevation="8dp">

    <com.google.android.material.appbarLayout.MaterialToolbar
        android:id="@+id/toolbar"
        android:layout_width="match_parent"
        android:layout_height="?attr/actionBarSize"
        android:background="@color/primary_brown"
        app:navigationIconTint="@color/white"
        app:titleTextColor="@color/white"
        app:subtitleTextColor="@color/white"
        app:titleCentered="false"
        app:title="@string/app_title"/>

</com.google.android.material.appbarLayout.AppBarLayout>
```

**Key Features:**
- Brown background (`@color/primary_brown`)
- White text and icons
- Proper elevation (8dp)
- Premium appearance

---

## 2️⃣ PREMIUM CARD LAYOUT

```xml
<?xml version="1.0" encoding="utf-8"?>
<com.google.android.material.card.MaterialCardView
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_margin="16dp"
    app:cardCornerRadius="16dp"
    app:cardElevation="8dp"
    app:strokeWidth="1dp"
    app:strokeColor="@color/border_light"
    app:cardBackgroundColor="@color/white"
    android:clickable="true"
    android:focusable="true"
    android:foreground="?attr/selectableItemBackground">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="24dp">

        <ImageView
            android:id="@+id/cardImage"
            android:layout_width="match_parent"
            android:layout_height="200dp"
            android:src="@drawable/placeholder"
            android:scaleType="centerCrop"
            android:contentDescription="Card Image"
            android:layout_marginBottom="16dp"
            android:background="@color/gray_100"
            android:clipToOutline="true"/>

        <TextView
            style="@style/TextAppearance.Pet.Title"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Card Title"
            android:layout_marginBottom="8dp"/>

        <TextView
            style="@style/TextAppearance.Pet.Body"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Card description text"
            android:textColor="@color/text_secondary"
            android:layout_marginBottom="16dp"/>

        <!-- Action Button -->
        <com.google.android.material.button.MaterialButton
            android:id="@+id/actionBtn"
            style="@style/Widget.Pet.Button.Premium"
            android:layout_width="match_parent"
            android:layout_height="48dp"
            android:text="Take Action"/>

    </LinearLayout>

</com.google.android.material.card.MaterialCardView>
```

**Key Features:**
- 16dp corner radius
- 8dp elevation
- 1dp border (border_light)
- Ripple effect on click
- Proper padding
- Premium styling

---

## 3️⃣ PREMIUM BUTTON GROUP

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="vertical"
    android:padding="24dp"
    android:background="@color/white">

    <!-- Primary Button (Green) -->
    <com.google.android.material.button.MaterialButton
        android:id="@+id/primaryBtn"
        style="@style/Widget.Pet.Button.Premium"
        android:layout_width="match_parent"
        android:layout_height="56dp"
        android:text="Primary Action"
        android:textSize="16sp"
        android:layout_marginBottom="12dp"
        app:icon="@drawable/ic_check"
        app:iconGravity="textStart"/>

    <!-- Secondary Button (Blue) -->
    <com.google.android.material.button.MaterialButton
        android:id="@+id/secondaryBtn"
        style="@style/Widget.Pet.Button.Secondary"
        android:layout_width="match_parent"
        android:layout_height="56dp"
        android:text="Secondary Action"
        android:layout_marginBottom="12dp"
        app:icon="@drawable/ic_info"/>

    <!-- Tertiary Button (Yellow) -->
    <com.google.android.material.button.MaterialButton
        android:id="@+id/tertiaryBtn"
        style="@style/Widget.Pet.Button.Tertiary"
        android:layout_width="match_parent"
        android:layout_height="56dp"
        android:text="Important Action"
        android:layout_marginBottom="12dp"/>

    <!-- Text Button -->
    <com.google.android.material.button.MaterialButton
        android:id="@+id/textBtn"
        style="@style/Widget.Pet.Button.Text"
        android:layout_width="wrap_content"
        android:layout_height="48dp"
        android:text="Learn More"/>

</LinearLayout>
```

**Button Colors:**
- Primary: Green (`#4CAF50`)
- Secondary: Blue outlined
- Tertiary: Yellow
- Text: Green text only

---

## 4️⃣ PREMIUM FORM LAYOUT

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="24dp"
    android:background="@color/bg_page">

    <!-- Form Title -->
    <TextView
        style="@style/TextAppearance.Pet.Title"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Contact Information"
        android:layout_marginBottom="24dp"/>

    <!-- Name Input -->
    <com.google.android.material.textfield.TextInputLayout
        style="@style/Widget.Pet.TextInputLayout.Premium"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="Full Name"
        android:layout_marginBottom="16dp"
        app:startIconDrawable="@drawable/ic_profile"
        app:counterEnabled="true"
        app:counterMaxLength="50">

        <com.google.android.material.textfield.TextInputEditText
            android:id="@+id/nameInput"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:inputType="textPersonName"/>
    </com.google.android.material.textfield.TextInputLayout>

    <!-- Email Input -->
    <com.google.android.material.textfield.TextInputLayout
        style="@style/Widget.Pet.TextInputLayout.Premium"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="Email Address"
        android:layout_marginBottom="16dp"
        app:startIconDrawable="@drawable/ic_email"
        app:endIconMode="clear_text">

        <com.google.android.material.textfield.TextInputEditText
            android:id="@+id/emailInput"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:inputType="textEmailAddress"/>
    </com.google.android.material.textfield.TextInputLayout>

    <!-- Phone Input -->
    <com.google.android.material.textfield.TextInputLayout
        style="@style/Widget.Pet.TextInputLayout.Premium"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="Phone Number"
        android:layout_marginBottom="16dp"
        app:startIconDrawable="@drawable/ic_phone">

        <com.google.android.material.textfield.TextInputEditText
            android:id="@+id/phoneInput"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:inputType="phone"/>
    </com.google.android.material.textfield.TextInputLayout>

    <!-- Message Input (Multiline) -->
    <com.google.android.material.textfield.TextInputLayout
        style="@style/Widget.Pet.TextInputLayout.Premium"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="Message"
        android:layout_marginBottom="24dp"
        app:boxMinHeight="150dp">

        <com.google.android.material.textfield.TextInputEditText
            android:id="@+id/messageInput"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:inputType="textMultiLine"
            android:gravity="top"
            android:minLines="4"/>
    </com.google.android.material.textfield.TextInputLayout>

    <!-- Submit Button -->
    <com.google.android.material.button.MaterialButton
        android:id="@+id/submitBtn"
        style="@style/Widget.Pet.Button.Premium"
        android:layout_width="match_parent"
        android:layout_height="56dp"
        android:text="Submit Form"
        android:textSize="16sp"/>

</LinearLayout>
```

**Key Features:**
- Premium input layout style
- Proper spacing (16dp between fields)
- Icons for each field
- Full-width submit button
- Light background

---

## 5️⃣ PREMIUM LIST ITEM

```xml
<?xml version="1.0" encoding="utf-8"?>
<com.google.android.material.card.MaterialCardView
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginHorizontal="16dp"
    android:layout_marginVertical="8dp"
    app:cardCornerRadius="12dp"
    app:cardElevation="4dp"
    app:strokeWidth="1dp"
    app:strokeColor="@color/border_light"
    app:cardBackgroundColor="@color/white"
    android:clickable="true"
    android:focusable="true"
    android:foreground="?attr/selectableItemBackground">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:padding="16dp"
        android:gravity="center_vertical">

        <!-- Avatar -->
        <com.google.android.material.imageview.ShapeableImageView
            android:id="@+id/avatar"
            android:layout_width="56dp"
            android:layout_height="56dp"
            android:src="@drawable/ic_profile"
            android:scaleType="centerCrop"
            android:background="@color/gray_100"
            android:contentDescription="User Avatar"
            app:shapeAppearanceOverlay="@style/ShapeAppearance.Circle"
            android:layout_marginEnd="16dp"/>

        <!-- Content -->
        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:orientation="vertical">

            <TextView
                style="@style/TextAppearance.Pet.Subtitle1"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="Item Title"
                android:layout_marginBottom="4dp"/>

            <TextView
                style="@style/TextAppearance.Pet.Caption"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="Item subtitle or description"
                android:textColor="@color/text_secondary"/>

        </LinearLayout>

        <!-- Action Icon -->
        <ImageView
            android:id="@+id/actionIcon"
            android:layout_width="24dp"
            android:layout_height="24dp"
            android:src="@drawable/ic_chevron_right"
            android:tint="@color/accent_green"
            android:contentDescription="Action"
            android:layout_marginStart="12dp"/>

    </LinearLayout>

</com.google.android.material.card.MaterialCardView>
```

**Key Features:**
- Round avatar using ShapeableImageView
- Multi-line text with hierarchy
- Green action icon
- Ripple effect
- Proper spacing

---

## 6️⃣ PREMIUM DIALOG

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="vertical"
    android:background="@color/white"
    android:padding="24dp">

    <!-- Dialog Icon -->
    <ImageView
        android:id="@+id/dialogIcon"
        android:layout_width="64dp"
        android:layout_height="64dp"
        android:src="@drawable/ic_check"
        android:tint="@color/accent_green"
        android:scaleType="centerInside"
        android:layout_gravity="center_horizontal"
        android:layout_marginBottom="16dp"
        android:contentDescription="Success"/>

    <!-- Dialog Title -->
    <TextView
        style="@style/TextAppearance.Pet.Title"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Success!"
        android:layout_gravity="center_horizontal"
        android:layout_marginBottom="8dp"/>

    <!-- Dialog Message -->
    <TextView
        style="@style/TextAppearance.Pet.Body"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Your action was completed successfully."
        android:textColor="@color/text_secondary"
        android:gravity="center"
        android:layout_marginBottom="24dp"/>

    <!-- Action Buttons -->
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:spacing="12dp">

        <!-- Negative Button -->
        <com.google.android.material.button.MaterialButton
            android:id="@+id/negativeBtn"
            style="@style/Widget.Pet.Button.Secondary"
            android:layout_width="0dp"
            android:layout_height="48dp"
            android:layout_weight="1"
            android:text="Cancel"/>

        <!-- Positive Button -->
        <com.google.android.material.button.MaterialButton
            android:id="@+id/positiveBtn"
            style="@style/Widget.Pet.Button.Premium"
            android:layout_width="0dp"
            android:layout_height="48dp"
            android:layout_weight="1"
            android:text="Continue"/>

    </LinearLayout>

</LinearLayout>
```

**Key Features:**
- Green success icon
- Clear title and message
- Two-button action bar
- Centered content
- Proper spacing

---

## 7️⃣ PREMIUM SECTION HEADER

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="vertical"
    android:paddingHorizontal="16dp"
    android:paddingVertical="12dp"
    android:background="@color/bg_page">

    <!-- Section Header with Icon -->
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:gravity="center_vertical"
        android:layout_marginBottom="12dp">

        <!-- Icon -->
        <ImageView
            android:id="@+id/sectionIcon"
            android:layout_width="28dp"
            android:layout_height="28dp"
            android:src="@drawable/ic_pets"
            android:tint="@color/accent_green"
            android:scaleType="centerInside"
            android:layout_marginEnd="12dp"
            android:contentDescription="Section"/>

        <!-- Title -->
        <TextView
            style="@style/TextAppearance.Pet.Subtitle1"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:text="Section Title"/>

        <!-- Action Link -->
        <TextView
            android:id="@+id/sectionAction"
            style="@style/TextAppearance.Pet.Caption"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="View All"
            android:textColor="@color/accent_green"
            android:textStyle="bold"/>

    </LinearLayout>

    <!-- Divider -->
    <View
        android:layout_width="match_parent"
        android:layout_height="1dp"
        android:background="@color/border_light"/>

</LinearLayout>
```

**Key Features:**
- Green icon
- Clear title hierarchy
- View All link
- Divider separator
- Organized layout

---

## 8️⃣ PREMIUM EMPTY STATE

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:gravity="center"
    android:padding="24dp"
    android:background="@color/bg_page">

    <!-- Empty State Icon -->
    <ImageView
        android:id="@+id/emptyIcon"
        android:layout_width="120dp"
        android:layout_height="120dp"
        android:src="@drawable/ic_empty_state"
        android:scaleType="centerInside"
        android:tint="@color/gray_400"
        android:layout_marginBottom="24dp"
        android:contentDescription="No items"/>

    <!-- Empty Title -->
    <TextView
        style="@style/TextAppearance.Pet.Title"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="No Items Yet"
        android:layout_gravity="center_horizontal"
        android:textColor="@color/text_primary"
        android:layout_marginBottom="8dp"/>

    <!-- Empty Description -->
    <TextView
        style="@style/TextAppearance.Pet.Body"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Start by adding your first item"
        android:gravity="center"
        android:textColor="@color/text_secondary"
        android:layout_marginBottom="32dp"/>

    <!-- Action Button -->
    <com.google.android.material.button.MaterialButton
        android:id="@+id/addBtn"
        style="@style/Widget.Pet.Button.Premium"
        android:layout_width="wrap_content"
        android:layout_height="48dp"
        android:text="Add New Item"
        android:paddingHorizontal="32dp"
        app:icon="@drawable/ic_add"
        app:iconGravity="textStart"/>

</LinearLayout>
```

**Key Features:**
- Centered empty state design
- Large icon (gray)
- Clear messaging
- Call-to-action button
- Professional appearance

---

## 9️⃣ PREMIUM BOTTOM SHEET

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="vertical"
    android:background="@drawable/bottom_sheet_background"
    android:padding="24dp">

    <!-- Handle -->
    <View
        android:layout_width="40dp"
        android:layout_height="4dp"
        android:background="@color/gray_300"
        android:layout_gravity="center_horizontal"
        android:layout_marginBottom="16dp"
        android:backgroundTintList="@color/gray_400"
        android:alpha="0.4"/>

    <!-- Title -->
    <TextView
        style="@style/TextAppearance.Pet.Title"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Choose an Option"
        android:layout_marginBottom="16dp"/>

    <!-- Option 1 -->
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:gravity="center_vertical"
        android:padding="12dp"
        android:background="@drawable/bottom_sheet_item_background"
        android:layout_marginBottom="8dp"
        android:clickable="true"
        android:focusable="true">

        <ImageView
            android:layout_width="24dp"
            android:layout_height="24dp"
            android:src="@drawable/ic_edit"
            android:tint="@color/accent_green"
            android:scaleType="centerInside"
            android:layout_marginEnd="16dp"
            android:contentDescription="Edit"/>

        <TextView
            style="@style/TextAppearance.Pet.Body"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Edit Item"/>
    </LinearLayout>

    <!-- Option 2 -->
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:gravity="center_vertical"
        android:padding="12dp"
        android:background="@drawable/bottom_sheet_item_background"
        android:layout_marginBottom="8dp"
        android:clickable="true"
        android:focusable="true">

        <ImageView
            android:layout_width="24dp"
            android:layout_height="24dp"
            android:src="@drawable/ic_share"
            android:tint="@color/accent_blue"
            android:scaleType="centerInside"
            android:layout_marginEnd="16dp"
            android:contentDescription="Share"/>

        <TextView
            style="@style/TextAppearance.Pet.Body"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Share Item"/>
    </LinearLayout>

    <!-- Option 3 (Delete - Red) -->
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:gravity="center_vertical"
        android:padding="12dp"
        android:background="@drawable/bottom_sheet_item_background"
        android:clickable="true"
        android:focusable="true">

        <ImageView
            android:layout_width="24dp"
            android:layout_height="24dp"
            android:src="@drawable/ic_delete"
            android:tint="@color/error"
            android:scaleType="centerInside"
            android:layout_marginEnd="16dp"
            android:contentDescription="Delete"/>

        <TextView
            style="@style/TextAppearance.Pet.Body"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Delete Item"
            android:textColor="@color/error"/>
    </LinearLayout>

</LinearLayout>
```

**Key Features:**
- Handle indicator
- Multiple options
- Color-coded actions (green, blue, red)
- Icons for each option
- Proper spacing

---

## 🔟 PREMIUM FLOATING ACTION BUTTON

```xml
<?xml version="1.0" encoding="utf-8"?>
<FrameLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent">

    <!-- Main FAB (Green) -->
    <com.google.android.material.floatingactionbutton.FloatingActionButton
        android:id="@+id/fab"
        style="@style/Widget.Pet.Button.Fab"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_gravity="bottom|end"
        android:layout_margin="24dp"
        android:src="@drawable/ic_add"
        android:contentDescription="Add"
        app:fabSize="normal"
        app:maxImageSize="24dp"/>

    <!-- Extended FAB -->
    <com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
        android:id="@+id/extendedFab"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_gravity="bottom|center_horizontal"
        android:layout_margin="24dp"
        android:text="Add New Pet"
        app:icon="@drawable/ic_add"
        app:iconTint="@color/white"
        app:backgroundTint="@color/accent_green"
        app:iconGravity="textStart"/>

</FrameLayout>
```

**Key Features:**
- Green background
- White icon
- Proper elevation
- Icons included
- Extended variant available

---

## 🎯 USAGE GUIDE

1. **Copy the template** that matches your needs
2. **Replace drawable references** with your actual drawables
3. **Update text** with your actual content
4. **Adjust sizing** as needed
5. **Test on device** for appearance

---

## ✨ KEY TAKEAWAYS

✅ Use `@style/Widget.Pet.Button.Premium` for buttons
✅ Use `@style/Widget.Pet.CardView.Premium` for cards
✅ Use `@style/TextAppearance.Pet.Title` for titles
✅ Use `@color/accent_green` for primary actions
✅ Use `@color/primary_brown` for toolbars
✅ Add 16dp padding to cards
✅ Add 8dp elevation to cards
✅ Use `@color/text_primary` for main text
✅ Use `@color/text_secondary` for helper text

Happy designing! 🎨✨


