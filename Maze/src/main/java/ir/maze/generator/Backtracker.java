package ir.maze.generator;

import ir.maze.datastructure.LinkedStack;
import ir.maze.model.*;
import java.util.*;

public final class Backtracker implements MazeGenerator {
  public Maze generate(int rows, int cols, long seed) {
    if (rows < 1 || cols < 1) throw new IllegalArgumentException();
    var walls = new boolean[rows][cols];
    for (var row : walls) Arrays.fill(row, true);
    var random = new Random(seed);
    var stack = new LinkedStack<Position>();
    var start = new Position(0, 0);
    walls[0][0] = false;
    stack.push(start);
    while (!stack.isEmpty()) {
      var p = stack.peek();
      int r = p.row(), c = p.col();
      var options = new ArrayList<Position>();
      for (var n :
          List.of(
              new Position(r - 2, c),
              new Position(r + 2, c),
              new Position(r, c - 2),
              new Position(r, c + 2))) {
        if (n.row() >= 0
            && n.row() < rows
            && n.col() >= 0
            && n.col() < cols
            && walls[n.row()][n.col()]) options.add(n);
      }
      if (options.isEmpty()) {
        stack.pop();
        continue;
      }
      var n = options.get(random.nextInt(options.size()));
      walls[(r + n.row()) / 2][(c + n.col()) / 2] = false;
      walls[n.row()][n.col()] = false;
      stack.push(n);
    }
    int y = rows - 1, x = cols - 1;
    walls[y - y % 2][x] = false;
    walls[y][x] = false;
    return new Maze(walls, start, new Position(y, x));
  }
}
