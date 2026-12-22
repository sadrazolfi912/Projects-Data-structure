package ir.maze.algorithm;

import ir.maze.model.Position;
import java.util.*;

public record Step(Kind kind, Position cell) {
  public enum Kind {
    VISIT,
    FRONTIER,
    BACKTRACK,
    TRANSIT,
    RETURN,
    PATH
  }

  /** Compact summary for callers without a trace. Not a walk through the grid. */
  public static List<Step> sequence(SolverResult result) {
    var steps = new ArrayList<Step>();
    result.visitOrder().forEach(p -> steps.add(new Step(Kind.VISIT, p)));
    result.path().forEach(p -> steps.add(new Step(Kind.PATH, p)));
    return List.copyOf(steps);
  }
}
