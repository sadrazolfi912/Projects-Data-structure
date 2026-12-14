package ir.maze.algorithm;

import ir.maze.model.Maze;

/** Implementations must not depend on JavaFX. See docs/ALGORITHMS.md. */
public interface MazeSolver {
    SolverResult solve(Maze maze);
}
