package com.example.pawcare;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * DatabaseHelper — FIXED v4
 * Added: Documents, Gallery, and Folder-scoped data (Version 7).
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME    = "PawCareDB";
    private static final int    DB_VERSION = 7;

    public static final String TABLE_PETS  = "pets";
    public static final String COL_ID      = "id";
    public static final String COL_UID     = "uid";
    public static final String COL_NAME    = "name";
    public static final String COL_SPECIES = "species";
    public static final String COL_BREED   = "breed";
    public static final String COL_DOB     = "dob";
    public static final String COL_GENDER  = "gender";
    public static final String COL_PHOTO   = "photo_url";

    public static final String TABLE_VACCINES  = "vaccines";
    public static final String COL_PET_ID      = "pet_id";
    public static final String COL_VACCINE     = "vaccine_name";
    public static final String COL_DATE_GIVEN  = "date_given";
    public static final String COL_NEXT_DUE    = "next_due";
    public static final String COL_CLINIC      = "clinic";

    public static final String TABLE_WEIGHTS   = "weights";
    public static final String COL_WEIGHT      = "weight_kg";
    public static final String COL_DATE        = "date";
    public static final String COL_NOTE        = "note";

    // --- Feeding & Medication ---
    public static final String TABLE_FEEDING_SCHEDULES = "feeding_schedules";
    public static final String COL_TIME               = "scheduled_time";

    public static final String TABLE_FEEDING_LOGS      = "feeding_logs";
    public static final String COL_FOOD_TYPE          = "food_type";
    public static final String COL_AMOUNT             = "amount";
    public static final String COL_LOGGED_TIME        = "logged_time";
    public static final String COL_STATUS             = "status";

    public static final String TABLE_MEDICATION_SCHEDULES = "medication_schedules";
    public static final String COL_MED_NAME              = "med_name";
    public static final String COL_DOSAGE               = "dosage";
    public static final String COL_UNIT                 = "unit";
    public static final String COL_FREQUENCY            = "frequency";
    public static final String COL_START_DATE           = "start_date";
    public static final String COL_END_DATE             = "end_date";

    public static final String TABLE_MEDICATION_LOGS     = "medication_logs";
    public static final String COL_MED_SCHED_ID         = "med_sched_id";

    // --- General Logs & Custom Categories ---
    public static final String TABLE_CUSTOM_CATEGORIES = "custom_categories";
    public static final String COL_CATEGORY_NAME       = "category_name";

    public static final String TABLE_GENERAL_LOGS      = "general_logs";
    public static final String COL_LOG_CATEGORY        = "log_category";
    public static final String COL_DATE_TIME           = "date_time";

    // --- Documents & Gallery ---
    public static final String TABLE_DOCUMENT_FOLDERS = "document_folders";
    public static final String COL_FOLDER_NAME        = "folder_name";
    public static final String COL_PARENT_FOLDER_ID   = "parent_folder_id";

    public static final String TABLE_PET_DOCUMENTS    = "pet_documents";
    public static final String COL_TITLE              = "title";
    public static final String COL_FILE_PATH          = "file_path";
    public static final String COL_FILE_TYPE          = "file_type";
    public static final String COL_UPLOADED_DATE      = "uploaded_date";
    public static final String COL_FOLDER_ID          = "folder_id";

    public static final String TABLE_PET_PHOTOS       = "pet_photos";
    public static final String COL_PHOTO_PATH         = "photo_path";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_PETS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COL_UID + " TEXT," + COL_NAME + " TEXT," +
                COL_SPECIES + " TEXT," + COL_BREED + " TEXT," +
                COL_DOB + " TEXT," + COL_GENDER + " TEXT," +
                COL_PHOTO + " TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_VACCINES + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COL_PET_ID + " INTEGER," + COL_VACCINE + " TEXT," +
                COL_DATE_GIVEN + " TEXT," + COL_NEXT_DUE + " TEXT," +
                COL_CLINIC + " TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_WEIGHTS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COL_PET_ID + " INTEGER," + COL_WEIGHT + " REAL," +
                COL_DATE + " TEXT," + COL_NOTE + " TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_FEEDING_SCHEDULES + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COL_PET_ID + " INTEGER," +
                COL_TIME + " TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_FEEDING_LOGS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COL_PET_ID + " INTEGER," +
                COL_FOOD_TYPE + " TEXT," +
                COL_AMOUNT + " TEXT," +
                COL_TIME + " TEXT," +
                COL_LOGGED_TIME + " TEXT," +
                COL_STATUS + " TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_MEDICATION_SCHEDULES + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COL_PET_ID + " INTEGER," +
                COL_MED_NAME + " TEXT," +
                COL_DOSAGE + " TEXT," +
                COL_UNIT + " TEXT," +
                COL_FREQUENCY + " INTEGER," +
                COL_START_DATE + " TEXT," +
                COL_END_DATE + " TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_MEDICATION_LOGS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COL_PET_ID + " INTEGER," +
                COL_MED_SCHED_ID + " INTEGER," +
                COL_DATE + " TEXT," +
                COL_TIME + " TEXT," +
                COL_STATUS + " TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_CUSTOM_CATEGORIES + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COL_PET_ID + " INTEGER," +
                COL_CATEGORY_NAME + " TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_GENERAL_LOGS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COL_PET_ID + " INTEGER," +
                COL_LOG_CATEGORY + " TEXT," +
                COL_DATE_TIME + " TEXT," +
                COL_PHOTO_PATH + " TEXT," +
                COL_NOTE + " TEXT," +
                COL_FOLDER_ID + " INTEGER)");

        db.execSQL("CREATE TABLE " + TABLE_DOCUMENT_FOLDERS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COL_PET_ID + " INTEGER," +
                COL_FOLDER_NAME + " TEXT," +
                COL_DATE + " TEXT," +
                COL_PARENT_FOLDER_ID + " INTEGER)");

        db.execSQL("CREATE TABLE " + TABLE_PET_DOCUMENTS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COL_PET_ID + " INTEGER," +
                COL_TITLE + " TEXT," +
                COL_FILE_PATH + " TEXT," +
                COL_FILE_TYPE + " TEXT," +
                COL_UPLOADED_DATE + " TEXT," +
                COL_NOTE + " TEXT," +
                COL_FOLDER_ID + " INTEGER)");

        db.execSQL("CREATE TABLE " + TABLE_PET_PHOTOS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COL_PET_ID + " INTEGER," +
                COL_PHOTO_PATH + " TEXT," +
                COL_UPLOADED_DATE + " TEXT," +
                COL_FOLDER_ID + " INTEGER)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 4) {
            db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_CUSTOM_CATEGORIES + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    COL_PET_ID + " INTEGER," +
                    COL_CATEGORY_NAME + " TEXT)");

            db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_GENERAL_LOGS + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    COL_PET_ID + " INTEGER," +
                    COL_LOG_CATEGORY + " TEXT," +
                    COL_DATE_TIME + " TEXT," +
                    COL_NOTE + " TEXT)");
        }
        if (oldVersion < 5) {
            db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_DOCUMENT_FOLDERS + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    COL_PET_ID + " INTEGER," +
                    COL_FOLDER_NAME + " TEXT," +
                    COL_DATE + " TEXT," +
                    COL_PARENT_FOLDER_ID + " INTEGER)");

            db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_PET_DOCUMENTS + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    COL_PET_ID + " INTEGER," +
                    COL_TITLE + " TEXT," +
                    COL_FILE_PATH + " TEXT," +
                    COL_FILE_TYPE + " TEXT," +
                    COL_UPLOADED_DATE + " TEXT," +
                    COL_NOTE + " TEXT," +
                    COL_FOLDER_ID + " INTEGER)");

            db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_PET_PHOTOS + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    COL_PET_ID + " INTEGER," +
                    COL_PHOTO_PATH + " TEXT," +
                    COL_UPLOADED_DATE + " TEXT)");
        }
        if (oldVersion < 6) {
            db.execSQL("ALTER TABLE " + TABLE_GENERAL_LOGS + " ADD COLUMN " + COL_PHOTO_PATH + " TEXT");
        }
        if (oldVersion < 7) {
            db.execSQL("ALTER TABLE " + TABLE_PET_PHOTOS + " ADD COLUMN " + COL_FOLDER_ID + " INTEGER");
            db.execSQL("ALTER TABLE " + TABLE_GENERAL_LOGS + " ADD COLUMN " + COL_FOLDER_ID + " INTEGER");
        }
    }

    // ── PET CRUD ─────────────────────────────────────────────────────────────

    public long insertPet(String uid, String name, String species,
                          String breed, String dob, String gender, String photoUrl) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv  = new ContentValues();
        cv.put(COL_UID, uid);   cv.put(COL_NAME, name);
        cv.put(COL_SPECIES, species); cv.put(COL_BREED, breed);
        cv.put(COL_DOB, dob);   cv.put(COL_GENDER, gender);
        cv.put(COL_PHOTO, photoUrl);
        return db.insert(TABLE_PETS, null, cv);
    }

    public Cursor getPetsByUid(String uid) {
        return getReadableDatabase().query(TABLE_PETS, null,
                COL_UID + "=?", new String[]{uid},
                null, null, COL_NAME + " ASC");
    }

    public Cursor getPetById(int id) {
        return getReadableDatabase().query(TABLE_PETS, null,
                COL_ID + "=?", new String[]{String.valueOf(id)},
                null, null, null);
    }

    public int updatePet(int id, String name, String species, String breed,
                         String dob, String gender, String photoUrl) {
        ContentValues cv = new ContentValues();
        cv.put(COL_NAME, name);   cv.put(COL_SPECIES, species);
        cv.put(COL_BREED, breed); cv.put(COL_DOB, dob);
        cv.put(COL_GENDER, gender); cv.put(COL_PHOTO, photoUrl);
        return getWritableDatabase().update(TABLE_PETS, cv,
                COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    public int deletePet(int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_VACCINES, COL_PET_ID + "=?", new String[]{String.valueOf(id)});
        return db.delete(TABLE_PETS, COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    // ── VACCINE CRUD ─────────────────────────────────────────────────────────

    public long insertVaccine(int petId, String vaccineName,
                              String dateGiven, String nextDue, String clinic) {
        ContentValues cv = new ContentValues();
        cv.put(COL_PET_ID, petId);   cv.put(COL_VACCINE, vaccineName);
        cv.put(COL_DATE_GIVEN, dateGiven); cv.put(COL_NEXT_DUE, nextDue);
        cv.put(COL_CLINIC, clinic);
        return getWritableDatabase().insert(TABLE_VACCINES, null, cv);
    }

    public int updateVaccine(int id, String vaccineName, String dateGiven,
                             String nextDue, String clinic) {
        ContentValues cv = new ContentValues();
        cv.put(COL_VACCINE, vaccineName);
        cv.put(COL_DATE_GIVEN, dateGiven);
        cv.put(COL_NEXT_DUE, nextDue);
        cv.put(COL_CLINIC, clinic);
        return getWritableDatabase().update(TABLE_VACCINES, cv,
                COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    public Cursor getVaccinesByPet(int petId) {
        return getReadableDatabase().query(TABLE_VACCINES, null,
                COL_PET_ID + "=?", new String[]{String.valueOf(petId)},
                null, null, COL_DATE_GIVEN + " DESC");
    }

    public int getVaccineCountForPet(int petId) {
        String sql = "SELECT COUNT(*) FROM " + TABLE_VACCINES + " WHERE " + COL_PET_ID + " = ?";
        Cursor c = getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(petId)});
        int count = 0;
        if (c.moveToFirst()) count = c.getInt(0);
        c.close();
        return count;
    }

    public int deleteVaccine(int id) {
        return getWritableDatabase().delete(TABLE_VACCINES,
                COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    public Cursor getUpcomingVaccines(String uid) {
        String sql = "SELECT v.*, p." + COL_NAME + " AS pet_name, p." + COL_SPECIES +
                " AS pet_species FROM " + TABLE_VACCINES + " v " +
                "JOIN " + TABLE_PETS + " p ON v." + COL_PET_ID + " = p." + COL_ID +
                " WHERE p." + COL_UID + " = ? AND v." + COL_NEXT_DUE + " != ''" +
                " ORDER BY v." + COL_NEXT_DUE + " ASC";
        return getReadableDatabase().rawQuery(sql, new String[]{uid});
    }

    public int getUpcomingReminderCount(int petId) {
        int count = 0;
        String vSql = "SELECT COUNT(*) FROM " + TABLE_VACCINES + " WHERE " + COL_PET_ID + " = ? AND " + COL_NEXT_DUE + " != ''";
        Cursor vCursor = getReadableDatabase().rawQuery(vSql, new String[]{String.valueOf(petId)});
        if (vCursor.moveToFirst()) count += vCursor.getInt(0);
        vCursor.close();

        String mSql = "SELECT COUNT(*) FROM " + TABLE_MEDICATION_SCHEDULES + " WHERE " + COL_PET_ID + " = ?";
        Cursor mCursor = getReadableDatabase().rawQuery(mSql, new String[]{String.valueOf(petId)});
        if (mCursor.moveToFirst()) count += mCursor.getInt(0);
        mCursor.close();

        return count;
    }

    // ── WEIGHT CRUD ──────────────────────────────────────────────────────────

    public long insertWeight(int petId, float weight, String date, String note) {
        ContentValues cv = new ContentValues();
        cv.put(COL_PET_ID, petId);
        cv.put(COL_WEIGHT, weight);
        cv.put(COL_DATE,   date);
        cv.put(COL_NOTE,   note);
        return getWritableDatabase().insert(TABLE_WEIGHTS, null, cv);
    }

    public Cursor getWeightsByPet(int petId) {
        return getReadableDatabase().query(TABLE_WEIGHTS, null,
                COL_PET_ID + "=?", new String[]{String.valueOf(petId)},
                null, null, COL_DATE + " DESC");
    }

    public Cursor getLatestWeight(int petId) {
        String sql = "SELECT * FROM " + TABLE_WEIGHTS + " WHERE " + COL_PET_ID + " = ? ORDER BY " + COL_DATE + " DESC LIMIT 1";
        return getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(petId)});
    }

    public int deleteWeight(int id) {
        return getWritableDatabase().delete(TABLE_WEIGHTS,
                COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    // ── FEEDING CRUD ─────────────────────────────────────────────────────────

    public long insertFeedingSchedule(int petId, String time) {
        ContentValues cv = new ContentValues();
        cv.put(COL_PET_ID, petId);
        cv.put(COL_TIME, time);
        return getWritableDatabase().insert(TABLE_FEEDING_SCHEDULES, null, cv);
    }

    public Cursor getFeedingSchedules(int petId) {
        return getReadableDatabase().query(TABLE_FEEDING_SCHEDULES, null,
                COL_PET_ID + "=?", new String[]{String.valueOf(petId)},
                null, null, COL_TIME + " ASC");
    }

    public int deleteFeedingSchedule(int id) {
        return getWritableDatabase().delete(TABLE_FEEDING_SCHEDULES,
                COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    public long logFeeding(int petId, String foodType, String amount, String scheduledTime, String loggedTime, String status) {
        ContentValues cv = new ContentValues();
        cv.put(COL_PET_ID, petId);
        cv.put(COL_FOOD_TYPE, foodType);
        cv.put(COL_AMOUNT, amount);
        cv.put(COL_TIME, scheduledTime);
        cv.put(COL_LOGGED_TIME, loggedTime);
        cv.put(COL_STATUS, status);
        return getWritableDatabase().insert(TABLE_FEEDING_LOGS, null, cv);
    }

    public Cursor getFeedingLogs(int petId) {
        return getReadableDatabase().query(TABLE_FEEDING_LOGS, null,
                COL_PET_ID + "=?", new String[]{String.valueOf(petId)},
                null, null, COL_ID + " DESC");
    }

    // ── MEDICATION CRUD ──────────────────────────────────────────────────────

    public long insertMedicationSchedule(int petId, String name, String dosage, String unit, int frequency, String start, String end) {
        ContentValues cv = new ContentValues();
        cv.put(COL_PET_ID, petId);
        cv.put(COL_MED_NAME, name);
        cv.put(COL_DOSAGE, dosage);
        cv.put(COL_UNIT, unit);
        cv.put(COL_FREQUENCY, frequency);
        cv.put(COL_START_DATE, start);
        cv.put(COL_END_DATE, end);
        return getWritableDatabase().insert(TABLE_MEDICATION_SCHEDULES, null, cv);
    }

    public Cursor getMedicationSchedules(int petId) {
        return getReadableDatabase().query(TABLE_MEDICATION_SCHEDULES, null,
                COL_PET_ID + "=?", new String[]{String.valueOf(petId)},
                null, null, null);
    }

    public long logMedication(int petId, int schedId, String date, String time, String status) {
        ContentValues cv = new ContentValues();
        cv.put(COL_PET_ID, petId);
        cv.put(COL_MED_SCHED_ID, schedId);
        cv.put(COL_DATE, date);
        cv.put(COL_TIME, time);
        cv.put(COL_STATUS, status);
        return getWritableDatabase().insert(TABLE_MEDICATION_LOGS, null, cv);
    }

    public Cursor getMedicationLogs(int petId) {
        return getReadableDatabase().query(TABLE_MEDICATION_LOGS, null,
                COL_PET_ID + "=?", new String[]{String.valueOf(petId)},
                null, null, COL_ID + " DESC");
    }

    // ── GENERAL LOGS CRUD ────────────────────────────────────────────────────

    public int updateGeneralLog(int id, String dateTime, String photoPath, String note) {
        ContentValues cv = new ContentValues();
        cv.put(COL_DATE_TIME, dateTime);
        cv.put(COL_PHOTO_PATH, photoPath);
        cv.put(COL_NOTE, note);
        return getWritableDatabase().update(TABLE_GENERAL_LOGS, cv, COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    public long insertGeneralLog(int petId, String category, String dateTime, String photoPath, String note, Integer folderId) {
        ContentValues cv = new ContentValues();
        cv.put(COL_PET_ID, petId);
        cv.put(COL_LOG_CATEGORY, category);
        cv.put(COL_DATE_TIME, dateTime);
        cv.put(COL_PHOTO_PATH, photoPath);
        cv.put(COL_NOTE, note);
        if (folderId == null) cv.putNull(COL_FOLDER_ID);
        else cv.put(COL_FOLDER_ID, folderId);
        return getWritableDatabase().insert(TABLE_GENERAL_LOGS, null, cv);
    }

    public Cursor getGeneralLogs(int petId, String category, Integer folderId) {
        String selection;
        String[] args;
        if (folderId == null) {
            selection = COL_PET_ID + "=? AND " + COL_LOG_CATEGORY + "=? AND " + COL_FOLDER_ID + " IS NULL";
            args = new String[]{String.valueOf(petId), category};
        } else {
            selection = COL_PET_ID + "=? AND " + COL_LOG_CATEGORY + "=? AND " + COL_FOLDER_ID + "=?";
            args = new String[]{String.valueOf(petId), category, String.valueOf(folderId)};
        }
        return getReadableDatabase().query(TABLE_GENERAL_LOGS, null, selection, args, null, null, COL_ID + " DESC");
    }

    // ── CUSTOM CATEGORIES CRUD ───────────────────────────────────────────────

    public long insertCustomCategory(int petId, String name) {
        ContentValues cv = new ContentValues();
        cv.put(COL_PET_ID, petId);
        cv.put(COL_CATEGORY_NAME, name);
        return getWritableDatabase().insert(TABLE_CUSTOM_CATEGORIES, null, cv);
    }

    public Cursor getCustomCategories(int petId) {
        return getReadableDatabase().query(TABLE_CUSTOM_CATEGORIES, null,
                COL_PET_ID + "=?", new String[]{String.valueOf(petId)},
                null, null, COL_CATEGORY_NAME + " ASC");
    }

    public int deleteCustomCategory(int id) {
        return getWritableDatabase().delete(TABLE_CUSTOM_CATEGORIES,
                COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    // ── DOCUMENTS & GALLERY CRUD ──────────────────────────────────────────────

    public long insertFolder(int petId, String folderName, String date, Integer parentFolderId) {
        ContentValues cv = new ContentValues();
        cv.put(COL_PET_ID, petId);
        cv.put(COL_FOLDER_NAME, folderName);
        cv.put(COL_DATE, date);
        if (parentFolderId == null) cv.putNull(COL_PARENT_FOLDER_ID);
        else cv.put(COL_PARENT_FOLDER_ID, parentFolderId);
        return getWritableDatabase().insert(TABLE_DOCUMENT_FOLDERS, null, cv);
    }

    public Cursor getFolders(int petId, Integer parentFolderId) {
        String selection;
        String[] args;
        if (parentFolderId == null) {
            selection = COL_PET_ID + "=? AND " + COL_PARENT_FOLDER_ID + " IS NULL";
            args = new String[]{String.valueOf(petId)};
        } else {
            selection = COL_PET_ID + "=? AND " + COL_PARENT_FOLDER_ID + "=?";
            args = new String[]{String.valueOf(petId), String.valueOf(parentFolderId)};
        }
        return getReadableDatabase().query(TABLE_DOCUMENT_FOLDERS, null, selection, args, null, null, COL_FOLDER_NAME + " ASC");
    }

    public long insertDocument(int petId, String title, String filePath, String fileType, String date, String note, Integer folderId) {
        ContentValues cv = new ContentValues();
        cv.put(COL_PET_ID, petId);
        cv.put(COL_TITLE, title);
        cv.put(COL_FILE_PATH, filePath);
        cv.put(COL_FILE_TYPE, fileType);
        cv.put(COL_UPLOADED_DATE, date);
        cv.put(COL_NOTE, note);
        if (folderId == null) cv.putNull(COL_FOLDER_ID);
        else cv.put(COL_FOLDER_ID, folderId);
        return getWritableDatabase().insert(TABLE_PET_DOCUMENTS, null, cv);
    }

    public Cursor getDocuments(int petId, Integer folderId) {
        String selection;
        String[] args;
        if (folderId == null) {
            selection = COL_PET_ID + "=? AND " + COL_FOLDER_ID + " IS NULL";
            args = new String[]{String.valueOf(petId)};
        } else {
            selection = COL_PET_ID + "=? AND " + COL_FOLDER_ID + "=?";
            args = new String[]{String.valueOf(petId), String.valueOf(folderId)};
        }
        return getReadableDatabase().query(TABLE_PET_DOCUMENTS, null, selection, args, null, null, COL_UPLOADED_DATE + " DESC");
    }

    public int getDocumentCountForPet(int petId) {
        String sql = "SELECT COUNT(*) FROM " + TABLE_PET_DOCUMENTS + " WHERE " + COL_PET_ID + " = ?";
        Cursor c = getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(petId)});
        int count = 0;
        if (c.moveToFirst()) count = c.getInt(0);
        c.close();
        return count;
    }

    public long insertPhoto(int petId, String photoPath, String date, Integer folderId) {
        ContentValues cv = new ContentValues();
        cv.put(COL_PET_ID, petId);
        cv.put(COL_PHOTO_PATH, photoPath);
        cv.put(COL_UPLOADED_DATE, date);
        if (folderId == null) cv.putNull(COL_FOLDER_ID);
        else cv.put(COL_FOLDER_ID, folderId);
        return getWritableDatabase().insert(TABLE_PET_PHOTOS, null, cv);
    }

    public Cursor getPhotosByPet(int petId, Integer folderId) {
        String selection;
        String[] args;
        if (folderId == null) {
            selection = COL_PET_ID + "=? AND " + COL_FOLDER_ID + " IS NULL";
            args = new String[]{String.valueOf(petId)};
        } else {
            selection = COL_PET_ID + "=? AND " + COL_FOLDER_ID + "=?";
            args = new String[]{String.valueOf(petId), String.valueOf(folderId)};
        }
        return getReadableDatabase().query(TABLE_PET_PHOTOS, null, selection, args, null, null, COL_UPLOADED_DATE + " DESC");
    }

    public int getPhotoCountForPet(int petId) {
        String sql = "SELECT COUNT(*) FROM " + TABLE_PET_PHOTOS + " WHERE " + COL_PET_ID + " = ?";
        Cursor c = getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(petId)});
        int count = 0;
        if (c.moveToFirst()) count = c.getInt(0);
        c.close();
        return count;
    }
}
