package com.example.pawcare;

import android.app.DatePickerDialog;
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

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class MedicationActivity extends AppCompatActivity {

    private LinearLayout layoutSchedules, layoutHistory;
    private int petId;
    private String petName;
    private DatabaseHelper dbHelper;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_medication);

        petId = getIntent().getIntExtra("pet_id", -1);
        petName = getIntent().getStringExtra("pet_name");
        dbHelper = new DatabaseHelper(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(petName + "'s Medications");
        }

        layoutSchedules = findViewById(R.id.layoutMedSchedules);
        layoutHistory = findViewById(R.id.layoutMedHistory);

        findViewById(R.id.btnAddMed).setOnClickListener(v -> showAddMedDialog());

        loadData();
    }

    private void loadData() {
        loadSchedules();
        loadHistory();
    }

    private void loadSchedules() {
        layoutSchedules.removeAllViews();
        Cursor c = dbHelper.getMedicationSchedules(petId);
        if (c != null) {
            if (c.moveToFirst()) {
                do {
                    int id = c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.COL_ID));
                    String name = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_MED_NAME));
                    String dosage = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_DOSAGE));
                    String unit = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_UNIT));
                    int freq = c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.COL_FREQUENCY));
                    String start = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_START_DATE));

                    addScheduleCard(id, name, dosage, unit, freq, start);
                } while (c.moveToNext());
            }
            c.close();
        }
    }

    private void addScheduleCard(int id, String name, String dosage, String unit, int freq, String start) {
        View v = LayoutInflater.from(this).inflate(R.layout.item_medication_schedule, layoutSchedules, false);
        ((TextView) v.findViewById(R.id.tvMedName)).setText(name);
        ((TextView) v.findViewById(R.id.tvMedDetails)).setText(dosage + " " + unit + ", " + freq + "x daily");
        ((TextView) v.findViewById(R.id.tvMedDates)).setText("Started: " + start);

        v.findViewById(R.id.btnMarkDose).setOnClickListener(view -> {
            String today = dateFormat.format(new Date());
            String now = timeFormat.format(new Date());
            dbHelper.logMedication(petId, id, today, now, "taken");
            Toast.makeText(this, "Dose logged for " + name, Toast.LENGTH_SHORT).show();
            loadHistory();
        });

        layoutSchedules.addView(v);
    }

    private void loadHistory() {
        layoutHistory.removeAllViews();
        Cursor c = dbHelper.getMedicationLogs(petId);
        if (c != null) {
            if (c.moveToFirst()) {
                do {
                    int schedId = c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.COL_MED_SCHED_ID));
                    String date = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_DATE));
                    String time = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_TIME));
                    
                    // Fetch med name for history
                    String medName = "Medication";
                    Cursor mc = dbHelper.getReadableDatabase().query(DatabaseHelper.TABLE_MEDICATION_SCHEDULES, 
                            new String[]{DatabaseHelper.COL_MED_NAME}, DatabaseHelper.COL_ID + "=?", 
                            new String[]{String.valueOf(schedId)}, null, null, null);
                    if (mc != null && mc.moveToFirst()) {
                        medName = mc.getString(0);
                        mc.close();
                    }

                    addHistoryRow(medName, date, time);
                } while (c.moveToNext());
            }
            c.close();
        }
    }

    private void addHistoryRow(String name, String date, String time) {
        View v = LayoutInflater.from(this).inflate(R.layout.item_medication_history, layoutHistory, false);
        ((TextView) v.findViewById(R.id.tvMedNameHistory)).setText(name);
        ((TextView) v.findViewById(R.id.tvMedDateTime)).setText(date + " at " + time);
        layoutHistory.addView(v);
    }

    private void showAddMedDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_medication, null);
        EditText etName = dialogView.findViewById(R.id.etMedName);
        EditText etDosage = dialogView.findViewById(R.id.etDosage);
        EditText etUnit = dialogView.findViewById(R.id.etUnit);
        EditText etFreq = dialogView.findViewById(R.id.etFrequency);
        EditText etStart = dialogView.findViewById(R.id.etStartDate);

        etStart.setText(dateFormat.format(new Date()));
        etStart.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, day) -> 
                etStart.setText(String.format(Locale.getDefault(), "%02d/%02d/%04d", day, month + 1, year)),
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        });

        new AlertDialog.Builder(this)
                .setTitle("Add Medication")
                .setView(dialogView)
                .setPositiveButton("Save", (d, w) -> {
                    String name = etName.getText().toString();
                    String dose = etDosage.getText().toString();
                    String unit = etUnit.getText().toString();
                    String freqStr = etFreq.getText().toString();
                    String start = etStart.getText().toString();

                    if (!name.isEmpty() && !freqStr.isEmpty()) {
                        int freq = Integer.parseInt(freqStr);
                        dbHelper.insertMedicationSchedule(petId, name, dose, unit, freq, start, "");
                        
                        // Schedule first notification for tomorrow (example logic)
                        String body = "Time for " + petName + "'s " + name;
                        NotificationHelper.scheduleReminder(this, "💊 Medication Reminder", body, start, "med_" + name);
                        
                        loadSchedules();
                    }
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
