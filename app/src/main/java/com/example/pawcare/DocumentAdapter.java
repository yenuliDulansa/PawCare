package com.example.pawcare;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.util.ArrayList;

public class DocumentAdapter extends RecyclerView.Adapter<DocumentAdapter.ViewHolder> {

    private final Context context;
    private final ArrayList<Object> items;
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onFolderClick(DocumentFolder folder);
        void onDocumentClick(PetDocument document);
        void onPhotoClick(PetPhoto photo);
        void onLogClick(GeneralLog log);
    }

    public DocumentAdapter(Context context, ArrayList<Object> items, OnItemClickListener listener) {
        this.context = context;
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_document, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Object item = items.get(position);
        if (item instanceof DocumentFolder) {
            DocumentFolder folder = (DocumentFolder) item;
            holder.tvName.setText(folder.getFolderName());
            holder.tvDate.setText("Created on " + folder.getCreatedDate());
            holder.ivIcon.setImageResource(android.R.drawable.ic_menu_agenda); // Folder icon
            holder.ivIcon.setColorFilter(context.getResources().getColor(R.color.brand_green));
            holder.itemView.setOnClickListener(v -> listener.onFolderClick(folder));
        } else if (item instanceof PetDocument) {
            PetDocument doc = (PetDocument) item;
            holder.tvName.setText(doc.getTitle());
            holder.tvDate.setText("Uploaded on " + doc.getUploadedDate());
            
            // Icon based on type
            if ("image".equalsIgnoreCase(doc.getFileType()) || doc.getFilePath().endsWith(".jpg") || doc.getFilePath().endsWith(".png")) {
                holder.ivIcon.setImageResource(R.drawable.ic_image);
            } else {
                holder.ivIcon.setImageResource(android.R.drawable.ic_menu_save); // File icon
            }
            holder.ivIcon.setColorFilter(context.getResources().getColor(R.color.gray));
            holder.itemView.setOnClickListener(v -> listener.onDocumentClick(doc));
        } else if (item instanceof PetPhoto) {
            PetPhoto photo = (PetPhoto) item;
            String fileName = new File(photo.getPhotoPath()).getName();
            holder.tvName.setText(fileName);
            holder.tvDate.setText("Uploaded on " + photo.getUploadedDate());
            holder.ivIcon.setImageResource(R.drawable.ic_image);
            holder.ivIcon.setColorFilter(context.getResources().getColor(R.color.gray));
            holder.itemView.setOnClickListener(v -> listener.onPhotoClick(photo));
        } else if (item instanceof GeneralLog) {
            GeneralLog log = (GeneralLog) item;
            holder.tvName.setText(log.getCategory() + " Log");
            holder.tvDate.setText(log.getDateTime());
            holder.ivIcon.setImageResource(android.R.drawable.ic_menu_edit);
            holder.ivIcon.setColorFilter(context.getResources().getColor(R.color.gray));
            holder.itemView.setOnClickListener(v -> listener.onLogClick(log));
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivIcon;
        TextView tvName, tvDate;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.ivIcon);
            tvName = itemView.findViewById(R.id.tvName);
            tvDate = itemView.findViewById(R.id.tvDate);
        }
    }
}
