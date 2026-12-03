
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Main {

  
    public static void main(String[] args) throws IOException{
        
       
    
       //testing Config
        Config config = Config.load("logger.conf");
        LoggerFactory factory = new LoggerFactory(config);
        Logger logger = factory.create("Dispatch");

        // Lab3: read cars
        String fileName = "cars.txt";

        try {
            CarReader filereader = ChooseReader.forFile(fileName);
            List<Car> cars = filereader.read();

            for (Car car : cars) {
                System.out.println(car);
            }

            System.out.println("----------------------------");
            System.out.println("Valid cars: " + cars.size());
            System.out.println("Rejected cars: " + filereader.getRejected());

            // Lab 10: stations from stations.conf (file order kept by StationFactory)
            Stats stats = new Stats();   // one shared object for all stations
            List<CarStation> stations = StationFactory.fromFile(Path.of("stations.conf"), stats);
            Config stationsConfig = Config.load("stations.conf");   // only for serve.every
            int serveEvery = Integer.parseInt(stationsConfig.getOr("serve.every", "4"));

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
            dispatcher.finish();

            stats.print();
            System.out.println("Unserved cars: " + unserved);

        } catch (IOException | IllegalArgumentException e) {
            System.err.println("ERROR: " + e.getMessage());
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
   