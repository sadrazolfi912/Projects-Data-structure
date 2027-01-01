package ir.maze.service;

import ir.maze.algorithm.*;
import ir.maze.model.Maze;
import ir.maze.model.Position;
import java.util.*;

/** One timed search. Presentation-only return and solution steps are outside the timer. */
public record Recording(Maze maze, Comparison.Measurement measurement, List<Step> steps) {
  public Recording {
    steps = List.copyOf(steps);
  }

  /** Counts search events, excluding the presentation-only path and return. */
  public long count(Step.Kind kind) {
    return steps.stream().filter(s -> s.kind() == kind).count();
  }

  private static void validate(Maze maze, SolverResult result, List<Step> steps) {
    var order = result.visitOrder();
    var visited = new HashSet<>(order);
    if (order.isEmpty() || !order.getFirst().equals(maze.start())
        || visited.size() != order.size()
        || !order.equals(steps.stream().filter(s -> s.kind() == Step.Kind.VISIT)
            .map(Step::cell).toList()))
      throw new IllegalArgumentException("Visits must match the unique expansion order");

    var path = result.path();
    if (result.found() != visited.contains(maze.goal()))
      throw new IllegalArgumentException("Goal and result disagree");
    if (result.found() && (!path.getFirst().equals(maze.start())
        || !path.getLast().equals(maze.goal()) || !visited.containsAll(path)
        || new HashSet<>(path).size() != path.size()))
      throw new IllegalArgumentException("Invalid reconstructed path");
    for (int i = 1; i < path.size(); i++)
      if (!maze.neighbors(path.get(i - 1)).contains(path.get(i)))
        throw new IllegalArgumentException("Disconnected path");

    if (steps.getFirst().kind() != Step.Kind.VISIT)
      throw new IllegalArgumentException("Expected initial visit");
    Position cursor = maze.start();
    var discovered = new HashSet<Position>();
    var expanded = new HashSet<Position>();
    boolean frontierAllowed = false;
    for (var step : steps) {
      Position next = step.cell();
      if (!maze.isWalkable(next)) throw new IllegalArgumentException("Blocked step");
      switch (step.kind()) {
        case VISIT -> {
          if (!cursor.equals(next) && !maze.neighbors(cursor).contains(next)
              && !discovered.contains(next))
            throw new IllegalArgumentException("Missing frontier parent for non-adjacent visit");
          if (discovered.contains(next) && !discovered.contains(cursor))
            throw new IllegalArgumentException("Missing parent chain");
          if (next.equals(maze.start())) discovered.add(next);
          expanded.add(next);
          cursor = next;
          frontierAllowed = true;
        }
        case FRONTIER -> {
          if (!frontierAllowed || !discovered.contains(cursor) || expanded.contains(next)
              || !maze.neighbors(cursor).contains(next))
            throw new IllegalArgumentException("Frontier must follow its visited parent");
          discovered.add(next);
        }
        case BACKTRACK -> {
          if (!expanded.contains(next) || !maze.neighbors(cursor).contains(next))
            throw new IllegalArgumentException("Invalid backtrack");
          cursor = next;
          frontierAllowed = false;
        }
        default -> throw new IllegalArgumentException("Presentation step in solver output");
      }
    }
    if (result.found() && !cursor.equals(maze.goal()))
      throw new IllegalArgumentException("Successful trace must finish at goal");
  }

  public static Recording capture(Maze maze, TracedSolver solver) {
    var steps = new ArrayList<Step>();
    var measurement = Comparison.measure(maze, m -> solver.solve(m, steps::add));
    validate(maze, measurement.result(), steps);
    var path = measurement.result().path();
    for (int i = path.size() - 2; i >= 0; --i) {
      steps.add(new Step(Step.Kind.RETURN, path.get(i)));
    }
    for (var p : path) steps.add(new Step(Step.Kind.PATH, p));
    return new Recording(maze, measurement, steps);
  }
}
