package com.example.pawcare;

public class FeedingSchedule {
    private int id;
    private int petId;
    private String time;

    public FeedingSchedule(int id, int petId, String time) {
        this.id = id;
        this.petId = petId;
        this.time = time;
    }

    public int getId() { return id; }
    public int getPetId() { return petId; }
    public String getTime() { return time; }
}
