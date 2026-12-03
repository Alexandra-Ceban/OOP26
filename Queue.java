interface Queue<T> {
    void enqueue(T item);
    T dequeue();
    int size();
    boolean isEmpty();
    //not every queue has a fixed capacity
    default boolean isFull(){
        return false;
    }
}

class LinkedQueue<T> implements Queue<T>{
    private static class Node<T>{
        final T value;
        Node<T> next;
        Node(T value){
            this.value=value;
        }
    }

    private Node<T>head;
      private Node<T>tail;
      private int size=0;

      @Override
      public void enqueue(T item){
        Node<T> node= new Node<>(item);
        //if queue is empty then head=tail=node
        if(tail==null){
            head=tail=node;
        }
        //else connect the old last Node to the new Node and also move tail
        else{
            tail.next=node;
            tail=node;
        }
        size++;
      }

      @Override
      public T dequeue() {
          if(isEmpty()) throw new QueueEmptyException();
          //save the first element and move head to the next Node
          T item=head.value;
          head=head.next;
          if(head==null) tail=null;
          size--;
          return item;
      }

      @Override 
      public int size(){
        return size;
      }

      @Override 
      public boolean isEmpty(){
        return size==0;
      }
}

class CircularQueue<T> implements Queue<T>{
   private final T[] data;
   private int head=0;
   private int size=0;

   @SuppressWarnings("unchecked")
   public CircularQueue(int capacity){
    if(capacity<=0){
        throw new IllegalArgumentException("capacity must be>0");
    }

    data=(T[]) new Object[capacity];
   }

   @Override
   public void enqueue(T item){
    if(isFull()) throw new QueueFullException(data.length);
    int tail=(head+size)%data.length;
    data[tail]=item;
    size++;
   }

   @Override
   public T dequeue() {
       if(isEmpty()) throw new QueueEmptyException();
       T item=data[head];
       data[head]=null;
    head=(head+1)%data.length;
    size--;
    return item;
   }

   @Override 
   public int size(){
    return size;
   }

   @Override 
   public boolean isEmpty(){
    return size==0;
   }

   @Override 
   public boolean isFull(){
    return size==data.length;
   }
}

class MyChoice<T> implements Queue<T>
{
      private T[] data;
    private int size = 0;

   
        @SuppressWarnings("unchecked")
    public MyChoice(int initialCapacity) {
        if (initialCapacity <= 0) throw new IllegalArgumentException("capacity must be > 0");
        data = (T[]) new Object[initialCapacity];
    }

    @Override
    @SuppressWarnings("unchecked")
    public void enqueue(T item) {
        if (size == data.length) {          
           
            T[] bigger = (T[]) new Object[data.length * 2];
            for (int i = 0; i < size; i++) bigger[i] = data[i];
            data = bigger;
        }
        data[size] = item;                   
        size++;
    }

    @Override
    public T dequeue() {
        if (isEmpty()) throw new QueueEmptyException();
        T item = data[0];                       // take from the front
        for (int i = 1; i < size; i++) data[i - 1] = data[i];   // shift left
        data[size - 1] = null;
        size--;
        return item;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }
}

//exceptions
class QueueFullException extends RuntimeException {
    public QueueFullException(int capacity) {
        super("Queue is full (capacity " + capacity + ")");
    }
}

class QueueEmptyException extends RuntimeException {
    public QueueEmptyException() {
        super("Cannot dequeue from an empty queue");
    }
}