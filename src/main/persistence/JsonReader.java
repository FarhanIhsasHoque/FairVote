package persistence;

import org.json.JSONArray;
import org.json.JSONObject;
import model.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

// Reads JSON data and rebuilds the Constituency
// Persistence classes modeled after the JSON demo app (WorkRoom)
public class JsonReader {
    private final String source;

    public JsonReader(String source) {
        this.source = source;
    }

    public Constituency read() throws IOException {
        String content = new String(Files.readAllBytes(Paths.get(source)));
        JSONObject json = new JSONObject(content);
        return parseConstituency(json);
    }

    private Constituency parseConstituency(JSONObject json) {
        String name = json.getString("name");
        Constituency con = new Constituency(name);

        JSONArray candidates = json.getJSONArray("candidates");
        for (int i = 0; i < candidates.length(); i++) {
            JSONObject c = candidates.getJSONObject(i);
            con.addCandidate(new Candidate(c.getString("name"), c.getString("party")));
        }

        JSONArray voters = json.getJSONArray("voters");
        for (int i = 0; i < voters.length(); i++) {
            JSONObject v = voters.getJSONObject(i);
            con.registerVoter(new Voter(v.getInt("id"), v.getString("name")));
        }

        // restore vote counts
        JSONObject votes = json.getJSONObject("votes");
        for (String label : votes.keySet()) {
            int count = votes.getInt(label);
            con.getResults().put(label, count);
        }

        return con;
    }
}