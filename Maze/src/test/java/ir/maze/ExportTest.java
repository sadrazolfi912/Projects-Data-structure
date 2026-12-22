package ir.maze;

import static org.junit.jupiter.api.Assertions.*;

import ir.maze.model.*;
import ir.maze.storage.MazeJson;
import org.junit.jupiter.api.Test;

class ExportTest {
  @Test
  void schema() {
    var m =
        new Maze(
            new boolean[][] {{false, true}, {false, false}},
            new Position(0, 0),
            new Position(1, 1));
    assertEquals(
        "{\"version\":1,\"walls\":[\"01\",\"00\"],\"start\":[0,0],\"goal\":[1,1],\"seed\":\"-9\",\"speed\":1.5}",
        MazeJson.export(m, -9, 1.5));
    assertThrows(IllegalArgumentException.class, () -> MazeJson.export(m, 0, Double.NaN));
  }
}
