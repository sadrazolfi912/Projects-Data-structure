package ir.maze;

import ir.maze.algorithm.*;
import ir.maze.datastructure.MinHeap;
import ir.maze.generator.Backtracker;
import ir.maze.model.*;
import ir.maze.service.*;
import ir.maze.view.Replay;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ComparisonTest {
  private final Position a = new Position(0,0);
  private final Position b = new Position(0,1);
  private final Position c = new Position(1,0);
  private final Position d = new Position(1,1);
  private final Maze square = new Maze(new boolean[2][2], a, d);

  @Test void missingProviderHasNoResults() {
    var runs = Comparison.capture(square, Optional.empty());
    assertTrue(runs.bfs().isEmpty());
    assertThrows(IllegalStateException.class, () -> runs.select("BFS"));
    assertThrows(IllegalArgumentException.class, () -> runs.select("unknown"));
    assertSame(square, runs.select("DFS").maze());
    assertSame(square, runs.select("Dijkstra").maze());
    assertEquals(2, runs.dijkstra().measurement().edges());
    assertEquals(3, runs.dijkstra().count(Step.Kind.FRONTIER));
  }

  @Test void traceFixtureOnlyChecksProviderAndReplayContract() {
    TracedSolver fixture = (maze, emit) -> {
      assertSame(square, maze);
      emit.accept(new Step(Step.Kind.VISIT, a));
      emit.accept(new Step(Step.Kind.FRONTIER, b));
      emit.accept(new Step(Step.Kind.FRONTIER, c));
      emit.accept(new Step(Step.Kind.VISIT, b));
      emit.accept(new Step(Step.Kind.FRONTIER, d));
      emit.accept(new Step(Step.Kind.VISIT, c));
      emit.accept(new Step(Step.Kind.VISIT, d));
      return new SolverResult(List.of(a,b,d), List.of(a,b,c,d));
    };
    var recording = Comparison.capture(square, Optional.of(fixture)).select("BFS");
    var replay = new Replay(recording);
    var transfer = new ArrayList<Position>();
    for (int i=0; i<32 && !replay.finished(); i++) {
      var before = replay.agent();
      replay.step();
      assertTrue(before.equals(replay.agent()) || square.neighbors(before).contains(replay.agent()));
      if (replay.phase() == Step.Kind.TRANSIT) transfer.add(replay.agent());
    }
    assertEquals(List.of(a), transfer);
    assertEquals(Replay.State.SOLVED, replay.state());
    assertEquals(4, recording.measurement().visited());
    assertEquals(Set.of(a,b,d), replay.path());
    replay.reset();
    assertEquals(Replay.State.READY, replay.state());
  }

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
    var runs = Comparison.capture(maze, Optional.empty());
    assertEquals(8, runs.dfs().measurement().edges());
    assertEquals(2, runs.dijkstra().measurement().edges());
  }

  @Test void unreachableAndSingletonMetrics() {
    for (var maze : List.of(new Maze(new boolean[][]{{false,true,false}},a,new Position(0,2)),
        new Maze(new boolean[1][1],a,a))) {
      var runs = Comparison.capture(maze, Optional.empty());
      for (var recording : List.of(runs.dfs(), runs.dijkstra())) {
        var metric = recording.measurement();
        assertEquals(maze.start().equals(maze.goal()) ? 0 : -1, metric.edges());
        assertEquals(1, metric.visited());
        assertTrue(metric.nanos() >= 0);
      }
    }
  }

  @Test void repeatedInputsKeepPathsAndCounts() {
    for (int n : new int[]{1,2,9,16,61}) {
      var maze = new Backtracker().generate(n, Math.max(1,n-1), 42);
      var first = Comparison.capture(maze, Optional.empty());
      var again = Comparison.capture(maze, Optional.empty());
      for (String name : List.of("DFS","Dijkstra")) {
        var run = first.select(name);
        assertEquals(run.steps(), again.select(name).steps());
        assertEquals(run.count(Step.Kind.VISIT), run.measurement().visited());
        assertEquals(maze.goal(), run.measurement().result().path().getLast());
      }
    }
  }

  @Test void weightedDistanceIsNotEdgeCount() {
    var maze = new Maze(new boolean[2][3],a,new Position(0,2));
    var solver = new Dijkstra(p -> p.equals(b) ? 20 : 2);
    var result = Recording.capture(maze, solver).measurement();
    assertEquals(4, result.edges());
    assertEquals(8L, result.result().path().stream().skip(1).mapToLong(solver.cost()::applyAsInt).sum());
    assertEquals(2, Comparison.capture(maze, Optional.empty()).dijkstra().measurement().edges());
  }

  @Test void heapInterleavesOffersAndDrains() {
    var heap = new MinHeap<Integer>();
    for (int n : List.of(7,3,3,9)) heap.add(n);
    assertEquals(3, heap.removeMin());
    heap.add(-1);
    for (int n : List.of(-1,3,7,9)) assertEquals(n,heap.removeMin());
    assertThrows(NoSuchElementException.class, heap::removeMin);
    assertThrows(NullPointerException.class, () -> heap.add(null));
  }
}
