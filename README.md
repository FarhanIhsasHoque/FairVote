

# FairVote
### Phase 0 — Project Proposal

**What will the application do?**  
*FairVote* is a console-based election manager/simulator. An administrator can set up constituencies, register voters, 
add candidates, open/close a mock election, accept ballots (one vote per voter), and display per-constituency and overall results.

**Who will use it?**  
**Election admins** (e.g., a demo operator) will configure constituencies, candidates, 
and voter registries, then run a mock election. A **voter role** will be simulated in the console to cast a ballot.

**Why is this project interesting to me?**  
I’m from Bangladesh and I care about civic processes, so building clean Java models for voters, 
constituencies, ballots, and tallies lets me practice OOP design, 
validation logic and separation of concerns—skills I want to strengthen for my CS career.

## User Stories

- As an **admin**, I want to **add a 'Voter' to the 'VoterRegistry'** so new voters can participate. *//adding X to list of Y*
- As an **admin**, I want to **add a 'Candidate' to a 'Constituency'** so local ballots are correct. *//adding X to list of Y*
- As an **admin**, I want to **view the list of voters**, optionally filtered by constituency. *viewing list*
- As an **admin**, I want to **view the list of candidates** for a constituency. *viewing list*
- As a **voter**, I want to **cast one ballot** for a candidate in **my constituency**.
- As an **admin**, I want the system to **reject a second ballot from the same voter**.
- As an **admin**, I want to **count votes per constituency** and **see the winner** for each one and 
- maybe create an overall result.
- As a **user**, I want the option to save the entire state of the application to a file.
- As a **user**, I want the option to load the entire state of the application from a file and resume exactly where I left off. 


# Instructions for End User

### • We can generate the first required action related to the user story "adding multiple Xs to a Y" by…
Clicking the **"Add Candidate"** button in the GUI.  
This allows you to add multiple **Candidates (X)** to the selected **Constituency (Y)**.

### • We can generate the second required action related to the user story "adding multiple Xs to a Y" by…
Clicking the **"Add Voter"** button.  
This allows you to add multiple **Voters (X)** to the selected **Constituency (Y)**.

### • We can locate my visual component by…
Opening the **Vote Chart/result** inside the GUI (press the **"Show Chart/result"** button).  
The bar chart displays all candidates and their current votes.

### • We can save the state of my application by…
Clicking the **"Save Constituencies"** button.  
This writes all constituencies, voters, candidates, and vote tallies to the JSON file.

### • We can reload the state of my application by…
Clicking the **"Load Constituencies"** button.  
This loads all saved constituencies and restores voters, candidates, and votes exactly as they were before.



## Phase 4: Task 2

In Phase 4, I added event logging using the **"Event"** and **"EventLog"** classes from the Alarm System example.  
Key model actions now log events:

- creating a Constituency
- adding a Candidate to a Constituency
- registering a Voter
- casting a vote

When a user closes the GUI window, the application prints all events that occurred since startup.

A representative sample of the events logged during one run of the program is shown below:

Sat Nov 22 16:07:21 PST 2025
Constituency created: "CON3"
Sat Nov 22 16:07:41 PST 2025
Candidate added to "CON3": c1 (p1)
Sat Nov 22 16:07:48 PST 2025
Candidate added to "CON3": c2 (p2)
Sat Nov 22 16:07:58 PST 2025
Voter registered in "CON3": id=1, name="v1"
Sat Nov 22 16:08:04 PST 2025
Voter registered in "CON3": id=2, name="v2"
Sat Nov 22 16:08:10 PST 2025
Vote cast in "CON3": voterId=1 -> c1 (p1)
Sat Nov 22 16:08:16 PST 2025
Vote cast in "CON3": voterId=2 -> c2 (p2)


## Phase 4: Task 3

My UML class diagram shows a relatively simple, hierarchical design centered on the `Constituency` class, which aggregates both `Candidate` and `Voter` objects. The GUI (`FairVoteGUI`) acts as the main coordinator in the system: it interacts with the model, triggers updates, and works with the persistence layer (`JsonReader` and `JsonWriter`) to load and save application state. The `Event` and `EventLog` classes form a separate logging subsystem that is shared across the application but remains independent from the election logic. The directional arrows in the diagram reflect these unidirectional dependencies clearly—for example, `Constituency` knows about its `Candidate` and `Voter` objects, while those classes do not reference the `Constituency` back.

If I had more time to refactor, I would improve the separation of concerns between the GUI and the model. Currently, `FairVoteGUI` directly manipulates the `Constituency` and also manages persistence, which gives the GUI too many responsibilities. Introducing a controller or service layer (such as an `ElectionManager`) would centralize the application logic in one place. The GUI would simply request operations from the controller, which would then update the model and handle reading or writing JSON. This would reduce coupling, improve testability and make the overall design easier to modify or extend without introducing new features.

