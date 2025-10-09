package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CandidateTest {

    private Candidate testCandidateWithParty;
    private Candidate testCandidateNoPartyNull;
    private Candidate testCandidateNoPartyEmpty;

    @BeforeEach
    void runBefore() {
        testCandidateWithParty = new Candidate("Nazif", "BAL");
        testCandidateNoPartyNull = new Candidate("Farhan", null); // becomes ""
        testCandidateNoPartyEmpty = new Candidate("Alice", "");   // stays ""
    }

    @Test
    void testConstructorWithParty() {
        assertEquals("Nazif", testCandidateWithParty.getName());
        assertEquals("BAL", testCandidateWithParty.getParty());
        assertEquals("Nazif (BAL)", testCandidateWithParty.label());
    }

    @Test
    void testConstructorNullPartyBecomesEmpty() {
        assertEquals("Farhan", testCandidateNoPartyNull.getName());
        assertEquals("", testCandidateNoPartyNull.getParty());
        assertEquals("Farhan", testCandidateNoPartyNull.label());
    }

    @Test
    void testEmptyParty() {
        assertEquals("Alice", testCandidateNoPartyEmpty.getName());
        assertEquals("", testCandidateNoPartyEmpty.getParty());
        assertEquals("Alice", testCandidateNoPartyEmpty.label());
    }
}

