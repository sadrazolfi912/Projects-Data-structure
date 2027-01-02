package datastructure;
import java.util.*;

// A small manually implemented array-backed stack.
public final class ArrayStack<T>{private final ArrayList<T> data=new ArrayList<>();public void push(T v){if(v==null)throw new IllegalArgumentException("Null stack item");data.add(v);}public T pop(){if(data.isEmpty())throw new NoSuchElementException("Stack is empty");return data.remove(data.size()-1);}public T peek(){if(data.isEmpty())throw new NoSuchElementException("Stack is empty");return data.get(data.size()-1);}public boolean isEmpty(){return data.isEmpty();}public int size(){return data.size();}public List<T> snapshot(){List<T> r=new ArrayList<>(data);Collections.reverse(r);return List.copyOf(r);}}
