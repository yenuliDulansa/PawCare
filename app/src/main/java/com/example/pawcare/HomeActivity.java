package com.example.pawcare;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.content.pm.PackageManager;
import android.os.Build;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;

/**
 * HomeActivity — FIXED v2
 *
 * Fix 1: onResume() always reloads the pet list → new pets appear immediately
 *         after returning from AddEditPetActivity (previously the list wasn't
 *         refreshing because notifyDataSetChanged wasn't being called correctly).
 *
 * Fix 2: FirebaseUser null-check added — if session expired the app goes back
 *         to LoginActivity instead of crashing.
 */
public class HomeActivity extends AppCompatActivity {

    private ListView             listViewPets;
    private LinearLayout         layoutEmpty;
    private FloatingActionButton fabAddPet;
    private BottomNavigationView bottomNav;

    private DatabaseHelper   dbHelper;
    private PetAdapter       petAdapter;
    private ArrayList<Pet>   petList;
    private String           currentUid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Check user is still logged in
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        currentUid = user.getUid();
        dbHelper   = new DatabaseHelper(this);
        petList    = new ArrayList<>();

        // Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Wire views
        listViewPets = findViewById(R.id.listViewPets);
        layoutEmpty  = findViewById(R.id.layoutEmpty);
        fabAddPet    = findViewById(R.id.fabAddPet);
        bottomNav    = findViewById(R.id.bottomNav);

        // Set up adapter — pass the SAME list reference so notifyDataSetChanged works
        petAdapter = new PetAdapter(this, petList);
        listViewPets.setAdapter(petAdapter);

        // Tap pet → open PetProfileActivity
        listViewPets.setOnItemClickListener((parent, view, position, id) -> {
            Pet p = petList.get(position);
            Intent intent = new Intent(HomeActivity.this, PetProfileActivity.class);
            intent.putExtra("pet_id",      p.getLocalId());
            intent.putExtra("pet_name",    p.getName());
            intent.putExtra("pet_species", p.getSpecies());
            intent.putExtra("pet_breed",   p.getBreed());
            intent.putExtra("pet_dob",     p.getDob());
            intent.putExtra("pet_gender",  p.getGender());
            intent.putExtra("pet_photo",   p.getPhotoUrl());
            startActivity(intent);
        });

        // FAB → Add new pet
        fabAddPet.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, AddEditPetActivity.class);
            intent.putExtra("mode", "add");
            startActivity(intent);
        });

        // Bottom navigation
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_ai) {
                startActivity(new Intent(HomeActivity.this, AIChatActivity.class));
                return true;
            } else if (id == R.id.nav_reminders) {
                startActivity(new Intent(HomeActivity.this, RemindersActivity.class));
                return true;
            }
            return true;
        });
        bottomNav.setSelectedItemId(R.id.nav_home);

        requestNotificationPermission();
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 101) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Notifications enabled", Toast.LENGTH_SHORT).show();
            }
        }
    }

    /**
     * FIX: onResume reloads every time — covers:
     *  - returning from AddEditPetActivity after adding a new pet
     *  - returning from PetProfileActivity after deleting a pet
     *  - app coming back from background
     */
    @Override
    protected void onResume() {
        super.onResume();
        bottomNav.setSelectedItemId(R.id.nav_home);
        loadPets();
    }

    private void loadPets() {
        petList.clear();  // clear existing entries first

        Cursor cursor = dbHelper.getPetsByUid(currentUid);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID));
                    String uid = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_UID));
                    String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NAME));
                    String species = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_SPECIES));
                    String breed = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_BREED));
                    String dob = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DOB));
                    String gender = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_GENDER));
                    String photoUrl = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PHOTO));
                    petList.add(new Pet(id, uid, name, species, breed, dob, gender, photoUrl));
                } while (cursor.moveToNext());
            }
            cursor.close();
        }

        // This triggers the ListView to redraw with new data
        petAdapter.notifyDataSetChanged();

        if (petList.isEmpty()) {
            layoutEmpty.setVisibility(View.VISIBLE);
            listViewPets.setVisibility(View.GONE);
        } else {
            layoutEmpty.setVisibility(View.GONE);
            listViewPets.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(0, 1, 0, "Logout").setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == 1) {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(HomeActivity.this, LoginActivity.class));
            finish();
        }
        return super.onOptionsItemSelected(item);
    }
}
