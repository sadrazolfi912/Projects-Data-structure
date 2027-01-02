package ir.maze;

import ir.maze.generator.Backtracker;
import ir.maze.model.*;
import ir.maze.storage.MazeJson;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ContractTest {
  @Test void invalidDimensionsAndExportSettings() {
    var generator = new Backtracker();
    for (int n : new int[]{-1, 0}) {
      assertThrows(IllegalArgumentException.class, () -> generator.generate(n,2,1));
      assertThrows(IllegalArgumentException.class, () -> generator.generate(2,n,1));
    }
    var m = generator.generate(1,1,1);
    for (double rate : new double[]{0, -1, 0.1, 9, Double.POSITIVE_INFINITY, Double.NaN})
      assertThrows(IllegalArgumentException.class, () -> MazeJson.export(m, 1, rate));
    assertTrue(MazeJson.export(m, Long.MIN_VALUE, .25).contains("\"seed\":\"-9223372036854775808\""));
  }
}
