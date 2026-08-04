package com.example.pet;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.example.pet.fragments.ClientHomeFragment;
import com.example.pet.fragments.ClientProfileFragment;
import com.example.pet.fragments.ClientFoodShowFragment;
import com.example.pet.fragments.MedicalFragmentClient;
import com.example.pet.fragments.ShowPetsFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;

public class ClientDashboardActivity extends AppCompatActivity {

    private static final String TAG = "ClientDashboard";
    private BottomNavigationView bottomNav;
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_client_dashboard);

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Get user info from Intent
        userEmail = getIntent().getStringExtra("userEmail");
        if (userEmail == null) {
            Log.e(TAG, "User email is null, may cause issues in fragments");
        }

        // Initialize Bottom Navigation
        bottomNav = findViewById(R.id.bottom_navigation);

        if (bottomNav == null) {
            Log.e(TAG, "BottomNavigationView not found in layout!");
            Toast.makeText(this, "UI Error: Navigation not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Set default fragment
        if (savedInstanceState == null) {
            loadFragment(new ClientHomeFragment());
        }

        setupBottomNavigation();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dashboard, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_adoption_requests) {
            startActivity(new Intent(this, ClientAdoptionActivity.class));
            return true;
        } else if (id == R.id.menu_logout) {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void setupBottomNavigation() {
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment fragment = null;
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                fragment = new ClientHomeFragment();
            } else if (itemId == R.id.nav_show_pets) {
                fragment = new ShowPetsFragment();
            } else if (itemId == R.id.nav_food) {
                fragment = new ClientFoodShowFragment();
            } else if (itemId == R.id.nav_medical) {
                fragment = new MedicalFragmentClient();
            } else if (itemId == R.id.nav_profile) {
                fragment = new ClientProfileFragment();
            }

            if (fragment != null) {
                loadFragment(fragment);
                return true;
            }
            return false;
        });
    }

    private void loadFragment(Fragment fragment) {
        try {
            // Optional: Pass data to fragments via arguments if needed
            if (userEmail != null) {
                Bundle args = new Bundle();
                args.putString("userEmail", userEmail);
                // Pass role if available from Intent
                String role = getIntent().getStringExtra("role");
                if (role != null) {
                    args.putString("role", role);
                }
                fragment.setArguments(args);
            }

            FragmentManager fm = getSupportFragmentManager();
            fm.beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .commit();
        } catch (Exception e) {
            Log.e(TAG, "Error loading fragment: " + e.getMessage());
        }
    }
}
