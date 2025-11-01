package persistence;

import org.json.JSONObject;
import java.io.FileWriter;
import java.io.IOException;

// Writes JSON data to file
public class JsonWriter {
    private final String destination;
    private FileWriter writer;

    public JsonWriter(String destination) {
        this.destination = destination;
    }

    // open file for writing
    public void open() throws IOException {
        writer = new FileWriter(destination);
    }

    // write a JSON object to file
    public void write(JSONObject jsonObject) throws IOException {
        writer.write(jsonObject.toString(4)); // 4 = pretty print indent
    }

    // close file
    public void close() throws IOException {
        if (writer != null) {
            writer.close();
        }
    }
}
