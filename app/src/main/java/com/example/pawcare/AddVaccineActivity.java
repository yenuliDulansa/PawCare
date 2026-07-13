package com.example.pawcare;

import android.app.DatePickerDialog;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.work.WorkManager;

import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/**
 * AddVaccineActivity — FIXED v2
 *
 * Fix 1: Now supports EDIT mode in addition to ADD mode.
 *         Mode set by Intent extra "vaccine_mode" = "add" or "edit".
 *         In edit mode the form pre-fills and updates the existing record.
 *
 * Fix 2: Toolbar wired correctly so back arrow works.
 *
 * Fix 3: setResult(RESULT_OK) called on save so PetProfileActivity
 *         knows to reload the vaccine list immediately.
 */
public class AddVaccineActivity extends AppCompatActivity {

    private TextInputEditText etVaccineName, etDateGiven, etNextDue, etClinic;
    private Button            btnSaveVaccine;

    private DatabaseHelper dbHelper;
    private int            petId;
    private String         petName;
    private String         vaccineMode; // "add" or "edit"
    private int            vaccineId = -1; // only set in edit mode

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_vaccine);

        // Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null)
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        dbHelper     = new DatabaseHelper(this);
        petId        = getIntent().getIntExtra("pet_id", -1);
        petName      = getIntent().getStringExtra("pet_name");
        vaccineMode  = getIntent().getStringExtra("vaccine_mode");
        vaccineId    = getIntent().getIntExtra("vaccine_id", -1);
        if (vaccineMode == null) vaccineMode = "add";

        // Wire views
        etVaccineName  = findViewById(R.id.etVaccineName);
        etDateGiven    = findViewById(R.id.etDateGiven);
        etNextDue      = findViewById(R.id.etNextDue);
        etClinic       = findViewById(R.id.etClinic);
        btnSaveVaccine = findViewById(R.id.btnSaveVaccine);

        // Date pickers
        etDateGiven.setOnClickListener(v -> showDatePicker(etDateGiven));
        etNextDue.setOnClickListener(v   -> showDatePicker(etNextDue));

        // Pre-fill if editing
        if ("edit".equals(vaccineMode) && vaccineId != -1) {
            if (getSupportActionBar() != null) getSupportActionBar().setTitle("Edit Vaccination");
            etVaccineName.setText(getIntent().getStringExtra("vaccine_name"));
            etDateGiven.setText(getIntent().getStringExtra("vaccine_date_given"));
            etNextDue.setText(getIntent().getStringExtra("vaccine_next_due"));
            etClinic.setText(getIntent().getStringExtra("vaccine_clinic"));
            btnSaveVaccine.setText("Update Record");
        } else {
            if (getSupportActionBar() != null) getSupportActionBar().setTitle("Add Vaccination");
        }

        btnSaveVaccine.setOnClickListener(v -> saveVaccine());
    }

    private void showDatePicker(TextInputEditText target) {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this,
                (view, year, month, day) ->
                        target.setText(String.format(Locale.getDefault(),
                                "%02d/%02d/%04d", day, month + 1, year)),
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void saveVaccine() {
        String vName    = etVaccineName.getText().toString().trim();
        String dGiven   = etDateGiven.getText().toString().trim();
        String nextDue  = etNextDue.getText().toString().trim();
        String clinic   = etClinic.getText().toString().trim();

        if (TextUtils.isEmpty(vName)) {
            etVaccineName.setError("Vaccine name is required");
            etVaccineName.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(dGiven)) {
            etDateGiven.setError("Date given is required");
            etDateGiven.requestFocus();
            return;
        }

        if ("edit".equals(vaccineMode) && vaccineId != -1) {
            // UPDATE existing record
            dbHelper.updateVaccine(vaccineId, vName, dGiven, nextDue, clinic);
            Toast.makeText(this, "Vaccination updated!", Toast.LENGTH_SHORT).show();
            
            // Cancel old reminder and schedule new one (if due date provided)
            String reminderTag = "vaccine_reminder_" + vaccineId;
            WorkManager.getInstance(this).cancelAllWorkByTag(reminderTag);
            if (!nextDue.isEmpty()) {
                scheduleReminder(vName, nextDue, vaccineId);
            }
        } else {
            // INSERT new record
            long rowId = dbHelper.insertVaccine(petId, vName, dGiven, nextDue, clinic);
            if (rowId == -1) {
                Toast.makeText(this, "Failed to save. Try again.", Toast.LENGTH_SHORT).show();
                return;
            }
            Toast.makeText(this, "Vaccination saved!", Toast.LENGTH_SHORT).show();
            if (!nextDue.isEmpty()) scheduleReminder(vName, nextDue, (int) rowId);
        }

        setResult(RESULT_OK);
        finish();
    }

    private void scheduleReminder(String vaccineName, String nextDueStr, int vaccineId) {
        String title = "💉 " + getString(R.string.notif_title);
        String body = petName + "'s " + vaccineName + " is due on " + nextDueStr + ". Book a vet appointment!";
        String reminderTag = "vaccine_reminder_" + vaccineId;
        
        NotificationHelper.scheduleReminder(this, title, body, nextDueStr, reminderTag);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}
