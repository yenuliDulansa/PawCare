package com.example.pawcare;

public class PetPhoto {
    private int id;
    private int petId;
    private String photoPath;
    private String uploadedDate;

    public PetPhoto(int id, int petId, String photoPath, String uploadedDate) {
        this.id = id;
        this.petId = petId;
        this.photoPath = photoPath;
        this.uploadedDate = uploadedDate;
    }

    public int getId() { return id; }
    public int getPetId() { return petId; }
    public String getPhotoPath() { return photoPath; }
    public String getUploadedDate() { return uploadedDate; }
}
