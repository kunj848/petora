package com.example.pet.adapters;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.pet.R;
import com.example.pet.models.FoodModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class FoodAdapter extends RecyclerView.Adapter<FoodAdapter.FoodViewHolder> {

    private static final String TAG = "FoodAdapter";
    private Context context;
    private List<FoodModel> foodList;
    private String currentUserEmail;
    private FirebaseFirestore db;
    private Set<String> likedFoodIds = new HashSet<>();

    public FoodAdapter(Context context, List<FoodModel> foodList) {
        this.context = context;
        this.foodList = foodList;
        this.db = FirebaseFirestore.getInstance();
        this.currentUserEmail = FirebaseAuth.getInstance().getCurrentUser() != null ? 
                FirebaseAuth.getInstance().getCurrentUser().getEmail() : null;
        
        fetchLikedFoods();
    }

    private void fetchLikedFoods() {
        if (currentUserEmail == null) return;

        db.collection("liked_food")
                .whereEqualTo("userEmail", currentUserEmail)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    likedFoodIds.clear();
                    for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots) {
                        String foodId = doc.getString("foodId");
                        if (foodId != null) likedFoodIds.add(foodId);
                    }
                    notifyDataSetChanged();
                })
                .addOnFailureListener(e -> Log.e(TAG, "Error fetching likes", e));
    }

    @NonNull
    @Override
    public FoodViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_food_card, parent, false);
        return new FoodViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FoodViewHolder holder, int position) {
        FoodModel food = foodList.get(position);

        holder.tvPetName.setText(food.getPetName() != null ? food.getPetName() : "Unknown Pet");
        holder.tvFoodType.setText(food.getFoodType() != null ? food.getFoodType() : "General");
        holder.tvDescription.setText(food.getDescription() != null ? food.getDescription() : "No description provided.");

        setupFoodTypeBadge(holder.tvFoodType, food.getFoodType());

        // Like/Heart logic
        boolean isLiked = likedFoodIds.contains(food.getFoodId());
        holder.ivLikeHeart.setImageResource(isLiked ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);

        holder.ivLikeHeart.setOnClickListener(v -> toggleLike(food, holder.ivLikeHeart));

        // Instagram-style double tap on image
        holder.ivPetImage.setOnClickListener(new View.OnClickListener() {
            private long lastClickTime = 0;
            @Override
            public void onClick(View v) {
                long clickTime = System.currentTimeMillis();
                if (clickTime - lastClickTime < 300) { // Double tap detected
                    if (!likedFoodIds.contains(food.getFoodId())) {
                        toggleLike(food, holder.ivLikeHeart);
                    }
                }
                lastClickTime = clickTime;
            }
        });

        String imageUrl = food.getPetImageUrl() != null ? food.getPetImageUrl() : food.getPetImage();
        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(context)
                    .load(imageUrl)
                    .placeholder(R.drawable.ic_pet_placeholder)
                    .error(R.drawable.ic_pet_placeholder)
                    .centerCrop()
                    .into(holder.ivPetImage);
        } else {
            holder.ivPetImage.setImageResource(R.drawable.ic_pet_placeholder);
        }
    }

    private void toggleLike(FoodModel food, ImageView heartIcon) {
        if (currentUserEmail == null || food.getFoodId() == null) {
            Toast.makeText(context, "Please login to like", Toast.LENGTH_SHORT).show();
            return;
        }

        String foodId = food.getFoodId();
        boolean currentlyLiked = likedFoodIds.contains(foodId);

        // Animation
        ScaleAnimation scaleAnimation = new ScaleAnimation(0.7f, 1.0f, 0.7f, 1.0f,
                Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
        scaleAnimation.setDuration(200);
        heartIcon.startAnimation(scaleAnimation);

        if (currentlyLiked) {
            // Unlike
            likedFoodIds.remove(foodId);
            heartIcon.setImageResource(R.drawable.ic_heart_outline);
            removeLikeFromFirestore(foodId);
        } else {
            // Like
            likedFoodIds.add(foodId);
            heartIcon.setImageResource(R.drawable.ic_heart_filled);
            addLikeToFirestore(food);
        }
    }

    private void addLikeToFirestore(FoodModel food) {
        Map<String, Object> likeData = new HashMap<>();
        likeData.put("userEmail", currentUserEmail);
        likeData.put("foodId", food.getFoodId());
        likeData.put("petName", food.getPetName());
        likeData.put("foodType", food.getFoodType());
        likeData.put("petImageUrl", food.getPetImageUrl() != null ? food.getPetImageUrl() : food.getPetImage());
        likeData.put("timestamp", System.currentTimeMillis());

        db.collection("liked_food")
                .document(currentUserEmail + "_" + food.getFoodId())
                .set(likeData)
                .addOnFailureListener(e -> Log.e(TAG, "Error saving like", e));
    }

    private void removeLikeFromFirestore(String foodId) {
        db.collection("liked_food")
                .document(currentUserEmail + "_" + foodId)
                .delete()
                .addOnFailureListener(e -> Log.e(TAG, "Error removing like", e));
    }

    private void setupFoodTypeBadge(TextView tv, String type) {
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(24f);
        
        int color;
        if (type == null) {
            color = ContextCompat.getColor(context, R.color.brand_primary);
        } else {
            switch (type.toLowerCase()) {
                case "breakfast": color = ContextCompat.getColor(context, R.color.brand_primary); break;
                case "lunch": color = ContextCompat.getColor(context, R.color.brand_secondary); break;
                case "dinner": color = ContextCompat.getColor(context, R.color.brand_accent); break;
                default: color = ContextCompat.getColor(context, R.color.brand_text_secondary); break;
            }
        }
        shape.setColor(color);
        tv.setBackground(shape);
    }

    @Override
    public int getItemCount() {
        return foodList.size();
    }

    public static class FoodViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPetImage, ivLikeHeart;
        TextView tvPetName, tvFoodType, tvDescription;

        public FoodViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPetImage = itemView.findViewById(R.id.ivPetImage);
            ivLikeHeart = itemView.findViewById(R.id.ivLikeHeart);
            tvPetName = itemView.findViewById(R.id.tvPetName);
            tvFoodType = itemView.findViewById(R.id.tvFoodType);
            tvDescription = itemView.findViewById(R.id.tvDescription);
        }
    }
}
