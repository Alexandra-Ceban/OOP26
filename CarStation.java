class CarStation {
    private final String name;
    private final Queue<Car> queue;
    private final Refuelable fuel;
    private final Dineable dining;
    private final Logger logger;

    CarStation(String name, Queue<Car> queue, Refuelable fuel, Dineable dining, Logger logger) {
        this.name = name;
        this.queue = queue;
        this.fuel = fuel;
        this.dining = dining;
        this.logger = logger;
    }

    String getName() { return name; }

    boolean canServe(Car car) {
        if (!fuel.accepts(car.getType())) return false;
        return !car.getIsDining() || dining.accepts(car.getP());
    }

    boolean isFull() { return queue.isFull(); }

    void addCar(Car car) {
        queue.enqueue(car);
        logger.trace("Car % added to the queue of station %", car.getId(), name);
    }

    void serveCars() {
        int count = 0;
        while (!queue.isEmpty()) {
            Car car = queue.dequeue();
            if (car.getIsDining()) dining.serveDinner(car);
            fuel.refuel(car);
            count++;
        }
        if (count > 0) {
            logger.info("Station % served % cars", name, count);
        }
    }
}
