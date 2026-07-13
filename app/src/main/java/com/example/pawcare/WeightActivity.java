package com.example.pawcare;

import android.app.DatePickerDialog;
import android.database.Cursor;
import android.graphics.Color;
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

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.Locale;

public class WeightActivity extends AppCompatActivity {

    private LineChart    weightChart;
    private LinearLayout linearLayoutWeights;
    private Button       btnAddWeight;

    private DatabaseHelper dbHelper;
    private int            petId;
    private String         petName;
    private final SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weight);

        petId   = getIntent().getIntExtra("pet_id", -1);
        petName = getIntent().getStringExtra("pet_name");

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(petName + "'s Weight");
        }

        dbHelper             = new DatabaseHelper(this);
        weightChart          = findViewById(R.id.weightChart);
        linearLayoutWeights  = findViewById(R.id.linearLayoutWeights);
        btnAddWeight         = findViewById(R.id.btnAddWeight);

        btnAddWeight.setOnClickListener(v -> showAddWeightDialog());

        setupChart();
        loadWeightData();
    }

    private void setupChart() {
        weightChart.getDescription().setEnabled(false);
        weightChart.setTouchEnabled(true);
        weightChart.setDragEnabled(true);
        weightChart.setScaleEnabled(true);
        weightChart.setPinchZoom(true);
        weightChart.setDrawGridBackground(false);

        XAxis xAxis = weightChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);
        xAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                // Convert float timestamp back to date string
                return new SimpleDateFormat("dd/MM", Locale.getDefault()).format(new Date((long) value));
            }
        });

        weightChart.getAxisRight().setEnabled(false);
    }

    private void loadWeightData() {
        linearLayoutWeights.removeAllViews();
        ArrayList<WeightEntry> weights = new ArrayList<>();
        ArrayList<Entry> chartEntries = new ArrayList<>();

        Cursor cursor = dbHelper.getWeightsByPet(petId);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    WeightEntry entry = new WeightEntry(
                            cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID)),
                            petId,
                            cursor.getFloat(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_WEIGHT)),
                            cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DATE)),
                            cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NOTE))
                    );
                    weights.add(entry);
                    addWeightCard(entry);

                    try {
                        Date date = sdf.parse(entry.getDate());
                        if (date != null) {
                            chartEntries.add(new Entry(date.getTime(), entry.getWeightKg()));
                        }
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }
                } while (cursor.moveToNext());
            }
            cursor.close();
        }

        if (!chartEntries.isEmpty()) {
            // Sort by date for the chart
            Collections.sort(chartEntries, (e1, e2) -> Float.compare(e1.getX(), e2.getX()));
            updateChart(chartEntries);
        } else {
            weightChart.clear();
            weightChart.setNoDataText("No weight data logged yet.");
        }
    }

    private void updateChart(ArrayList<Entry> entries) {
        LineDataSet dataSet = new LineDataSet(entries, "Weight (kg)");
        dataSet.setColor(Color.parseColor("#1D9E75")); // brand_green
        dataSet.setCircleColor(Color.parseColor("#1D9E75"));
        dataSet.setLineWidth(2f);
        dataSet.setCircleRadius(4f);
        dataSet.setDrawCircleHole(false);
        dataSet.setValueTextSize(10f);
        dataSet.setDrawFilled(true);
        dataSet.setFillColor(Color.parseColor("#1D9E75"));
        dataSet.setFillAlpha(50);

        LineData lineData = new LineData(dataSet);
        weightChart.setData(lineData);
        weightChart.invalidate(); // refresh
    }

    private void addWeightCard(WeightEntry entry) {
        View view = LayoutInflater.from(this).inflate(R.layout.list_item_weight, linearLayoutWeights, false);
        ((TextView) view.findViewById(R.id.tvWeightValue)).setText(entry.getWeightKg() + " kg");
        ((TextView) view.findViewById(R.id.tvWeightDate)).setText(entry.getDate());
        
        TextView tvNote = view.findViewById(R.id.tvWeightNote);
        if (entry.getNote() != null && !entry.getNote().isEmpty()) {
            tvNote.setText(entry.getNote());
            tvNote.setVisibility(View.VISIBLE);
        }

        view.findViewById(R.id.btnDeleteWeight).setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Delete Entry")
                    .setMessage("Delete this weight record?")
                    .setPositiveButton("Delete", (d, w) -> {
                        dbHelper.deleteWeight(entry.getId());
                        loadWeightData();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        linearLayoutWeights.addView(view);
    }

    private void showAddWeightDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_weight, null);
        builder.setView(dialogView);

        EditText etWeight = dialogView.findViewById(R.id.etWeightValue);
        EditText etDate   = dialogView.findViewById(R.id.etWeightDate);
        EditText etNote   = dialogView.findViewById(R.id.etWeightNote);

        // Pre-fill today's date
        etDate.setText(sdf.format(new Date()));
        etDate.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, day) -> 
                etDate.setText(String.format(Locale.getDefault(), "%02d/%02d/%04d", day, month + 1, year)),
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        });

        builder.setTitle("Log Weight")
                .setPositiveButton("Save", (dialog, which) -> {
                    String weightStr = etWeight.getText().toString();
                    String dateStr   = etDate.getText().toString();
                    String note      = etNote.getText().toString();

                    if (!weightStr.isEmpty()) {
                        float weight = Float.parseFloat(weightStr);
                        dbHelper.insertWeight(petId, weight, dateStr, note);
                        loadWeightData();
                    } else {
                        Toast.makeText(this, "Please enter weight", Toast.LENGTH_SHORT).show();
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
