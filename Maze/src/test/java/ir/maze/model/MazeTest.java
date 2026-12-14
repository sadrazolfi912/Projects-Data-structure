package ir.maze.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MazeTest {
    @Test void validatesWallsBoundsAndDefensiveCopy() {
        boolean[][] grid = {{false,true},{false,false}};
        Maze maze = new Maze(grid,new Position(0,0),new Position(1,1));
        grid[0][0] = true;
        assertEquals(2,maze.rows());
        assertEquals(2,maze.cols());
        assertTrue(maze.isWalkable(new Position(0,0)));
        assertFalse(maze.isWalkable(new Position(0,1)));
        assertFalse(maze.isWalkable(new Position(-1,0)));
    }
    @Test void rejectsInvalidGridsAndEndpoints() {
        assertThrows(IllegalArgumentException.class, () -> new Maze(new boolean[][] {{false},{false,true}},new Position(0,0),new Position(0,0)));
        assertThrows(IllegalArgumentException.class, () -> new Maze(new boolean[][] {{true}},new Position(0,0),new Position(0,0)));
    }
}
