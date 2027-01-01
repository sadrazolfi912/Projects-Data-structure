package ir.maze.service;

import ir.maze.algorithm.*;
import ir.maze.model.Maze;
import java.util.Optional;

public record Comparison(Measurement dfs, Measurement bfs) {
  /** A missing BFS provider never creates a measurement or a playback option. */
  public record Runs(Recording dfs, Optional<Recording> bfs, Recording dijkstra) {
    public Runs {
      if (dfs.maze() != dijkstra.maze() || bfs.filter(r -> r.maze() != dfs.maze()).isPresent())
        throw new IllegalArgumentException("All recordings must use the same maze instance");
    }

    public Recording select(String name) {
      return switch (name) {
        case "DFS" -> dfs;
        case "Dijkstra" -> dijkstra;
        case "BFS" -> bfs.orElseThrow(() -> new IllegalStateException("BFS unavailable"));
        default -> throw new IllegalArgumentException("Unknown recording");
      };
    }
  }

  public static Runs capture(Maze maze, Optional<TracedSolver> breadthFirst) {
    var dfs = Recording.capture(maze, new DfsSolver());
    var bfs = breadthFirst.map(solver -> Recording.capture(maze, solver));
    var heap = Recording.capture(maze, new Dijkstra(p -> 1));
    return new Runs(dfs, bfs, heap);
  }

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
