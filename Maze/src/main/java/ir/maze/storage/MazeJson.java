package ir.maze.storage;

import ir.maze.model.*;
import java.util.*;

public final class MazeJson {
  private static String pair(Position p) {
    return "[" + p.row() + "," + p.col() + "]";
  }

  public static String export(Maze m, long seed, double speed) {
    if (!Double.isFinite(speed) || speed <= 0) throw new IllegalArgumentException();
    var rows = new StringJoiner(",", "[", "]");
    for (int y = 0; y < m.rows(); y++) {
      var line = new StringBuilder("\"");
      for (int x = 0; x < m.cols(); x++) line.append(m.isWalkable(new Position(y, x)) ? '0' : '1');
      rows.add(line.append('"').toString());
    }
    return "{\"version\":1,\"walls\":"
        + rows
        + ",\"start\":"
        + pair(m.start())
        + ",\"goal\":"
        + pair(m.goal())
        + ",\"seed\":\""
        + seed
        + "\",\"speed\":"
        + speed
        + "}";
  }
}
