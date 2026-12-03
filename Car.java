public class Car {
    private final int id;
    private final Type type;
   private final Passengers p;
   private final boolean isDining;
   private final int consumption;

   Car(int id, Type type, Passengers p, boolean isDining, int consumption){
    this.id=id;
    this.type=type;
    this.p=p;
    this.isDining=isDining;
    this.consumption=consumption;

   }

   public int getId(){
    return id;
   }

    public Type getType(){
    return type;
   }

    public Passengers getP(){
    return p;
   }

    public int consumption(){
    return consumption;
   }

    public boolean getIsDining(){
    return isDining;
   }

   public String toString(){
    return "Car{"+ " id="+id +", type=" + type +
            ", passengers=" + p +
            ", isDining=" + isDining +
            ", consumption=" + consumption +
            '}';
   }
   

}
