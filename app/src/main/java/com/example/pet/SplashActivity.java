package com.example.pet;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;

public class SplashActivity extends AppCompatActivity {

    ImageView logo;
    TextView appName, tagline;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Install splash screen before calling setContentView()
        SplashScreen.installSplashScreen(this);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash_screen);

        logo = findViewById(R.id.logo);
        appName = findViewById(R.id.appName);
        tagline = findViewById(R.id.tagline);

        // Load animations
        Animation fade = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        Animation scale = AnimationUtils.loadAnimation(this, R.anim.scale_up);
        Animation translate = AnimationUtils.loadAnimation(this, R.anim.translate_up);

        // Apply animations
        logo.startAnimation(scale);
        appName.startAnimation(translate);
        tagline.startAnimation(fade);

        // Delay and navigate to LoginActivity
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        }, 3000);
    }
}
