package com.example.pawcare;

/**
 * ReminderItem.java — data model for one vaccination reminder card.
 * Used by ReminderAdapter to populate the Reminders screen.
 */
public class ReminderItem {
    private final String  petName;
    private final String  petSpecies;
    private final String  vaccineName;
    private final String  nextDue;
    private final String  clinic;
    private final boolean overdue; // true = due date has already passed (shown in red)

    public ReminderItem(String petName, String petSpecies, String vaccineName,
                        String nextDue, String clinic, boolean overdue) {
        this.petName     = petName;
        this.petSpecies  = petSpecies;
        this.vaccineName = vaccineName;
        this.nextDue     = nextDue;
        this.clinic      = clinic;
        this.overdue     = overdue;
    }

    public String  getPetName()     { return petName; }
    public String  getPetSpecies()  { return petSpecies; }
    public String  getVaccineName() { return vaccineName; }
    public String  getNextDue()     { return nextDue; }
    public String  getClinic()      { return clinic; }
    public boolean isOverdue()      { return overdue; }
}
