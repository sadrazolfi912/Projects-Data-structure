package ir.maze;

import ir.maze.algorithm.*;
import ir.maze.generator.Backtracker;
import ir.maze.model.*;
import ir.maze.service.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RecordingTest {
  private final Position a = new Position(0,0);
  private final Position b = new Position(0,1);
  private final Position c = new Position(1,0);
  private final Position d = new Position(1,1);
  private final Maze square = new Maze(new boolean[2][2], a, d);

  @Test void rejectInvalidContractsBeforePlayback() {
    assertThrows(IllegalArgumentException.class, () -> Recording.capture(square, (maze, emit) ->
        new SolverResult(List.of(), List.of(a))));
    assertThrows(IllegalArgumentException.class, () -> Recording.capture(square, (maze, emit) -> {
      for (var p : List.of(a,b,c,d)) emit.accept(new Step(Step.Kind.VISIT,p));
      return new SolverResult(List.of(a,b,d), List.of(a,b,c,d));
    }));
    assertThrows(IllegalArgumentException.class, () -> Recording.capture(square, (maze, emit) -> {
      for (var p : List.of(a,b,d)) emit.accept(new Step(Step.Kind.VISIT,p));
      return new SolverResult(List.of(a,d), List.of(a,b,d));
    }));
  }

  @Test void cyclicGridDoesNotImplyShortestDfs() {
    var maze = new Maze(new boolean[3][3], a, new Position(2,0));
    var runs = Recording.capture(maze);
    assertEquals(8, runs.measurement().edges());
    assertTrue(maze.neighbors(a).contains(c) && maze.neighbors(c).contains(maze.goal()));
  }

  @Test void unreachableAndSingletonMetrics() {
    for (var maze : List.of(new Maze(new boolean[][]{{false,true,false}},a,new Position(0,2)),
        new Maze(new boolean[1][1],a,a))) {
      var recording = Recording.capture(maze);
      var metric = recording.measurement();
      assertEquals(maze.start().equals(maze.goal()) ? 0 : -1, metric.edges());
      assertEquals(1, metric.visited());
      assertTrue(metric.nanos() >= 0);
    }
  }

  @Test void repeatedInputsKeepPathsAndCounts() {
    for (int n : new int[]{1,2,9,16,61}) {
      var maze = new Backtracker().generate(n, Math.max(1,n-1), 42);
      var first = Recording.capture(maze);
      var again = Recording.capture(maze);

      assertEquals(first.steps(), again.steps());
      assertEquals(first.count(Step.Kind.VISIT), first.measurement().visited());
      assertEquals(maze.goal(), first.measurement().result().path().getLast());
    }
  }
}
