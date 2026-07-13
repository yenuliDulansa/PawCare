package com.example.pawcare;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.squareup.picasso.Picasso;

import java.io.File;
import java.util.List;

public class LogAdapter extends RecyclerView.Adapter<LogAdapter.ViewHolder> {

    private Context context;
    private List<GeneralLog> logs;
    private OnLogActionListener listener;

    public interface OnLogActionListener {
        void onEditLog(GeneralLog log);
        void onDeleteLog(GeneralLog log);
    }

    public LogAdapter(Context context, List<GeneralLog> logs, OnLogActionListener listener) {
        this.context = context;
        this.logs = logs;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_general_log, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        GeneralLog log = logs.get(position);
        holder.tvDateTime.setText(log.getDateTime());
        holder.tvNote.setText(log.getNote());

        if (log.getPhotoPath() != null && !log.getPhotoPath().isEmpty()) {
            holder.ivPhoto.setVisibility(View.VISIBLE);
            Picasso.get().load(new File(log.getPhotoPath())).into(holder.ivPhoto);
        } else {
            holder.ivPhoto.setVisibility(View.GONE);
        }

        holder.btnEdit.setOnClickListener(v -> listener.onEditLog(log));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteLog(log));
    }

    @Override
    public int getItemCount() {
        return logs.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDateTime, tvNote;
        ImageView ivPhoto;
        Button btnEdit, btnDelete;

        ViewHolder(View itemView) {
            super(itemView);
            tvDateTime = itemView.findViewById(R.id.tvDateTime);
            tvNote = itemView.findViewById(R.id.tvNote);
            ivPhoto = itemView.findViewById(R.id.ivLogPhoto);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}