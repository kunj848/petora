package com.example.pet;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.pet.models.Pet;

public class PetDetailsAdminActivity extends AppCompatActivity {

    private static final String TAG = "PetDetailsAdminActivity";
    private ImageView ivPetImage;
    private TextView tvName, tvInfo, tvFullDetails, tvContactDetails;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pet_details);

        initializeViews();
        loadPetData();
    }

    private void initializeViews() {
        ivPetImage = findViewById(R.id.ivPetDetailsImage);
        tvName = findViewById(R.id.tvDetailsPetName);
        tvInfo = findViewById(R.id.tvDetailsPetInfo);
        tvFullDetails = findViewById(R.id.tvFullDetails);
        tvContactDetails = findViewById(R.id.tvContactDetails);
    }

    private void loadPetData() {
        Pet pet = (Pet) getIntent().getSerializableExtra("pet_data");
        if (pet != null) {
            displayFromPetObject(pet);
        } else {
            // Try loading individual extras if object not found
            String petName = getIntent().getStringExtra("petName");
            if (petName != null) {
                tvName.setText(petName);
                tvInfo.setText(getIntent().getStringExtra("petInfo"));
                tvFullDetails.setText(getIntent().getStringExtra("fullDetails"));
                tvContactDetails.setText(getIntent().getStringExtra("contactDetails"));
                String imageBase64 = getIntent().getStringExtra("imageBase64");
                if (imageBase64 != null) decodeAndSetImage(imageBase64);
            }
        }
    }

    private void displayFromPetObject(Pet pet) {
        tvName.setText(pet.getPetName() != null ? pet.getPetName() : "Unknown");
        tvInfo.setText((pet.getBreed() != null ? pet.getBreed() : "Unknown") + " | " + pet.getAge());

        StringBuilder details = new StringBuilder();
        details.append("Color: ").append(pet.getColor() != null ? pet.getColor() : "N/A").append("\n");
        details.append("Size: ").append(pet.getSize() != null ? pet.getSize() : "N/A").append("\n");
        details.append("Gender: ").append(pet.getGender() != null ? pet.getGender() : "N/A").append("\n");
        details.append("Location: ").append(pet.getLocation() != null ? pet.getLocation() : "N/A").append("\n");
        details.append("Description: ").append(pet.getDescription() != null ? pet.getDescription() : "No description available.");
        tvFullDetails.setText(details.toString());

//        tvContactDetails.setText("Contact: " + (pet.getContactInfo() != null ? pet.getContactInfo() : "No contact info"));

        String imageData = pet.getImageBase64();
        if (imageData == null || imageData.isEmpty()) imageData = pet.getImageUrl();

        if (imageData != null && !imageData.isEmpty()) {
            if (imageData.startsWith("http")) {
                com.bumptech.glide.Glide.with(this).load(imageData).into(ivPetImage);
            } else {
                decodeAndSetImage(imageData);
            }
        } else {
            ivPetImage.setImageResource(R.drawable.ic_pet_placeholder);
        }
    }

    private void decodeAndSetImage(String base64) {
        try {
            byte[] decodedString = Base64.decode(base64, Base64.DEFAULT);
            Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
            ivPetImage.setImageBitmap(decodedByte);
        } catch (Exception e) {
            Log.e(TAG, "Error decoding image", e);
            ivPetImage.setImageResource(R.drawable.ic_pet_placeholder);
        }
    }
}
