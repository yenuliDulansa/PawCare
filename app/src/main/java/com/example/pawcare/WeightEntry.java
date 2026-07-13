package com.example.pawcare;

/**
 * WeightEntry — data model for a weight tracking record.
 */
public class WeightEntry {
    private int    id;
    private int    petId;
    private float  weightKg;
    private String date;
    private String note;

    public WeightEntry(int id, int petId, float weightKg, String date, String note) {
        this.id       = id;
        this.petId    = petId;
        this.weightKg = weightKg;
        this.date     = date;
        this.note     = note;
    }

    public int    getId()       { return id; }
    public int    getPetId()    { return petId; }
    public float  getWeightKg() { return weightKg; }
    public String getDate()     { return date; }
    public String getNote()     { return note; }
}
