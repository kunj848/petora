package com.example.pet;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.example.pet.fragments.AdminHomeFragment;
import com.example.pet.fragments.AdminClientsFragment;
import com.example.pet.fragments.AdminSheltersFragment;
import com.example.pet.fragments.AdminProfileFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.appbar.MaterialToolbar;

public class AdminDashboardActivity extends AppCompatActivity {

    private static final String TAG = "AdminDashboard";
    private BottomNavigationView bottomNav;
    private MaterialToolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        // Initialize Views
        bottomNav = findViewById(R.id.admin_bottom_navigation);
        toolbar = findViewById(R.id.adminToolbar);

        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        // Set default fragment
        if (savedInstanceState == null) {
            loadFragment(new AdminHomeFragment(), "Admin Console");
        }

        // Navigation listener
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment fragment = null;
            String title = "";
            int itemId = item.getItemId();

            if (itemId == R.id.nav_admin_home) {
                fragment = new AdminHomeFragment();
                title = "Admin Console";
            } else if (itemId == R.id.nav_admin_clients) {
                fragment = new AdminClientsFragment();
                title = "Manage Clients";
            }  else if (itemId == R.id.nav_admin_profile) {
                fragment = new AdminProfileFragment();
                title = "Admin Profile";
            }

            if (fragment != null) {
                loadFragment(fragment, title);
                return true;
            }
            return false;
        });
    }

    private void loadFragment(Fragment fragment, String title) {
        // Update Toolbar Title
        if (toolbar != null) {
            toolbar.setTitle(title);
        }

        FragmentManager fm = getSupportFragmentManager();
        FragmentTransaction ft = fm.beginTransaction();
        ft.setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out);
        ft.replace(R.id.admin_fragment_container, fragment);
        ft.commit();
        
        Log.d(TAG, "Loaded Fragment: " + title);
    }
}
