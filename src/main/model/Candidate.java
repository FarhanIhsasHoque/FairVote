package model;

import org.json.JSONObject;

// Represents a candidate with a name and party(optional).
// The identity of a candidate is (name, party).

public class Candidate {
    private final String name;
    private final String party;

    // REQUIRES: name has non-zero length; party may be null or empty
    // Modifies: this
    // EFFECTS: constructs a candidate with given name and party (empty string if
    // party null)

    public Candidate(String name, String party) {
        this.name = name;
        this.party = (party == null) ? "" : party;
    }

    public String getName() {
        return name;
    }

    public String getParty() {
        return party;
    }

    // EFFECTS: returns a label "name (party)" or just "name" if party empty

    public String label() {
        return party.isEmpty() ? name : name + " (" + party + ")";
    }


    // EFFECTS: converts this candidate to a JSON object
    public JSONObject toJson() {
        JSONObject json = new JSONObject();
        json.put("name", name);
        json.put("party", party);
        return json;
    }
}
