package persistence;

// Code modeled after the JsonSerializationDemo sample project(WorkRoom)

import org.json.JSONObject;

import java.io.FileWriter;
import java.io.IOException;

// Represents a writer that writes JSON representation of fairvote to file

public class JsonWriter {

    private final String destination;
    private FileWriter writer;

    /**
     * REQUIRES: destination is a relative path under ./data (e.g.,
     * "./data/fairvote.json")
     * EFFECTS: constructs a writer configured to write to destination
     */
    public JsonWriter(String destination) {
        this.destination = destination;
    }

    /**
     * MODIFIES: this
     * EFFECTS: opens the destination for writing; throws IOException if the file
     * cannot be opened
     */
    public void open() throws IOException {
        writer = new FileWriter(destination);
    }

    /**
     * MODIFIES: this
     * EFFECTS: writes the given JSON object to the destination using pretty
     * formatting;
     * throws IOException if a write error occurs
     */
    public void write(JSONObject jsonObject) throws IOException {
        writer.write(jsonObject.toString(4));
    }

    /**
     * MODIFIES: this
     * EFFECTS: closes the destination; safe to call once; throws IOException on
     * close errors
     */
    public void close() throws IOException {
        if (writer != null) {
            writer.close();
        }
    }
}
