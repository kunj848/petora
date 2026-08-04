package com.example.pet.adapters;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pet.R;
import com.example.pet.models.DoctorModel;

import java.util.List;

/**
 * MedicalAdapter - RecyclerView adapter for displaying doctors with animation, call, and WhatsApp feature.
 */
public class MedicalAdapter extends RecyclerView.Adapter<MedicalAdapter.ViewHolder> {

    private final List<DoctorModel> doctorList;

    public MedicalAdapter(List<DoctorModel> doctorList) {
        this.doctorList = doctorList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_medical, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DoctorModel doctor = doctorList.get(position);
        holder.tvDocName.setText(doctor.getName());
        holder.tvDocEmail.setText(doctor.getEmail());
        holder.tvDocContact.setText(doctor.getContact());

        // Handle Phone Icon Click
        holder.ivCall.setOnClickListener(v -> {
            String contact = doctor.getContact();
            if (contact != null && !contact.isEmpty()) {
                openDialer(v.getContext(), contact);
            } else {
                Toast.makeText(v.getContext(), "Contact number not available", Toast.LENGTH_SHORT).show();
            }
        });

        // Handle WhatsApp Icon Click
        holder.ivWhatsapp.setOnClickListener(v -> {
            String contact = doctor.getContact();
            if (contact != null && !contact.isEmpty()) {
                openWhatsApp(v.getContext(), contact);
            } else {
                Toast.makeText(v.getContext(), "Contact number not available", Toast.LENGTH_SHORT).show();
            }
        });

        // Simple Fade-In Animation
        setAnimation(holder.itemView, position);
    }

    /**
     * Opens the system dialer with the provided contact number.
     */
    private void openDialer(Context context, String phoneNumber) {
        try {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:" + phoneNumber));
            context.startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(context, "Could not open dialer", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Opens WhatsApp chat with the provided contact number and a pre-filled message.
     */
    private void openWhatsApp(Context context, String phoneNumber) {
        // Clean the phone number (remove spaces and symbols)
        String cleanNumber = phoneNumber.replaceAll("[^0-9]", "");
        
        // Add country code if it looks like a 10-digit Indian number
        if (cleanNumber.length() == 10) {
            cleanNumber = "91" + cleanNumber;
        }

        try {
            String message = "Hello Doctor, I need consultation regarding my pet.";
            String url = "https://wa.me/" + cleanNumber + "?text=" + Uri.encode(message);
            
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(url));
            context.startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(context, "WhatsApp not installed or error opening chat", Toast.LENGTH_SHORT).show();
        }
    }

    private void setAnimation(View viewToAnimate, int position) {
        Animation animation = AnimationUtils.loadAnimation(viewToAnimate.getContext(), android.R.anim.fade_in);
        animation.setDuration(500);
        viewToAnimate.startAnimation(animation);
    }

    @Override
    public int getItemCount() {
        return doctorList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDocName, tvDocEmail, tvDocContact;
        ImageView ivCall, ivWhatsapp;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDocName = itemView.findViewById(R.id.tvDocName);
            tvDocEmail = itemView.findViewById(R.id.tvDocEmail);
            tvDocContact = itemView.findViewById(R.id.tvDocContact);
            ivCall = itemView.findViewById(R.id.ivCall);
            ivWhatsapp = itemView.findViewById(R.id.ivWhatsapp);
        }
    }
}
