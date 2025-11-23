package ui;

import model.Candidate;
import model.Constituency;
import model.Voter;
import persistence.JsonReader;
import persistence.JsonWriter;
import javax.swing.*;
import javax.swing.plaf.nimbus.NimbusLookAndFeel;
import java.awt.*;
import java.io.File;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import org.json.JSONArray;
import org.json.JSONObject;
import model.Event;
import model.EventLog;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

// Represents the main GUI window for the FairVote application.
// Allows the user to manage constituencies, candidates, voters,
// cast votes, view results, and save/load application state.
public class FairVoteGUI extends JFrame {
    private Constituency currentConstituency;
    private JLabel constituencyLabel;
    private JPanel mainPanel;
    private JPanel buttonPanel;
    private JButton addCandidateBtn;
    private JButton viewCandidatesBtn;
    private JButton registerVoterBtn;
    private JButton castVoteBtn;
    private JButton showResultsBtn;
    private static final String DATA_DIR = "./data";

    // REQUIRES: data directory must be readable/writable by the program
    // MODIFIES: this, file system (may create data directory)
    // EFFECTS: initializes look and feel, data directory, prompts user to select or
    // create a constituency, builds GUI components (menu, header, main panel),
    // and displays the main application window
    public FairVoteGUI() {
        super("FairVote App - GUI Version");
        trySetLookAndFeel();
        initDataDir();
        selectOrCreateConstituency();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Effects: prints all logged events to console when the window is closing
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                printEventLogOnExit();
            }
        });

        setSize(900, 600);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(248, 249, 250));
        createMenuBar();
        createHeader();
        createMainPanel();
        setupButtonActions();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // MODIFIES: UIManager
    // EFFECTS: attempts to set Nimbus look and feel; if it fails, prints stack
    // trace
    private void trySetLookAndFeel() {
        try {
            UIManager.setLookAndFeel(new NimbusLookAndFeel());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // MODIFIES: file system
    // EFFECTS: ensures that the data directory exists, creating it if necessary
    private void initDataDir() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    // REQUIRES: currentConstituency is non-null
    // MODIFIES: this
    // EFFECTS: creates and installs a menu bar with a File menu that allows
    // loading from and saving to file
    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        JMenuItem loadItem = new JMenuItem("Load from file");
        loadItem.addActionListener(e -> loadFromFile());
        fileMenu.add(loadItem);
        JMenuItem saveItem = new JMenuItem("Save to file");
        saveItem.addActionListener(e -> saveToFile());
        fileMenu.add(saveItem);
        menuBar.add(fileMenu);
        setJMenuBar(menuBar);
    }

    // REQUIRES: currentConstituency is non-null
    // MODIFIES: this
    // EFFECTS: creates and adds a header panel that displays the current
    // constituency name at the top of the window
    private void createHeader() {
        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.setBackground(new Color(52, 152, 219));
        northPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        constituencyLabel = new JLabel("Current Constituency: " + currentConstituency.getName());
        constituencyLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        constituencyLabel.setForeground(Color.WHITE);
        northPanel.add(constituencyLabel, BorderLayout.WEST);
        add(northPanel, BorderLayout.NORTH);
    }

    // MODIFIES: this
    // EFFECTS: creates and adds the main panel containing all action buttons
    private void createMainPanel() {
        mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(new Color(248, 249, 250));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(50, 100, 50, 100));
        buttonPanel = new JPanel(new GridLayout(1, 5, 20, 20));
        buttonPanel.setBackground(new Color(248, 249, 250));
        addCandidateBtn = createStyledButton("Add Candidate", new Color(46, 204, 113), Color.WHITE);
        viewCandidatesBtn = createStyledButton("View Candidates", new Color(52, 152, 219), Color.WHITE);
        registerVoterBtn = createStyledButton("Register Voter", new Color(155, 89, 182), Color.WHITE);
        castVoteBtn = createStyledButton("Cast Vote", new Color(231, 76, 60), Color.WHITE);
        showResultsBtn = createStyledButton("Show Results", new Color(241, 196, 15), Color.BLACK);
        buttonPanel.add(addCandidateBtn);
        buttonPanel.add(viewCandidatesBtn);
        buttonPanel.add(registerVoterBtn);
        buttonPanel.add(castVoteBtn);
        buttonPanel.add(showResultsBtn);
        mainPanel.add(Box.createVerticalGlue());
        mainPanel.add(buttonPanel);
        mainPanel.add(Box.createVerticalGlue());
        add(mainPanel, BorderLayout.CENTER);
    }

    // REQUIRES: addCandidateBtn, viewCandidatesBtn, registerVoterBtn,
    // castVoteBtn, showResultsBtn are non-null
    // MODIFIES: this
    // EFFECTS: attaches action listeners to all main buttons to trigger
    // the appropriate operations when clicked
    private void setupButtonActions() {
        addCandidateBtn.addActionListener(e -> addCandidate());
        viewCandidatesBtn.addActionListener(e -> viewCandidates());
        registerVoterBtn.addActionListener(e -> registerVoter());
        castVoteBtn.addActionListener(e -> castVote());
        showResultsBtn.addActionListener(e -> showResults());
    }

    // REQUIRES: text, bgColor, fgColor are non-null
    // EFFECTS: returns a JButton with the given text and colors styled with
    // consistent font, padding, and preferred size
    private JButton createStyledButton(String text, Color bgColor, Color fgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(bgColor);
        button.setForeground(fgColor);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(15, 30, 15, 30));
        button.setPreferredSize(new Dimension(150, 50));
        return button;
    }

    // REQUIRES: data directory exists and is readable
    // MODIFIES: this
    // EFFECTS: collects existing constituency names from files, prompts the user
    // to select an existing constituency or create a new one, and updates
    // currentConstituency accordingly
    private void selectOrCreateConstituency() {
        java.util.List<String> existing = getExistingConstituencies();
        java.util.List<String> options = buildOptions(existing);
        String choice = showSelectionDialog(options);
        handleConstituencyChoice(choice, existing);
    }

    // REQUIRES: data directory exists
    // EFFECTS: returns a list of constituency names based on existing .json files
    // in the data directory
    private java.util.List<String> getExistingConstituencies() {
        File dir = new File(DATA_DIR);
        File[] files = dir.listFiles((d, name) -> name.endsWith(".json"));
        java.util.List<String> existing = new ArrayList<>();
        if (files != null) {
            for (File f : files) {
                existing.add(f.getName().replace(".json", ""));
            }
        }
        return existing;
    }

    // REQUIRES: existing is non-null
    // EFFECTS: returns a list of options where "Create New Constituency" is first
    // followed by all existing constituency names
    private java.util.List<String> buildOptions(java.util.List<String> existing) {
        java.util.List<String> options = new ArrayList<>();
        options.add("Create New Constituency");
        options.addAll(existing);
        return options;
    }

    // REQUIRES: options is non-empty
    // EFFECTS: shows a dialog for the user to choose an option, returning the
    // selected string or null if the user cancels
    private String showSelectionDialog(java.util.List<String> options) {
        return (String) JOptionPane.showInputDialog(this, "Select existing constituency or create new:",
                "Select Constituency", JOptionPane.PLAIN_MESSAGE, null, options.toArray(),
                options.get(0));
    }

    // REQUIRES: existing is non-null
    // MODIFIES: this
    // EFFECTS: if choice is "Create New Constituency", prompts for a new name and
    // creates that constituency; if choice is an existing name, creates a
    // new Constituency object with that name; if choice is null, uses default
    // or first existing constituency name
    private void handleConstituencyChoice(String choice, java.util.List<String> existing) {
        if (choice == null) {
            choice = existing.isEmpty() ? "Default" : existing.get(0);
        }
        if (choice.equals("Create New Constituency")) {
            handleNewConstituency();
        } else {
            currentConstituency = new Constituency(choice);
        }
    }

    // MODIFIES: this
    // EFFECTS: prompts the user for a new constituency name; if blank, uses
    // "Default";
    // then sets currentConstituency to a new Constituency with that name
    private void handleNewConstituency() {
        String newName = JOptionPane.showInputDialog(this, "Enter new constituency name:");
        if (newName == null || newName.trim().isEmpty()) {
            newName = "Default";
        }
        currentConstituency = new Constituency(newName.trim());
    }

    // REQUIRES: currentConstituency is non-null and its JSON file (if any) is
    // well-formed
    // MODIFIES: currentConstituency, this (shows dialog)
    // EFFECTS: if a JSON file for currentConstituency exists, loads it, fixes
    // internal
    // vote data, replaces currentConstituency, and shows success message;
    // otherwise shows a "No file to load" message or error on failure
    private void loadFromFile() {
        String fileName = DATA_DIR + "/" + currentConstituency.getName() + ".json";
        File file = new File(fileName);
        if (!file.exists()) {
            showMessage("No file to load.");
            return;
        }
        try {
            Constituency loaded = new JsonReader(fileName).read();
            fixInternalMaps(loaded, fileName);
            currentConstituency = loaded;
            showMessage("Loaded successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            showError("Load failed.");
        }
    }

    // REQUIRES: currentConstituency is non-null
    // MODIFIES: file system, this (shows dialog)
    // EFFECTS: saves currentConstituency to its JSON file and shows a success
    // message;
    // shows an error message if saving fails
    private void saveToFile() {
        saveConstituency(currentConstituency);
        showMessage("Saved successfully.");
    }

    // REQUIRES: fileName refers to a readable JSON file; con is non-null
    // MODIFIES: con
    // EFFECTS: reads raw JSON from fileName and sets con's internal voteCounts and
    // votedIds fields based on the "votes" and "votedIds" entries using reflection;
    // on error, shows an error message
    private void fixInternalMaps(Constituency con, String fileName) {
        try {
            String content = Files.readString(Path.of(fileName), StandardCharsets.UTF_8);
            JSONObject root = new JSONObject(content);
            Map<String, Integer> votesMap = parseVotes(root);
            setVoteCounts(con, votesMap);
            Set<Integer> votedSet = parseVotedIds(root);
            setVotedIds(con, votedSet);
        } catch (Exception e) {
            e.printStackTrace();
            showError("Error fixing internal data.");
        }
    }

    // REQUIRES: root is non-null
    // EFFECTS: if root has a "votes" object, returns a map from candidate label to
    // vote count parsed from that object; otherwise returns an empty map
    private Map<String, Integer> parseVotes(JSONObject root) {
        Map<String, Integer> votesMap = new HashMap<>();
        if (root.has("votes")) {
            JSONObject votesObj = root.getJSONObject("votes");
            for (String key : votesObj.keySet()) {
                votesMap.put(key, votesObj.getInt(key));
            }
        }
        return votesMap;
    }

    // REQUIRES: con and votesMap are non-null
    // MODIFIES: con
    // EFFECTS: sets con's private voteCounts field to votesMap via reflection
    private void setVoteCounts(Constituency con, Map<String, Integer> votesMap) throws Exception {
        Field voteField = Constituency.class.getDeclaredField("voteCounts");
        voteField.setAccessible(true);
        voteField.set(con, votesMap);
    }

    // REQUIRES: root is non-null
    // EFFECTS: if root has a "votedIds" array, returns a set of those IDs;
    // otherwise
    // returns an empty set
    private Set<Integer> parseVotedIds(JSONObject root) {
        Set<Integer> votedSet = new HashSet<>();
        if (root.has("votedIds")) {
            JSONArray votedArray = root.getJSONArray("votedIds");
            for (int i = 0; i < votedArray.length(); i++) {
                votedSet.add(votedArray.getInt(i));
            }
        }
        return votedSet;
    }

    // REQUIRES: con and votedSet are non-null
    // MODIFIES: con
    // EFFECTS: sets con's private votedIds field to votedSet via reflection
    private void setVotedIds(Constituency con, Set<Integer> votedSet) throws Exception {
        Field votedField = Constituency.class.getDeclaredField("votedIds");
        votedField.setAccessible(true);
        votedField.set(con, votedSet);
    }

    // REQUIRES: cons is non-null
    // MODIFIES: file system
    // EFFECTS: writes cons (including votedIds) as JSON to ./data/<cons.name>.json;
    // shows error dialog if saving fails
    private void saveConstituency(Constituency cons) {
        String fileName = DATA_DIR + "/" + cons.getName() + ".json";
        try {
            JSONObject json = addVotedIdsToJson(cons, cons.toJson());
            JsonWriter writer = new JsonWriter(fileName);
            writer.open();
            writer.write(json);
            writer.close();
        } catch (Exception e) {
            e.printStackTrace();
            showError("Error saving " + cons.getName());
        }
    }

    // REQUIRES: cons is non-null; json is a JSONObject produced by cons.toJson()
    // MODIFIES: json
    // EFFECTS: reads cons's votedIds via reflection and adds them as a "votedIds"
    // array
    // to json, then returns the modified JSON object
    private JSONObject addVotedIdsToJson(Constituency cons, JSONObject json) throws Exception {
        Field votedField = Constituency.class.getDeclaredField("votedIds");
        votedField.setAccessible(true);
        Set<Integer> voted = (Set<Integer>) votedField.get(cons);
        JSONArray votedArray = createVotedArray(voted);
        json.put("votedIds", votedArray);
        return json;
    }

    // REQUIRES: voted is non-null
    // EFFECTS: returns a JSONArray containing all voter IDs from voted
    private JSONArray createVotedArray(Set<Integer> voted) {
        JSONArray votedArray = new JSONArray();
        for (Integer id : voted) {
            votedArray.put(id);
        }
        return votedArray;
    }

    // REQUIRES: currentConstituency is non-null
    // MODIFIES: currentConstituency, this (shows dialog)
    // EFFECTS: prompts user for candidate name and party; if name is non-empty,
    // attempts
    // to add a new candidate to currentConstituency and shows a message
    // indicating success or duplicate
    private void addCandidate() {
        String cname = getCandidateName();
        if (cname == null || cname.trim().isEmpty()) {
            return;
        }
        cname = cname.trim();
        String party = getParty();
        if (party != null) {
            party = party.trim();
        }
        boolean ok = currentConstituency.addCandidate(new Candidate(cname, party));
        showMessage(ok ? "Candidate added." : "Duplicate candidate (same name/party).");
    }

    // MODIFIES: this (shows dialog)
    // EFFECTS: prompts user to enter a candidate name, and returns the string
    // entered;
    // returns null if user cancels
    private String getCandidateName() {
        return JOptionPane.showInputDialog(this, "Candidate name:");
    }

    // MODIFIES: this (shows dialog)
    // EFFECTS: prompts user to enter a party name, and returns the string entered;
    // returns null if user cancels
    private String getParty() {
        return JOptionPane.showInputDialog(this, "Party (optional):");
    }

    // REQUIRES: message is non-null
    // MODIFIES: this (shows dialog)
    // EFFECTS: displays a message dialog with the given message
    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    // REQUIRES: currentConstituency is non-null
    // MODIFIES: this (shows dialog)
    // EFFECTS: if there are no candidates, shows a message saying so; otherwise,
    // builds a formatted list of candidates and displays it in a dialog
    private void viewCandidates() {
        java.util.List<Candidate> list = currentConstituency.getCandidates();
        if (list.isEmpty()) {
            showMessage("No candidates yet.");
            return;
        }
        String message = buildCandidatesMessage(list);
        JOptionPane.showMessageDialog(this, message, "Candidates", JOptionPane.INFORMATION_MESSAGE);
    }

    // REQUIRES: list is non-null
    // EFFECTS: returns a multi-line string enumerating the candidates in list
    // with their labels
    private String buildCandidatesMessage(java.util.List<Candidate> list) {
        StringBuilder sb = new StringBuilder("Candidates:\n");
        int i = 1;
        for (Candidate c : list) {
            sb.append(i++).append(". ").append(c.label()).append("\n");
        }
        return sb.toString();
    }

    // REQUIRES: currentConstituency is non-null
    // MODIFIES: currentConstituency, this (shows dialog)
    // EFFECTS: prompts user for voter ID and name; if valid and ID not already
    // used,
    // registers a new voter and shows success message, otherwise shows error
    private void registerVoter() {
        String idStr = getVoterIdInput();
        if (idStr == null) {
            return;
        }
        int id = parseVoterId(idStr);
        if (id <= 0) {
            showMessage("Invalid ID");
            return;
        }
        String name = getVoterName();
        if (name == null || name.trim().isEmpty()) {
            showMessage("Invalid Name");
            return;
        }
        boolean ok = currentConstituency.registerVoter(new Voter(id, name.trim()));
        showMessage(ok ? "Voter registered!" : "Voter ID exists!");
    }

    // MODIFIES: this (shows dialog)
    // EFFECTS: prompts user to enter a voter ID and returns the input string;
    // returns null if user cancels
    private String getVoterIdInput() {
        return JOptionPane.showInputDialog(this, "Voter ID (number > 0):");
    }

    // REQUIRES: idStr is non-null
    // EFFECTS: returns integer parsed from idStr, or -1 if parsing fails
    private int parseVoterId(String idStr) {
        try {
            return Integer.parseInt(idStr);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // MODIFIES: this (shows dialog)
    // EFFECTS: prompts user to enter a voter name and returns the string entered;
    // returns null if user cancels
    private String getVoterName() {
        return JOptionPane.showInputDialog(this, "Voter Name:");
    }

    // REQUIRES: currentConstituency is non-null
    // MODIFIES: currentConstituency, this (shows dialog)
    // EFFECTS: if there are no candidates, shows message and returns; otherwise,
    // prompts for voter ID and candidate choice, attempts to cast a vote,
    // and shows success or failure message
    private void castVote() {
        if (currentConstituency.getCandidates().isEmpty()) {
            showMessage("No candidates available.");
            return;
        }
        String voterStr = getVoterIdForVote();
        if (voterStr == null) {
            return;
        }
        int voterId = parseVoterIdForVote(voterStr);
        if (voterId <= 0) {
            showMessage("Invalid ID");
            return;
        }
        Candidate candidate = selectCandidate();
        if (candidate == null) {
            return;
        }
        boolean ok = currentConstituency.castVote(voterId, candidate);
        showMessage(ok ? "Vote recorded!" : "Vote failed (already voted or invalid voter)");
    }

    // MODIFIES: this (shows dialog)
    // EFFECTS: prompts user to enter a voter ID for voting and returns the string;
    // returns null if user cancels
    private String getVoterIdForVote() {
        return JOptionPane.showInputDialog(this, "Enter Voter ID:");
    }

    // REQUIRES: voterStr is non-null
    // EFFECTS: returns integer parsed from voterStr, or -1 if parsing fails
    private int parseVoterIdForVote(String voterStr) {
        try {
            return Integer.parseInt(voterStr);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // REQUIRES: currentConstituency is non-null and has at least one candidate
    // MODIFIES: this (shows dialog)
    // EFFECTS: shows a dialog listing candidates by label, lets user select one,
    // and returns the corresponding Candidate; returns null if user cancels
    private Candidate selectCandidate() {
        Object[] options = currentConstituency.getCandidates().stream().map(Candidate::label).toArray();
        String selected = (String) JOptionPane.showInputDialog(this, "Select candidate:", "Vote",
                JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
        if (selected == null) {
            return null;
        }
        return currentConstituency.getCandidates().stream()
                .filter(c -> c.label().equals(selected))
                .findFirst().orElse(null);
    }

    // REQUIRES: currentConstituency is non-null
    // MODIFIES: this
    // EFFECTS: if there are no candidates, shows a message and returns; otherwise,
    // obtains vote results and displays them in a bar-chart window
    private void showResults() {
        if (currentConstituency.getCandidates().isEmpty()) {
            showMessage("No candidates.");
            return;
        }
        Map<String, Integer> results = currentConstituency.getResults();
        java.util.List<Candidate> candidates = new ArrayList<>(currentConstituency.getCandidates());
        createResultsFrame(candidates, results);
    }

    // REQUIRES: candidates and results are non-null
    // MODIFIES: this
    // EFFECTS: creates and shows a new JFrame that displays a bar chart of vote
    // counts for the given candidates
    private void createResultsFrame(java.util.List<Candidate> candidates, Map<String, Integer> results) {
        JFrame resultsFrame = new JFrame("Results - " + currentConstituency.getName());
        resultsFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        resultsFrame.setSize(800, 500);
        resultsFrame.setLocationRelativeTo(this);
        BarChartPanel chartPanel = new BarChartPanel(candidates, results);
        chartPanel.setBackground(Color.WHITE);
        chartPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        resultsFrame.add(chartPanel, BorderLayout.CENTER);
        resultsFrame.add(createCloseButtonPanel(resultsFrame), BorderLayout.SOUTH);
        resultsFrame.setVisible(true);
    }

    // REQUIRES: resultsFrame is non-null
    // MODIFIES: this
    // EFFECTS: returns a panel containing a Close button that disposes resultsFrame
    // when clicked
    private JPanel createCloseButtonPanel(JFrame resultsFrame) {
        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> resultsFrame.dispose());
        JPanel btnPanel = new JPanel();
        btnPanel.add(closeBtn);
        return btnPanel;
    }

    // REQUIRES: message is non-null
    // MODIFIES: this (shows dialog)
    // EFFECTS: displays an error message dialog with the given message
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    // Represents a panel that draws a bar chart of vote counts for candidates
    private static class BarChartPanel extends JPanel {
        private final java.util.List<Candidate> candidates;
        private final Map<String, Integer> votes;
        private static final Color[] BAR_COLORS = { new Color(52, 152, 219), new Color(46, 204, 113),
                new Color(155, 89, 182), new Color(231, 76, 60), new Color(241, 196, 15) };

        // REQUIRES: candidates and votes are non-null
        // MODIFIES: this
        // EFFECTS: constructs a bar chart panel for the given candidates and vote map
        public BarChartPanel(java.util.List<Candidate> candidates, Map<String, Integer> votes) {
            this.candidates = candidates;
            this.votes = votes;
        }

        // REQUIRES: g is non-null
        // MODIFIES: this
        // EFFECTS: paints a horizontal bar chart of vote counts for each candidate
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int width = getWidth();
            int height = getHeight();
            if (width < 100 || height < 100 || candidates.isEmpty()) {
                return;
            }
            int maxVotes = votes.values().stream().mapToInt(Integer::intValue).max().orElse(1);
            int marginLeft = 150;
            int marginRight = 100;
            int chartWidth = width - marginLeft - marginRight;
            int barHeight = 30;
            int spacing = 15;
            int startY = 50;
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            for (int i = 0; i < candidates.size(); i++) {
                paintBar(g2, i, maxVotes, chartWidth, barHeight, spacing, startY, marginLeft);
            }
        }

        // REQUIRES: g2 is non-null; 0 <= i < candidates.size(); maxVotes > 0;
        // chartWidth, barHeight, spacing, startY, marginLeft are valid
        // MODIFIES: this
        // EFFECTS: draws the bar, label, and vote count for the i-th candidate
        private void paintBar(Graphics2D g2, int i, int maxVotes, int chartWidth, int barHeight, int spacing,
                int startY, int marginLeft) {
            Candidate c = candidates.get(i);
            String label = c.label();
            int voteCount = votes.getOrDefault(label, 0);
            int y = startY + i * (barHeight + spacing);
            g2.setColor(Color.BLACK);
            g2.drawString(label, 10, y + barHeight / 2 + 4);
            double scale = (double) chartWidth / maxVotes;
            int barLength = (int) (voteCount * scale);
            g2.setColor(BAR_COLORS[i % BAR_COLORS.length]);
            g2.fillRoundRect(marginLeft, y, barLength, barHeight, 5, 5);
            g2.setColor(Color.BLACK);
            g2.drawRoundRect(marginLeft, y, chartWidth, barHeight, 5, 5);
            g2.drawString(voteCount + " votes", marginLeft + chartWidth + 10, y + barHeight / 2 + 4);
        }
    }

    // EFFECTS: prints all events in the EventLog to the console
    private void printEventLogOnExit() {
        for (Event e : EventLog.getInstance()) {
            System.out.println(e.toString());
        }
    }

}
