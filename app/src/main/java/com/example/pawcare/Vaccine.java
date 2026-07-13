package com.example.pawcare;

/**
 * Vaccine.java — data model for a vaccination record.
 */
public class Vaccine {
    private int    localId;
    private int    petId;
    private String vaccineName;
    private String dateGiven;
    private String nextDue;
    private String clinic;

    public Vaccine() {}

    public Vaccine(int localId, int petId, String vaccineName,
                   String dateGiven, String nextDue, String clinic) {
        this.localId     = localId;
        this.petId       = petId;
        this.vaccineName = vaccineName;
        this.dateGiven   = dateGiven;
        this.nextDue     = nextDue;
        this.clinic      = clinic;
    }

    public int    getLocalId()     { return localId; }
    public int    getPetId()       { return petId; }
    public String getVaccineName() { return vaccineName; }
    public String getDateGiven()   { return dateGiven; }
    public String getNextDue()     { return nextDue; }
    public String getClinic()      { return clinic; }

    public void setLocalId(int id)             { this.localId = id; }
    public void setPetId(int id)               { this.petId = id; }
    public void setVaccineName(String name)    { this.vaccineName = name; }
    public void setDateGiven(String date)      { this.dateGiven = date; }
    public void setNextDue(String date)        { this.nextDue = date; }
    public void setClinic(String clinic)       { this.clinic = clinic; }
}
