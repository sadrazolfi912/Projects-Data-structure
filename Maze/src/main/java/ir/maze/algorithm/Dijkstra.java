package ir.maze.algorithm;

import ir.maze.datastructure.MinHeap;
import ir.maze.model.*;
import java.util.*;
import java.util.function.ToIntFunction;

public record Dijkstra(ToIntFunction<Position> cost) implements TracedSolver {
  private record Entry(long distance, Position p) implements Comparable<Entry> {
    public int compareTo(Entry b) {
      return Long.compare(distance, b.distance);
    }
  }

  public SolverResult solve(Maze m, java.util.function.Consumer<Step> record) {
    var weights = new int[m.rows()][m.cols()];
    for (int y = 0; y < m.rows(); y++)
      for (int x = 0; x < m.cols(); x++) {
        var p = new Position(y, x);
        if (m.isWalkable(p) && (weights[y][x] = cost.applyAsInt(p)) < 0)
          throw new IllegalArgumentException();
      }
    var heap = new MinHeap<Entry>();
    var dist = new HashMap<Position, Long>();
    var parent = new HashMap<Position, Position>();
    var visited = new ArrayList<Position>();
    dist.put(m.start(), 0L);
    heap.add(new Entry(0, m.start()));
    while (!heap.isEmpty()) {
      var e = heap.removeMin();
      var p = e.p();
      if (e.distance() != dist.get(p)) continue;
      visited.add(p);
      record.accept(new Step(Step.Kind.VISIT, p));
      if (p.equals(m.goal())) {
        var path = new ArrayList<Position>();
        for (var v = p; v != null; v = parent.get(v)) path.add(v);
        return new SolverResult(path.reversed(), visited);
      }
      for (var n : m.neighbors(p)) {
        long d = Math.addExact(e.distance(), weights[n.row()][n.col()]);
        if (d < dist.getOrDefault(n, Long.MAX_VALUE)) {
          dist.put(n, d);
          parent.put(n, p);
          record.accept(new Step(Step.Kind.FRONTIER, n));
          heap.add(new Entry(d, n));
        }
      }
    }
    return new SolverResult(List.of(), visited);
  }
}
