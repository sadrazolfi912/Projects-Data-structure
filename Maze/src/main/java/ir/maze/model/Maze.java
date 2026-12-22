package ir.maze.model;

import java.util.Objects;

/** Immutable grid; true denotes a wall. Independent of JavaFX. */
public final class Maze {
  private final boolean[][] walls;
  private final Position start;
  private final Position goal;

  public Maze(boolean[][] walls, Position start, Position goal) {
    Objects.requireNonNull(walls, "walls");
    if (walls.length == 0 || walls[0] == null || walls[0].length == 0) {
      throw new IllegalArgumentException("Grid must be nonempty");
    }
    int width = walls[0].length;
    this.walls = new boolean[walls.length][width];
    for (int r = 0; r < walls.length; r++) {
      if (walls[r] == null || walls[r].length != width) {
        throw new IllegalArgumentException("Grid must be rectangular");
      }
      this.walls[r] = walls[r].clone();
    }
    this.start = Objects.requireNonNull(start, "start");
    this.goal = Objects.requireNonNull(goal, "goal");
    if (!isWalkable(start) || !isWalkable(goal)) {
      throw new IllegalArgumentException("Start and goal must be walkable");
    }
  }

  public int rows() {
    return walls.length;
  }

  public int cols() {
    return walls[0].length;
  }

  public Position start() {
    return start;
  }

  public Position goal() {
    return goal;
  }

  public boolean contains(Position p) {
    return p != null && p.row() >= 0 && p.row() < rows() && p.col() >= 0 && p.col() < cols();
  }

  public boolean isWalkable(Position p) {
    return contains(p) && !walls[p.row()][p.col()];
  }

  public java.util.List<Position> neighbors(Position p) {
    if (!isWalkable(p)) return java.util.List.of();
    int r = p.row(), c = p.col();
    return java.util.stream.Stream.of(
            new Position(r - 1, c),
            new Position(r, c + 1),
            new Position(r + 1, c),
            new Position(r, c - 1))
        .filter(this::isWalkable)
        .toList();
  }
}
