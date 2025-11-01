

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