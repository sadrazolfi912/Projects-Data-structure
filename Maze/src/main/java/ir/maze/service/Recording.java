package ir.maze.service;

import ir.maze.algorithm.*;
import ir.maze.model.Maze;
import java.util.*;

/** One timed search. Presentation-only return and solution steps are outside the timer. */
public record Recording(Maze maze, Comparison.Measurement measurement, List<Step> steps) {
  public Recording {
    steps = List.copyOf(steps);
  }

  public static Recording capture(Maze maze, TracedSolver solver) {
    var steps = new ArrayList<Step>();
    var measurement = Comparison.measure(maze, m -> solver.solve(m, steps::add));
    var path = measurement.result().path();
    for (int i = path.size() - 2; i >= 0; --i) {
      steps.add(new Step(Step.Kind.RETURN, path.get(i)));
    }
    for (var p : path) steps.add(new Step(Step.Kind.PATH, p));
    return new Recording(maze, measurement, steps);
  }
}
