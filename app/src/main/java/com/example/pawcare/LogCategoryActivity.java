package com.example.pawcare;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class LogCategoryActivity extends AppCompatActivity {

    private EditText etSearch;
    private RecyclerView rvCategories;
    private CategoryAdapter adapter;
    private int petId;
    private String petName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_log_category);

        petId = getIntent().getIntExtra("pet_id", -1);
        petName = getIntent().getStringExtra("pet_name");

        etSearch = findViewById(R.id.etSearch);
        rvCategories = findViewById(R.id.rvCategories);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnClose).setOnClickListener(v -> finish());

        setupList();
        setupSearch();
    }

    private void setupList() {
        List<Category> categories = new ArrayList<>();
        // Specialized activities for Food and Medication
        categories.add(new Category("Food", android.R.drawable.ic_menu_today, FeedingLogActivity.class));
        categories.add(new Category("Medication", android.R.drawable.ic_menu_my_calendar, MedicationActivity.class));
        
        // Point Grooming directly to CreateLogActivity for immediate entry + reminder
        categories.add(new Category("Grooming", android.R.drawable.ic_menu_edit, CreateLogActivity.class));

        // Add custom categories from DB and direct them to CreateLogActivity
        Cursor c = new DatabaseHelper(this).getCustomCategories(petId);
        if (c != null) {
            while (c.moveToNext()) {
                String name = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_CATEGORY_NAME));
                categories.add(new Category(name, android.R.drawable.ic_menu_edit, CreateLogActivity.class));
            }
            c.close();
        }

        categories.add(new Category("Other", android.R.drawable.ic_input_add, OtherLogActivity.class));

        adapter = new CategoryAdapter(categories);
        rvCategories.setLayoutManager(new LinearLayoutManager(this));
        rvCategories.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        rvCategories.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        setupList(); // Refresh list to show new categories
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private static class Category {
        String name;
        int iconRes;
        Class<?> targetActivity;

        Category(String name, int iconRes, Class<?> targetActivity) {
            this.name = name;
            this.iconRes = iconRes;
            this.targetActivity = targetActivity;
        }
    }

    private class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {
        private List<Category> allCategories;
        private List<Category> filteredCategories;

        CategoryAdapter(List<Category> categories) {
            this.allCategories = new ArrayList<>(categories);
            this.filteredCategories = new ArrayList<>(categories);
        }

        void filter(String query) {
            filteredCategories.clear();
            if (query.isEmpty()) {
                filteredCategories.addAll(allCategories);
            } else {
                for (Category c : allCategories) {
                    if (c.name.toLowerCase().contains(query.toLowerCase())) {
                        filteredCategories.add(c);
                    }
                }
            }
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_log_category, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Category category = filteredCategories.get(position);
            holder.tvName.setText(category.name);
            holder.ivIcon.setImageResource(category.iconRes);
            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(LogCategoryActivity.this, category.targetActivity);
                intent.putExtra("pet_id", petId);
                intent.putExtra("pet_name", petName);
                intent.putExtra("category", category.name);
                startActivity(intent);
            });
        }

        @Override
        public int getItemCount() {
            return filteredCategories.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            ImageView ivIcon;
            TextView tvName;

            ViewHolder(View itemView) {
                super(itemView);
                ivIcon = itemView.findViewById(R.id.ivIcon);
                tvName = itemView.findViewById(R.id.tvCategoryName);
            }
        }
    }
}
