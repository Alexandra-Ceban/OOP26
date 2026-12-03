
import java.io.IOException;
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

            // Day 6: stations from config
            List<String> stationConfig = List.of(
                "# name = fuel restaurant queue capacity",
                "station.north = ELECTRIC PEOPLE circular 8",
                "station.south = ELECTRIC ROBOTS linked 0",
                "station.express = GAS PEOPLE circular 4",
                "station.pump-kin = GAS ROBOTS array 8");

            Stats stats = new Stats();   // one shared object for all stations
            List<CarStation> stations = StationFactory.fromLines(stationConfig, stats);

            for (Car car : cars) {
                if (!place(car, stations)) {
                    // every matching queue is full: serve everyone, then try again
                    for (CarStation s : stations) s.serveCars();
                    if (!place(car, stations)) {
                        System.out.println("No station for " + car);
                    }
                }
            }

            for (CarStation s : stations) s.serveCars();
            stats.print();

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

    // puts the car in the first matching station that has room
    private static boolean place(Car car, List<CarStation> stations) {
        for (CarStation s : stations) {
            if (!s.canServe(car)) continue;
            try {
                s.addCar(car);
                return true;
            } catch (QueueFullException e) {
                // this station is full, try the next one
            }
        }
        return false;
    }
       
    }
   