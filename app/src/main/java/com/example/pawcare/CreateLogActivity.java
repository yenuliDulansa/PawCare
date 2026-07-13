package com.example.pawcare;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.squareup.picasso.Picasso;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class CreateLogActivity extends AppCompatActivity {

    private TextView tvTitle;
    private EditText etDateTime, etNote;
    private ImageView ivLogPhoto;
    private SwitchMaterial switchReminder;
    private int petId;
    private String category;
    private DatabaseHelper dbHelper;
    private Calendar calendar = Calendar.getInstance();
    private final SimpleDateFormat dateTimeFormat = new SimpleDateFormat("dd MMM yyyy hh:mm a", Locale.getDefault());
    
    private String mode = "create";
    private int logId = -1;
    private String selectedPhotoPath = null;
    private Integer folderId = null;

    private final ActivityResultLauncher<String> imagePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedPhotoPath = saveImageLocally(uri);
                    if (selectedPhotoPath != null) {
                        ivLogPhoto.setVisibility(View.VISIBLE);
                        Picasso.get().load(new File(selectedPhotoPath)).into(ivLogPhoto);
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_log);

        dbHelper = new DatabaseHelper(this);
        petId = getIntent().getIntExtra("pet_id", -1);
        category = getIntent().getStringExtra("category");
        mode = getIntent().getStringExtra("mode");
        if (getIntent().hasExtra("folder_id")) {
            int fid = getIntent().getIntExtra("folder_id", -1);
            if (fid != -1) folderId = fid;
        }
        if (mode == null) mode = "create";

        tvTitle = findViewById(R.id.tvTitle);
        etDateTime = findViewById(R.id.etDateTime);
        etNote = findViewById(R.id.etNote);
        ivLogPhoto = findViewById(R.id.ivLogPhoto);
        switchReminder = findViewById(R.id.switchReminder);

        if ("edit".equals(mode)) {
            logId = getIntent().getIntExtra("log_id", -1);
            tvTitle.setText("Edit " + category + " Log");
            etDateTime.setText(getIntent().getStringExtra("date_time"));
            etNote.setText(getIntent().getStringExtra("note"));
            selectedPhotoPath = getIntent().getStringExtra("photo_path");
            if (selectedPhotoPath != null && !selectedPhotoPath.isEmpty()) {
                ivLogPhoto.setVisibility(View.VISIBLE);
                Picasso.get().load(new File(selectedPhotoPath)).into(ivLogPhoto);
            }
            // Reminders for existing logs are complex to track here, 
            // so we disable the switch in edit mode for now.
            switchReminder.setVisibility(View.GONE);
        } else {
            tvTitle.setText("Create " + category + " Log");
            etDateTime.setText(dateTimeFormat.format(calendar.getTime()));
        }

        etDateTime.setOnClickListener(v -> showDateTimePicker());
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnSave).setOnClickListener(v -> saveLog());
        findViewById(R.id.btnAddImage).setOnClickListener(v -> imagePickerLauncher.launch("image/*"));

        setupBottomNav();
    }

    private String saveImageLocally(Uri uri) {
        try {
            InputStream is = getContentResolver().openInputStream(uri);
            File dir = new File(getFilesDir(), "log_photos");
            if (!dir.exists()) dir.mkdirs();
            File file = new File(dir, "log_" + System.currentTimeMillis() + ".jpg");
            FileOutputStream os = new FileOutputStream(file);
            byte[] buf = new byte[1024];
            int len;
            while ((len = is.read(buf)) > 0) os.write(buf, 0, len);
            os.close();
            is.close();
            return file.getAbsolutePath();
        } catch (Exception e) {
            return null;
        }
    }

    private void showDateTimePicker() {
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            calendar.set(Calendar.YEAR, year);
            calendar.set(Calendar.MONTH, month);
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            
            new TimePickerDialog(this, (view1, hourOfDay, minute) -> {
                calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                calendar.set(Calendar.MINUTE, minute);
                etDateTime.setText(dateTimeFormat.format(calendar.getTime()));
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), false).show();
            
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void saveLog() {
        String dateTime = etDateTime.getText().toString();
        String note = etNote.getText().toString();
        
        long result;
        if ("edit".equals(mode)) {
            result = dbHelper.updateGeneralLog(logId, dateTime, selectedPhotoPath, note);
        } else {
            result = dbHelper.insertGeneralLog(petId, category, dateTime, selectedPhotoPath, note, folderId);
            
            // Handle Reminder if checked
            if (result > 0 && switchReminder.isChecked()) {
                scheduleLogReminder();
            }
        }

        if (result > 0) {
            Toast.makeText(this, category + " log saved!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error saving log", Toast.LENGTH_SHORT).show();
        }
    }

    private void scheduleLogReminder() {
        String title = "⏰ " + category + " Reminder";
        String body = "Time for " + category + " (Note: " + etNote.getText().toString() + ")";
        
        // Use the calendar timestamp directly to avoid parsing issues
        NotificationHelper.scheduleReminderAt(this, title, body, calendar.getTimeInMillis(), "log_" + System.currentTimeMillis());
    }

    private void setupBottomNav() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_home);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, HomeActivity.class));
                return true;
            } else if (id == R.id.nav_ai) {
                startActivity(new Intent(this, AIChatActivity.class));
                return true;
            } else if (id == R.id.nav_reminders) {
                startActivity(new Intent(this, RemindersActivity.class));
                return true;
            }
            return false;
        });
    }
}
