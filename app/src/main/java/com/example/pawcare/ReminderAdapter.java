package com.example.pawcare;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import java.util.ArrayList;

/**
 * ReminderAdapter — FIXED v2
 *
 * Each vaccination reminder is shown as its own separate card.
 * - Green urgency bar + green badge  → upcoming (due in future)
 * - Red urgency bar + red badge      → overdue (due date already passed)
 * - Clinic shown when available
 * - Pet species shown as emoji prefix on pet name
 */
public class ReminderAdapter extends ArrayAdapter<ReminderItem> {

    private final Context               context;
    private final ArrayList<ReminderItem> items;

    public ReminderAdapter(Context context, ArrayList<ReminderItem> items) {
        super(context, R.layout.list_item_reminder, items);
        this.context = context;
        this.items   = items;
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.list_item_reminder, parent, false);
            holder                  = new ViewHolder();
            holder.viewUrgency      = convertView.findViewById(R.id.viewUrgency);
            holder.tvPetName        = convertView.findViewById(R.id.tvReminderPetName);
            holder.tvVaccineName    = convertView.findViewById(R.id.tvReminderVaccineName);
            holder.tvClinic         = convertView.findViewById(R.id.tvReminderClinic);
            holder.tvDueDate        = convertView.findViewById(R.id.tvReminderDueDate);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        ReminderItem item = items.get(position);

        // Pet name with species emoji prefix
        String emoji = speciesEmoji(item.getPetSpecies());
        holder.tvPetName.setText(emoji + " " + item.getPetName());

        // Vaccine name
        holder.tvVaccineName.setText("💉 " + item.getVaccineName());

        // Clinic (hide if empty)
        if (item.getClinic() != null && !item.getClinic().isEmpty()) {
            holder.tvClinic.setText("📍 " + item.getClinic());
            holder.tvClinic.setVisibility(View.VISIBLE);
        } else {
            holder.tvClinic.setVisibility(View.GONE);
        }

        // Due date
        holder.tvDueDate.setText(formatShortDate(item.getNextDue()));

        // Color: red if overdue, green if upcoming
        int color = item.isOverdue()
                ? Color.parseColor("#D32F2F")   // red
                : Color.parseColor("#1D9E75");  // brand green

        holder.viewUrgency.setBackgroundColor(color);

        // Also tint the badge background behind the due date
        View badge = (View) holder.tvDueDate.getParent();
        badge.setBackgroundColor(color);

        return convertView;
    }

    /** Convert DD/MM/YYYY → DD/MM/YY for compact badge display */
    private String formatShortDate(String date) {
        if (date == null || date.isEmpty()) return "—";
        // e.g. "12/08/2026" → "12/08/26"
        String[] parts = date.split("/");
        if (parts.length == 3 && parts[2].length() == 4) {
            return parts[0] + "/" + parts[1] + "/" + parts[2].substring(2);
        }
        return date;
    }

    /** Returns an emoji matching the pet's species */
    private String speciesEmoji(String species) {
        if (species == null) return "🐾";
        switch (species.toLowerCase()) {
            case "dog":     return "🐶";
            case "cat":     return "🐱";
            case "bird":    return "🐦";
            case "rabbit":  return "🐰";
            case "fish":    return "🐟";
            case "hamster": return "🐹";
            default:        return "🐾";
        }
    }

    static class ViewHolder {
        View     viewUrgency;
        TextView tvPetName;
        TextView tvVaccineName;
        TextView tvClinic;
        TextView tvDueDate;
    }
}
