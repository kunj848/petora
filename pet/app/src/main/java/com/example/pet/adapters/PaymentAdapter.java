package com.example.pet.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pet.R;
import com.example.pet.models.Payment;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

/**
 * Payment Adapter for RecyclerView
 */
public class PaymentAdapter extends RecyclerView.Adapter<PaymentAdapter.ViewHolder> {

    private final List<Payment> payments;

    public PaymentAdapter(List<Payment> payments) {
        this.payments = payments;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_payment, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Payment payment = payments.get(position);

        if (payment != null) {
            // Set amount
            if (payment.getAmount() != null) {
                holder.tvAmount.setText(String.format("$%.2f", payment.getAmount()));
            } else {
                holder.tvAmount.setText("$0.00");
            }

            // Set payment method
            holder.tvPaymentMethod.setText(payment.getPaymentMethod() != null ? payment.getPaymentMethod() : "Unknown");

            // Set status
            holder.tvPaymentStatus.setText(payment.getStatus() != null ? payment.getStatus() : "Unknown");

            // Set date
            if (payment.getPaymentDate() != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.US);
                String dateString = sdf.format(payment.getPaymentDate().toDate());
                holder.tvPaymentDate.setText("Date: " + dateString);
            } else {
                holder.tvPaymentDate.setText("Date: N/A");
            }

            // Set description
            holder.tvDescription.setText(payment.getDescription() != null ? payment.getDescription() : "No description");
        }
    }

    @Override
    public int getItemCount() {
        return payments.size();
    }

    /**
     * ViewHolder for Payment items
     */
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvAmount;
        TextView tvPaymentMethod;
        TextView tvPaymentStatus;
        TextView tvPaymentDate;
        TextView tvDescription;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            tvPaymentMethod = itemView.findViewById(R.id.tvPaymentMethod);
            tvPaymentStatus = itemView.findViewById(R.id.tvPaymentStatus);
            tvPaymentDate = itemView.findViewById(R.id.tvPaymentDate);
            tvDescription = itemView.findViewById(R.id.tvDescription);
        }
    }
}

