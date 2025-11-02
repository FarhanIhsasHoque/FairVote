package model;

import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;
import model.Constituency;
import model.Candidate;
import persistence.JsonReader;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

@ExcludeFromJacocoGeneratedReport
public class JsonReaderTest {

    private static void write(String path, String contents) throws IOException {
        Files.writeString(Path.of(path), contents, StandardCharsets.UTF_8);
    }

    @Test
    void testReadTypical() throws Exception {
        String path = "./data/test-read-typical.json";
        write(path,
                "{\n" +
                        "  \"name\": \"Downtown\",\n" +
                        "  \"candidates\": [\n" +
                        "    { \"name\": \"Nazif\",  \"party\": \"BAL\" },\n" +
                        "    { \"name\": \"Farhan\", \"party\": \"BNP\" }\n" +
                        "  ]\n" + // voters and votes are optional; omitted here
                        "}\n");

        JsonReader reader = new JsonReader(path);
        Constituency c = reader.read();

        assertEquals("Downtown", c.getName());
        assertEquals(2, c.getCandidates().size());
        assertEquals("Nazif", c.getCandidates().get(0).getName());
        assertEquals("BAL", c.getCandidates().get(0).getParty());
        assertEquals("Farhan", c.getCandidates().get(1).getName());
        assertEquals("BNP", c.getCandidates().get(1).getParty());
    }

    @Test
    void testReadEmptyCandidates() throws Exception {
        String path = "./data/test-read-empty.json";
        write(path,
                "{\n" +
                        "  \"name\": \"Empty\",\n" +
                        "  \"candidates\": []\n" +
                        "}\n");

        JsonReader reader = new JsonReader(path);
        Constituency c = reader.read();

        assertEquals("Empty", c.getName());
        assertEquals(0, c.getCandidates().size());
    }

    @Test
    void testReadBadPathThrows() {
        JsonReader reader = new JsonReader("./data/\0illegal.json");
        assertThrows(IOException.class, () -> reader.read());
    }
}
