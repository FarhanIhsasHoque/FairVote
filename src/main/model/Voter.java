package model;

// Represents a voter with a unique id (within a constituency) and a display name.

public class Voter {
    private final int id;
    private final String name;

    // REQUIRES: id and name have non-zero length
    // Modifies: this
    // EFFECTS:  constructs a voter with given id and name
    public Voter(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}

