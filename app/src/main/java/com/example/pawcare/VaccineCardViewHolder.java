package com.example.pawcare;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * VaccineCardViewHolder — Helper to create and add vaccine cards to a LinearLayout
 * Used by PetProfileActivity to display vaccines as individual cards instead of a ListView
 */
public class VaccineCardViewHolder {

    public interface OnDeleteClickListener {
        void onDeleteClick();
    }

    public interface OnEditClickListener {
        void onEditClick();
    }

    public static void createAndAddCard(Context context, LinearLayout container, Vaccine vaccine,
                                        OnDeleteClickListener deleteListener, OnEditClickListener editListener) {
        // Inflate the vaccine card layout
        View cardView = LayoutInflater.from(context)
                .inflate(R.layout.list_item_vaccine, container, false);

        // Find views in the inflated card
        TextView tvVaccineName = cardView.findViewById(R.id.tvVaccineName);
        TextView tvDateGiven   = cardView.findViewById(R.id.tvDateGiven);
        TextView tvClinic      = cardView.findViewById(R.id.tvClinic);
        TextView tvNextDue     = cardView.findViewById(R.id.tvNextDue);
        ImageButton btnEdit    = cardView.findViewById(R.id.btnEditVaccine);
        ImageButton btnDelete  = cardView.findViewById(R.id.btnDeleteVaccine);

        // Populate card data
        tvVaccineName.setText(vaccine.getVaccineName() != null ? vaccine.getVaccineName() : "");
        tvDateGiven.setText("Given: " + (vaccine.getDateGiven() != null ? vaccine.getDateGiven() : "Unknown"));
        tvClinic.setText(vaccine.getClinic() != null ? vaccine.getClinic() : "");
        if (vaccine.getNextDue() != null && !vaccine.getNextDue().isEmpty()) {
            tvNextDue.setText("Due: " + vaccine.getNextDue());
            tvNextDue.setVisibility(View.VISIBLE);
        }

        // Set button listeners
        btnEdit.setOnClickListener(v -> editListener.onEditClick());
        btnDelete.setOnClickListener(v -> deleteListener.onDeleteClick());

        // Add card to container
        container.addView(cardView);
    }
}
