class CarStation {
    private final String name;
    private final Queue<Car> queue;
    private final Refuelable fuel;
    private final Dineable dining;

    CarStation(String name, Queue<Car> queue, Refuelable fuel, Dineable dining) {
        this.name = name;
        this.queue = queue;
        this.fuel = fuel;
        this.dining = dining;
    }

    String getName() { return name; }

    boolean canServe(Car car) {
        if (!fuel.accepts(car.getType())) return false;
        return !car.getIsDining() || dining.accepts(car.getP());
    }

    boolean isFull() { return queue.isFull(); }

    void addCar(Car car) { queue.enqueue(car); }

    void serveCars() {
        while (!queue.isEmpty()) {
            Car car = queue.dequeue();
            if (car.getIsDining()) dining.serveDinner(car);
            fuel.refuel(car);
        }
    }
}
