package com.example.pawcare;

public class MedicationLog {
    private int id;
    private int petId;
    private int medSchedId;
    private String date;
    private String time;
    private String status;

    public MedicationLog(int id, int petId, int medSchedId, String date, String time, String status) {
        this.id = id;
        this.petId = petId;
        this.medSchedId = medSchedId;
        this.date = date;
        this.time = time;
        this.status = status;
    }

    public int getId() { return id; }
    public int getPetId() { return petId; }
    public int getMedSchedId() { return medSchedId; }
    public String getDate() { return date; }
    public String getTime() { return time; }
    public String getStatus() { return status; }
}
