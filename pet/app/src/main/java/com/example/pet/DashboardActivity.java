package com.example.pet;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.airbnb.lottie.LottieAnimationView;
import com.example.pet.adapters.ImageSliderAdapter;
import com.example.pet.adapters.PetAdapter;
import com.example.pet.auth.GoogleAuthManager;
import com.example.pet.models.PetModel;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class DashboardActivity extends AppCompatActivity {

    private static final String TAG = "DashboardActivity";
    private GoogleAuthManager googleAuthManager;
    private TextView welcomeText;
    private FirebaseFirestore firestore;
    private RecyclerView recyclerPets;
    private PetAdapter petAdapter;
    private final List<com.example.pet.models.PetModel> petList = new ArrayList<>();
    private ViewPager2 imageSlider;
    private LottieAnimationView lottieAddPet, lottieAddStore;
    private FloatingActionButton fab, fabAddPet, fabAddStore;
    private boolean isFabOpen = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                moveTaskToBack(true);
            }
        });

        googleAuthManager = new GoogleAuthManager(this);
        firestore = FirebaseFirestore.getInstance();

        String userName = getUserName();

        setupToolbar();
        setupWelcomeText(userName);
        setupImageSlider();
        setupRecyclerView();
        loadPetsFromFirestore();
        setupLottieAnimations();
        setupFabs(userName);
        setupBottomNavigation(userName);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadPetsFromFirestore();
    }

    private String getUserName() {
        String userName = getIntent().getStringExtra("userName");
        if (userName == null) {
            try {
                if (googleAuthManager.isInitialized() && googleAuthManager.isLoggedIn()) {
                    userName = googleAuthManager.getUserName();
                }
            } catch (Exception e) {
                Log.e(TAG, "Error getting user name from Google Auth", e);
            }
        }
        return userName;
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
        }
    }

    private void setupWelcomeText(String userName) {
        welcomeText = findViewById(R.id.welcomeText);
        if (userName != null && !userName.isEmpty()) {
            welcomeText.setText("Welcome, " + userName + "!");
        } else {
            displayWelcomeMessage();
        }
    }

    private void setupImageSlider() {
        imageSlider = findViewById(R.id.imageSlider);
        List<Integer> sliderImages = new ArrayList<>();
        sliderImages.add(R.drawable.dog_1);
        sliderImages.add(R.drawable.cat_1);
        sliderImages.add(R.drawable.animal_1);
        imageSlider.setAdapter(new ImageSliderAdapter(sliderImages));
    }

    private void setupRecyclerView() {
        recyclerPets = findViewById(R.id.recyclerPets);
        recyclerPets.setLayoutManager(new LinearLayoutManager(this));
        petAdapter = new PetAdapter(this, petList);
        recyclerPets.setAdapter(petAdapter);
    }

    private void setupLottieAnimations() {
        lottieAddPet = findViewById(R.id.lottieAddPet);
        lottieAddStore = findViewById(R.id.lottieAddStore);
        lottieAddPet.setOnClickListener(v -> startActivity(new Intent(DashboardActivity.this, AddPetActivity.class)));
        lottieAddStore.setOnClickListener(v -> showAddStoreDialog());
    }

    private void setupFabs(String userName) {
        fab = findViewById(R.id.fab);
        fabAddPet = findViewById(R.id.fab_add_pet);
        fabAddStore = findViewById(R.id.fab_add_store);

        fabAddPet.setVisibility(View.GONE);
        fabAddStore.setVisibility(View.GONE);

        fab.setOnClickListener(v -> {
            if (isFabOpen) {
                closeFabMenu();
            } else {
                openFabMenu();
            }
        });

        fabAddPet.setOnClickListener(v -> startActivity(new Intent(DashboardActivity.this, AddPetActivity.class)));
        fabAddStore.setOnClickListener(v -> showAddStoreDialog());

        boolean isAdminUser = "admin".equalsIgnoreCase(userName);
        if (!isAdminUser) {
            fab.setVisibility(View.GONE);
        }
    }

    private void openFabMenu() {
        isFabOpen = true;
        fab.animate().rotation(45f);
        fabAddPet.setVisibility(View.VISIBLE);
        fabAddStore.setVisibility(View.VISIBLE);
        fabAddPet.animate().translationY(-getResources().getDimension(R.dimen.fab_margin_1));
        fabAddStore.animate().translationY(-getResources().getDimension(R.dimen.fab_margin_2));
    }

    private void closeFabMenu() {
        isFabOpen = false;
        fab.animate().rotation(0f);
        fabAddPet.animate().translationY(0);
        fabAddStore.animate().translationY(0).setListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                if (!isFabOpen) {
                    fabAddPet.setVisibility(View.GONE);
                    fabAddStore.setVisibility(View.GONE);
                }
            }
        });
    }

    private void setupBottomNavigation(String userName) {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(menuItem -> {
            int itemId = menuItem.getItemId();
            if (itemId == R.id.nav_pets) {
                recyclerPets.setVisibility(View.VISIBLE);
                return true;
            } else if (itemId == R.id.nav_stores) {
                showStoresList();
                return true;
            } else if (itemId == R.id.nav_profile) {
                showProfileDialog(userName);
                return true;
            }
            return false;
        });
    }

    private void loadPetsFromFirestore() {
        petList.clear();
        firestore.collection("Pets")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        try {
                            com.example.pet.models.PetModel pet = document.toObject(com.example.pet.models.PetModel.class);
                            petList.add(pet);
                            Log.d(TAG, "Pet loaded: " + pet.getName());
                        } catch (Exception e) {
                            Log.e(TAG, "Error parsing pet data", e);
                        }
                    }
                    if (petAdapter != null) {
                        petAdapter.notifyDataSetChanged();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error loading pets from Firestore: " + e.getMessage());
                    Toast.makeText(DashboardActivity.this, "Error loading pets", Toast.LENGTH_SHORT).show();
                });
    }

    private void showAddStoreDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add Store");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        final EditText inputName = new EditText(this);
        inputName.setHint("Store name");
        layout.addView(inputName);
        final EditText inputAddr = new EditText(this);
        inputAddr.setHint("Address");
        layout.addView(inputAddr);
        final EditText inputPhone = new EditText(this);
        inputPhone.setHint("Phone");
        inputPhone.setInputType(InputType.TYPE_CLASS_PHONE);
        layout.addView(inputPhone);

        builder.setView(layout);

        builder.setPositiveButton("Add", (dialog, which) -> {
            String sName = inputName.getText().toString().trim();
            String sAddr = inputAddr.getText().toString().trim();
            String sPhone = inputPhone.getText().toString().trim();
            if (!sName.isEmpty()) {
                // Save to Firestore Stores collection
                java.util.Map<String, Object> storeData = new java.util.HashMap<>();
                storeData.put("name", sName);
                storeData.put("address", sAddr);
                storeData.put("phone", sPhone);
                storeData.put("timestamp", com.google.firebase.firestore.FieldValue.serverTimestamp());
                
                firestore.collection("Stores")
                        .add(storeData)
                        .addOnSuccessListener(documentReference -> {
                            Toast.makeText(DashboardActivity.this, "Store added", Toast.LENGTH_SHORT).show();
                        })
                        .addOnFailureListener(e -> {
                            Log.e(TAG, "Error adding store: " + e.getMessage());
                            Toast.makeText(DashboardActivity.this, "Failed to add store", Toast.LENGTH_SHORT).show();
                        });
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showStoresList() {
        firestore.collection("Stores")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    StringBuilder sb = new StringBuilder();
                    if (queryDocumentSnapshots.isEmpty()) {
                        sb.append("No stores added yet.");
                    } else {
                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            String name = document.getString("name");
                            String address = document.getString("address");
                            String phone = document.getString("phone");
                            
                            if (name != null) {
                                sb.append(name).append("\n");
                            }
                            if (address != null) {
                                sb.append(address).append("\n");
                            }
                            if (phone != null) {
                                sb.append("Phone: ").append(phone);
                            }
                            sb.append("\n\n");
                        }
                    }
                    new AlertDialog.Builder(DashboardActivity.this)
                            .setTitle("Stores")
                            .setMessage(sb.toString())
                            .setPositiveButton("OK", null)
                            .show();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error loading stores: " + e.getMessage());
                    Toast.makeText(DashboardActivity.this, "Error loading stores", Toast.LENGTH_SHORT).show();
                });
    }

    private void showProfileDialog(String userName) {
        new AlertDialog.Builder(this)
                .setTitle("Profile")
                .setMessage("User: " + (userName != null ? userName : "Guest") + "\nEmail: " + (googleAuthManager.isLoggedIn() ? googleAuthManager.getUserEmail() : "N/A"))
                .setPositiveButton("Logout", (dialog, which) -> {
                    googleAuthManager.signOut(DashboardActivity.this);
                    startActivity(new Intent(DashboardActivity.this, LoginActivity.class));
                    finish();
                })
                .setNegativeButton("Close", null)
                .show();
    }

    private void displayWelcomeMessage() {
        if (welcomeText != null) {
            welcomeText.setText("Welcome to Pet Adoption!");
        }
    }
}
