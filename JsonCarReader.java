import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class JsonCarReader implements CarReader {
    
    private final Path file;
      private int rejected=0;

    public JsonCarReader (String fileName){
       this.file=Path.of(fileName);
    }

    @Override
    public List<Car> read() throws IOException {
        List<Car> cars = new ArrayList<>();
        String text = Files.readString(file);
        JsonArray array = JsonParser.parseString(text).getAsJsonArray();

        for (JsonElement element : array) {
            try {
                cars.add(parse(element));
            } catch (InvalidCarException e) {
                rejected++;
                System.err.println("ERROR " + e.getMessage());
            }
        }
        return cars;
    }

    @Override
    public int getRejected() { return rejected; }

    private Car parse(JsonElement element) throws InvalidCarException {
        if (!element.isJsonObject()) {
            throw new InvalidCarException("entry is not an object: " + element);
        }
        JsonObject o = element.getAsJsonObject();

        int id = readInt(o, "id", "?");

        String typeText = readString(o, "type", id);
        Type type;
        try { type = Type.valueOf(typeText); }
        catch (IllegalArgumentException e) {
            throw new InvalidCarException("car " + id + ": unknown type " + typeText);
        }

        String passText = readString(o, "passengers", id);
        Passengers passengers;
        try { passengers = Passengers.valueOf(passText); }
        catch (IllegalArgumentException e) {
            throw new InvalidCarException("car " + id + ": unknown passengers " + passText);
        }

        JsonElement d = o.get("isDining");
        if (d == null || d.isJsonNull()
                || !d.isJsonPrimitive() || !d.getAsJsonPrimitive().isBoolean()) {
            throw new InvalidCarException("car " + id + ": isDining missing or not true/false");
        }
        boolean dining = d.getAsBoolean();

        int consumption = readInt(o, "consumption", String.valueOf(id));
        if (consumption < 0) {
            throw new InvalidCarException("car " + id + ": negative consumption " + consumption);
        }

        return new Car(id, type, passengers, dining, consumption);
    }

    private String readString(JsonObject o, String field, Object id) throws InvalidCarException {
        JsonElement e = o.get(field);
        if (e == null || e.isJsonNull()) {          // missing field or "field": null
            throw new InvalidCarException("car " + id + ": missing " + field);
        }
        if (!e.isJsonPrimitive() || !e.getAsJsonPrimitive().isString()) {
            throw new InvalidCarException("car " + id + ": " + field + " is not a string");
        }
        return e.getAsString();
    }

    private int readInt(JsonObject o, String field, Object id) throws InvalidCarException {
        JsonElement e = o.get(field);
        if (e == null || e.isJsonNull()) {
            throw new InvalidCarException("car " + id + ": missing " + field);
        }
        try {
            if (!e.getAsJsonPrimitive().isNumber()) throw new NumberFormatException();
            return e.getAsBigDecimal().intValueExact();   // rejects 3.5, accepts 39
        } catch (RuntimeException ex) {
            throw new InvalidCarException("car " + id + ": " + field + " is not an integer: " + e);
        }
    }
}
