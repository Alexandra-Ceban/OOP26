import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class JsonCarReader implements CarReader {

    private final Path file;
    private final Logger logger;
    private int rejected = 0;

    public JsonCarReader(String fileName, Logger logger) {
        this.file = Path.of(fileName);
        this.logger = logger;
    }

    @Override
    public List<Car> read() throws IOException {
        List<Car> cars = new ArrayList<>();

        String text = Files.readString(file);

        Pattern pattern = Pattern.compile("\\{([^{}]*)\\}");
        Matcher matcher = pattern.matcher(text);

        while (matcher.find()) {
            try {
                Car car = parse(matcher.group(1));
                cars.add(car);
                logger.trace("Car % was read", car.getId());
            } catch (InvalidCarException e) {
                rejected++;
                logger.error("Invalid car: %", e.getMessage());
            }
        }

        return cars;
    }

    private Car parse(String text) throws InvalidCarException {
        int id = readInt(text, "id");

        String typeText = readString(text, "type");
        Type type;

        try {
            type = Type.valueOf(typeText);
        } catch (IllegalArgumentException e) {
            throw new InvalidCarException("Unknown type: " + typeText);
        }

        String passText = readString(text, "passengers");
        Passengers passengers;

        try {
            passengers = Passengers.valueOf(passText);
        } catch (IllegalArgumentException e) {
            throw new InvalidCarException("Unknown passengers: " + passText);
        }

        boolean dining = readBoolean(text, "isDining");

        int consumption = readInt(text, "consumption");

        if (consumption < 0) {
            throw new InvalidCarException("Negative consumption");
        }

        return new Car(id, type, passengers, dining, consumption);
    }

    private String readString(String text, String field)
            throws InvalidCarException {

        Matcher m = Pattern.compile(
            "\"" + field + "\"\\s*:\\s*\"([^\"]*)\""
        ).matcher(text);

        if (!m.find()) {
            throw new InvalidCarException("Missing or invalid " + field);
        }

        return m.group(1);
    }

    private int readInt(String text, String field)
            throws InvalidCarException {

        Matcher m = Pattern.compile(
            "\"" + field + "\"\\s*:\\s*(-?\\d+)"
        ).matcher(text);

        if (!m.find()) {
            throw new InvalidCarException("Missing or invalid " + field);
        }

        try {
            return Integer.parseInt(m.group(1));
        } catch (NumberFormatException e) {
            throw new InvalidCarException("Invalid integer: " + field);
        }

        
    }

    private boolean readBoolean(String text, String field)
            throws InvalidCarException {

        Matcher m = Pattern.compile(
            "\"" + field + "\"\\s*:\\s*(true|false)"
        ).matcher(text);

        if (!m.find()) {
            throw new InvalidCarException("Missing or invalid " + field);
        }

        return Boolean.parseBoolean(m.group(1));
    }

    @Override
    public int getRejected() {
        return rejected;
    }
}