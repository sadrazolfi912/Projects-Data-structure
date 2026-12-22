package ir.maze;

import ir.maze.algorithm.*;
import ir.maze.generator.Backtracker;
import ir.maze.model.*;
import ir.maze.service.Recording;
import ir.maze.view.Replay;
import java.util.*;
import org.junit.jupiter.api.Test;

import static ir.maze.algorithm.Step.Kind.*;
import static ir.maze.view.Replay.State.*;
import static org.junit.jupiter.api.Assertions.*;

class ReplayTest {
  private final Position start = new Position(0, 0);
  private final Maze fork = new Maze(new boolean[][]{{false,false},{false,true}},
      start, new Position(1, 0));

  @Test void stackPopAndReturnHaveDistinctSteps() {
    var replay = new Replay(Recording.capture(fork, new DfsSolver()));
    var phases = new ArrayList<Step.Kind>();
    var cells = new ArrayList<Position>();
    while (!replay.finished()) {
      replay.step();
      phases.add(replay.phase());
      cells.add(replay.agent());
    }
    assertEquals(List.of(VISIT, VISIT, BACKTRACK, VISIT, RETURN, PATH, PATH), phases);
    assertEquals(List.of(start, new Position(0, 1), start, fork.goal(), start, start, fork.goal()), cells);
    assertEquals(Set.of(start, fork.goal()), replay.path());
    assertEquals(SOLVED, replay.state());
  }

  @Test void clockHonorsPauseStepResetAndEnd() {
    var replay = new Replay(Recording.capture(fork, new DfsSolver()));
    assertEquals(READY, replay.state());
    replay.play();
    replay.tick();
    assertEquals(2, replay.frontier().size());
    replay.pause();
    replay.tick();
    assertEquals(1, replay.visited().size());
    replay.step();
    assertEquals(PAUSED, replay.state());
    assertEquals(2, replay.visited().size());
    replay.play();
    replay.tick();
    assertEquals(BACKTRACK, replay.phase());
    replay.reset();
    replay.tick();
    assertTrue(replay.frontier().isEmpty() && replay.visited().isEmpty() && replay.path().isEmpty());
    assertEquals(start, replay.agent());
    assertNull(replay.phase());
    replay.play();
    for (int i = 0; i < 50; i++) replay.tick();
    replay.play();
    replay.step();
    assertEquals(SOLVED, replay.state());
    assertEquals(fork.goal(), replay.agent());
  }

  @Test void visitsMatchSearchEvenWhenHeapJumpsAcrossWalls() {
    var mazes = new ArrayList<Maze>();
    mazes.add(new Maze(new boolean[6][8], start, new Position(5, 6)));
    for (int seed = 0; seed < 15; seed++) mazes.add(new Backtracker().generate(16, 23, seed));
    for (var m : mazes) {
      for (var solver : List.<TracedSolver>of(new DfsSolver(), new Dijkstra(p -> (p.row()+p.col())%4))) {
        var recording = Recording.capture(m, solver);
        var replay = new Replay(recording);
        var order = new ArrayList<Position>();
        var path = new ArrayList<Position>();
        for (int i = 0; !replay.finished(); i++) {
          assertTrue(i < 100000);
          var before = replay.agent();
          replay.step();
          assertTrue(before.equals(replay.agent()) || m.neighbors(before).contains(replay.agent()));
          if (replay.phase() == VISIT) order.add(replay.agent());
          if (replay.phase() == PATH) path.add(replay.agent());
        }
        var stats = recording.measurement();
        assertEquals(stats.result().visitOrder(), order);
        assertEquals(stats.result().path(), path);
        assertEquals(replay.visited().size(), stats.visited());
        assertEquals(path.size() - 1, stats.edges());
        assertEquals(m.goal(), replay.agent());
      }
    }
  }

  @Test void singletonAndDisconnectedStop() {
    for (var solver : List.<TracedSolver>of(new DfsSolver(), new Dijkstra(p -> 1))) {
      var m = new Maze(new boolean[][]{{false,true,false}}, start, new Position(0,2));
      var r = new Replay(Recording.capture(m, solver));
      r.step();
      assertEquals(UNREACHABLE, r.state());
      assertTrue(r.path().isEmpty());
      var single = new Maze(new boolean[1][1], start, start);
      r = new Replay(Recording.capture(single, solver));
      r.step();
      r.step();
      assertEquals(SOLVED, r.state());
      assertEquals(Set.of(start), r.path());
    }
  }
}
