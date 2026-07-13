package com.example.pawcare;

public class MedicationSchedule {
    private int id;
    private int petId;
    private String medName;
    private String dosage;
    private String unit;
    private int frequency;
    private String startDate;
    private String endDate;

    public MedicationSchedule(int id, int petId, String medName, String dosage, String unit, int frequency, String startDate, String endDate) {
        this.id = id;
        this.petId = petId;
        this.medName = medName;
        this.dosage = dosage;
        this.unit = unit;
        this.frequency = frequency;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public int getId() { return id; }
    public int getPetId() { return petId; }
    public String getMedName() { return medName; }
    public String getDosage() { return dosage; }
    public String getUnit() { return unit; }
    public int getFrequency() { return frequency; }
    public String getStartDate() { return startDate; }
    public String getEndDate() { return endDate; }
}
