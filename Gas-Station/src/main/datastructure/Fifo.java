package datastructure;

import java.util.*;

public final class Fifo<T> implements Queue<T> {
  private static final class Node<T> {
    final T value;
    Node<T> next;

    Node(T v) {
      value = Objects.requireNonNull(v);
    }
  }

  private Node<T> head, tail;
  private int count;

  public void enqueue(T v) {
    var n = new Node<>(v);
    if (tail == null) head = n;
    else tail.next = n;
    tail = n;
    count++;
  }

  public Optional<T> peek() {
    return head == null ? Optional.empty() : Optional.of(head.value);
  }

  public Optional<T> dequeue() {
    var v = peek();
    if (head != null) {
      head = head.next;
      if (head == null) tail = null;
      count--;
    }
    return v;
  }

  public int size() {
    return count;
  }

  public List<T> snapshot() {
    var list = new ArrayList<T>();
    for (var n = head; n != null; n = n.next) list.add(n.value);
    return List.copyOf(list);
  }
}
