
package ir.maze.game;

import ir.maze.model.Maze;
import ir.maze.model.Position;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MazeGameTest {

    // Create a small maze for movement tests.
    private Maze createMaze() {
        boolean[][] walls = {
            {false, true,  false},
            {false, false, false},
            {false, true,  false}
        };

        return new Maze(
            walls,
            new Position(0, 0),
            new Position(2, 2)
        );
    }

    // Check that the player starts at the start cell.
    @Test
    void playerStartsAtStartPosition() {
        MazeGame game = new MazeGame(createMaze());

        assertEquals(new Position(0, 0), game.position());
        assertFalse(game.hasWon());
    }

    // Check that the player can move to a walkable cell.
    @Test
    void playerCanMoveToWalkableCell() {
        MazeGame game = new MazeGame(createMaze());

        assertTrue(game.move(MazeGame.Direction.DOWN));
        assertEquals(new Position(1, 0), game.position());
    }

    // Check that walls and maze boundaries block movement.
    @Test
    void playerCannotMoveIntoWallOrOutsideMaze() {
        MazeGame game = new MazeGame(createMaze());

        assertFalse(game.move(MazeGame.Direction.UP));
        assertFalse(game.move(MazeGame.Direction.RIGHT));

        assertEquals(new Position(0, 0), game.position());
    }

    // Check that reaching the goal wins the game.
@Test
void reachingGoalWinsTheGame() {
    MazeGame game = new MazeGame(createMaze());

    game.move(MazeGame.Direction.DOWN);
    game.move(MazeGame.Direction.RIGHT);
    game.move(MazeGame.Direction.RIGHT);
    game.move(MazeGame.Direction.DOWN);

    assertEquals(new Position(2, 2), game.position());
    assertTrue(game.hasWon());
}
    // Check that reset returns the player to the start.
    @Test
    void resetReturnsPlayerToStart() {
        MazeGame game = new MazeGame(createMaze());

        game.move(MazeGame.Direction.DOWN);
        game.reset();

        assertEquals(new Position(0, 0), game.position());
        assertFalse(game.hasWon());
    }
}
