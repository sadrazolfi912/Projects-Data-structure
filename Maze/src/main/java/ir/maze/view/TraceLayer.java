package ir.maze.view;

import ir.maze.model.*;
import javafx.scene.canvas.Canvas;
import javafx.scene.paint.Color;

/** Transparent playback layer. The base renderer keeps the start and goal visible. */
public final class TraceLayer {
  private static final Color VISITED = Color.web("#4987b8");
  private static final Color FRONTIER = Color.web("#c099ff");
  private static final Color SOLUTION = Color.web("#3ce1d2");
  private static final Color AGENT = Color.web("#ff547b");
  private static final Color INK = Color.web("#0b1324");

  private final Canvas canvas;
  private final Maze maze;
  private double size, x, y;

  public TraceLayer(Canvas canvas, Maze maze) {
    this.canvas = canvas;
    this.maze = maze;
  }

  public void draw(Replay replay) {
    var g = canvas.getGraphicsContext2D();
    double width = canvas.getWidth(), height = canvas.getHeight();
    g.clearRect(0, 0, width, height);
    size = Math.min(width / maze.cols(), height / maze.rows());
    if (size <= 0) return;
    x = (width - maze.cols() * size) / 2;
    y = (height - maze.rows() * size) / 2;
    fill(replay.visited(), VISITED);
    fill(replay.frontier(), FRONTIER);
    fill(replay.path(), SOLUTION);

    if (maze.start().equals(maze.goal())) {
      g.setFill(Color.web("#22c55e"));
      g.fillRect(x + maze.start().col()*size + 1, y + maze.start().row()*size + 1,
          size/2 - 1, size - 2);
    }
    var p = replay.agent();
    double cx = x + (p.col() + .5)*size, cy = y + (p.row() + .5)*size;
    double radius = Math.max(2, Math.min(20, size * .34));
    g.setFill(AGENT);
    g.fillOval(cx-radius, cy-radius, 2*radius, 2*radius);
    g.setStroke(INK);
    g.setLineWidth(Math.min(2, radius/3));
    g.strokeOval(cx-radius, cy-radius, 2*radius, 2*radius);
    g.setFill(Color.WHITE);
    g.fillOval(cx-radius*.37, cy-radius*.37, radius*.74, radius*.74);
  }

  private void fill(Iterable<Position> cells, Color color) {
    var g = canvas.getGraphicsContext2D();
    g.setFill(color);
    for (var p : cells) {
      if (p.equals(maze.start()) || p.equals(maze.goal())) continue;
      g.fillRect(x + p.col()*size + 1, y + p.row()*size + 1, size-2, size-2);
    }
  }
  // Draw the manual player on the overlay.
  public void drawPlayer(Position player) {
    var g = canvas.getGraphicsContext2D();
    double width = canvas.getWidth();
    double height = canvas.getHeight();

    g.clearRect(0, 0, width, height);

    size = Math.min(width / maze.cols(), height / maze.rows());
    if (size <= 0) return;

    x = (width - maze.cols() * size) / 2;
    y = (height - maze.rows() * size) / 2;

    double radius = Math.max(2, Math.min(20, size * .34));
    double cx = x + (player.col() + .5) * size;
    double cy = y + (player.row() + .5) * size;

    g.setFill(AGENT);
    g.fillOval(cx - radius, cy - radius, 2 * radius, 2 * radius);

    g.setStroke(INK);
    g.setLineWidth(Math.min(2, radius / 3));
    g.strokeOval(cx - radius, cy - radius, 2 * radius, 2 * radius);

    g.setFill(Color.WHITE);
    g.fillOval(cx - radius * .37, cy - radius * .37,
        radius * .74, radius * .74);
  }
}
