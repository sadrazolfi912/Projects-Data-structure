package ir.maze;

import ir.maze.generator.Backtracker;
import ir.maze.service.Recording;
import ir.maze.storage.MazeJson;
import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class ImportTest {
  private final String valid = """
      {"version":1,"walls":["010"],"start":[0,0],"goal":[0,2],"seed":"42","speed":1}
      """;

  @Test void preservesTopologyRegardlessOfSeed() throws IOException {
    var saved = MazeJson.parse(valid);
    assertFalse(Recording.capture(saved.maze()).measurement().result().found());
    for (long seed : new long[]{Long.MIN_VALUE,42,Long.MAX_VALUE}) {
      var text = MazeJson.export(new Backtracker().generate(61,61,seed), seed, 8);
      var decoded = MazeJson.parse(text);
      assertEquals(text, MazeJson.export(decoded.maze(), decoded.seed(), decoded.speed()));
    }
  }

  @Test void rejectsBadSchemaTopologyAndSettings() {
    for (String bad : List.of("", "null", "{", valid + "{}", valid.replace("010","00x"),
        valid.replace("010","010\",\"0"), valid.replace("010","110"), valid.replace("0,2","0,3"),
        valid.replace("0,0","0.1,0"), valid.replace("42","x"), valid.replace("42","9223372036854775808"),
        valid.replace(":1",":2"), valid.replace("1}","0}"), valid.replace("1}","9}"),
        valid.replace("1}","1,\"speed\":2}"), valid.replace("010","0".repeat(62)))) {
      try {
        MazeJson.parse(bad);
        fail(bad);
      } catch (IOException | IllegalArgumentException expected) {
        assertNotNull(expected.getMessage());
      }
    }
  }

  @Test void publishingProtectsExistingData(@TempDir Path dir) throws IOException {
    Path file = dir.resolve("maze.json");
    MazeJson.save(file, valid, false);
    assertThrows(FileAlreadyExistsException.class, () -> MazeJson.save(file, "bad", false));
    assertEquals(valid, Files.readString(file));
    MazeJson.save(file, valid.replace("42", "73"), true);
    assertEquals(73, MazeJson.load(file).seed());
    assertThrows(IOException.class, () -> MazeJson.save(dir, valid, true));
    try (var files = Files.list(dir)) {
      assertEquals(List.of(file), files.toList());
    }
  }

  @Test void boundedDirectParsing() {
    assertThrows(IllegalArgumentException.class, () -> MazeJson.parse(valid + " ".repeat(65536)));
  }

  @Test void boundedFileRead(@TempDir Path dir) throws IOException {
    var file = dir.resolve("maze.json");
    Files.writeString(file, valid);
    assertEquals(42, MazeJson.load(file).seed());
    Files.writeString(file, valid + " ".repeat(65536));
    assertThrows(IllegalArgumentException.class, () -> MazeJson.load(file));
  }
}
