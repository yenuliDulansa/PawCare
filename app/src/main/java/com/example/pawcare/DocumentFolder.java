package com.example.pawcare;

public class DocumentFolder {
    private int id;
    private int petId;
    private String folderName;
    private String createdDate;
    private Integer parentFolderId;

    public DocumentFolder(int id, int petId, String folderName, String createdDate, Integer parentFolderId) {
        this.id = id;
        this.petId = petId;
        this.folderName = folderName;
        this.createdDate = createdDate;
        this.parentFolderId = parentFolderId;
    }

    public int getId() { return id; }
    public int getPetId() { return petId; }
    public String getFolderName() { return folderName; }
    public String getCreatedDate() { return createdDate; }
    public Integer getParentFolderId() { return parentFolderId; }
}
