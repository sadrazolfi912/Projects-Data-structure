package datastructure;

import java.util.*;

public interface Queue<T> {
  void enqueue(T value);

  Optional<T> dequeue();

  Optional<T> peek();

  int size();

  default boolean isEmpty() {
    return size() == 0;
  }

  List<T> snapshot();
}
