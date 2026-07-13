package com.example.pawcare;

public class GeneralLog {
    private int id;
    private int petId;
    private String category;
    private String dateTime;
    private String photoPath;
    private String note;

    public GeneralLog(int id, int petId, String category, String dateTime, String photoPath, String note) {
        this.id = id;
        this.petId = petId;
        this.category = category;
        this.dateTime = dateTime;
        this.photoPath = photoPath;
        this.note = note;
    }

    public int getId() { return id; }
    public int getPetId() { return petId; }
    public String getCategory() { return category; }
    public String getDateTime() { return dateTime; }
    public String getPhotoPath() { return photoPath; }
    public String getNote() { return note; }
}