package ir.maze.algorithm;

import ir.maze.model.Maze;
import java.util.function.Consumer;

/** Optional instrumentation. The original solver contract stays usable without a recorder. */
public interface TracedSolver extends MazeSolver {
  SolverResult solve(Maze maze, Consumer<Step> record);

  @Override
  default SolverResult solve(Maze maze) {
    return solve(maze, ignored -> {});
  }
}
