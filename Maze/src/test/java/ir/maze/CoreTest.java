package ir.maze;

import static org.junit.jupiter.api.Assertions.*;

import ir.maze.algorithm.*;
import ir.maze.datastructure.*;
import ir.maze.generator.*;
import ir.maze.model.*;
import ir.maze.service.*;
import java.util.*;
import org.junit.jupiter.api.Test;

class CoreTest {
  Position a = new Position(0, 0);

  @Test
  void stack() {
    var s = new LinkedStack<Integer>();
    s.push(3);
    s.push(7);
    assertEquals(7, s.peek());
    assertEquals(7, s.pop());
    assertEquals(3, s.pop());
    assertTrue(s.isEmpty());
    assertThrows(NoSuchElementException.class, s::pop);
    assertThrows(NoSuchElementException.class, s::peek);
    s.push(1);
    assertEquals(1, s.pop());
  }

  @Test
  void blocked() {
    var m = new Maze(new boolean[][] {{false, true, false}}, a, new Position(0, 2));
    var t = Recording.capture(m).measurement();
    assertEquals(-1, t.edges());
    assertEquals(1, t.visited());
    assertFalse(t.result().found());
  }

  @Test
  void single() {
    var m = new Backtracker().generate(1, 1, 1);
    var c = Recording.capture(m).measurement();
    assertEquals(0, c.edges());
    assertEquals(1, c.visited());
    assertTrue(c.nanos() >= 0);
  }

  @Test
  void backtrack() {
    var goal = new Position(1, 0);
    var m = new Maze(new boolean[][] {{false, false}, {false, true}}, a, goal);
    var r = new DfsSolver().solve(m);
    assertEquals(List.of(a, goal), r.path());
    assertEquals(List.of(a, new Position(0, 1), goal), r.visitOrder());
    assertEquals(
        List.of(Step.Kind.VISIT, Step.Kind.VISIT, Step.Kind.VISIT, Step.Kind.PATH, Step.Kind.PATH),
        Step.sequence(r).stream().map(Step::kind).toList());
  }

  @Test
  void grids() {
    var gen = new Backtracker();
    assertThrows(IllegalArgumentException.class, () -> gen.generate(0, 1, 0));
    for (int y = 1; y <= 16; y++)
      for (int x = 1; x <= 16; x++)
        for (long seed = -1; seed <= 2; seed++) {
          var m = gen.generate(y, x, seed);
          var other = gen.generate(y, x, seed);
          var result = new DfsSolver().solve(m);
          var path = result.path();
          assertEquals(a, path.getFirst());
          assertEquals(m.goal(), path.getLast());
          assertEquals(path.size(), new HashSet<>(path).size());
          for (int i = 1; i < path.size(); i++)
            assertTrue(m.neighbors(path.get(i - 1)).contains(path.get(i)));
          var reachable = new HashSet<Position>();
          var q = new LinkedStack<Position>();
          q.push(a);
          while (!q.isEmpty()) {
            var p = q.pop();
            if (reachable.add(p)) m.neighbors(p).forEach(q::push);
          }
          for (int r = 0; r < y; r++)
            for (int c = 0; c < x; c++) {
              var p = new Position(r, c);
              assertEquals(m.isWalkable(p), other.isWalkable(p));
              assertEquals(m.isWalkable(p), reachable.contains(p));
            }
        }
  }
}
