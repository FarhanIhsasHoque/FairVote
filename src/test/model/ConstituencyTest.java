package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ConstituencyTest {

    private Constituency con;
    private Candidate nazifBal;
    private Candidate farhanBnp;

    @BeforeEach
    void runBefore() {
        con = new Constituency("Downtown");
        nazifBal = new Candidate("Nazif", "BAL");
        farhanBnp = new Candidate("Farhan", "BNP");
    }

    @Test
    void testAddMultipleCandidatesAndList() {
        assertTrue(con.addCandidate(nazifBal));
        assertTrue(con.addCandidate(farhanBnp));
        // duplicate by label should be rejected
        assertFalse(con.addCandidate(new Candidate("Nazif", "BAL")));

        assertEquals(2, con.getCandidates().size());
        assertEquals("Nazif (BAL)", con.getCandidates().get(0).label());
        assertEquals("Farhan (BNP)", con.getCandidates().get(1).label());
    }

    @Test
    void testRegisterMultipleVoters_DuplicateIdRejected() {
        assertTrue(con.registerVoter(new Voter(1, "Ayesha")));
        assertTrue(con.registerVoter(new Voter(2, "Rayhan")));
        assertFalse(con.registerVoter(new Voter(1, "Duplicate"))); // same id
        assertEquals(2, con.getVoterCount());
    }

    @Test
    void testCastVoteOnceAndResults() {
        con.addCandidate(nazifBal);
        con.addCandidate(farhanBnp);

        con.registerVoter(new Voter(1, "Ayesha"));
        con.registerVoter(new Voter(2, "Rayhan"));
        con.registerVoter(new Voter(3, "Samira"));

        assertTrue(con.castVote(1, nazifBal));
        assertTrue(con.castVote(2, nazifBal));
        assertTrue(con.castVote(3, farhanBnp));

        // duplicate vote from voter 1 should fail
        assertFalse(con.castVote(1, farhanBnp));
        assertTrue(con.hasVoted(1));

        Map<String,Integer> results = con.getResults();
        assertEquals(2, results.get("Nazif (BAL)"));
        assertEquals(1, results.get("Farhan (BNP)"));
    }

    @Test
    void testInvalidVoteCasesReturnFalse() {
        con.addCandidate(nazifBal);
        con.registerVoter(new Voter(1, "Ayesha"));

        // unknown candidate -> false
        assertFalse(con.castVote(1, new Candidate("Ghost", null)));
        // unknown voter -> false
        assertFalse(con.castVote(99, nazifBal));
    }
}

