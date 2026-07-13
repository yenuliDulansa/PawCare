package com.example.pawcare;

public class PetDocument {
    private int id;
    private int petId;
    private String title;
    private String filePath;
    private String fileType;
    private String uploadedDate;
    private String notes;
    private Integer folderId;

    public PetDocument(int id, int petId, String title, String filePath, String fileType, String uploadedDate, String notes, Integer folderId) {
        this.id = id;
        this.petId = petId;
        this.title = title;
        this.filePath = filePath;
        this.fileType = fileType;
        this.uploadedDate = uploadedDate;
        this.notes = notes;
        this.folderId = folderId;
    }

    public int getId() { return id; }
    public int getPetId() { return petId; }
    public String getTitle() { return title; }
    public String getFilePath() { return filePath; }
    public String getFileType() { return fileType; }
    public String getUploadedDate() { return uploadedDate; }
    public String getNotes() { return notes; }
    public Integer getFolderId() { return folderId; }
}
