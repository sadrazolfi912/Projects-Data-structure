package ir.maze.generator;

import ir.maze.model.Maze;

/** Same parameters and seed should yield the same grid. */
public interface MazeGenerator {
    Maze generate(int rows, int cols, long seed);
}
