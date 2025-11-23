package model;

import java.util.*;
import org.json.JSONArray;
import org.json.JSONObject;

// Represents a constituency containing candidates and voters.
// add/list candidates, register voters, one-vote-per-voter, and view results.

public class Constituency {
    private final String name;
    private final List<Candidate> candidates; // insertion order preserved for UI
    private final Map<Integer, Voter> votersById; // unique voter ids (id > 0)
    private final Map<String, Integer> voteCounts; // key = candidate label, value = vote count
    private final Set<Integer> votedIds; // voter ids who already voted

    // REQUIRES: name has non-zero length
    // MODIFIES: this
    // EFFECTS: constructs an empty constituency with given name and logs creation
    public Constituency(String name) {
        this.name = name;
        this.candidates = new ArrayList<>();
        this.votersById = new HashMap<>();
        this.voteCounts = new HashMap<>();
        this.votedIds = new HashSet<>();
        EventLog.getInstance().logEvent(
                new Event("Constituency created: \"" + name + "\""));
    }

    // EFFECTS: returns the name of this constituency
    public String getName() {
        return name;
    }

    // REQUIRES: c != null
    // MODIFIES: this
    // EFFECTS: adds candidate if not already present by label(); returns true if
    //          added, false otherwise; logs successful addition
    public boolean addCandidate(Candidate c) {
        String label = c.label();
        if (hasCandidateLabel(label)) {
            return false; // duplicate by label -> not added
        }
        candidates.add(c);
        voteCounts.putIfAbsent(label, 0); // ensure a bucket exists in counts

        EventLog.getInstance().logEvent(
                new Event("Candidate added to \"" + name + "\": " + label));

        return true;
    }

    // EFFECTS: returns an unmodifiable list of candidates in insertion order
    public List<Candidate> getCandidates() {
        return Collections.unmodifiableList(candidates);
    }

    // REQUIRES: voter != null
    // MODIFIES: this
    // EFFECTS: registers voter if id not already present; returns true if added,
    //          false otherwise; logs successful registration
    public boolean registerVoter(Voter v) {
        if (votersById.containsKey(v.getId())) {
            return false; // duplicate voter id
        }
        votersById.put(v.getId(), v);

        EventLog.getInstance().logEvent(
                new Event("Voter registered in \"" + name + "\": id=" + v.getId()
                        + ", name=\"" + v.getName() + "\""));

        return true;
    }

    // EFFECTS: returns number of registered voters
    public int getVoterCount() {
        return votersById.size();
    }

    // REQUIRES: voterId is registered; candidate exists in this constituency; voter
    //           hasn't voted yet
    // MODIFIES: this
    // EFFECTS: records a vote and returns true;
    //          returns false if voter unknown OR candidate unknown OR voter already voted.
    //          Logs successful votes.
    public boolean castVote(int voterId, Candidate candidate) {
        if (!votersById.containsKey(voterId)) {
            return false; // unregistered voter
        }
        String label = candidate.label();
        if (!hasCandidateLabel(label)) {
            return false; // candidate not in this constituency
        }
        if (votedIds.contains(voterId)) {
            return false; // already voted
        }
        votedIds.add(voterId);
        voteCounts.put(label, voteCounts.get(label) + 1);

        EventLog.getInstance().logEvent(
                new Event("Vote cast in \"" + name + "\": voterId=" + voterId
                        + " -> " + label));

        return true;
    }

    // EFFECTS: returns a copy of the mapping (label -> count)
    public Map<String, Integer> getResults() {
        return new HashMap<>(voteCounts);
    }

    // EFFECTS: returns true if voter already voted in this constituency
    public boolean hasVoted(int voterId) {
        return votedIds.contains(voterId);
    }

    // EFFECTS: helper to check candidate existence by label string
    private boolean hasCandidateLabel(String label) {
        for (Candidate c : candidates) {
            if (c.label().equals(label)) {
                return true;
            }
        }
        return false;
    }

    // EFFECTS: returns this constituency as a JSON object
    public JSONObject toJson() {
        JSONObject json = new JSONObject();
        json.put("name", name);

        JSONArray candArray = new JSONArray();
        for (Candidate c : candidates) {
            candArray.put(c.toJson());
        }
        json.put("candidates", candArray);

        JSONArray voterArray = new JSONArray();
        for (Voter v : votersById.values()) {
            voterArray.put(v.toJson());
        }
        json.put("voters", voterArray);

        JSONObject votesObj = new JSONObject(voteCounts);
        json.put("votes", votesObj);

        return json;
    }
}
