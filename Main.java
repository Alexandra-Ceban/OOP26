
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Main {

  
    // Run:  java Main stations-good.conf
    public static void main(String[] args) throws IOException{

        // 1. the config file name comes from the command line
        if (args.length == 0) {
            System.out.println("Usage: java Main <config-file>");
            return;
        }
        String configFile = args[0];

        try {
            // 2. one config file for everything: input, serve.every, log.*, station.*
            Config config = Config.load(configFile);
            LoggerFactory factory = new LoggerFactory(config);
            Logger logger = factory.create("Dispatch");

            // 3. read the cars
            String carsFile = config.getOr("input", "cars.txt");
            CarReader filereader = ChooseReader.forFile(carsFile, logger);
            List<Car> cars = filereader.read();
            int rejected = filereader.getRejected();

            // 4. build the stations (StationFactory keeps the file order)
            Stats stats = new Stats();   // one shared object for all stations
            List<CarStation> stations = StationFactory.fromFile(Path.of(configFile), stats, logger);
            int serveEvery = Integer.parseInt(config.getOr("serve.every", "5"));

            // 5. send every car to a station
            Dispatcher dispatcher = new Dispatcher(stations, serveEvery, logger);
            int unserved = 0;
            for (Car car : cars) {
                try {
                    dispatcher.dispatch(car);
                } catch (NoStationException e) {
                    logger.error(e.getMessage());
                    unserved++;
                }
            }
            dispatcher.finish();   // serve the cars that are still waiting

            // 6. final statistics
            int total = cars.size() + rejected;
            logger.info("Final stats: served %, rejected %, unserved %",
                    stats.getServed(), rejected, unserved);
            stats.printJson(total, rejected);
            System.out.println("Served: " + stats.getServed());
            System.out.println("Rejected: " + rejected);
            System.out.println("Unserved: " + unserved);

        } catch (IOException | IllegalArgumentException e) {
            System.err.println("ERROR: " + e.getMessage());
            return;
        }

        // Day 5: queue tests
        Queue<Integer> numbers = new LinkedQueue<>();
        numbers.enqueue(10);
        numbers.enqueue(20);
        numbers.enqueue(30);
        System.out.println(numbers.dequeue());   // 10 (first in, first out)
        System.out.println(numbers.size());      // 2

        Queue<String> words = new MyChoice<>(2); // grows past its starting size of 2
        words.enqueue("a");
        words.enqueue("b");
        words.enqueue("c");
        System.out.println(words.dequeue());     // a

        Queue<Integer> small = new CircularQueue<>(2);
        small.enqueue(1);
        small.enqueue(2);
        System.out.println(small.isFull());      // true
        try {
            small.enqueue(3);                    // too many
        } catch (QueueFullException e) {
            System.out.println("Caught: " + e.getMessage());
        }

        Queue<Integer> empty = new LinkedQueue<>();
        try {
            empty.dequeue();
        } catch (QueueEmptyException e) {
            System.out.println("Caught: " + e.getMessage());
        }
    }
       
    }
   