package com.example.pawcare;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

/**
 * RemindersActivity — REDESIGNED v2
 *
 * Fix 1: Each vaccination is now its own separate card (was all squashed together)
 * Fix 2: Due date shown as a colored badge (green → on time, red → overdue)
 * Fix 3: Bottom navigation works correctly
 * Fix 4: Clinic shown per reminder when available
 */
public class RemindersActivity extends AppCompatActivity {

    private ListView             listViewReminders;
    private TextView             tvNoReminders;
    private BottomNavigationView bottomNav;
    private DatabaseHelper       dbHelper;
    private ReminderAdapter      reminderAdapter;
    private ArrayList<ReminderItem> reminderList;
    private String               currentUid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reminders);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        currentUid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        dbHelper   = new DatabaseHelper(this);

        listViewReminders = findViewById(R.id.listViewReminders);
        tvNoReminders     = findViewById(R.id.tvNoReminders);
        bottomNav         = findViewById(R.id.bottomNav);

        reminderList    = new ArrayList<>();
        reminderAdapter = new ReminderAdapter(this, reminderList);
        listViewReminders.setAdapter(reminderAdapter);

        // Bottom navigation
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.nav_reminders);
            bottomNav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_home) {
                    startActivity(new Intent(this, HomeActivity.class));
                    return true;
                } else if (id == R.id.nav_ai) {
                    startActivity(new Intent(this, AIChatActivity.class));
                    return true;
                }
                return true;
            });
        }

        loadReminders();
    }

    private void loadReminders() {
        reminderList.clear();

        Cursor cursor = dbHelper.getUpcomingVaccines(currentUid);
        if (cursor != null && cursor.moveToFirst()) {
            do {
                String petName     = cursor.getString(cursor.getColumnIndexOrThrow("pet_name"));
                String petSpecies  = cursor.getString(cursor.getColumnIndexOrThrow("pet_species"));
                String vaccineName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_VACCINE));
                String nextDue     = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NEXT_DUE));
                String clinic      = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CLINIC));

                // Determine if overdue
                boolean overdue = isOverdue(nextDue);

                reminderList.add(new ReminderItem(petName, petSpecies,
                        vaccineName, nextDue, clinic, overdue));

            } while (cursor.moveToNext());
            cursor.close();
        }

        reminderAdapter.notifyDataSetChanged();

        if (reminderList.isEmpty()) {
            tvNoReminders.setVisibility(View.VISIBLE);
            listViewReminders.setVisibility(View.GONE);
        } else {
            tvNoReminders.setVisibility(View.GONE);
            listViewReminders.setVisibility(View.VISIBLE);
        }
    }

    /** Returns true if the due date has already passed */
    private boolean isOverdue(String nextDueStr) {
        if (nextDueStr == null || nextDueStr.isEmpty()) return false;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            Date dueDate = sdf.parse(nextDueStr);
            return dueDate != null && dueDate.before(new Date());
        } catch (ParseException e) {
            return false;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadReminders();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}
