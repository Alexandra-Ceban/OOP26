interface Queue<T> {
    void enqueue(T item);
    T dequeue();
    int size();
    boolean isEmpty();
    default boolean isFull(){
        return false;
    }
}

class LinkedQueue<T> implements Queue<T>{
  
}


class CircularQueue<T> implements Queue<T>{

}

class MyChoice<T> implements Queue<T>
{

}