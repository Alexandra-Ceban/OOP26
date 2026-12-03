final class Stats {
    private int electricCars, gasCars, peopleDinners, robotDinners;

    synchronized void electric() { electricCars++; }
    synchronized void gas()      { gasCars++; }
    synchronized void people()   { peopleDinners++; }
    synchronized void robots()   { robotDinners++; }

    synchronized void print() {
        System.out.println("Electric cars: " + electricCars + ", gas cars: " + gasCars
            + ", people dinners: " + peopleDinners + ", robot dinners: " + robotDinners);
    }
}

// ---------- service interfaces ----------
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
        public void serveDinner(Car car) { }
    };
}

class ElectricStation implements Refuelable {
    private final Stats stats;
    ElectricStation(Stats stats) { this.stats = stats; }
    public boolean accepts(Type type) { return type == Type.ELECTRIC; }
    public void refuel(Car car) {
        System.out.println("Refueling electric car " + car.getId());
        stats.electric();
    }
}

class GasStation implements Refuelable {
    private final Stats stats;
    GasStation(Stats stats) { this.stats = stats; }
    public boolean accepts(Type type) { return type == Type.GAS; }
    public void refuel(Car car) {
        System.out.println("Refueling gas car " + car.getId());
        stats.gas();
    }
}

class PeopleDinner implements Dineable {
    private final Stats stats;
    PeopleDinner(Stats stats) { this.stats = stats; }
    public boolean accepts(Passengers p) { return p == Passengers.PEOPLE; }
    public void serveDinner(Car car) {
        System.out.println("Serving dinner to people in car " + car.getId());
        stats.people();
    }
}

class RobotDinner implements Dineable {
    private final Stats stats;
    RobotDinner(Stats stats) { this.stats = stats; }
    public boolean accepts(Passengers p) { return p == Passengers.ROBOTS; }
    public void serveDinner(Car car) {
        System.out.println("Serving dinner to robots in car " + car.getId());
        stats.robots();
    }
}


// unchecked on purpose: nobody catches it, so a broken config closes the program
class ConfigException extends RuntimeException {
    public ConfigException(String message) { super(message); }
}