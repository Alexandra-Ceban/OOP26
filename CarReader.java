import java.util.List;
import java.io.IOException;

public interface CarReader {
    
    List <Car> read() throws IOException;
    int getRejected();
   
    
}
