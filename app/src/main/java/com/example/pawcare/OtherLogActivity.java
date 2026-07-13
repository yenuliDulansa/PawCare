package com.example.pawcare;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class OtherLogActivity extends AppCompatActivity {

    private RecyclerView rvCustomCategories;
    private CustomCategoryAdapter adapter;
    private int petId;
    private String petName;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_other_logs);

        dbHelper = new DatabaseHelper(this);
        petId = getIntent().getIntExtra("pet_id", -1);
        petName = getIntent().getStringExtra("pet_name");

        rvCustomCategories = findViewById(R.id.rvCustomCategories);
        rvCustomCategories.setLayoutManager(new LinearLayoutManager(this));

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnAddCategory).setOnClickListener(v -> showAddCategoryDialog());

        loadCategories();
    }

    private void loadCategories() {
        List<CustomCategory> list = new ArrayList<>();
        Cursor c = dbHelper.getCustomCategories(petId);
        if (c != null) {
            while (c.moveToNext()) {
                int id = c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.COL_ID));
                String name = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_CATEGORY_NAME));
                list.add(new CustomCategory(id, name));
            }
            c.close();
        }
        adapter = new CustomCategoryAdapter(list);
        rvCustomCategories.setAdapter(adapter);
    }

    private void showAddCategoryDialog() {
        EditText etName = new EditText(this);
        etName.setHint("Category Name (e.g. Bath)");
        
        new AlertDialog.Builder(this)
                .setTitle("New Category")
                .setView(etName)
                .setPositiveButton("Add", (d, w) -> {
                    String name = etName.getText().toString().trim();
                    if (!name.isEmpty()) {
                        dbHelper.insertCustomCategory(petId, name);
                        loadCategories();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private static class CustomCategory {
        int id;
        String name;
        CustomCategory(int id, String name) { this.id = id; this.name = name; }
    }

    private class CustomCategoryAdapter extends RecyclerView.Adapter<CustomCategoryAdapter.ViewHolder> {
        private List<CustomCategory> categories;

        CustomCategoryAdapter(List<CustomCategory> categories) {
            this.categories = categories;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_log_category, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            CustomCategory category = categories.get(position);
            holder.tvName.setText(category.name);
            holder.ivIcon.setImageResource(android.R.drawable.ic_menu_edit);
            
            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(OtherLogActivity.this, CreateLogActivity.class);
                intent.putExtra("pet_id", petId);
                intent.putExtra("pet_name", petName);
                intent.putExtra("category", category.name);
                startActivity(intent);
            });

            holder.itemView.setOnLongClickListener(v -> {
                String[] options = {"Edit", "Delete"};
                new AlertDialog.Builder(OtherLogActivity.this)
                        .setTitle(category.name)
                        .setItems(options, (dialog, which) -> {
                            if (which == 0) { // Edit
                                EditText etName = new EditText(OtherLogActivity.this);
                                etName.setText(category.name);
                                new AlertDialog.Builder(OtherLogActivity.this)
                                        .setTitle("Edit Category")
                                        .setView(etName)
                                        .setPositiveButton("Save", (d, w) -> {
                                            String newName = etName.getText().toString().trim();
                                            if (!newName.isEmpty()) {
                                                dbHelper.getWritableDatabase().execSQL(
                                                        "UPDATE " + DatabaseHelper.TABLE_CUSTOM_CATEGORIES + 
                                                        " SET " + DatabaseHelper.COL_CATEGORY_NAME + "=? WHERE " + DatabaseHelper.COL_ID + "=?",
                                                        new Object[]{newName, category.id});
                                                loadCategories();
                                            }
                                        })
                                        .setNegativeButton("Cancel", null)
                                        .show();
                            } else { // Delete
                                new AlertDialog.Builder(OtherLogActivity.this)
                                        .setTitle("Delete Category")
                                        .setMessage("Are you sure you want to delete '" + category.name + "'?")
                                        .setPositiveButton("Delete", (d, w) -> {
                                            dbHelper.deleteCustomCategory(category.id);
                                            loadCategories();
                                        })
                                        .setNegativeButton("Cancel", null)
                                        .show();
                            }
                        })
                        .show();
                return true;
            });
        }

        @Override
        public int getItemCount() {
            return categories.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            android.widget.ImageView ivIcon;
            TextView tvName;

            ViewHolder(View itemView) {
                super(itemView);
                ivIcon = itemView.findViewById(R.id.ivIcon);
                tvName = itemView.findViewById(R.id.tvCategoryName);
            }
        }
    }
}
