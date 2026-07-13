package com.example.pawcare;

public class FeedingLog {
    private int id;
    private int petId;
    private String foodType;
    private String amount;
    private String scheduledTime;
    private String loggedTime;
    private String status;

    public FeedingLog(int id, int petId, String foodType, String amount, String scheduledTime, String loggedTime, String status) {
        this.id = id;
        this.petId = petId;
        this.foodType = foodType;
        this.amount = amount;
        this.scheduledTime = scheduledTime;
        this.loggedTime = loggedTime;
        this.status = status;
    }

    public int getId() { return id; }
    public int getPetId() { return petId; }
    public String getFoodType() { return foodType; }
    public String getAmount() { return amount; }
    public String getScheduledTime() { return scheduledTime; }
    public String getLoggedTime() { return loggedTime; }
    public String getStatus() { return status; }
}
