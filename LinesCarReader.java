import java.util.ArrayList;
import java.util.List;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class LinesCarReader implements CarReader{
      private final Path file;
      private int rejected=0;

    public LinesCarReader (String fileName){
       this.file=Path.of(fileName);
    }

    @Override 
    public List<Car> read() throws IOException{
        List <Car> cars= new ArrayList<>();
        for(String line: Files.readAllLines(file)){
            if(line.isBlank()) continue;
            try{
                cars.add(parse(line));
            }
            catch(InvalidCarException e){
                rejected++;
                System.out.println("ERROR "+e.getMessage());
            }
        }
        return cars;
    }

    @Override 
    public int getRejected(){
        return rejected;
    }

    public Car parse(String line) throws InvalidCarException{
        String[] w= line.trim().split("\\s+");
        if(w.length!=5){
            throw new InvalidCarException("Line "+line+": expected 5 fields, got "+w.length);

        }
        int id;
        try{
            id=Integer.parseInt(w[0]);
        }
        catch(NumberFormatException e){
            throw new InvalidCarException("Line "+line+": BAD ID "+w[0]);
        }

        Type type;
        try{
            type=Type.valueOf(w[1]);
        }
        catch(NumberFormatException e){
            throw new InvalidCarException("car "+id+":uknown type "+w[1]);
        }


        Passengers p;
        try{
            p=Passengers.valueOf(w[2]);
        }
        catch(NumberFormatException e){
            throw new InvalidCarException("car "+id+": uknown passengers "+w[2]);
        }

        if(!w[3].equals("true")&& !w[3].equals("false")){
            throw new InvalidCarException("car "+id+" isDining must be true/false, got "+ w[3]);
        }
        boolean isDining=w[3].equals("true");

        int consumption;
        try{
            consumption=Integer.parseInt(w[4]);
        }
        catch(NumberFormatException e){
            throw new InvalidCarException("car "+ id+" consumption is not a number: "+w[4]);
        }
        if(consumption<0){
            throw new InvalidCarException("Car "+ id+ " :negative consumption "+consumption);
        }

        return new Car(id, type, p, isDining, consumption);
    }
}
