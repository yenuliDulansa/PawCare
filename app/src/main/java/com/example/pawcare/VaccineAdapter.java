package com.example.pawcare;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;

import java.util.ArrayList;

/**
 * VaccineAdapter — FIXED v2
 *
 * Fix: Added OnEditClickListener interface so each vaccination row
 *      has BOTH a delete button AND an edit button.
 *      The edit button launches AddVaccineActivity in edit mode.
 */
public class VaccineAdapter extends ArrayAdapter<Vaccine> {

    public interface OnDeleteClickListener { void onDelete(Vaccine vaccine); }
    public interface OnEditClickListener   { void onEdit(Vaccine vaccine);   }

    private final Context              context;
    private final ArrayList<Vaccine>   vaccineList;
    private final OnDeleteClickListener deleteListener;
    private final OnEditClickListener   editListener;

    public VaccineAdapter(Context context, ArrayList<Vaccine> list,
                          OnDeleteClickListener deleteListener,
                          OnEditClickListener editListener) {
        super(context, R.layout.list_item_vaccine, list);
        this.context        = context;
        this.vaccineList    = list;
        this.deleteListener = deleteListener;
        this.editListener   = editListener;
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView  = LayoutInflater.from(context)
                    .inflate(R.layout.list_item_vaccine, parent, false);
            holder              = new ViewHolder();
            holder.tvVaccineName = convertView.findViewById(R.id.tvVaccineName);
            holder.tvDateGiven   = convertView.findViewById(R.id.tvDateGiven);
            holder.tvClinic      = convertView.findViewById(R.id.tvClinic);
            holder.tvNextDue     = convertView.findViewById(R.id.tvNextDue);
            holder.btnDelete     = convertView.findViewById(R.id.btnDeleteVaccine);
            holder.btnEdit       = convertView.findViewById(R.id.btnEditVaccine);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Vaccine v = vaccineList.get(position);

        holder.tvVaccineName.setText(v.getVaccineName());
        holder.tvDateGiven.setText("Given: " + (v.getDateGiven().isEmpty() ? "—" : v.getDateGiven()));
        holder.tvClinic.setText(v.getClinic() != null && !v.getClinic().isEmpty()
                ? "📍 " + v.getClinic() : "");

        if (v.getNextDue() != null && !v.getNextDue().isEmpty()) {
            holder.tvNextDue.setText("Due: " + v.getNextDue());
            holder.tvNextDue.setVisibility(View.VISIBLE);
        } else {
            holder.tvNextDue.setVisibility(View.GONE);
        }

        holder.btnDelete.setOnClickListener(view -> {
            if (deleteListener != null) deleteListener.onDelete(v);
        });

        holder.btnEdit.setOnClickListener(view -> {
            if (editListener != null) editListener.onEdit(v);
        });

        return convertView;
    }

    static class ViewHolder {
        TextView    tvVaccineName, tvDateGiven, tvClinic, tvNextDue;
        ImageButton btnDelete, btnEdit;
    }
}
