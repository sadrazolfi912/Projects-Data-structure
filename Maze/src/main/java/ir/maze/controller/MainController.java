package ir.maze.controller;

import javafx.event.EventHandler;
import ir.maze.algorithm.Step;
import ir.maze.game.MazeGame;
import ir.maze.generator.Backtracker;
import ir.maze.service.Recording;
import ir.maze.storage.MazeJson;
import ir.maze.view.*;

import java.nio.file.Files;
import java.util.Locale;
import java.nio.file.Path;
import java.util.concurrent.ThreadLocalRandom;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.*;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.stage.FileChooser;

public final class MainController {

  @FXML private Canvas mazeCanvas, overlay;
  @FXML private Pane board, controls, settings;
  @FXML private TextField rows, cols, seed;
  @FXML private Label statusLabel, notice, details, rate, visited, length, dfsStats;
  @FXML private ComboBox<String> recordings;
  @FXML private Slider speed;
  @FXML private Button playButton, pauseButton, stepButton, resetButton, exportButton;

  private record Runs(long seed, Recording dfs, double speed) {}

  private int moves;
  private Runs runs;
  private Task<?> active;
  private Playback playback;
  private Replay replay;
  private TraceLayer trace;

  // Store the manual game state.
  private MazeGame game;
  private boolean manualMode;

  // Keep one keyboard handler for registration and removal.
  private final EventHandler<KeyEvent> keyHandler = this::handleKeyPress;

  @FXML
  private void initialize() {
    recordings.getItems().setAll("DFS", "Manual Play");
    board.setOnMousePressed(e -> board.requestFocus());
    recordings.getSelectionModel().selectFirst();

    board.widthProperty().addListener(o -> resize());
    board.heightProperty().addListener(o -> resize());
    speed.valueProperty().addListener(o -> updateRate());

    // Listen for keyboard input.
    board.sceneProperty().addListener((observable, oldScene, newScene) -> {
      if (oldScene != null) {
        oldScene.removeEventFilter(KeyEvent.KEY_PRESSED, keyHandler);
      }
      if (newScene != null) {
        newScene.addEventFilter(KeyEvent.KEY_PRESSED, keyHandler);
      }
    });

    generate();
  }

  private int dimension(TextField field, String name) {
    try {
      int n = Integer.parseInt(field.getText().strip());
      if (n >= 1 && n <= 61) return n;
    } catch (NumberFormatException ignored) {
      // Use the same message for invalid dimensions.
    }

    throw new IllegalArgumentException(
        name + " must be an integer from 1 to 61.");
  }

  @FXML
  private void randomSeed() {
    seed.setText(Long.toString(ThreadLocalRandom.current().nextLong()));
    notice.setText("Press Generate to use this seed.");
  }

  @FXML
  private void generate() {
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

    double rate = speed.getValue();
    compute(() -> new Runs(s, Recording.capture(new Backtracker().generate(r, c, s)), rate));
  }

  private void compute(java.util.concurrent.Callable<Runs> operation) {
    if (playback != null) playback.pause();
    busy(true);
    notice.setText("");
    statusLabel.setText("Computing…");
    var task = new Task<Runs>() {
      @Override protected Runs call() throws Exception { return operation.call(); }
    };
    task.setOnSucceeded(e -> {
      if (active != task) return;
      active = null;
      runs = task.getValue();
      var maze = runs.dfs().maze();
      rows.setText(Integer.toString(maze.rows()));
      cols.setText(Integer.toString(maze.cols()));
      seed.setText(Long.toString(runs.seed()));
      speed.setValue(runs.speed());
      updateRate();
      details.setText(maze.rows() + " × " + maze.cols() + "    /    Seed " + runs.seed());
      dfsStats.setText(summary(runs.dfs()));
      busy(false);
      select();
    });
    task.setOnFailed(e -> {
      if (active != task) return;
      active = null;
      busy(false);
      if (runs == null) statusLabel.setText("Unavailable");
      notice.setText("Check the maze file, dimensions and settings.");
    });
    active = task;
    Thread.startVirtualThread(task);
  }

  private void busy(boolean busy) {
    controls.setDisable(busy || runs == null);
    recordings.setDisable(busy || runs == null);
    settings.setDisable(busy);
    board.setDisable(busy);
    exportButton.setDisable(busy || runs == null);

    if (!busy && runs != null) {
      if (manualMode) renderManual();
      else render();
    }
  }

  private static String summary(Recording run) {
    var m = run.measurement();

    return String.format(
        Locale.ROOT,
        "%s    %.3f ms%n%d visited   ·   %s",
        "DFS",
        m.nanos() / 1_000_000.0,
        m.visited(),
        (m.result().found() ? m.edges() + " edges" : "No path")
            + " · " + run.count(Step.Kind.BACKTRACK) + " returns"
    );
  }

  // Select an algorithm or manual game mode.
  @FXML
  private void select() {
    if (runs == null) return;

    if (playback != null) {
      playback.pause();
    }

    notice.setText("");
    String selected = recordings.getSelectionModel().getSelectedItem();

    manualMode = "Manual Play".equals(selected);

    if (manualMode) {
      moves = 0;
      game = new MazeGame(runs.dfs().maze());
      replay = null;
      playback = null;
      trace = new TraceLayer(overlay, runs.dfs().maze());

      updateModeControls();
      resize();
      renderManual();
      board.requestFocus();
      return;
    }

    game = null;

    var run = runs.dfs();

    replay = new Replay(run);
    trace = new TraceLayer(overlay, run.maze());
    playback = new Playback(replay, this::render);

    updateRate();
    updateModeControls();
    resize();
    render();
  }

  // Update the controls for the selected mode.
  private void updateModeControls() {
    if (manualMode) {
      playButton.setDisable(true);
      pauseButton.setDisable(true);
      stepButton.setDisable(true);
      resetButton.setDisable(game == null);
      speed.setDisable(true);
    } else {
      playButton.setDisable(false);
      pauseButton.setDisable(true);
      stepButton.setDisable(false);
      resetButton.setDisable(false);
      speed.setDisable(false);
    }
  }

  private void resize() {
    if (runs == null || trace == null) return;

    for (var canvas : new Canvas[]{mazeCanvas, overlay}) {
      canvas.setWidth(board.getWidth());
      canvas.setHeight(board.getHeight());
    }

    MazeRenderer.draw(mazeCanvas, runs.dfs().maze());

    if (manualMode && game != null) {
      trace.drawPlayer(game.position());
    } else if (replay != null) {
      trace.draw(replay);
    }
  }

  private void updateRate() {
    if (playback != null) {
      playback.speed(speed.getValue());
    }

    rate.setText(String.format(Locale.ROOT, "%.2f×", speed.getValue()));
  }

  private String phase() {
    if (replay.phase() == null) return "Starting";

    return switch (replay.phase()) {
      case VISIT -> "Exploring";
      case BACKTRACK -> "Backtracking";
      case RETURN -> "Returning to start";
      case PATH -> "Tracing solution";
    };
  }

  private void render() {
    if (manualMode || replay == null || trace == null) return;

    trace.draw(replay);

    statusLabel.setText(switch (replay.state()) {
      case READY -> "Ready";
      case PLAYING -> phase();
      case PAUSED -> "Paused  /  " + phase();
      case SOLVED -> "Solved";
      case UNREACHABLE -> "No path";
    });

    visited.setText("Visited  " + replay.visited().size());

    length.setText(
        "Path  " +
        (replay.path().isEmpty() ? "—" : replay.path().size() - 1)
    );

    boolean playing = replay.state() == Replay.State.PLAYING;

    playButton.setText(
        replay.state() == Replay.State.PAUSED ? "Resume" : "Play"
    );

    playButton.setDisable(playing || replay.finished());
    pauseButton.setDisable(!playing);
    stepButton.setDisable(playing || replay.finished());
    resetButton.setDisable(replay.state() == Replay.State.READY);
  }

  // Render the current manual game state.
  private void renderManual() {
    if (!manualMode || game == null || trace == null) return;

    trace.drawPlayer(game.position());

    visited.setText("Manual Play");
    length.setText("Moves  " + moves);

    statusLabel.setText(
        game.hasWon() ? "You won!" : "Manual Play"
    );

    if (game.hasWon()) {
      notice.setText("Congratulations! You reached the goal.");
    }
  }

  // Handle keyboard movement in manual mode.
  private void handleKeyPress(KeyEvent event) {
    if (!manualMode || game == null || game.hasWon()) return;

    if (board.getScene() == null) return;

    var focus = board.getScene().getFocusOwner();

    // Handle movement only when the game board has focus.
    if (focus != board || board.isDisabled()) return;

    MazeGame.Direction direction = switch (event.getCode()) {
      case UP, W -> MazeGame.Direction.UP;
      case DOWN, S -> MazeGame.Direction.DOWN;
      case LEFT, A -> MazeGame.Direction.LEFT;
      case RIGHT, D -> MazeGame.Direction.RIGHT;
      default -> null;
    };

    if (direction == null) return;

    event.consume();

    if (game.move(direction)) {
      moves++;
      notice.setText("");
      renderManual();
    } else {
      notice.setText("You cannot move through walls or outside the maze.");
    }
  }

  private Path chooseFile(boolean saving) {
    if (playback != null) playback.pause();
    var dialog = new TextInputDialog();
    dialog.initOwner(board.getScene().getWindow());
    dialog.setTitle(saving ? "Export JSON" : "Import JSON");
    dialog.setHeaderText("Enter a JSON file path or browse");
    dialog.getEditor().setPrefColumnCount(36);
    dialog.getEditor().setId("filePath");
    var browse = new Button("Browse…");
    browse.setOnAction(e -> {
      var chooser = new FileChooser();
      chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON", "*.json"));
      if (saving) chooser.setInitialFileName("maze-" + runs.seed() + ".json");
      var owner = browse.getScene().getWindow();
      var file = saving ? chooser.showSaveDialog(owner) : chooser.showOpenDialog(owner);
      if (file != null) dialog.getEditor().setText(file.getAbsolutePath());
    });
    dialog.getDialogPane().setGraphic(browse);
    var value = dialog.showAndWait();
    if (value.isEmpty() || value.get().isBlank()) return null;
    try {
      return Path.of(value.get().strip());
    } catch (java.nio.file.InvalidPathException ex) {
      notice.setText("Invalid file path.");
      return null;
    }
  }

  @FXML private void importMaze() {
    var path = chooseFile(false);
    if (path == null) return;
    compute(() -> {
      var data = MazeJson.load(path);
      return new Runs(data.seed(), Recording.capture(data.maze()), data.speed());
    });
  }

  @FXML private void export() {
    var path = chooseFile(true);
    if (path == null) return;
    boolean exists = Files.exists(path);
    if (exists) {
      var alert = new Alert(Alert.AlertType.CONFIRMATION, "Replace " + path + "?");
      alert.initOwner(board.getScene().getWindow());
      if (alert.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
    }
    var current = runs;
    double multiplier = speed.getValue();
    var task = new Task<Void>() {
      @Override protected Void call() throws Exception {
        String data = MazeJson.export(current.dfs().maze(), current.seed(), multiplier);
        MazeJson.save(path, data, exists);
        return null;
      }
    };
    busy(true);

    task.setOnSucceeded(e -> {
      if (active != task) return;
      active = null;
      busy(false);
      notice.setText("Saved maze with seed " + current.seed());
    });

    task.setOnFailed(e -> {
      if (active != task) return;
      active = null;
      busy(false);
      notice.setText("Could not save JSON. Choose a writable file.");
    });

    active = task;
    Thread.startVirtualThread(task);
  }

  public void stop() {
    if (active != null) active.cancel(true);
    active = null;
    if (playback != null) playback.reset();
  }

  @FXML
  private void play() {
    if (!manualMode && playback != null) {
      playback.play();
    }
  }

  @FXML
  private void pause() {
    if (!manualMode && playback != null) {
      playback.pause();
    }
  }

  @FXML
  private void step() {
    if (!manualMode && playback != null) {
      playback.step();
    }
  }

  // Reset the selected mode.
  @FXML
  private void reset() {
    if (manualMode && game != null) {
      game.reset();
      moves = 0;
      notice.setText("");
      renderManual();
      board.requestFocus();
    } else if (playback != null) {
      playback.reset();
    }
  }
}
