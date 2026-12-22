package ir.maze.datastructure;

import java.util.*;

public final class MinHeap<T extends Comparable<T>> {
  private final ArrayList<T> a = new ArrayList<>();

  public boolean isEmpty() {
    return a.isEmpty();
  }

  public void add(T v) {
    Objects.requireNonNull(v);
    int i = a.size();
    a.add(v);
    while (i > 0 && a.get((i - 1) / 2).compareTo(v) > 0) {
      a.set(i, a.get((i - 1) / 2));
      i = (i - 1) / 2;
    }
    a.set(i, v);
  }

  public T removeMin() {
    var min = a.getFirst();
    var v = a.removeLast();
    if (a.isEmpty()) return min;
    int i = 0;
    while (i < a.size() / 2) {
      int j = i * 2 + 1;
      if (j + 1 < a.size() && a.get(j + 1).compareTo(a.get(j)) < 0) j++;
      if (a.get(j).compareTo(v) >= 0) break;
      a.set(i, a.get(j));
      i = j;
    }
    a.set(i, v);
    return min;
  }
}
