package com.example.pet.fragments;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.CompositePageTransformer;
import androidx.viewpager2.widget.MarginPageTransformer;
import androidx.viewpager2.widget.ViewPager2;

import com.bumptech.glide.Glide;
import com.example.pet.LoginActivity;
import com.example.pet.R;
import com.example.pet.models.PetModel;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClientHomeFragment extends Fragment {

    private static final String TAG = "ClientHomeFragment";
    private static final String PREFS_NAME = "PetoraPrefs";
    private static final String KEY_LAST_SEEN_PET_TS = "last_seen_pet_ts";
    private static final String CHANNEL_ID = "pet_channel";

    private FirebaseFirestore db;
    private TextView welcomeText, tvSeeAllPets;
    private LinearLayout petContainer;
    private RecyclerView categoryRecyclerView;
    private ViewPager2 viewPager2;
    private Handler sliderHandler = new Handler();
    private String selectedCategory = "All";

    // New Pet Arrival UI
    private MaterialCardView newPetBanner;
    private TextView tvBannerMessage;
    private ImageView ivCloseBanner;
    private ListenerRegistration petListener;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_client_home, container, false);

        db = FirebaseFirestore.getInstance();

        // Initialize Views
        welcomeText = view.findViewById(R.id.welcome_text);
        tvSeeAllPets = view.findViewById(R.id.tvSeeAllPets);
        petContainer = view.findViewById(R.id.petContainer);
        categoryRecyclerView = view.findViewById(R.id.categoryRecyclerView);
        viewPager2 = view.findViewById(R.id.clientPromoSlider);

        // Banner Views
        newPetBanner = view.findViewById(R.id.newPetBanner);
        tvBannerMessage = view.findViewById(R.id.tvBannerMessage);
        ivCloseBanner = view.findViewById(R.id.ivCloseBanner);

        if (ivCloseBanner != null) {
            ivCloseBanner.setOnClickListener(v -> newPetBanner.setVisibility(View.GONE));
        }

        setupSlider();
        setupCategories();
        fetchPets(null);

        // Real-time Notification + Banner Logic
        setupRealTimePetListener();

        if (tvSeeAllPets != null) {
            tvSeeAllPets.setOnClickListener(v -> {
                FragmentTransaction transaction = getParentFragmentManager().beginTransaction();
                transaction.replace(R.id.fragment_container, new ShowPetsFragment());
                transaction.addToBackStack(null);
                transaction.commit();
            });
        }

        // Fetch and display logged-in client ID
        fetchAndDisplayClientId();

        return view;
    }

    private void fetchAndDisplayClientId() {
        // Get currently logged-in user
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        // Check if user is logged in
        if (user == null) {
            Log.e(TAG, "No user logged in");
            return;
        }

        String uid = user.getUid();
        Log.d(TAG, "Fetching clientId for UID: " + uid);

        // Fetch user document from Firestore
        db.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        String clientId = doc.getString("clientId");
                        String userName = doc.getString("name");

                        if (clientId != null && !clientId.isEmpty()) {
                            Log.d(TAG, "Client ID found: " + clientId);
                            updateWelcomeUI(userName, clientId);
                        } else {
                            Log.w(TAG, "Client ID not found in document");
                            updateWelcomeUI(userName, null);
                        }
                    } else {
                        Log.e(TAG, "User document does not exist in Firestore");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error fetching clientId from Firestore", e);
                });
    }

    private void updateWelcomeUI(String userName, String clientId) {
        if (welcomeText == null) {
            return;
        }

        // Build welcome message with client ID if available
        if (clientId != null && !clientId.isEmpty()) {
            welcomeText.setText("Welcome to Petora\nID: " + clientId);
            Log.d(TAG, "Welcome text updated with clientId: " + clientId);
        } else {
            welcomeText.setText("Welcome to Petora");
            Log.d(TAG, "Welcome text updated without clientId");
        }
    }

    private void setupRealTimePetListener() {
        petListener = db.collection("Pets")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(1)
                .addSnapshotListener((value, error) -> {
                    if (error != null || value == null) return;

                    for (DocumentChange dc : value.getDocumentChanges()) {
                        if (dc.getType() == DocumentChange.Type.ADDED) {
                            QueryDocumentSnapshot doc = dc.getDocument();
                            Timestamp timestamp = doc.getTimestamp("createdAt");
                            String petName = doc.getString("name");

                            if (timestamp != null) {
                                long newTs = timestamp.toDate().getTime();
                                if (isNewPet(newTs)) {
                                    showNewPetArrival(petName != null ? petName : "A cute pet");
                                    saveLastSeenTimestamp(newTs);
                                }
                            }
                        }
                    }
                });
    }

    private boolean isNewPet(long newTs) {
        if (getContext() == null) return false;
        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        long lastTs = prefs.getLong(KEY_LAST_SEEN_PET_TS, 0);
        return newTs > lastTs;
    }

    private void saveLastSeenTimestamp(long ts) {
        if (getContext() == null) return;
        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putLong(KEY_LAST_SEEN_PET_TS, ts).apply();
    }

    private void showNewPetArrival(String petName) {
        // 1. Show Banner
        if (newPetBanner != null && tvBannerMessage != null) {
            tvBannerMessage.setText("New Pet Arrival 🐾: " + petName);
            newPetBanner.setVisibility(View.VISIBLE);
            
            // Auto hide after 5 seconds
            new Handler().postDelayed(() -> {
                if (isAdded()) newPetBanner.setVisibility(View.GONE);
            }, 5000);
        }

        // 2. Show System Notification
        showSystemNotification("New Pet Arrival 🐾", "Check out " + petName + " waiting for a home!");
    }

    private void showSystemNotification(String title, String message) {
        Context context = getContext();
        if (context == null) return;

        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "Pet Updates", NotificationManager.IMPORTANCE_HIGH);
            manager.createNotificationChannel(channel);
        }

        Intent intent = new Intent(context, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_pet)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        manager.notify((int) System.currentTimeMillis(), builder.build());
    }

    private void setupSlider() {
        if (viewPager2 == null) return;
        List<Integer> sliderItems = new ArrayList<>();
        sliderItems.add(R.drawable.dog6);
        sliderItems.add(R.drawable.cat1);
        sliderItems.add(R.drawable.f1);

        viewPager2.setAdapter(new SliderAdapter(sliderItems));
        viewPager2.setClipToPadding(false);
        viewPager2.setClipChildren(false);
        viewPager2.setOffscreenPageLimit(3);

        CompositePageTransformer compositePageTransformer = new CompositePageTransformer();
        compositePageTransformer.addTransformer(new MarginPageTransformer(40));
        viewPager2.setPageTransformer(compositePageTransformer);

        viewPager2.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                sliderHandler.removeCallbacks(sliderRunnable);
                sliderHandler.postDelayed(sliderRunnable, 3000);
            }
        });
    }

    private void setupCategories() {
        if (categoryRecyclerView == null) return;
        List<Category> categories = new ArrayList<>();
        categories.add(new Category("Dog", R.drawable.dog1));
        categories.add(new Category("Cat", R.drawable.cat1));
        categories.add(new Category("Fish", R.drawable.f1));

        categoryRecyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        categoryRecyclerView.setAdapter(new CategoryAdapter(categories, category -> {
            if (selectedCategory.equals(category)) {
                selectedCategory = "All";
                fetchPets(null);
            } else {
                selectedCategory = category;
                fetchPets(category);
            }
        }));
    }

    private void fetchPets(@Nullable String category) {
        if (petContainer == null) return;

        Query query = db.collection("Pets");
        if (category != null && !category.isEmpty()) {
            query = query.whereEqualTo("type", category); // Fixed category -> type based on PetModel
        } else {
            query = query.orderBy("createdAt", Query.Direction.DESCENDING);
        }

        query.get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    petContainer.removeAllViews();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        try {
                            PetModel pet = document.toObject(PetModel.class);
                            if (pet != null) {
                                pet.setPetId(document.getId());
                                pet.setShelterId(document.getString("shelterId"));
                                addPetCardToUI(pet);
                            }
                        } catch (Exception e) {
                            Log.e(TAG, "Error parsing pet: ", e);
                        }
                    }
                });
    }

    private void addPetCardToUI(PetModel pet) {
        View cardView = getLayoutInflater().inflate(R.layout.client_card_details, petContainer, false);

        ImageView petImage = cardView.findViewById(R.id.petImage);
        TextView petName = cardView.findViewById(R.id.petName);
        TextView petBreed = cardView.findViewById(R.id.petBreed);
        TextView petAge = cardView.findViewById(R.id.petAge);

        petName.setText(pet.getName() != null ? pet.getName() : "Unknown");
        petBreed.setText(pet.getBreed() != null ? pet.getBreed() : "Unknown Breed");
        petAge.setText(pet.getAge() != null ? pet.getAge() : "N/A");

        String imageSource = pet.getImageUrl() != null ? pet.getImageUrl() : pet.getImageBase64();

        if (imageSource != null && !imageSource.isEmpty()) {
            if (imageSource.startsWith("http")) {
                Glide.with(this).load(imageSource).placeholder(R.drawable.ic_pet_placeholder).into(petImage);
            } else {
                try {
                    byte[] decodedString = Base64.decode(imageSource, Base64.DEFAULT);
                    Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                    petImage.setImageBitmap(decodedByte);
                } catch (Exception e) {
                    petImage.setImageResource(R.drawable.ic_pet_placeholder);
                }
            }
        } else {
            petImage.setImageResource(R.drawable.ic_pet_placeholder);
        }

        cardView.setOnClickListener(v -> {
            Map<String, Object> request = new HashMap<>();
            request.put("petId", pet.getPetId());
            request.put("petName", pet.getName());
            request.put("status", "pending");
            request.put("timestamp", System.currentTimeMillis());

            db.collection("AdoptionRequests").add(request)
                    .addOnSuccessListener(doc -> {
                        Toast.makeText(getContext(), "Request Sent", Toast.LENGTH_SHORT).show();
                    });
        });

        petContainer.addView(cardView);
    }

    private Runnable sliderRunnable = new Runnable() {
        @Override
        public void run() {
            if (viewPager2 != null && viewPager2.getAdapter() != null) {
                viewPager2.setCurrentItem(viewPager2.getCurrentItem() + 1);
            }
        }
    };

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (petListener != null) petListener.remove();
    }

    @Override
    public void onPause() {
        super.onPause();
        sliderHandler.removeCallbacks(sliderRunnable);
    }

    @Override
    public void onResume() {
        super.onResume();
        sliderHandler.postDelayed(sliderRunnable, 3000);
    }

    interface OnCategoryClickListener {
        void onCategoryClick(String category);
    }

    static class Category {
        String name; int icon;
        Category(String name, int icon) { this.name = name; this.icon = icon; }
    }

    static class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {
        private List<Category> list;
        private OnCategoryClickListener listener;
        CategoryAdapter(List<Category> list, OnCategoryClickListener listener) { 
            this.list = list; 
            this.listener = listener;
        }
        @NonNull @Override public ViewHolder onCreateViewHolder(@NonNull ViewGroup p, int t) {
            return new ViewHolder(LayoutInflater.from(p.getContext()).inflate(R.layout.item_category_chip, p, false));
        }
        @Override public void onBindViewHolder(@NonNull ViewHolder h, int p) {
            Category item = list.get(p);
            h.t.setText(item.name); 
            h.i.setImageResource(item.icon);
            h.itemView.setOnClickListener(v -> listener.onCategoryClick(item.name));
        }
        @Override public int getItemCount() { return list.size(); }
        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView t; ImageView i;
            ViewHolder(View v) { super(v); t = v.findViewById(R.id.categoryName); i = v.findViewById(R.id.categoryIcon); }
        }
    }

    static class SliderAdapter extends RecyclerView.Adapter<SliderAdapter.ViewHolder> {
        private List<Integer> list;
        SliderAdapter(List<Integer> list) { this.list = list; }
        @NonNull @Override public ViewHolder onCreateViewHolder(@NonNull ViewGroup p, int t) {
            return new ViewHolder(LayoutInflater.from(p.getContext()).inflate(R.layout.item_slider_home, p, false));
        }
        @Override public void onBindViewHolder(@NonNull ViewHolder h, int p) {
            h.i.setImageResource(list.get(p % list.size()));
        }
        @Override public int getItemCount() { return Integer.MAX_VALUE; }
        static class ViewHolder extends RecyclerView.ViewHolder {
            ImageView i; ViewHolder(View v) { super(v); i = v.findViewById(R.id.sliderImage); }
        }
    }
}
