package ir.maze.algorithm;

import ir.maze.model.Position;
import java.util.List;

/** Empty path means no solution. A found path includes both endpoints. */
public record SolverResult(List<Position> path, List<Position> visitOrder) {
    public SolverResult {
        path = List.copyOf(path);
        visitOrder = List.copyOf(visitOrder);
    }
    public boolean found() { return !path.isEmpty(); }
}
