
package ir.maze.game;

import ir.maze.model.Maze;
import ir.maze.model.Position;
import java.util.Objects;

// Manage player movement and game state.
public final class MazeGame {

    // Define the four movement directions.
    public enum Direction {
        UP(-1, 0),
        DOWN(1, 0),
        LEFT(0, -1),
        RIGHT(0, 1);

        private final int rowChange;
        private final int colChange;

        Direction(int rowChange, int colChange) {
            this.rowChange = rowChange;
            this.colChange = colChange;
        }
    }

    private final Maze maze;
    private Position player;

    public MazeGame(Maze maze) {
        this.maze = Objects.requireNonNull(maze, "maze");
        this.player = maze.start();
    }

    // Move the player only when the target cell is walkable.
    public boolean move(Direction direction) {
        Objects.requireNonNull(direction, "direction");

        Position next = new Position(
            player.row() + direction.rowChange,
            player.col() + direction.colChange
        );

        if (!maze.isWalkable(next)) {
            return false;
        }

        player = next;
        return true;
    }

    // Return the current player position.
    public Position position() {
        return player;
    }

    // Check whether the player reached the goal.
    public boolean hasWon() {
        return player.equals(maze.goal());
    }

    // Return the player to the start position.
    public void reset() {
        player = maze.start();
    }
}
