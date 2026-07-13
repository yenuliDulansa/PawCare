package com.example.pawcare;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Calendar;
import java.util.Locale;

import de.hdodenhof.circleimageview.CircleImageView;

/**
 * AddEditPetActivity — Local Image Storage
 *
 * Photos are stored locally in the app's private files directory.
 * This ensures persistence across app restarts without requiring Firebase Storage.
 * File path is saved to SQLite database.
 */
public class AddEditPetActivity extends AppCompatActivity {

    private CircleImageView   ivPetPhoto;
    private TextInputEditText etName, etBreed, etDob;
    private Spinner           spinnerSpecies;
    private RadioGroup        rgGender;
    private RadioButton       rbMale, rbFemale;
    private Button            btnSave, btnDelete;

    private DatabaseHelper dbHelper;
    private String         currentUid;
    private String         mode;
    private int            petId = -1;
    private Uri            selectedImageUri = null;
    private String         existingPhotoUrl = "";

    // Modern photo picker (replaces deprecated startActivityForResult)
    private final ActivityResultLauncher<String> imagePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    // Preview immediately using PetAdapter's smart loader
                    PetAdapter.loadPhoto(ivPetPhoto, uri.toString());
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_pet);

        // Wire toolbar (layout now includes a Toolbar with id=toolbar)
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        currentUid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        dbHelper   = new DatabaseHelper(this);
        mode       = getIntent().getStringExtra("mode");
        petId      = getIntent().getIntExtra("pet_id", -1);

        // Wire views
        ivPetPhoto     = findViewById(R.id.ivPetPhoto);
        etName         = findViewById(R.id.etName);
        etBreed        = findViewById(R.id.etBreed);
        etDob          = findViewById(R.id.etDob);
        spinnerSpecies = findViewById(R.id.spinnerSpecies);
        rgGender       = findViewById(R.id.rgGender);
        rbMale         = findViewById(R.id.rbMale);
        rbFemale       = findViewById(R.id.rbFemale);
        btnSave        = findViewById(R.id.btnSave);
        btnDelete      = findViewById(R.id.btnDelete);

        // Species spinner
        ArrayAdapter<CharSequence> speciesAdapter = ArrayAdapter.createFromResource(
                this, R.array.species_array, android.R.layout.simple_spinner_item);
        speciesAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSpecies.setAdapter(speciesAdapter);

        // Photo tap → open gallery
        ivPetPhoto.setOnClickListener(v -> imagePickerLauncher.launch("image/*"));

        // DOB tap → date picker
        etDob.setOnClickListener(v -> showDatePicker());

        if ("edit".equals(mode) && petId != -1) {
            getSupportActionBar().setTitle("Edit Pet");
            prefillFields();
            btnDelete.setVisibility(View.VISIBLE);
        } else {
            getSupportActionBar().setTitle("Add Pet");
        }

        btnSave.setOnClickListener(v -> savePet());
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this,
                (view, year, month, day) ->
                        etDob.setText(String.format(Locale.getDefault(),
                                "%02d/%02d/%04d", day, month + 1, year)),
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void prefillFields() {
        String name     = getIntent().getStringExtra("pet_name");
        String species  = getIntent().getStringExtra("pet_species");
        String breed    = getIntent().getStringExtra("pet_breed");
        String dob      = getIntent().getStringExtra("pet_dob");
        String gender   = getIntent().getStringExtra("pet_gender");
        existingPhotoUrl = getIntent().getStringExtra("pet_photo");
        if (existingPhotoUrl == null) existingPhotoUrl = "";

        etName.setText(name);
        if (breed  != null) etBreed.setText(breed);
        if (dob    != null) etDob.setText(dob);

        // Set spinner selection
        if (species != null) {
            String[] arr = getResources().getStringArray(R.array.species_array);
            for (int i = 0; i < arr.length; i++) {
                if (arr[i].equals(species)) { spinnerSpecies.setSelection(i); break; }
            }
        }

        // Set gender
        if ("Female".equals(gender)) rbFemale.setChecked(true);
        else                         rbMale.setChecked(true);

        // Load existing photo
        if (!existingPhotoUrl.isEmpty()) {
            PetAdapter.loadPhoto(ivPetPhoto, existingPhotoUrl);
        }
    }

    private void savePet() {
        String name    = etName.getText().toString().trim();
        String species = spinnerSpecies.getSelectedItem().toString();
        String breed   = etBreed.getText().toString().trim();
        String dob     = etDob.getText().toString().trim();
        String gender  = rbFemale.isChecked() ? "Female" : "Male";

        if (TextUtils.isEmpty(name)) {
            etName.setError("Pet name is required");
            etName.requestFocus();
            return;
        }

        btnSave.setEnabled(false);
        btnSave.setText("Saving...");

        if (selectedImageUri != null) {
            // Save image locally first, then write to database
            String localPhotoPath = saveImageLocally(selectedImageUri);
            writeToDatabase(name, species, breed, dob, gender, localPhotoPath);
        } else {
            writeToDatabase(name, species, breed, dob, gender, existingPhotoUrl);
        }
    }

    /** Log warning if saving with temporary content:// URI (shouldn't happen now) */
    private void writeToDatabase(String name, String species, String breed,
                                 String dob, String gender, String photoUrl) {
        
        if (photoUrl != null && photoUrl.startsWith("content://")) {
            android.util.Log.w("AddEditPet", "WARNING: Saving pet with content:// URI (not recommended)");
        }
        
        if ("edit".equals(mode) && petId != -1) {
            dbHelper.updatePet(petId, name, species, breed, dob, gender, photoUrl);
            Toast.makeText(this, name + " updated!", Toast.LENGTH_SHORT).show();
        } else {
            long newId = dbHelper.insertPet(currentUid, name, species, breed, dob, gender, photoUrl);
            if (newId == -1) {
                Toast.makeText(this, "Failed to save pet. Try again.", Toast.LENGTH_SHORT).show();
                btnSave.setEnabled(true);
                btnSave.setText("Save");
                return;
            }
            Toast.makeText(this, name + " added!", Toast.LENGTH_SHORT).show();
        }
        setResult(RESULT_OK); // tell HomeActivity to reload
        finish();
    }

    /**
     * Copy image from gallery URI to app's private files directory.
     * Returns the absolute file path for persistent storage.
     */
    private String saveImageLocally(Uri imageUri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            if (inputStream == null) return null;
            
            // Create pet_photos directory if it doesn't exist
            File photosDir = new File(getFilesDir(), "pet_photos");
            if (!photosDir.exists()) {
                photosDir.mkdirs();
            }
            
            // Save with unique filename based on timestamp
            File photoFile = new File(photosDir, System.currentTimeMillis() + ".jpg");
            FileOutputStream outputStream = new FileOutputStream(photoFile);
            
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            
            inputStream.close();
            outputStream.close();
            
            android.util.Log.d("AddEditPet", "Image saved locally: " + photoFile.getAbsolutePath());
            return photoFile.getAbsolutePath();
        } catch (Exception e) {
            android.util.Log.e("AddEditPet", "Failed to save image locally: " + e.getMessage());
            Toast.makeText(this, "Failed to save photo. Try again.", Toast.LENGTH_SHORT).show();
            btnSave.setEnabled(true);
            btnSave.setText("Save");
            return null;
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Pet")
                .setMessage("Delete this pet and ALL its records?")
                .setPositiveButton("Delete", (d, w) -> {
                    dbHelper.deletePet(petId);
                    Toast.makeText(this, "Pet deleted.", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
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
