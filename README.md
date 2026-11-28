

# FairVote

A Java election simulator for managing constituencies, candidates, voters, and mock voting. FairVote includes a graphical interface, vote visualizations, JSON save/load functionality, and event logging.

Developed as an individual project for CPSC 210 at the University of British Columbia.

## Features

- Create and manage constituencies.
- Add candidates and register voters within a constituency.
- Record votes and prevent a voter from voting twice.
- View candidate vote totals in a bar chart.
- Save election data to JSON and restore it between sessions.
- Log model actions and print the session's event history when the GUI closes.

## Technologies

- **Java:** object-oriented application development
- **JSON:** persistent storage of election data
- **JUnit:** unit testing
- **GUI:** interactive election management and results visualization

## Motivation

Growing up in Bangladesh sparked my interest in civic participation and electoral processes. I built FairVote to explore these interests while developing my skills in object-oriented design, input validation, testing, and application state management.

FairVote is an educational simulator intended for mock elections.

## Using the Application

Once the graphical interface is running:

1. Create or select a constituency.
2. Click **Add Candidate** to register candidates.
3. Click **Add Voter** to register voters.
4. Cast votes for candidates within the relevant constituency.
5. Use **Show Chart/result** to view candidate vote totals.
6. Click **Save Constituencies** to save the election state.
7. Click **Load Constituencies** to restore saved election data.

Closing the GUI prints the events recorded during the session to the console.

## Design

The application has three main areas:

- **Election model:** `Constituency` aggregates `Candidate` and `Voter` objects and manages election data.
- **User interface:** `FairVoteGUI` provides interactive controls and coordinates model updates.
- **Persistence:** `JsonReader` and `JsonWriter` load and save application state.

A separate logging subsystem uses `Event` and `EventLog` to record actions such as constituency creation, candidate registration, voter registration, and voting.

## Testing

The project includes JUnit tests to verify application behaviour.

## Future Improvements

- Introduce an `ElectionManager` controller or service layer to separate application coordination from the GUI.
- Move persistence coordination out of `FairVoteGUI` to reduce its responsibilities.
- Expand tests as the application evolves.

## Acknowledgments

Developed for UBC CPSC 210. The `Event` and `EventLog` classes were adapted from the course's Alarm System example.

## Author

**Farhan Ihsas Hoque**  
Mathematics undergraduate, University of British Columbia