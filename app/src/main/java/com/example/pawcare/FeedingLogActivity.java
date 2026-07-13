package com.example.pawcare;

import android.app.TimePickerDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;

import androidx.core.content.ContextCompat;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class FeedingLogActivity extends AppCompatActivity {

    private LinearLayout layoutSchedules, layoutQuickLog, layoutHistory;
    private int petId;
    private String petName;
    private DatabaseHelper dbHelper;
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feeding_log);

        petId = getIntent().getIntExtra("pet_id", -1);
        petName = getIntent().getStringExtra("pet_name");
        dbHelper = new DatabaseHelper(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(petName + "'s Feeding");
        }

        layoutSchedules = findViewById(R.id.layoutSchedules);
        layoutQuickLog = findViewById(R.id.layoutQuickLog);
        layoutHistory = findViewById(R.id.layoutHistory);

        findViewById(R.id.btnAddSchedule).setOnClickListener(v -> showAddTimeDialog());

        loadData();
    }

    private void loadData() {
        loadSchedules();
        loadHistory();
    }

    private void loadSchedules() {
        layoutSchedules.removeAllViews();
        layoutQuickLog.removeAllViews();
        
        Cursor c = dbHelper.getFeedingSchedules(petId);
        if (c != null) {
            if (c.moveToFirst()) {
                do {
                    int id = c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.COL_ID));
                    String time = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_TIME));
                    
                    // Add to Recurring list
                    addScheduleRow(id, time);
                    
                    // Add to Quick Log
                    addQuickLogRow(time);
                } while (c.moveToNext());
            }
            c.close();
        }
    }

    private void addScheduleRow(int id, String time) {
        View v = LayoutInflater.from(this).inflate(android.R.layout.simple_list_item_1, layoutSchedules, false);
        TextView tv = v.findViewById(android.R.id.text1);
        tv.setText(time);
        v.setOnLongClickListener(view -> {
            new AlertDialog.Builder(this)
                    .setTitle("Remove Schedule")
                    .setMessage("Remove " + time + " from recurring times?")
                    .setPositiveButton("Remove", (d, w) -> {
                        dbHelper.deleteFeedingSchedule(id);
                        loadSchedules();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            return true;
        });
        layoutSchedules.addView(v);
    }

    private void addQuickLogRow(String time) {
        CardView card = new CardView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, 16);
        card.setLayoutParams(params);
        card.setRadius(24);
        card.setCardElevation(2);

        LinearLayout layout = new LinearLayout(this);
        layout.setPadding(32, 32, 32, 32);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.setGravity(android.view.Gravity.CENTER_VERTICAL);

        TextView tv = new TextView(this);
        tv.setText(time + " Feeding");
        tv.setTypeface(null, android.graphics.Typeface.BOLD);
        tv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        Button btn = new Button(this);
        btn.setText("Mark Done");
        btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(ContextCompat.getColor(this, R.color.brand_green)));
        btn.setOnClickListener(v -> showLogFeedingDialog(time));

        layout.addView(tv);
        layout.addView(btn);
        card.addView(layout);
        layoutQuickLog.addView(card);
    }

    private void loadHistory() {
        layoutHistory.removeAllViews();
        Cursor c = dbHelper.getFeedingLogs(petId);
        if (c != null) {
            if (c.moveToFirst()) {
                do {
                    String food = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_FOOD_TYPE));
                    String amount = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_AMOUNT));
                    String time = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_TIME));
                    String loggedAt = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_LOGGED_TIME));
                    
                    addHistoryRow(food, amount, time, loggedAt);
                } while (c.moveToNext());
            }
            c.close();
        }
    }

    private void addHistoryRow(String food, String amount, String scheduled, String loggedAt) {
        View v = LayoutInflater.from(this).inflate(R.layout.item_feeding_history, layoutHistory, false);
        ((TextView) v.findViewById(R.id.tvFoodType)).setText(food);
        ((TextView) v.findViewById(R.id.tvAmount)).setText(amount);
        ((TextView) v.findViewById(R.id.tvTime)).setText(scheduled + " (Logged at " + loggedAt + ")");
        layoutHistory.addView(v);
    }

    private void showAddTimeDialog() {
        Calendar mcurrentTime = Calendar.getInstance();
        int hour = mcurrentTime.get(Calendar.HOUR_OF_DAY);
        int minute = mcurrentTime.get(Calendar.MINUTE);
        TimePickerDialog mTimePicker;
        mTimePicker = new TimePickerDialog(this, (timePicker, selectedHour, selectedMinute) -> {
            String time = String.format(Locale.getDefault(), "%02d:%02d", selectedHour, selectedMinute);
            dbHelper.insertFeedingSchedule(petId, time);
            loadSchedules();
        }, hour, minute, true);
        mTimePicker.setTitle("Select Feeding Time");
        mTimePicker.show();
    }

    private void showLogFeedingDialog(String scheduledTime) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_log_feeding, null);
        EditText etFood = dialogView.findViewById(R.id.etFoodType);
        EditText etAmount = dialogView.findViewById(R.id.etAmount);

        new AlertDialog.Builder(this)
                .setTitle("Log Feeding")
                .setView(dialogView)
                .setPositiveButton("Log", (d, w) -> {
                    String food = etFood.getText().toString();
                    String amount = etAmount.getText().toString();
                    String now = timeFormat.format(new Date());
                    dbHelper.logFeeding(petId, food, amount, scheduledTime, now, "done");
                    loadHistory();
                    Toast.makeText(this, "Feeding logged!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}
