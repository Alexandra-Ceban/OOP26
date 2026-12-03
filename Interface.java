

// Shared counters: static = one copy for the whole class,
// so two ElectricStations update the same number.
final class Stats {
    private static int electricCars, gasCars, peopleDinners, robotDinners;

    static synchronized void electric() { electricCars++; }
    static synchronized void gas()      { gasCars++; }
    static synchronized void people()   { peopleDinners++; }
    static synchronized void robots()   { robotDinners++; }

    static synchronized void print() {
        System.out.println("Electric cars: " + electricCars
            + ", gas cars: " + gasCars
            + ", people dinners: " + peopleDinners
            + ", robot dinners: " + robotDinners);
    }
}

    interface Refuelable {
    boolean accepts(Type type);
    void refuel(Car car);
    }
    
    interface Dineable {
    boolean accepts(Passengers passengers);
    void serveDinner(Car car);

    // Null Object: "no restaurant" accepts nobody and does nothing
    Dineable NONE = new Dineable() {
        public boolean accepts(Passengers p) { return false; }
        public void serveDinner(Car car) { /* nothing */ }
    };
}


class ElectricStation implements Refuelable {
    public boolean accepts(Type type) { return type == Type.ELECTRIC; }
    public void refuel(Car car) {
        System.out.println("Refueling electric car " + car.getId());
        Stats.electric();
    }
}

class GasStation implements Refuelable {
    public boolean accepts(Type type) { return type == Type.GAS; }
    public void refuel(Car car) {
        System.out.println("Refueling gas car " + car.getId());
        Stats.gas();
    }
}

class PeopleDinner implements Dineable {
    public boolean accepts(Passengers p) { return p == Passengers.PEOPLE; }
    public void serveDinner(Car car) {
        System.out.println("Serving dinner to people in car " + car.getId());
        Stats.people();
    }
}

class RobotDinner implements Dineable {
    public boolean accepts(Passengers p) { return p == Passengers.ROBOTS; }
    public void serveDinner(Car car) {
        System.out.println("Serving dinner to robots in car " + car.getId());
        Stats.robots();
    }
}

class Stop {
    private final Refuelable fuel;
    private final Dineable dining;

    Stop(Refuelable fuel, Dineable dining) {
        this.fuel = fuel;
        this.dining = (dining == null) ? Dineable.NONE : dining;
    }

    void service(Car car) {
        if (fuel.accepts(car.getType()))
            fuel.refuel(car);

        // your Car has an isDining flag, so only serve cars that want dinner
        if (car.getIsDining() && dining.accepts(car.getP()))
            dining.serveDinner(car);
    }
}

