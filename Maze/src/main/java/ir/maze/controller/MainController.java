package ir.maze.controller;

import ir.maze.algorithm.*;
import ir.maze.generator.Backtracker;
import ir.maze.service.Recording;
import ir.maze.storage.MazeJson;
import ir.maze.view.*;
import java.nio.file.Files;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.*;
import javafx.scene.layout.Pane;
import javafx.stage.FileChooser;

public final class MainController {
  @FXML private Canvas mazeCanvas, overlay;
  @FXML private Pane board, controls, settings;
  @FXML private TextField rows, cols, seed;
  @FXML private Label statusLabel, notice, details, rate, visited, length, dfsStats, heapStats;
  @FXML private ComboBox<String> recordings;
  @FXML private Slider speed;
  @FXML private Button playButton, pauseButton, stepButton, resetButton, exportButton;

  private record Runs(long seed, Recording dfs, Recording heap) {}
  private Runs runs;
  private Playback playback;
  private Replay replay;
  private TraceLayer trace;

  @FXML private void initialize() {
    recordings.getItems().setAll("DFS", "Dijkstra");
    recordings.getSelectionModel().selectFirst();
    board.widthProperty().addListener(o -> resize());
    board.heightProperty().addListener(o -> resize());
    speed.valueProperty().addListener(o -> updateRate());
    generate();
  }

  private int dimension(TextField field, String name) {
    try {
      int n = Integer.parseInt(field.getText().strip());
      if (n >= 1 && n <= 61) return n;
    } catch (NumberFormatException ignored) {
      // Use the same message for out-of-range values and non-integers.
    }
    throw new IllegalArgumentException(name + " must be an integer from 1 to 61.");
  }

  @FXML private void randomSeed() {
    seed.setText(Long.toString(ThreadLocalRandom.current().nextLong()));
    notice.setText("Press Generate to use this seed.");
  }

  @FXML private void generate() {
    int r, c;
    long s;
    try {
      r = dimension(rows, "Rows");
      c = dimension(cols, "Columns");
      s = Long.parseLong(seed.getText().strip());
    } catch (NumberFormatException invalidSeed) {
      notice.setText("Seed must be a signed 64-bit integer.");
      return;
    } catch (IllegalArgumentException invalidSize) {
      notice.setText(invalidSize.getMessage());
      return;
    }
    if (playback != null) playback.pause();
    busy(true);
    notice.setText("");
    statusLabel.setText("Computing…");
    var task = new Task<Runs>() {
      @Override protected Runs call() {
        var maze = new Backtracker().generate(r, c, s);
        return new Runs(s, Recording.capture(maze, new DfsSolver()),
            Recording.capture(maze, new Dijkstra(p -> 1)));
      }
    };
    task.setOnSucceeded(e -> {
      runs = task.getValue();
      details.setText(r + " × " + c + "    /    Seed " + s);
      dfsStats.setText(summary("DFS", runs.dfs()));
      heapStats.setText(summary("Dijkstra", runs.heap()));
      busy(false);
      select();
    });
    task.setOnFailed(e -> {
      busy(false);
      statusLabel.setText("Generation failed");
      notice.setText("Could not build maze. Try a smaller size.");
    });
    Thread.startVirtualThread(task);
  }

  private void busy(boolean busy) {
    controls.setDisable(busy || runs == null);
    recordings.setDisable(busy || runs == null);
    settings.setDisable(busy);
    exportButton.setDisable(runs == null);
  }

  private static String summary(String name, Recording run) {
    var m = run.measurement();
    return String.format(Locale.ROOT, "%s    %.3f ms%n%d visited   ·   %s", name,
        m.nanos()/1_000_000.0, m.visited(), m.result().found() ? m.edges()+" edges" : "No path");
  }

  @FXML private void select() {
    if (runs == null) return;
    if (playback != null) playback.reset();
    var run = recordings.getSelectionModel().getSelectedIndex() == 0 ? runs.dfs() : runs.heap();
    replay = new Replay(run);
    trace = new TraceLayer(overlay, run.maze());
    playback = new Playback(replay, this::render);
    updateRate();
    resize();
    render();
  }

  private void resize() {
    if (runs == null) return;
    for (var canvas : new Canvas[]{mazeCanvas, overlay}) {
      canvas.setWidth(board.getWidth());
      canvas.setHeight(board.getHeight());
    }
    MazeRenderer.draw(mazeCanvas, runs.dfs().maze());
    trace.draw(replay);
  }

  private void updateRate() {
    if (playback != null) playback.speed(speed.getValue());
    rate.setText(String.format(Locale.ROOT, "%.2f×", speed.getValue()));
  }

  private String phase() {
    if (replay.phase() == null) return "Starting";
    return switch (replay.phase()) {
      case VISIT, FRONTIER -> "Exploring";
      case BACKTRACK -> "Backtracking";
      case TRANSIT -> "Moving to next cell";
      case RETURN -> "Returning to start";
      case PATH -> "Tracing solution";
    };
  }

  private void render() {
    trace.draw(replay);
    statusLabel.setText(switch (replay.state()) {
      case READY -> "Ready";
      case PLAYING -> phase();
      case PAUSED -> "Paused  /  " + phase();
      case SOLVED -> "Solved";
      case UNREACHABLE -> "No path";
    });
    visited.setText("Visited  " + replay.visited().size());
    length.setText("Path  " + (replay.path().isEmpty() ? "—" : replay.path().size()-1));
    boolean playing = replay.state() == Replay.State.PLAYING;
    playButton.setText(replay.state() == Replay.State.PAUSED ? "Resume" : "Play");
    playButton.setDisable(playing || replay.finished());
    pauseButton.setDisable(!playing);
    stepButton.setDisable(playing || replay.finished());
    resetButton.setDisable(replay.state() == Replay.State.READY);
  }

  @FXML private void export() {
    playback.pause();
    var chooser = new FileChooser();
    chooser.setTitle("Export current maze");
    chooser.setInitialFileName("maze-" + runs.seed() + ".json");
    chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON", "*.json"));
    var file = chooser.showSaveDialog(board.getScene().getWindow());
    if (file == null) return;
    var current = runs;
    double multiplier = speed.getValue();
    var task = new Task<Void>() {
      @Override protected Void call() throws Exception {
        Files.writeString(file.toPath(), MazeJson.export(current.dfs().maze(), current.seed(), multiplier));
        return null;
      }
    };
    busy(true);
    task.setOnSucceeded(e -> {
      busy(false);
      notice.setText("Saved maze with seed " + current.seed());
    });
    task.setOnFailed(e -> {
      busy(false);
      notice.setText("Could not save JSON. Choose a writable file.");
    });
    Thread.startVirtualThread(task);
  }

  @FXML private void play() { playback.play(); }
  @FXML private void pause() { playback.pause(); }
  @FXML private void step() { playback.step(); }
  @FXML private void reset() { playback.reset(); }
}
