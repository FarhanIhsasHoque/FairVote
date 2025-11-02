package ui;

import model.Candidate;
import model.Constituency;
import model.Voter;

import java.util.Map;
import java.util.Scanner;

import persistence.JsonWriter;
import persistence.JsonReader;
import java.io.IOException;

public class FairVoteApp {
    private static final String JSON_STORE = "./data/fairvote.json";
    private Constituency con;
    private Scanner input;

    // EFFECTS: runs the FairVote application
    public FairVoteApp() {
        runApp();
    }

    // MODIFIES: this
    // EFFECTS: processes user input
    private void runApp() {
        boolean keepGoing = true;
        String command;

        init();

        while (keepGoing) {
            displayMenu();
            command = input.next().trim().toLowerCase();

            if (command.equals("q")) {
                keepGoing = false;
            } else {
                processCommand(command);
            }
        }

        System.out.println("\nGoodbye!");
    }

    // MODIFIES: this
    // EFFECTS: processes user command
    private void processCommand(String command) {
        if (command.equals("a")) {
            doAddCandidate();
        } else if (command.equals("l")) {
            doListCandidates();
        } else if (command.equals("r")) {
            doRegisterVoter();
        } else if (command.equals("c")) {
            doCastVote();
        } else if (command.equals("s")) {
            doShowResults();
        } else if (command.equals("v")) {
            doSave();
        } else if (command.equals("o")) {
            doLoad();
        } else {
            System.out.println("Selection not valid...");
        }
    }

    // MODIFIES: this
    // EFFECTS: initializes constituency and scanner
    private void init() {
        input = new Scanner(System.in);
        input.useDelimiter("\r?\n|\r");

        System.out.print("Constituency name: ");
        String name = input.next().trim();
        if (name.isEmpty()) {
            name = "Default";
        }
        con = new Constituency(name);
    }

    // EFFECTS: displays menu of options to user
    private void displayMenu() {
        System.out.println("\nSelect from:");
        System.out.println("\ta -> add candidate");
        System.out.println("\tl -> list candidates");
        System.out.println("\tr -> register voter");
        System.out.println("\tc -> cast vote");
        System.out.println("\ts -> show results");
        System.out.println("\tv -> save data");
        System.out.println("\to -> load data");
        System.out.println("\tq -> quit");
    }

    // MODIFIES: this
    // EFFECTS: adds a candidate to the constituency
    private void doAddCandidate() {
        System.out.print("Candidate name: ");
        String cname = input.next().trim();
        System.out.print("Party (optional): ");
        String party = input.next().trim();

        boolean ok = con.addCandidate(new Candidate(cname, party));
        if (ok) {
            System.out.println("Candidate added.");
        } else {
            System.out.println("Duplicate candidate (same name/party).");
        }
    }

    // EFFECTS: lists all candidates
    private void doListCandidates() {
        var list = con.getCandidates();
        if (list.isEmpty()) {
            System.out.println("No candidates yet.");
            return;
        }
        System.out.println("Candidates:");
        int i = 1;
        for (Candidate c : list) {
            System.out.println("\t" + (i++) + ". " + c.label());
        }
    }

    // MODIFIES: this
    // EFFECTS: registers a voter (numeric id > 0) if id not already present
    private void doRegisterVoter() {
        System.out.print("Voter id (number > 0): ");
        Integer id = safeNextInt();
        if (id == null || id <= 0) {
            System.out.println("Invalid id.");
            clearLine();
            return;
        }

        System.out.print("Voter name: ");
        String name = input.next().trim();

        boolean ok = con.registerVoter(new Voter(id, name));
        if (ok) {
            System.out.println("Voter registered.");
        } else {
            System.out.println("That voter id already exists.");
        }
    }

    // MODIFIES: this
    // EFFECTS: casts a vote (one per voter) if voter & candidate are valid
    private void doCastVote() {
        var list = con.getCandidates();
        if (list.isEmpty()) {
            System.out.println("No candidates to vote for.");
            return;
        }

        Integer voterId = promptValidVoterId();
        if (voterId == null) {
            return; // message already printed
        }

        Candidate selected = promptCandidateSelection(list);
        if (selected == null) {
            return; // message already printed
        }

        boolean ok = con.castVote(voterId, selected);
        System.out.println(ok ? "Vote recorded. Thank you!"
                : "Vote failed (check: registered? candidate exists? already voted?).");
    }

    // EFFECTS: asks for voter id; returns id if valid (>0), otherwise prints error
    // and returns null
    private Integer promptValidVoterId() {
        System.out.print("Your voter id: ");
        Integer voterId = safeNextInt();
        if (voterId == null || voterId <= 0) {
            System.out.println("Invalid id.");
            clearLine();
            return null;
        }
        return voterId;
    }

    // EFFECTS: prints candidate list and returns chosen candidate; null if invalid
    // choice
    private Candidate promptCandidateSelection(java.util.List<Candidate> list) {
        System.out.println("Choose candidate number:");
        int i = 1;
        for (Candidate c : list) {
            System.out.println("\t" + i + ") " + c.label());
            i++;
        }
        System.out.print("Number: ");
        Integer choice = safeNextInt();
        if (choice == null || choice < 1 || choice > list.size()) {
            System.out.println("Invalid candidate number.");
            clearLine();
            return null;
        }
        return list.get(choice - 1);
    }

    // EFFECTS: prints results as Label -> count
    private void doShowResults() {
        if (con.getCandidates().isEmpty()) {
            System.out.println("No candidates.");
            return;
        }
        Map<String, Integer> results = con.getResults();
        System.out.println("Results:");
        for (Candidate c : con.getCandidates()) {
            String label = c.label();
            int count = results.getOrDefault(label, 0);
            System.out.println("\t" + label + " -> " + count);
        }
    }

    // EFFECTS: returns next intor null if parsing fails
    private Integer safeNextInt() {
        String tok = input.next().trim();
        try {
            return Integer.parseInt(tok);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // MODIFIES: this
    // EFFECTS: consumes remainder of current line if present
    private void clearLine() {
        if (input.hasNextLine()) {
            input.nextLine();
        }
    }

    private void doSave() {
        JsonWriter writer = new JsonWriter(JSON_STORE);
        try {
            writer.open();
            writer.write(con.toJson());
            writer.close();
            System.out.println("Data saved to " + JSON_STORE);
        } catch (IOException e) {
            System.out.println("Unable to write to file: " + JSON_STORE);
        }
    }

    private void doLoad() {
        JsonReader reader = new JsonReader(JSON_STORE);
        try {
            con = reader.read();
            System.out.println("Data loaded successfully from " + JSON_STORE);
        } catch (IOException e) {
            System.out.println("Unable to read from file: " + JSON_STORE);
        }
    }
}
