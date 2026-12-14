package ir.maze.controller;

import ir.maze.model.Maze;
import ir.maze.model.Position;
import ir.maze.view.MazeRenderer;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Label;

public final class MainController {
    @FXML private Canvas mazeCanvas;
    @FXML private Label statusLabel;

    @FXML private void initialize() { showPreview(); }

    @FXML private void showPreview() {
        boolean W = true, O = false;
        var maze = new Maze(new boolean[][] {
            {O,O,W,O,O,O,O}, {W,O,W,O,W,W,O}, {O,O,O,O,O,W,O},
            {O,W,W,W,O,W,O}, {O,O,O,W,O,O,O}
        }, new Position(0,0), new Position(4,6));
        MazeRenderer.draw(mazeCanvas, maze);
        statusLabel.setText("Starter preview only — solvers and movement are TODO.");
    }
}
