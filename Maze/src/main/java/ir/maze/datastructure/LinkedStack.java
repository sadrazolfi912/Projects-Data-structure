package ir.maze.datastructure;

public final class LinkedStack<T> {
  private record Node<T>(T value, Node<T> next) {}

  private Node<T> top;

  public boolean isEmpty() {
    return top == null;
  }

  public void push(T item) {
    top = new Node<>(item, top);
  }

  public T peek() {
    if (isEmpty()) throw new java.util.NoSuchElementException();
    return top.value();
  }

  public T pop() {
    T item = peek();
    top = top.next();
    return item;
  }
}
