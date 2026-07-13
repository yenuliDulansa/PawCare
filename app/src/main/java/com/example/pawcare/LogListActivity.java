package com.example.pawcare;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class LogListActivity extends AppCompatActivity implements LogAdapter.OnLogActionListener {

    private RecyclerView rvLogs;
    private TextView tvEmpty;
    private LogAdapter adapter;
    private List<GeneralLog> logList = new ArrayList<>();
    private DatabaseHelper dbHelper;
    private int petId;
    private String category;
    private Integer folderId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_log_list);

        dbHelper = new DatabaseHelper(this);
        petId = getIntent().getIntExtra("pet_id", -1);
        category = getIntent().getStringExtra("category");
        if (getIntent().hasExtra("folder_id")) {
            int fid = getIntent().getIntExtra("folder_id", -1);
            if (fid != -1) folderId = fid;
        }

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(category + " Logs");
        }

        rvLogs = findViewById(R.id.rvLogs);
        tvEmpty = findViewById(R.id.tvEmpty);
        rvLogs.setLayoutManager(new LinearLayoutManager(this));
        
        adapter = new LogAdapter(this, logList, this);
        rvLogs.setAdapter(adapter);

        findViewById(R.id.btnCreateLog).setOnClickListener(v -> {
            Intent intent = new Intent(this, CreateLogActivity.class);
            intent.putExtra("pet_id", petId);
            intent.putExtra("category", category);
            if (folderId != null) intent.putExtra("folder_id", (int)folderId);
            startActivity(intent);
        });

        loadLogs();
    }

    private void loadLogs() {
        logList.clear();
        Cursor c = dbHelper.getGeneralLogs(petId, category, folderId);
        if (c != null) {
            while (c.moveToNext()) {
                logList.add(new GeneralLog(
                        c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.COL_ID)),
                        c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.COL_PET_ID)),
                        c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_LOG_CATEGORY)),
                        c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_DATE_TIME)),
                        c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_PHOTO_PATH)),
                        c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_NOTE))
                ));
            }
            c.close();
        }
        adapter.notifyDataSetChanged();
        tvEmpty.setVisibility(logList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadLogs();
    }

    @Override
    public void onEditLog(GeneralLog log) {
        Intent intent = new Intent(this, CreateLogActivity.class);
        intent.putExtra("mode", "edit");
        intent.putExtra("log_id", log.getId());
        intent.putExtra("pet_id", petId);
        intent.putExtra("category", category);
        intent.putExtra("date_time", log.getDateTime());
        intent.putExtra("note", log.getNote());
        intent.putExtra("photo_path", log.getPhotoPath());
        if (folderId != null) intent.putExtra("folder_id", (int)folderId);
        startActivity(intent);
    }

    @Override
    public void onDeleteLog(GeneralLog log) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Log")
                .setMessage("Are you sure you want to delete this log?")
                .setPositiveButton("Delete", (d, w) -> {
                    dbHelper.getWritableDatabase().delete(DatabaseHelper.TABLE_GENERAL_LOGS,
                            DatabaseHelper.COL_ID + "=?", new String[]{String.valueOf(log.getId())});
                    loadLogs();
                    Toast.makeText(this, "Log deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}