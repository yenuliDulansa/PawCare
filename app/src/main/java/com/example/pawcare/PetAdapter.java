package com.example.pawcare;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.squareup.picasso.Picasso;

import java.io.File;
import java.util.ArrayList;

import de.hdodenhof.circleimageview.CircleImageView;

/**
 * PetAdapter — FIXED v2
 *
 * Fix: Photo loading now handles three cases:
 *   1. Firebase Storage URL  (starts with "https://")  → Picasso loads directly
 *   2. Local file path       (starts with "/")         → converted to file:// URI
 *   3. Content URI string    (starts with "content://") → loaded as Uri
 *   4. Empty/null            → shows placeholder icon
 *
 * Previously photos weren't loading because local file paths weren't being
 * converted to proper URIs before being passed to Picasso.
 */
public class PetAdapter extends ArrayAdapter<Pet> {

    private final Context        context;
    private final ArrayList<Pet> petList;

    public PetAdapter(Context context, ArrayList<Pet> petList) {
        super(context, R.layout.list_item_pet, petList);
        this.context = context;
        this.petList = petList;
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.list_item_pet, parent, false);
            holder           = new ViewHolder();
            holder.ivPhoto   = convertView.findViewById(R.id.ivPetPhoto);
            holder.tvName    = convertView.findViewById(R.id.tvPetName);
            holder.tvSpecies = convertView.findViewById(R.id.tvPetSpecies);
            holder.tvDob     = convertView.findViewById(R.id.tvPetDob);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Pet pet = petList.get(position);
        holder.tvName.setText(pet.getName() != null ? pet.getName() : "");
        holder.tvSpecies.setText(pet.getSpeciesBreed());
        holder.tvDob.setText("Born: " + (pet.getDob() != null && !pet.getDob().isEmpty()
                ? pet.getDob() : "Unknown"));

        // ── FIX: smart photo loading ──────────────────────────────────────
        loadPhoto(holder.ivPhoto, pet.getPhotoUrl());

        return convertView;
    }

    /**
     * Loads a photo into a CircleImageView from any source:
     * https:// URL, content:// URI, /path/to/file, or null.
     */
    public static void loadPhoto(CircleImageView imageView, String photoUrl) {
        if (photoUrl == null || photoUrl.isEmpty()) {
            imageView.setImageResource(R.drawable.ic_pet_placeholder);
            return;
        }

        try {
            if (photoUrl.startsWith("https://") || photoUrl.startsWith("http://")) {
                // Firebase Storage or remote URL
                Picasso.get()
                        .load(photoUrl)
                        .placeholder(R.drawable.ic_pet_placeholder)
                        .error(R.drawable.ic_pet_placeholder)
                        .into(imageView);

            } else if (photoUrl.startsWith("content://")) {
                // Content URI (from gallery picker)
                Picasso.get()
                        .load(Uri.parse(photoUrl))
                        .placeholder(R.drawable.ic_pet_placeholder)
                        .error(R.drawable.ic_pet_placeholder)
                        .into(imageView);

            } else if (photoUrl.startsWith("/")) {
                // Absolute file path → convert to file:// URI
                File file = new File(photoUrl);
                if (file.exists()) {
                    Picasso.get()
                            .load(file)
                            .placeholder(R.drawable.ic_pet_placeholder)
                            .error(R.drawable.ic_pet_placeholder)
                            .into(imageView);
                } else {
                    imageView.setImageResource(R.drawable.ic_pet_placeholder);
                }
            } else {
                imageView.setImageResource(R.drawable.ic_pet_placeholder);
            }
        } catch (Exception e) {
            imageView.setImageResource(R.drawable.ic_pet_placeholder);
        }
    }

    static class ViewHolder {
        CircleImageView ivPhoto;
        TextView        tvName;
        TextView        tvSpecies;
        TextView        tvDob;
    }
}
