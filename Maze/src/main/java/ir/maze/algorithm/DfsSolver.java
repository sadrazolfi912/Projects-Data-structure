package ir.maze.algorithm;

import ir.maze.datastructure.LinkedStack;
import ir.maze.model.*;
import java.util.*;

public final class DfsSolver implements TracedSolver {
  public SolverResult solve(Maze maze, java.util.function.Consumer<Step> record) {
    var stack = new LinkedStack<Position>();
    var order = new ArrayList<Position>();
    boolean[][] seen = new boolean[maze.rows()][maze.cols()];
    stack.push(maze.start());
    while (!stack.isEmpty()) {
      var p = stack.peek();
      if (!seen[p.row()][p.col()]) {
        seen[p.row()][p.col()] = true;
        order.add(p);
        record.accept(new Step(Step.Kind.VISIT, p));
        if (p.equals(maze.goal())) {
          var path = new ArrayList<Position>();
          while (!stack.isEmpty()) path.add(stack.pop());
          return new SolverResult(path.reversed(), order);
        }
      }
      var next = maze.neighbors(p).stream().filter(n -> !seen[n.row()][n.col()]).findFirst();
      if (next.isEmpty()) {
        stack.pop();
        if (!stack.isEmpty()) record.accept(new Step(Step.Kind.BACKTRACK, stack.peek()));
      } else stack.push(next.get());
    }
    return new SolverResult(List.of(), order);
  }
}
