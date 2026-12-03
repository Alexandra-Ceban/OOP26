// checked on purpose: the caller MUST decide what to do with a car nobody can take
public class NoStationException extends Exception {
    public NoStationException(Car car) {
        super("No station can take car " + car.getId());
    }
}
