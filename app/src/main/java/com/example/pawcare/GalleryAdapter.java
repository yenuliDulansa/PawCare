package com.example.pawcare;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.squareup.picasso.Picasso;

import java.io.File;
import java.util.ArrayList;

public class GalleryAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_PHOTO  = 1;

    private final Context context;
    private final ArrayList<Object> items;
    private final OnPhotoClickListener listener;

    public interface OnPhotoClickListener {
        void onPhotoClick(PetPhoto photo);
    }

    public GalleryAdapter(Context context, ArrayList<Object> items, OnPhotoClickListener listener) {
        this.context = context;
        this.items = items;
        this.listener = listener;
    }

    @Override
    public int getItemViewType(int position) {
        return (items.get(position) instanceof String) ? TYPE_HEADER : TYPE_PHOTO;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_HEADER) {
            View v = LayoutInflater.from(context).inflate(R.layout.item_gallery_header, parent, false);
            return new HeaderViewHolder(v);
        } else {
            View v = LayoutInflater.from(context).inflate(R.layout.item_gallery_photo, parent, false);
            return new PhotoViewHolder(v);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof HeaderViewHolder) {
            ((HeaderViewHolder) holder).tvMonth.setText((String) items.get(position));
        } else {
            PetPhoto photo = (PetPhoto) items.get(position);
            PhotoViewHolder ph = (PhotoViewHolder) holder;
            
            String path = photo.getPhotoPath();
            if (path.startsWith("/")) {
                Picasso.get().load(new File(path)).into(ph.ivThumbnail);
            } else {
                Picasso.get().load(Uri.parse(path)).into(ph.ivThumbnail);
            }
            
            ph.itemView.setOnClickListener(v -> listener.onPhotoClick(photo));
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class HeaderViewHolder extends RecyclerView.ViewHolder {
        TextView tvMonth;
        public HeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMonth = itemView.findViewById(R.id.tvMonthHeader);
        }
    }

    public static class PhotoViewHolder extends RecyclerView.ViewHolder {
        ImageView ivThumbnail;
        public PhotoViewHolder(@NonNull View itemView) {
            super(itemView);
            ivThumbnail = itemView.findViewById(R.id.ivThumbnail);
        }
    }

    // Helper to setup span size lookup for GridLayoutManager
    public static void setupSpanSizeLookup(GridLayoutManager layoutManager, GalleryAdapter adapter) {
        layoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                return adapter.getItemViewType(position) == TYPE_HEADER ? layoutManager.getSpanCount() : 1;
            }
        });
    }
}
