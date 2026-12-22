package ir.maze.service;

import ir.maze.algorithm.*;
import ir.maze.model.Maze;

public record Comparison(Measurement dfs, Measurement bfs) {
  public record Measurement(SolverResult result, long nanos) {
    public int visited() {
      return result.visitOrder().size();
    }

    public int edges() {
      return result.path().size() - 1;
    }

    public String summary() {
      return visited()
          + " visited | "
          + (result.found() ? edges() + " edges" : "unreachable")
          + " | "
          + nanos
          + " ns";
    }
  }

  public static Measurement measure(Maze maze, MazeSolver solver) {
    long start = System.nanoTime();
    var result = solver.solve(maze);
    return new Measurement(result, System.nanoTime() - start);
  }

  public static Comparison run(Maze maze, MazeSolver bfs) {
    return new Comparison(measure(maze, new DfsSolver()), measure(maze, bfs));
  }

  public String summary() {
    return "DFS " + dfs.summary() + "\nBFS " + bfs.summary();
  }
}
