// One Stats object is created in Main and shared by all services.
// It counts only cars that were really SERVED, so it can be compared with stats.json.
final class Stats {
    private int served = 0;
    private int electric = 0, gas = 0;
    private int people = 0, robots = 0;
    private int dining = 0, notDining = 0;
    private int peopleDinners = 0, robotDinners = 0;
    private int consumptionElectric = 0, consumptionGas = 0;

    // called by ElectricStation / GasStation: every served car is refueled exactly once
    void carRefueled(Car car) {
        served++;

        if (car.getType() == Type.ELECTRIC) {
            electric++;
            consumptionElectric += car.consumption();
        } else {
            gas++;
            consumptionGas += car.consumption();
        }

        if (car.getP() == Passengers.PEOPLE) people++;
        else robots++;

        if (car.getIsDining()) dining++;
        else notDining++;
    }

    // called by PeopleDinner / RobotDinner
    void peopleDinner() { peopleDinners++; }
    void robotDinner()  { robotDinners++; }

    int getServed() { return served; }

    // same shape as the generator's stats.json (without SEED, we don't know it)
    void printJson(int total, int rejected) {
        System.out.println("{");
        System.out.println("    \"TOTAL\": " + total + ",");
        System.out.println("    \"REJECTED\": " + rejected + ",");
        System.out.println("    \"ELECTRIC\": " + electric + ",");
        System.out.println("    \"GAS\": " + gas + ",");
        System.out.println("    \"PEOPLE\": " + people + ",");
        System.out.println("    \"ROBOTS\": " + robots + ",");
        System.out.println("    \"DINING\": " + dining + ",");
        System.out.println("    \"NOT_DINING\": " + notDining + ",");
        System.out.println("    \"DINING_BY\": {\"PEOPLE\": " + peopleDinners + ", \"ROBOTS\": " + robotDinners + "},");
        System.out.println("    \"CONSUMPTION\": {\"ELECTRIC\": " + consumptionElectric + ", \"GAS\": " + consumptionGas + "}");
        System.out.println("}");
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
        stats.carRefueled(car);
    }
}

class GasStation implements Refuelable {
    private final Stats stats;
    GasStation(Stats stats) { this.stats = stats; }
    public boolean accepts(Type type) { return type == Type.GAS; }
    public void refuel(Car car) {
        System.out.println("Refueling gas car " + car.getId());
        stats.carRefueled(car);
    }
}

class PeopleDinner implements Dineable {
    private final Stats stats;
    PeopleDinner(Stats stats) { this.stats = stats; }
    public boolean accepts(Passengers p) { return p == Passengers.PEOPLE; }
    public void serveDinner(Car car) {
        System.out.println("Serving dinner to people in car " + car.getId());
        stats.peopleDinner();
    }
}

class RobotDinner implements Dineable {
    private final Stats stats;
    RobotDinner(Stats stats) { this.stats = stats; }
    public boolean accepts(Passengers p) { return p == Passengers.ROBOTS; }
    public void serveDinner(Car car) {
        System.out.println("Serving dinner to robots in car " + car.getId());
        stats.robotDinner();
    }
}
