package com.example.pawcare;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;

import de.hdodenhof.circleimageview.CircleImageView;

/**
 * PetProfileActivity — Redesigned with a card-based feature grid.
 */
public class PetProfileActivity extends AppCompatActivity {

    private CircleImageView ivPetPhoto;
    private TextView        tvPetName, tvPetDetails;
    private Button          btnEditPet;
    
    private CardView cardLogs, cardWeights, cardReminders, cardVaccines, cardDocuments, cardGallery;
    private TextView tvLogStatus, tvWeightStatus, tvReminderStatus, tvVaccineStatus, tvDocumentStatus, tvGalleryStatus;

    private DatabaseHelper dbHelper;

    private int    petId;
    private String petName, petSpecies, petBreed, petDob, petGender, petPhoto;

    private static final int REQ_EDIT_PET = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pet_profile);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Pet Profile");
        }

        dbHelper = new DatabaseHelper(this);

        // Receive pet data from Intent
        petId      = getIntent().getIntExtra("pet_id", -1);
        petName    = getIntent().getStringExtra("pet_name");
        petSpecies = getIntent().getStringExtra("pet_species");
        petBreed   = getIntent().getStringExtra("pet_breed");
        petDob     = getIntent().getStringExtra("pet_dob");
        petGender  = getIntent().getStringExtra("pet_gender");
        petPhoto   = getIntent().getStringExtra("pet_photo");

        ivPetPhoto   = findViewById(R.id.ivPetPhoto);
        tvPetName    = findViewById(R.id.tvPetName);
        tvPetDetails = findViewById(R.id.tvPetDetails);
        btnEditPet   = findViewById(R.id.btnEditPet);

        // Feature cards
        cardLogs      = findViewById(R.id.cardLogs);
        cardWeights   = findViewById(R.id.cardWeights);
        cardReminders = findViewById(R.id.cardReminders);
        cardVaccines  = findViewById(R.id.cardVaccines);
        cardDocuments = findViewById(R.id.cardDocuments);
        cardGallery   = findViewById(R.id.cardGallery);

        // Status labels
        tvLogStatus      = findViewById(R.id.tvLogStatus);
        tvWeightStatus   = findViewById(R.id.tvWeightStatus);
        tvReminderStatus = findViewById(R.id.tvReminderStatus);
        tvVaccineStatus  = findViewById(R.id.tvVaccineStatus);
        tvDocumentStatus = findViewById(R.id.tvDocumentStatus);
        tvGalleryStatus  = findViewById(R.id.tvGalleryStatus);

        fillHeader();
        setupClickListeners();
        updateStatuses();
    }

    private void fillHeader() {
        tvPetName.setText(petName != null ? petName : "");
        StringBuilder sb = new StringBuilder();
        if (petSpecies != null && !petSpecies.isEmpty()) sb.append(petSpecies);
        if (petBreed   != null && !petBreed.isEmpty())   sb.append(" · ").append(petBreed);
        if (petGender  != null && !petGender.isEmpty())  sb.append(" · ").append(petGender);
        if (petDob     != null && !petDob.isEmpty())     sb.append("  |  Born ").append(petDob);
        tvPetDetails.setText(sb.toString());
        PetAdapter.loadPhoto(ivPetPhoto, petPhoto);
    }

    private void setupClickListeners() {
        btnEditPet.setOnClickListener(v -> {
            Intent intent = new Intent(PetProfileActivity.this, AddEditPetActivity.class);
            intent.putExtra("mode",        "edit");
            intent.putExtra("pet_id",      petId);
            intent.putExtra("pet_name",    petName);
            intent.putExtra("pet_species", petSpecies);
            intent.putExtra("pet_breed",   petBreed);
            intent.putExtra("pet_dob",     petDob);
            intent.putExtra("pet_gender",  petGender);
            intent.putExtra("pet_photo",   petPhoto);
            startActivityForResult(intent, REQ_EDIT_PET);
        });

        cardLogs.setOnClickListener(v -> {
            Intent intent = new Intent(this, LogCategoryActivity.class);
            intent.putExtra("pet_id",   petId);
            intent.putExtra("pet_name", petName);
            startActivity(intent);
        });

        cardWeights.setOnClickListener(v   -> {
            Intent intent = new Intent(this, WeightActivity.class);
            intent.putExtra("pet_id",   petId);
            intent.putExtra("pet_name", petName);
            startActivity(intent);
        });
        cardReminders.setOnClickListener(v -> {
            // Navigate to RemindersActivity (generic or filtered for this pet)
            Intent intent = new Intent(this, RemindersActivity.class);
            startActivity(intent);
        });
        cardVaccines.setOnClickListener(v  -> {
            Intent intent = new Intent(this, VaccineListActivity.class);
            intent.putExtra("pet_id",   petId);
            intent.putExtra("pet_name", petName);
            startActivity(intent);
        });
        cardDocuments.setOnClickListener(v -> {
            Intent intent = new Intent(this, DocumentsActivity.class);
            intent.putExtra("pet_id", petId);
            startActivity(intent);
        });
        cardGallery.setOnClickListener(v   -> {
            Intent intent = new Intent(this, GalleryActivity.class);
            intent.putExtra("pet_id", petId);
            startActivity(intent);
        });
    }

    private void updateStatuses() {
        try {
            // Fetch real counts from DB
            int vaccineCount = dbHelper.getVaccineCountForPet(petId);
            tvVaccineStatus.setText(getString(R.string.vaccine_count_format, vaccineCount, vaccineCount == 1 ? "record" : "records"));

            // Fetch latest weight
            Cursor weightCursor = dbHelper.getLatestWeight(petId);
            if (weightCursor != null) {
                if (weightCursor.moveToFirst()) {
                    float weight = weightCursor.getFloat(weightCursor.getColumnIndexOrThrow(DatabaseHelper.COL_WEIGHT));
                    String date = weightCursor.getString(weightCursor.getColumnIndexOrThrow(DatabaseHelper.COL_DATE));
                    tvWeightStatus.setText("Latest: " + weight + "kg (" + date + ")");
                } else {
                    tvWeightStatus.setText("No records yet");
                }
                weightCursor.close();
            }

            // Combined Reminders
            int reminderCount = dbHelper.getUpcomingReminderCount(petId);
            tvReminderStatus.setText(reminderCount + " pending");

            tvLogStatus.setText("Feeding, Meds");
            
            int docCount = dbHelper.getDocumentCountForPet(petId);
            tvDocumentStatus.setText(docCount + (docCount == 1 ? " file" : " files"));
            
            int photoCount = dbHelper.getPhotoCountForPet(petId);
            tvGalleryStatus.setText(photoCount + (photoCount == 1 ? " photo" : " photos"));
        } catch (Exception e) {
            android.util.Log.e("PetProfile", "Error updating statuses", e);
        }
    }

    private void showFeatureNotImplemented(String feature) {
        Toast.makeText(this, feature + " feature coming soon!", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && requestCode == REQ_EDIT_PET) {
            refreshPetFromDb();
        }
    }

    private void refreshPetFromDb() {
        Cursor c = dbHelper.getPetById(petId);
        if (c != null && c.moveToFirst()) {
            petName    = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_NAME));
            petSpecies = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_SPECIES));
            petBreed   = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_BREED));
            petDob     = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_DOB));
            petGender  = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_GENDER));
            petPhoto   = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_PHOTO));
            c.close();
            fillHeader();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateStatuses();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}
