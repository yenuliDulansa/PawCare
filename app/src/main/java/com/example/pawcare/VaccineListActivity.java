package com.example.pawcare;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.ArrayList;

public class VaccineListActivity extends AppCompatActivity {

    private LinearLayout linearLayoutVaccines;
    private Button       btnAddVaccine;

    private DatabaseHelper dbHelper;
    private int            petId;
    private String         petName;

    private static final int REQ_ADD_VACCINE  = 101;
    private static final int REQ_EDIT_VACCINE = 102;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vaccine_list);

        petId   = getIntent().getIntExtra("pet_id", -1);
        petName = getIntent().getStringExtra("pet_name");

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(petName + "'s Vaccines");
        }

        dbHelper             = new DatabaseHelper(this);
        linearLayoutVaccines = findViewById(R.id.linearLayoutVaccines);
        btnAddVaccine        = findViewById(R.id.btnAddVaccine);

        btnAddVaccine.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddVaccineActivity.class);
            intent.putExtra("vaccine_mode", "add");
            intent.putExtra("pet_id",       petId);
            intent.putExtra("pet_name",     petName);
            startActivityForResult(intent, REQ_ADD_VACCINE);
        });

        loadVaccines();
    }

    private void loadVaccines() {
        linearLayoutVaccines.removeAllViews();
        Cursor cursor = dbHelper.getVaccinesByPet(petId);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    Vaccine vaccine = new Vaccine(
                            cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID)),
                            petId,
                            cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_VACCINE)),
                            cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DATE_GIVEN)),
                            cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NEXT_DUE)),
                            cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CLINIC))
                    );

                    VaccineCardViewHolder.createAndAddCard(
                            this,
                            linearLayoutVaccines,
                            vaccine,
                            () -> { // Delete
                                new AlertDialog.Builder(this)
                                        .setTitle("Delete Record")
                                        .setMessage("Delete this vaccination record?")
                                        .setPositiveButton("Delete", (d, w) -> {
                                            dbHelper.deleteVaccine(vaccine.getLocalId());
                                            loadVaccines();
                                        })
                                        .setNegativeButton("Cancel", null)
                                        .show();
                            },
                            () -> { // Edit
                                Intent intent = new Intent(this, AddVaccineActivity.class);
                                intent.putExtra("vaccine_mode",      "edit");
                                intent.putExtra("vaccine_id",        vaccine.getLocalId());
                                intent.putExtra("pet_id",            petId);
                                intent.putExtra("pet_name",          petName);
                                intent.putExtra("vaccine_name",      vaccine.getVaccineName());
                                intent.putExtra("vaccine_date_given",vaccine.getDateGiven());
                                intent.putExtra("vaccine_next_due",  vaccine.getNextDue());
                                intent.putExtra("vaccine_clinic",    vaccine.getClinic());
                                startActivityForResult(intent, REQ_EDIT_VACCINE);
                            }
                    );
                } while (cursor.moveToNext());
            }
            cursor.close();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) loadVaccines();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}
