package persistence;

import model.Candidate;

// Code modeled after the sample project(WorkRoom)

import model.Constituency;
import model.Voter;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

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
        final String content;
        try {
            content = Files.readString(Path.of(source), StandardCharsets.UTF_8);
        } catch (InvalidPathException | SecurityException e) {
            throw new IOException("Invalid or disallowed path: " + source, e);
        } catch (NoSuchFileException e) {
            throw new IOException("File not found: " + source, e);
        }
        JSONObject root = new JSONObject(content);
        return parseConstituency(root);
    }

    /**
     * EFFECTS: parses a Constituency from the given root JSON object and returns it
     */
    protected Constituency parseConstituency(JSONObject root) {
        String name = root.getString("name");
        Constituency con = new Constituency(name);

        if (root.has("candidates")) {
            addCandidates(con, root.getJSONArray("candidates"));
        }
        if (root.has("voters")) {
            addVoters(con, root.getJSONArray("voters"));
        }
        if (root.has("votes")) {
            restoreVotes(con, root.getJSONObject("votes"));
        }
        return con;
    }

    /**
     * MODIFIES: con
     * EFFECTS: parses all candidates from the array and adds them to con
     */
    protected void addCandidates(Constituency con, JSONArray candidatesArray) {
        for (int i = 0; i < candidatesArray.length(); i++) {
            JSONObject c = candidatesArray.getJSONObject(i);
            String cname = c.getString("name");
            String party = c.optString("party", "");
            con.addCandidate(new Candidate(cname, party));
        }
    }

    /**
     * MODIFIES: con
     * EFFECTS: parses all voters from the array and registers them in con
     */
    protected void addVoters(Constituency con, JSONArray votersArray) {
        for (int i = 0; i < votersArray.length(); i++) {
            JSONObject v = votersArray.getJSONObject(i);
            int id = v.getInt("id");
            String name = v.getString("name");
            con.registerVoter(new Voter(id, name));
        }
    }

    /**
     * MODIFIES: con
     * EFFECTS: restores vote counts in con from the given JSON object mapping label
     * -> count
     */
    protected void restoreVotes(Constituency con, JSONObject votesObject) {
        for (String label : votesObject.keySet()) {
            int count = votesObject.getInt(label);
            // Assumes con.getResults() yields a mutable map (as in your earlier code)
            con.getResults().put(label, count);
        }
    }
}
