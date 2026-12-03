import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
final class StationFactory {
    private static final String PREFIX = "station.";

    static List<CarStation> fromFile(Path path, Stats stats) throws IOException {
        return fromLines(Files.readAllLines(path), stats);
    }

    static List<CarStation> fromLines(List<String> lines, Stats stats) {
        List<CarStation> stations = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            if (!line.startsWith(PREFIX)) continue;   // e.g. serve.every belongs to Config
            try {
                stations.add(parse(line, stats));
            } catch (ConfigException e) {
                throw new ConfigException("line " + (i + 1) + ": " + e.getMessage());
            }
        }
        return stations;
    }

    private static CarStation parse(String line, Stats stats) {
        int eq = line.indexOf('=');
        if (eq < 0) throw new ConfigException("missing '='");

        String key = line.substring(0, eq).trim();
        if (!key.startsWith(PREFIX)) throw new ConfigException("key must start with 'station.'");
        String name = key.substring(PREFIX.length());
        if (name.isEmpty()) throw new ConfigException("station has no name");

        String[] parts = line.substring(eq + 1).trim().split("\\s+");
        if (parts.length != 4)
            throw new ConfigException("expected: <fuel> <restaurant> <queue> <capacity>");

        Refuelable fuel = makeFuel(parts[0], stats);
        Dineable dining = makeDining(parts[1], stats);
        Queue<Car> queue = makeQueue(parts[2], parts[3]);
        return new CarStation(name, queue, fuel, dining);
    }

    private static Refuelable makeFuel(String word, Stats stats) {
        return switch (word.toUpperCase()) {
            case "ELECTRIC" -> new ElectricStation(stats);
            case "GAS"      -> new GasStation(stats);
            default -> throw new ConfigException("unknown fuel '" + word + "'");
        };
    }

    private static Dineable makeDining(String word, Stats stats) {
        return switch (word.toUpperCase()) {
            case "PEOPLE" -> new PeopleDinner(stats);
            case "ROBOTS" -> new RobotDinner(stats);
            case "NONE"   -> Dineable.NONE;
            default -> throw new ConfigException("unknown restaurant '" + word + "'");
        };
    }

    private static Queue<Car> makeQueue(String word, String capacityText) {
        int capacity;
        try {
            capacity = Integer.parseInt(capacityText);
        } catch (NumberFormatException e) {
            throw new ConfigException("capacity '" + capacityText + "' is not a number");
        }
        return switch (word.toLowerCase()) {
            case "circular" -> {
                if (capacity <= 0) throw new ConfigException("circular queue needs a capacity > 0");
                yield new CircularQueue<>(capacity);
            }
            case "linked" -> new LinkedQueue<>();
            case "array" -> {
                if (capacity <= 0) throw new ConfigException("array queue needs an initial capacity > 0");
                yield new MyChoice<>(capacity);
            }
            default -> throw new ConfigException("unknown queue type '" + word + "'");
        };
    }
}