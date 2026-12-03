import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// The ONLY class that knows the concrete classes (ElectricStation, CircularQueue, ...).
// Line format:  station.<name> = <fuel> <restaurant> <queue> [capacity]
final class StationFactory {
    private static final String PREFIX = "station.";

    static List<CarStation> fromFile(Path path, Stats stats, Logger logger) throws IOException {
        return fromLines(Files.readAllLines(path), stats, logger);
    }

    static List<CarStation> fromLines(List<String> lines, Stats stats, Logger logger) {
        List<CarStation> stations = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (!line.startsWith(PREFIX)) continue;   // comments, serve.every, log.* ...

            try {
                stations.add(parse(line, stats, logger));
            } catch (ConfigException e) {
                // Lab 11: a broken line must NOT crash the program -> log it and skip it
                logger.error("Broken station line % (%): %", i + 1, line, e.getMessage());
            }
        }
        return stations;
    }

    private static CarStation parse(String line, Stats stats, Logger logger) {
        int eq = line.indexOf('=');
        if (eq < 0) throw new ConfigException("missing '='");

        String name = line.substring(PREFIX.length(), eq).trim();
        if (name.isEmpty()) throw new ConfigException("station has no name");

        String[] parts = line.substring(eq + 1).trim().split("\\s+");
        if (parts.length != 3 && parts.length != 4) {
            throw new ConfigException("expected: <fuel> <restaurant> <queue> [capacity]");
        }

        // capacity is optional (a linked queue does not need one)
        String capacityText = "";
        if (parts.length == 4) {
            capacityText = parts[3];
        }

        Refuelable fuel = makeFuel(parts[0], stats);
        Dineable dining = makeDining(parts[1], stats);
        Queue<Car> queue = makeQueue(parts[2], capacityText);

        logger.info("Station % built: fuel %, restaurant %, queue %",
                name, parts[0], parts[1], parts[2]);
        return new CarStation(name, queue, fuel, dining, logger);
    }

    private static Refuelable makeFuel(String word, Stats stats) {
        String w = word.toUpperCase();
        if (w.equals("ELECTRIC")) return new ElectricStation(stats);
        if (w.equals("GAS"))      return new GasStation(stats);
        throw new ConfigException("unknown fuel '" + word + "'");
    }

    private static Dineable makeDining(String word, Stats stats) {
        String w = word.toUpperCase();
        if (w.equals("PEOPLE")) return new PeopleDinner(stats);
        if (w.equals("ROBOTS")) return new RobotDinner(stats);
        if (w.equals("NONE"))   return Dineable.NONE;
        throw new ConfigException("unknown restaurant '" + word + "'");
    }

    private static Queue<Car> makeQueue(String word, String capacityText) {
        String w = word.toLowerCase();

        if (w.equals("linked")) {
            return new LinkedQueue<>();          // no capacity needed
        }

        if (w.equals("circular") || w.equals("array")) {
            int capacity = readCapacity(word, capacityText);
            if (w.equals("circular")) return new CircularQueue<>(capacity);
            return new MyChoice<>(capacity);
        }

        throw new ConfigException("unknown queue type '" + word + "'");
    }

    private static int readCapacity(String queueType, String capacityText) {
        if (capacityText.isEmpty()) {
            throw new ConfigException(queueType + " queue needs a capacity");
        }
        int capacity;
        try {
            capacity = Integer.parseInt(capacityText);
        } catch (NumberFormatException e) {
            throw new ConfigException("capacity '" + capacityText + "' is not a number");
        }
        if (capacity <= 0) {
            throw new ConfigException(queueType + " queue needs a capacity > 0");
        }
        return capacity;
    }
}
