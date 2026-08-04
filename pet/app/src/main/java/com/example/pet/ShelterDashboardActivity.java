package com.example.pet;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.example.pet.fragments.ShelterFoodFragment;
import com.example.pet.fragments.ShelterHomeFragment;
import com.example.pet.fragments.ShelterFragmentShowToday;
import com.example.pet.fragments.ShelterProfileFragment;
import com.example.pet.fragments.MedicalRegistrationFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * ShelterDashboardActivity - Main dashboard for shelter role.
 * Manages navigation between Home, Requests, Add Pet, Food, and Medical.
 */
public class ShelterDashboardActivity extends AppCompatActivity {

    private static final String TAG = "ShelterDashboard";
    private BottomNavigationView bottomNav;
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shelter_dashboard);

        // Retrieve user information from intent
        userEmail = getIntent().getStringExtra("userEmail");
        Log.d(TAG, "Shelter Dashboard initialized for: " + userEmail);

        bottomNav = findViewById(R.id.bottom_navigation);

        // Load default fragment
        if (savedInstanceState == null) {
            loadFragment(new ShelterHomeFragment());
        }

        setupBottomNavigation();
    }

    /**
     * Set up BottomNavigationView listeners
     */
    private void setupBottomNavigation() {
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment fragment = null;
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                fragment = new ShelterHomeFragment();
            } else if (itemId == R.id.nav_requests_today) {
                fragment = new ShelterFragmentShowToday();
            } else if (itemId == R.id.nav_add_pet) {
                // Add Pet remains an Activity
                Intent intent = new Intent(ShelterDashboardActivity.this, AddPetActivity.class);
                intent.putExtra("userEmail", userEmail);
                startActivity(intent);
                return true;
            } else if (itemId == R.id.nav_medical) {
                // ✅ Load MedicalRegistrationFragment instead of opening an Activity
                fragment = new MedicalRegistrationFragment();
                Log.d(TAG, "Navigating to Medical Registration Fragment");
            } else if (itemId == R.id.nav_food) {
                fragment = new ShelterFoodFragment();
            } else if (itemId == R.id.nav_profile) {
                fragment = new ShelterProfileFragment();
            }

            if (fragment != null) {
                loadFragment(fragment);
                return true;
            }
            return false;
        });
    }

    /**
     * Loads the selected fragment into the container and passes arguments.
     * @param fragment The fragment to display
     */
    private void loadFragment(Fragment fragment) {
        try {
            // Pass user session data to fragments via Bundle
            Bundle args = new Bundle();
            args.putString("userEmail", userEmail);
            String role = getIntent().getStringExtra("role");
            if (role != null) {
                args.putString("role", role);
            }
            fragment.setArguments(args);

            FragmentManager fm = getSupportFragmentManager();
            fm.beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                    .commit();
        } catch (Exception e) {
            Log.e(TAG, "Error loading fragment: " + e.getMessage());
        }
    }
}
