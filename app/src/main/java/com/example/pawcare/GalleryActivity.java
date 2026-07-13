package com.example.pawcare;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class GalleryActivity extends AppCompatActivity implements GalleryAdapter.OnPhotoClickListener {

    private RecyclerView rvGallery;
    private View tvEmpty;
    private GalleryAdapter adapter;
    private ArrayList<Object> items = new ArrayList<>();
    private DatabaseHelper dbHelper;
    private int petId;
    private Integer folderId = null;

    private Uri cameraImageUri;

    private final ActivityResultLauncher<String> pickerLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) savePhoto(uri);
            });

    private final ActivityResultLauncher<Uri> cameraLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), success -> {
                if (success && cameraImageUri != null) savePhoto(cameraImageUri);
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gallery);

        petId = getIntent().getIntExtra("pet_id", -1);
        if (petId == -1) { finish(); return; }
        
        if (getIntent().hasExtra("folder_id")) {
            int fid = getIntent().getIntExtra("folder_id", -1);
            if (fid != -1) folderId = fid;
        }

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Gallery");
        }

        dbHelper = new DatabaseHelper(this);
        rvGallery = findViewById(R.id.rvGallery);
        tvEmpty = findViewById(R.id.tvEmpty);

        GridLayoutManager layoutManager = new GridLayoutManager(this, 3);
        adapter = new GalleryAdapter(this, items, this);
        GalleryAdapter.setupSpanSizeLookup(layoutManager, adapter);
        rvGallery.setLayoutManager(layoutManager);
        rvGallery.setAdapter(adapter);

        findViewById(R.id.btnAddPhoto).setOnClickListener(v -> showAddPhotoOptions());

        loadPhotos();
    }

    private void loadPhotos() {
        items.clear();
        Cursor cursor = dbHelper.getPhotosByPet(petId, folderId);
        String lastMonth = "";
        
        if (cursor != null) {
            while (cursor.moveToNext()) {
                String dateStr = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_UPLOADED_DATE));
                String currentMonth = formatMonth(dateStr);
                
                if (!currentMonth.equals(lastMonth)) {
                    items.add(currentMonth);
                    lastMonth = currentMonth;
                }
                
                items.add(new PetPhoto(
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID)),
                        petId,
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PHOTO_PATH)),
                        dateStr
                ));
            }
            cursor.close();
        }
        
        adapter.notifyDataSetChanged();
        tvEmpty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private String formatMonth(String dateStr) {
        try {
            Date date = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).parse(dateStr);
            return new SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(date);
        } catch (Exception e) {
            return "Other";
        }
    }

    private void showAddPhotoOptions() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.layout_bottom_sheet_actions, null);

        view.findViewById(R.id.optionFiles).setVisibility(View.GONE);
        view.findViewById(R.id.optionCreateFolder).setVisibility(View.GONE);

        view.findViewById(R.id.btnCloseSheet).setOnClickListener(v -> dialog.dismiss());
        view.findViewById(R.id.optionGallery).setOnClickListener(v -> {
            pickerLauncher.launch("image/*");
            dialog.dismiss();
        });
        view.findViewById(R.id.optionCamera).setOnClickListener(v -> {
            openCamera();
            dialog.dismiss();
        });

        dialog.setContentView(view);
        dialog.show();
    }

    private void openCamera() {
        try {
            File photoFile = new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "temp_gallery.jpg");
            cameraImageUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", photoFile);
            cameraLauncher.launch(cameraImageUri);
        } catch (Exception e) {
            Toast.makeText(this, "Camera error", Toast.LENGTH_SHORT).show();
        }
    }

    private void savePhoto(Uri uri) {
        String path = savePhotoLocally(uri);
        if (path != null) {
            String date = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
            dbHelper.insertPhoto(petId, path, date, folderId);
            loadPhotos();
        }
    }

    private String savePhotoLocally(Uri uri) {
        try {
            InputStream is = getContentResolver().openInputStream(uri);
            File dir = new File(getFilesDir(), "pet_gallery");
            if (!dir.exists()) dir.mkdirs();
            File file = new File(dir, "photo_" + System.currentTimeMillis() + ".jpg");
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

    @Override
    public void onPhotoClick(PetPhoto photo) {
        try {
            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", new File(photo.getPhotoPath()));
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, "image/*");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Cannot view photo", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}