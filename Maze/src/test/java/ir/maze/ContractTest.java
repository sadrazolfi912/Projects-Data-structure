package ir.maze;

import ir.maze.algorithm.*;
import ir.maze.datastructure.MinHeap;
import ir.maze.generator.Backtracker;
import ir.maze.model.*;
import ir.maze.storage.MazeJson;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ContractTest {
  @Test void heapHandlesDuplicatesReuseAndEmpty() {
    var heap = new MinHeap<Integer>();
    var data = new Random(17).ints(4000, -50, 51).sorted().boxed().toList();
    data.reversed().forEach(heap::add);
    for (int item : data) assertEquals(item, heap.removeMin());
    assertTrue(heap.isEmpty());
    assertThrows(NoSuchElementException.class, heap::removeMin);
    heap.add(-10);
    assertEquals(-10, heap.removeMin());
  }

  @Test void weightedPathCostsUseLongAndStartIsFree() {
    var m = new Maze(new boolean[2][4], new Position(0,0), new Position(0,3));
    var r = new Dijkstra(p -> p.row()==1 ? 0 : Integer.MAX_VALUE).solve(m);
    assertEquals(List.of(m.start(), new Position(1,0), new Position(1,1),
        new Position(1,2), new Position(1,3), m.goal()), r.path());
    assertEquals(4, new Dijkstra(p -> Integer.MAX_VALUE).solve(m).path().size());
  }

  @Test void invalidDimensionsAndExportSettings() {
    var generator = new Backtracker();
    for (int n : new int[]{-1, 0}) {
      assertThrows(IllegalArgumentException.class, () -> generator.generate(n,2,1));
      assertThrows(IllegalArgumentException.class, () -> generator.generate(2,n,1));
    }
    var m = generator.generate(1,1,1);
    for (double rate : new double[]{0, -1, Double.POSITIVE_INFINITY, Double.NaN})
      assertThrows(IllegalArgumentException.class, () -> MazeJson.export(m, 1, rate));
    assertTrue(MazeJson.export(m, Long.MIN_VALUE, .25).contains("\"seed\":\"-9223372036854775808\""));
  }
}
