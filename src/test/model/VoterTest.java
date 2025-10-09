package model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VoterTest {

    @Test
    void testConstructor() {
        Voter v = new Voter(1, "Ayesha");
        assertEquals(1, v.getId());
        assertEquals("Ayesha", v.getName());
    }
}

