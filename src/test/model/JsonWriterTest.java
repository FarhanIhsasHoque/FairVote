package model;

import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;
import model.Candidate;
import model.Constituency;
import persistence.JsonWriter;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

@ExcludeFromJacocoGeneratedReport
public class JsonWriterTest {

    @Test
    void testWriteTypical() throws Exception {
        String path = "./data/test-save-typical.json";

        Constituency con = new Constituency("RoundTrip");
        con.addCandidate(new Candidate("Carol", "Gamma"));
        con.addCandidate(new Candidate("Dave", "Delta"));

        JsonWriter writer = new JsonWriter(path);
        writer.open();
        writer.write(con.toJson());
        writer.close();

        assertTrue(Files.exists(Path.of(path)));

        String content = Files.readString(Path.of(path));
        JSONObject json = new JSONObject(content);

        assertEquals("RoundTrip", json.getString("name"));
        assertEquals(2, json.getJSONArray("candidates").length());
        assertEquals("Carol", json.getJSONArray("candidates").getJSONObject(0).getString("name"));
        assertEquals("Gamma", json.getJSONArray("candidates").getJSONObject(0).getString("party"));
        assertEquals("Dave", json.getJSONArray("candidates").getJSONObject(1).getString("name"));
        assertEquals("Delta", json.getJSONArray("candidates").getJSONObject(1).getString("party"));
    }

    @Test
    void testWriteEmptyConstituency() throws Exception {
        String path = "./data/test-save-empty.json";
        Constituency con = new Constituency("Empty");

        JsonWriter writer = new JsonWriter(path);
        writer.open();
        writer.write(con.toJson());
        writer.close();

        String content = Files.readString(Path.of(path));
        JSONObject json = new JSONObject(content);

        assertEquals("Empty", json.getString("name"));
        assertEquals(0, json.getJSONArray("candidates").length());
    }

    @Test
    void testOpenBadPathThrows() {
        String badPath = "./data/\0illegal.json";
        JsonWriter writer = new JsonWriter(badPath);
        assertThrows(IOException.class, writer::open);
    }
}

