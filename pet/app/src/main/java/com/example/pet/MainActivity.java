package com.example.pet;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;

import androidx.appcompat.app.AppCompatActivity;

import com.example.pet.helpers.BatteryThemeManager;

public class MainActivity extends AppCompatActivity {

    View logo, appName, tagline;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Apply battery-based theme BEFORE setContentView
        BatteryThemeManager.applyThemeBasedOnBattery(this);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        logo = findViewById(R.id.logo);
        appName = findViewById(R.id.appName);
        tagline = findViewById(R.id.tagline);

        // Logo Animation
        logo.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(1500)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .start();

        // App Name Animation
        appName.animate()
                .alpha(1f)
                .setStartDelay(800)
                .setDuration(1000)
                .start();

        // Tagline Animation
        tagline.animate()
                .alpha(1f)
                .setStartDelay(1200)
                .setDuration(1000)
                .start();

        // Move to Login Screen after 3 seconds
        new Handler().postDelayed(() -> {
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        }, 3000);
    }
}
