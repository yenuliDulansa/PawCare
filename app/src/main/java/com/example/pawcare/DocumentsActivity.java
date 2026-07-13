package com.example.pawcare;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.webkit.MimeTypeMap;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.Stack;

public class DocumentsActivity extends AppCompatActivity implements DocumentAdapter.OnItemClickListener {

    private RecyclerView rvDocuments;
    private TextView tvBreadcrumb, tvEmpty;
    private DocumentAdapter adapter;
    private ArrayList<Object> items = new ArrayList<>();
    private DatabaseHelper dbHelper;
    private int petId;
    private Integer currentFolderId = null;
    private Stack<Integer> folderStack = new Stack<>();
    private Stack<String> breadcrumbStack = new Stack<>();

    private Uri cameraImageUri;

    private final ActivityResultLauncher<String> galleryLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) saveDocument(uri, "image");
            });

    private final ActivityResultLauncher<String> fileLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    String type = getContentResolver().getType(uri);
                    saveDocument(uri, type != null ? type : "file");
                }
            });

    private final ActivityResultLauncher<Uri> cameraLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), success -> {
                if (success && cameraImageUri != null) {
                    saveDocument(cameraImageUri, "image");
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_documents);

        petId = getIntent().getIntExtra("pet_id", -1);
        if (petId == -1) { finish(); return; }

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Documents");
        }

        dbHelper = new DatabaseHelper(this);
        rvDocuments = findViewById(R.id.rvDocuments);
        tvBreadcrumb = findViewById(R.id.tvBreadcrumb);
        tvEmpty = findViewById(R.id.tvEmpty);

        rvDocuments.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DocumentAdapter(this, items, this);
        rvDocuments.setAdapter(adapter);

        findViewById(R.id.btnAddDocument).setOnClickListener(v -> showActionsBottomSheet());

        breadcrumbStack.push("Root");
        loadItems();
    }

    private void loadItems() {
        items.clear();
        
        // Load folders
        Cursor folderCursor = dbHelper.getFolders(petId, currentFolderId);
        if (folderCursor != null) {
            while (folderCursor.moveToNext()) {
                items.add(new DocumentFolder(
                        folderCursor.getInt(folderCursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID)),
                        folderCursor.getInt(folderCursor.getColumnIndexOrThrow(DatabaseHelper.COL_PET_ID)),
                        folderCursor.getString(folderCursor.getColumnIndexOrThrow(DatabaseHelper.COL_FOLDER_NAME)),
                        folderCursor.getString(folderCursor.getColumnIndexOrThrow(DatabaseHelper.COL_DATE)),
                        currentFolderId
                ));
            }
            folderCursor.close();
        }

        // Load documents only (Removed Gallery photos and Logs from here)
        Cursor docCursor = dbHelper.getDocuments(petId, currentFolderId);
        if (docCursor != null) {
            while (docCursor.moveToNext()) {
                items.add(new PetDocument(
                        docCursor.getInt(docCursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID)),
                        docCursor.getInt(docCursor.getColumnIndexOrThrow(DatabaseHelper.COL_PET_ID)),
                        docCursor.getString(docCursor.getColumnIndexOrThrow(DatabaseHelper.COL_TITLE)),
                        docCursor.getString(docCursor.getColumnIndexOrThrow(DatabaseHelper.COL_FILE_PATH)),
                        docCursor.getString(docCursor.getColumnIndexOrThrow(DatabaseHelper.COL_FILE_TYPE)),
                        docCursor.getString(docCursor.getColumnIndexOrThrow(DatabaseHelper.COL_UPLOADED_DATE)),
                        docCursor.getString(docCursor.getColumnIndexOrThrow(DatabaseHelper.COL_NOTE)),
                        currentFolderId
                ));
            }
            docCursor.close();
        }

        adapter.notifyDataSetChanged();
        tvEmpty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
        updateBreadcrumb();
    }

    private void updateBreadcrumb() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < breadcrumbStack.size(); i++) {
            sb.append(breadcrumbStack.get(i));
            if (i < breadcrumbStack.size() - 1) sb.append(" > ");
        }
        tvBreadcrumb.setText(sb.toString());
        tvBreadcrumb.setVisibility(breadcrumbStack.size() > 1 ? View.VISIBLE : View.GONE);
    }

    private void showActionsBottomSheet() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.layout_bottom_sheet_actions, null);
        
        view.findViewById(R.id.btnCloseSheet).setOnClickListener(v -> dialog.dismiss());
        view.findViewById(R.id.optionGallery).setOnClickListener(v -> {
            galleryLauncher.launch("image/*");
            dialog.dismiss();
        });
        view.findViewById(R.id.optionFiles).setOnClickListener(v -> {
            fileLauncher.launch("*/*");
            dialog.dismiss();
        });
        view.findViewById(R.id.optionCamera).setOnClickListener(v -> {
            openCamera();
            dialog.dismiss();
        });
        view.findViewById(R.id.optionCreateFolder).setOnClickListener(v -> {
            showCreateFolderDialog();
            dialog.dismiss();
        });

        dialog.setContentView(view);
        dialog.show();
    }

    private void openCamera() {
        try {
            File photoFile = new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "temp_capture.jpg");
            cameraImageUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", photoFile);
            cameraLauncher.launch(cameraImageUri);
        } catch (Exception e) {
            Toast.makeText(this, "Camera error", Toast.LENGTH_SHORT).show();
        }
    }

    private void showCreateFolderDialog() {
        EditText etFolderName = new EditText(this);
        etFolderName.setHint("Folder Name");
        new AlertDialog.Builder(this)
                .setTitle("Create Folder")
                .setView(etFolderName)
                .setPositiveButton("Create", (d, w) -> {
                    String name = etFolderName.getText().toString().trim();
                    if (!TextUtils.isEmpty(name)) {
                        String date = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
                        dbHelper.insertFolder(petId, name, date, currentFolderId);
                        loadItems();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void saveDocument(Uri uri, String type) {
        String fileName = getFileName(uri);
        String filePath = saveFileLocally(uri, fileName);
        if (filePath != null) {
            String date = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
            dbHelper.insertDocument(petId, fileName, filePath, type, date, "", currentFolderId);
            loadItems();
            Toast.makeText(this, "File uploaded", Toast.LENGTH_SHORT).show();
        }
    }

    private String saveFileLocally(Uri uri, String fileName) {
        try {
            InputStream is = getContentResolver().openInputStream(uri);
            File dir = new File(getFilesDir(), "pet_documents");
            if (!dir.exists()) dir.mkdirs();
            File file = new File(dir, System.currentTimeMillis() + "_" + fileName);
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

    private String getFileName(Uri uri) {
        String result = null;
        if (uri.getScheme().equals("content")) {
            Cursor cursor = getContentResolver().query(uri, null, null, null, null);
            try {
                if (cursor != null && cursor.moveToFirst()) {
                    result = cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME));
                }
            } finally {
                if (cursor != null) cursor.close();
            }
        }
        if (result == null) {
            result = uri.getPath();
            int cut = result.lastIndexOf('/');
            if (cut != -1) result = result.substring(cut + 1);
        }
        return result;
    }

    @Override
    public void onFolderClick(DocumentFolder folder) {
        folderStack.push(currentFolderId);
        breadcrumbStack.push(folder.getFolderName());
        currentFolderId = folder.getId();
        loadItems();
    }

    @Override
    public void onDocumentClick(PetDocument document) {
        try {
            File file = new File(document.getFilePath());
            if (!file.exists()) {
                Toast.makeText(this, "File does not exist", Toast.LENGTH_SHORT).show();
                return;
            }

            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file);
            
            // Reliable extension extraction
            String fileName = file.getName();
            String extension = "";
            int lastDot = fileName.lastIndexOf('.');
            if (lastDot >= 0) {
                extension = fileName.substring(lastDot + 1).toLowerCase();
            }

            String mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension);
            
            if (mime == null) {
                String storedType = document.getFileType();
                if ("image".equalsIgnoreCase(storedType)) {
                    mime = "image/*";
                } else if (storedType != null && storedType.contains("/")) {
                    mime = storedType;
                } else {
                    mime = "*/*";
                }
            }

            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, mime);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            
            startActivity(Intent.createChooser(intent, "Open " + document.getTitle()));
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Cannot open file: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onPhotoClick(PetPhoto photo) {
        // This is now only for photos specifically added to documents if any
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
    public void onLogClick(GeneralLog log) {
        Intent intent = new Intent(this, CreateLogActivity.class);
        intent.putExtra("mode", "edit");
        intent.putExtra("log_id", log.getId());
        intent.putExtra("pet_id", petId);
        intent.putExtra("category", log.getCategory());
        intent.putExtra("date_time", log.getDateTime());
        intent.putExtra("note", log.getNote());
        intent.putExtra("photo_path", log.getPhotoPath());
        if (currentFolderId != null) intent.putExtra("folder_id", (int)currentFolderId);
        startActivity(intent);
    }

    @Override
    public void onBackPressed() {
        if (!folderStack.isEmpty()) {
            currentFolderId = folderStack.pop();
            breadcrumbStack.pop();
            loadItems();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
