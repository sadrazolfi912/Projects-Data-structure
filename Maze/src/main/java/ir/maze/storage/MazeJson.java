package ir.maze.storage;

import ir.maze.model.*;
import java.util.*;
import java.io.IOException;
import java.nio.file.*;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.core.JsonParser;

public final class MazeJson {
  private static String pair(Position p) {
    return "[" + p.row() + "," + p.col() + "]";
  }

  public static String export(Maze m, long seed, double speed) {
    if (m.rows() > 61 || m.cols() > 61 || !(speed >= 0.25 && speed <= 8))
      throw new IllegalArgumentException("Outside supported maze dimensions or playback speed");
    var rows = new StringJoiner(",", "[", "]");
    for (int y = 0; y < m.rows(); y++) {
      var line = new StringBuilder("\"");
      for (int x = 0; x < m.cols(); x++) line.append(m.isWalkable(new Position(y, x)) ? '0' : '1');
      rows.add(line.append('"').toString());
    }
    return "{\"version\":1,\"walls\":"
        + rows
        + ",\"start\":"
        + pair(m.start())
        + ",\"goal\":"
        + pair(m.goal())
        + ",\"seed\":\""
        + seed
        + "\",\"speed\":"
        + speed
        + "}";
  }

  public record Saved(Maze maze, long seed, double speed) {}

  private static final ObjectMapper JSON = new ObjectMapper()
      .enable(JsonParser.Feature.STRICT_DUPLICATE_DETECTION)
      .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);

  /** Publish only complete JSON. Never truncate a previously saved maze on write failure. */
  public static void save(Path path, String data, boolean replace) throws IOException {
    Path target = path.toAbsolutePath();
    if (Files.exists(target, LinkOption.NOFOLLOW_LINKS)
        && (!replace || !Files.isRegularFile(target, LinkOption.NOFOLLOW_LINKS)))
      throw new FileAlreadyExistsException(target.toString());
    Path temp = Files.createTempFile(target.getParent(), ".maze-", ".tmp");
    try {
      Files.writeString(temp, data);
      if (Thread.currentThread().isInterrupted()) throw new java.io.InterruptedIOException();
      if (replace) Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
      else Files.move(temp, target);
    } finally {
      Files.deleteIfExists(temp);
    }
  }

  public static Saved load(Path file) throws IOException {
    try (var stream = Files.newInputStream(file)) {
      byte[] data = stream.readNBytes(65537);
      if (data.length > 65536) throw new IllegalArgumentException("File exceeds 64 KiB");
      return parse(new String(data, java.nio.charset.StandardCharsets.UTF_8));
    }
  }

  public static Saved parse(String text) throws IOException {
    if (text == null || text.length() > 65536 || text.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 65536)
      throw new IllegalArgumentException("Expected up to 64 KiB of JSON");
    JsonNode root = JSON.readTree(text);
    if (root == null || !root.isObject() || root.size() != 6
        || !root.path("version").isInt() || root.path("version").intValue() != 1
        || !root.path("seed").isTextual() || !root.path("speed").isNumber())
      throw new IllegalArgumentException("Expected version 1 maze settings");
    long seed = Long.parseLong(root.get("seed").textValue());
    double speed = root.get("speed").doubleValue();
    if (!(speed >= 0.25 && speed <= 8)) throw new IllegalArgumentException("Speed out of range");
    var rows = root.path("walls");
    if (!rows.isArray() || rows.isEmpty() || rows.size() > 61)
      throw new IllegalArgumentException("Invalid rows");
    boolean[][] walls = new boolean[rows.size()][];
    for (int i = 0; i < walls.length; i++) {
      var line = rows.get(i).textValue();
      if (line == null || !line.matches("[01]{1,61}"))
        throw new IllegalArgumentException("Invalid walls");
      walls[i] = new boolean[line.length()];
      for (int c = 0; c < line.length(); c++) walls[i][c] = line.charAt(c) == '1';
    }
    return new Saved(new Maze(walls, position(root.path("start")), position(root.path("goal"))), seed, speed);
  }

  private static Position position(JsonNode pair) {
    if (!pair.isArray() || pair.size() != 2 || !pair.get(0).isInt() || !pair.get(1).isInt())
      throw new IllegalArgumentException("Expected [row, column]");
    return new Position(pair.get(0).intValue(), pair.get(1).intValue());
  }
}
