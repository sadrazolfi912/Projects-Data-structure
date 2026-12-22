package ir.maze.controller;

import ir.maze.algorithm.*;
import ir.maze.generator.Backtracker;
import ir.maze.model.*;
import ir.maze.service.Comparison;
import ir.maze.view.*;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.*;
import javafx.scene.paint.Color;

public final class MainController {
  @FXML private Canvas mazeCanvas;
  @FXML private Label statusLabel;
  @FXML private Slider speed;
  private Playback playback;

  @FXML
  private void initialize() {
    var maze = new Backtracker().generate(15, 27, 42);
    show(maze, Comparison.measure(maze, new DfsSolver()), null);
    speed.valueProperty().addListener((o, a, b) -> playback.speed(b.doubleValue()));
  }

  public void show(Maze maze, Comparison.Measurement selected, Comparison both) {
    if (playback != null) playback.reset();
    Runnable clear = () -> MazeRenderer.draw(mazeCanvas, maze);
    clear.run();
    statusLabel.setText(both == null ? "DFS " + selected.summary() : both.summary());
    playback =
        new Playback(
            selected.result(),
            step -> {
              var p = step.cell();
              if (p.equals(maze.start()) || p.equals(maze.goal())) return;
              var gc = mazeCanvas.getGraphicsContext2D();
              double size =
                  Math.min(
                      mazeCanvas.getWidth() / maze.cols(), mazeCanvas.getHeight() / maze.rows());
              gc.setFill(step.kind() == Step.Kind.PATH ? Color.DEEPSKYBLUE : Color.LIGHTSTEELBLUE);
              gc.fillRect(
                  (mazeCanvas.getWidth() - maze.cols() * size) / 2 + p.col() * size + 1,
                  (mazeCanvas.getHeight() - maze.rows() * size) / 2 + p.row() * size + 1,
                  size - 2,
                  size - 2);
            },
            clear);
    playback.speed(speed.getValue());
  }

  @FXML
  private void play() {
    playback.play();
  }

  @FXML
  private void pause() {
    playback.pause();
  }

  @FXML
  private void reset() {
    playback.reset();
  }
}
