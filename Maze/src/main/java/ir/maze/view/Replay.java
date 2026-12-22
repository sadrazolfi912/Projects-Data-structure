package ir.maze.view;

import ir.maze.algorithm.Step;
import ir.maze.model.Position;
import ir.maze.service.Recording;
import java.util.*;

import static ir.maze.algorithm.Step.Kind.*;

/** Deterministic cursor independent of the JavaFX clock. One tick moves at most one edge. */
public final class Replay {
  public enum State { READY, PLAYING, PAUSED, SOLVED, UNREACHABLE }

  private final Recording recording;
  private final Set<Position> visited = new HashSet<>();
  private final Set<Position> frontier = new HashSet<>();
  private final Set<Position> path = new HashSet<>();
  private final Map<Position, Position> parent = new HashMap<>();
  private final Map<Position, Integer> depth = new HashMap<>();
  private final List<Position> transit = new ArrayList<>();
  private State state;
  private Step.Kind phase;
  private Position agent;
  private int index;

  public Replay(Recording recording) {
    this.recording = recording;
    reset();
  }

  public State state() { return state; }
  public Step.Kind phase() { return phase; }
  public Position agent() { return agent; }
  public Set<Position> visited() { return Collections.unmodifiableSet(visited); }
  public Set<Position> frontier() { return Collections.unmodifiableSet(frontier); }
  public Set<Position> path() { return Collections.unmodifiableSet(path); }
  public boolean finished() { return state == State.SOLVED || state == State.UNREACHABLE; }

  public void reset() {
    state = State.READY;
    index = 0;
    phase = null;
    agent = recording.maze().start();
    visited.clear();
    frontier.clear();
    path.clear();
    transit.clear();
    parent.clear();
    depth.clear();
    depth.put(agent, 0);
  }

  public void play() {
    if (!finished()) state = State.PLAYING;
  }

  public void pause() {
    if (state == State.PLAYING) state = State.PAUSED;
  }

  public void tick() {
    if (state == State.PLAYING) advance();
  }

  public void step() {
    if (finished() || state == State.PLAYING) return;
    state = State.PAUSED;
    advance();
  }

  private void advance() {
    var events = recording.steps();
    var next = events.get(index);
    // Consecutive heap extractions need not be adjacent. Follow the actual
    // predecessor tree to the next settled vertex without counting transit as visits.
    if (next.kind() == VISIT && transit.isEmpty() && !agent.equals(next.cell())
        && !recording.maze().neighbors(agent).contains(next.cell())) {
      routeTo(next.cell());
    }
    if (!transit.isEmpty()) {
      move(transit.removeLast(), TRANSIT);
      return;
    }

    move(next.cell(), next.kind());
    index++;
    if (phase == VISIT) {
      visited.add(agent);
      frontier.remove(agent);
      // The visible frontier is the open, unvisited boundary, including DFS alternatives.
      for (var p : recording.maze().neighbors(agent)) if (!visited.contains(p)) frontier.add(p);
      while (index < events.size() && events.get(index).kind() == FRONTIER) {
        var child = events.get(index++).cell();
        parent.put(child, agent);
        depth.put(child, depth.get(agent) + 1);
      }
    } else if (phase == RETURN || phase == PATH) {
      frontier.clear();
      if (phase == PATH) path.add(agent);
    }
    if (index == events.size()) {
      state = recording.measurement().result().found() ? State.SOLVED : State.UNREACHABLE;
    }
  }

  private void move(Position target, Step.Kind kind) {
    if (!agent.equals(target) && !recording.maze().neighbors(agent).contains(target))
      throw new IllegalStateException("Invalid move from " + agent + " to " + target);
    agent = target;
    phase = kind;
  }

  // Store intermediate cells in reverse order. Stop at the common ancestor.
  // Compute only the next transfer, never materialize a quadratic walk.
  private void routeTo(Position target) {
    var from = agent;
    var to = target;
    var up = new ArrayList<Position>();
    while (!from.equals(to)) {
      if (depth.get(from) >= depth.get(to)) {
        from = parent.get(from);
        up.add(from);
      } else {
        if (!to.equals(target)) transit.add(to);
        to = parent.get(to);
      }
    }
    transit.addAll(up.reversed());
  }
}
