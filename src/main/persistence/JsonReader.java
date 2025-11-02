package persistence;

// Code modeled after the sample project(WorkRoom)

import model.Constituency;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;

// Reads a Constituency from JSON stored in a file.

public class JsonReader {

    private final String source;

    /**
     * REQUIRES: source is a relative path under ./data (e.g.,
     * "./data/fairvote.json")
     * EFFECTS: constructs a reader configured to read from source
     */
    public JsonReader(String source) {
        this.source = source;
    }

    /**
     * EFFECTS: reads JSON from source and returns a Constituency reconstructed from
     * it;
     * throws IOException if an I/O error occurs while reading
     */
    public Constituency read() throws IOException {
        throw new UnsupportedOperationException("Spec-only stub: implement in next step");
    }

    /**
     * EFFECTS: parses a Constituency from the given root JSON object and returns it
     */
    protected Constituency parseConstituency(JSONObject root) {
        throw new UnsupportedOperationException("Spec-only stub: implement in next step");
    }

    /**
     * MODIFIES: con
     * EFFECTS: parses all candidates from the array and adds them to con
     */
    protected void addCandidates(Constituency con, JSONArray candidatesArray) {
        // stub
    }

    /**
     * MODIFIES: con
     * EFFECTS: parses all voters from the array and registers them in con
     */
    protected void addVoters(Constituency con, JSONArray votersArray) {
        // stub
    }

    /**
     * MODIFIES: con
     * EFFECTS: restores vote counts in con from the given JSON object mapping label
     * -> count
     */
    protected void restoreVotes(Constituency con, JSONObject votesObject) {
        // stub
    }
}
