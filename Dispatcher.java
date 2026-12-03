import java.util.List;

class Dispatcher {
    private final List<CarStation> stations;   // in config-file order
    private final int serveEvery;
    private final Logger logger;
    private int placed = 0;                     // cars put in a queue so far

    Dispatcher(List<CarStation> stations, int serveEvery, Logger logger) {
        if (serveEvery <= 0) throw new ConfigException("serve.every must be > 0");
        this.stations = stations;
        this.serveEvery = serveEvery;
        this.logger = logger;
    }

    // puts the car in the first station that can serve it and is not full
    void dispatch(Car car) throws NoStationException {
        for (CarStation s : stations) {
            if (!s.canServe(car)) continue;
            if (s.isFull()) {
                logger.warn("Station % is full, car % tries the next one", s.getName(), car.getId());
                continue;
            }
            s.addCar(car);
            logger.info("Car % -> station %", car.getId(), s.getName());
            placed++;
            if (placed % serveEvery == 0) serveAll();
            return;
        }
        throw new NoStationException(car);
    }

    // no more cars: serve the ones still waiting
    void finish() {
        serveAll();
    }

    private void serveAll() {
        for (CarStation s : stations) s.serveCars();
    }
}
