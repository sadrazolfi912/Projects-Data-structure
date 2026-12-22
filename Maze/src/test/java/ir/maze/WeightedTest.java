package ir.maze;

import static org.junit.jupiter.api.Assertions.*;

import ir.maze.algorithm.*;
import ir.maze.generator.*;
import ir.maze.model.*;
import java.util.*;
import org.junit.jupiter.api.Test;

class WeightedTest {
  @Test
  void detour() {
    var m = new Maze(new boolean[2][3], new Position(0, 0), new Position(0, 2));
    assertEquals(
        5, new Dijkstra(p -> p.equals(new Position(0, 1)) ? 10 : 1).solve(m).path().size());
    assertThrows(IllegalArgumentException.class, () -> new Dijkstra(p -> -1).solve(m));
    assertTrue(new Dijkstra(p -> 0).solve(m).found());
  }

  @Test
  void bfsReference() {
    for (int i = 0; i < 30; i++) {
      var m = new Backtracker().generate(16, 19, i);
      var q = new ArrayDeque<Position>();
      var dist = new HashMap<Position, Integer>();
      q.add(m.start());
      dist.put(m.start(), 0);
      while (!q.isEmpty()) {
        var p = q.remove();
        for (var v : m.neighbors(p)) if (dist.putIfAbsent(v, dist.get(p) + 1) == null) q.add(v);
      }
      assertEquals(dist.get(m.goal()), new Dijkstra(p -> 1).solve(m).path().size() - 1);
    }
  }
}
