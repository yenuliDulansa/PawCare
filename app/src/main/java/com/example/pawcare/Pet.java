package com.example.pawcare;

/**
 * Pet.java — data model class for a pet.
 * Used to pass pet data between activities via Intent (Practical 05 pattern).
 */
public class Pet {
    private int    localId;   // SQLite row ID (for local operations)
    private String firestoreId; // Firestore document ID
    private String uid;       // Firebase user UID (owner)
    private String name;
    private String species;
    private String breed;
    private String dob;
    private String gender;
    private String photoUrl;

    // Required empty constructor for Firestore
    public Pet() {}

    public Pet(int localId, String uid, String name, String species,
               String breed, String dob, String gender, String photoUrl) {
        this.localId  = localId;
        this.uid      = uid;
        this.name     = name;
        this.species  = species;
        this.breed    = breed;
        this.dob      = dob;
        this.gender   = gender;
        this.photoUrl = photoUrl;
    }

    // Getters
    public int    getLocalId()     { return localId; }
    public String getFirestoreId() { return firestoreId; }
    public String getUid()         { return uid; }
    public String getName()        { return name; }
    public String getSpecies()     { return species; }
    public String getBreed()       { return breed; }
    public String getDob()         { return dob; }
    public String getGender()      { return gender; }
    public String getPhotoUrl()    { return photoUrl; }

    // Setters
    public void setLocalId(int id)          { this.localId = id; }
    public void setFirestoreId(String id)   { this.firestoreId = id; }
    public void setUid(String uid)          { this.uid = uid; }
    public void setName(String name)        { this.name = name; }
    public void setSpecies(String species)  { this.species = species; }
    public void setBreed(String breed)      { this.breed = breed; }
    public void setDob(String dob)          { this.dob = dob; }
    public void setGender(String gender)    { this.gender = gender; }
    public void setPhotoUrl(String url)     { this.photoUrl = url; }

    // Helper: display species + breed combined
    public String getSpeciesBreed() {
        if (breed == null || breed.isEmpty()) return species;
        return species + " · " + breed;
    }
}
