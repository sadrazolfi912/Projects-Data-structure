# Maze

A Java 21 / JavaFX 21 university project for learning data structures and maze pathfinding. Generate seeded mazes, play DFS and unit-cost Dijkstra recordings, compare their measurements and export versioned JSON.

## Setup

Install JDK 21 and Apache Maven 3.9.x; put both on PATH and check `java -version` and `mvn -version`. Maven downloads the pinned JavaFX dependencies on the first build (internet required). JavaFX SDK installation is not separately required for Maven execution. The starter uses the classpath, not JPMS. No Maven Wrapper binaries are bundled.

From the repository root:

```powershell
cd Maze
mvn test
mvn javafx:run
```

On Windows you can alternatively run `powershell -ExecutionPolicy Bypass -File scripts/run.ps1`. On Linux/macOS, `bash scripts/run.sh`. A graphical desktop is required for JavaFX. `mvn verify` compiles and tests without launching the GUI. CI is configured for this command.

## Structure

- `src/main/java/ir/maze`: app entry points and domain/UI packages.
- `src/main/resources/ir/maze`: FXML, CSS and assets.
- `src/test/java/ir/maze`: model, search, data structure, export and replay tests.
- `docs`: requirements, algorithm contracts, architecture and report templates.
- `examples`: input examples; no parser yet.
- `scripts`: local launch/build helpers.

## Development scope

The custom stack supports search and generation. Dijkstra uses a custom min-heap. See [architecture](docs/ARCHITECTURE-FA.md), [algorithm notes](docs/ALGORITHMS-FA.md), [user guide](docs/USER-GUIDE-FA.md) and [test evidence](../docs/TEST-EVIDENCE.md).

## Current limitations

The available recordings cover Alireza's scope. Manual Play uses arrow keys or WASD with board focus. Custom queue/BFS, A* and JSON import are still pending. See the [comparison contract](docs/COMPARISON.md). The duration shown includes tracing during search and excludes playback. Generated mazes are connected.

## Equal team contribution

- Alireza: model, custom stack, DFS, generator, animation and statistics.
- Sadra: JavaFX setup, custom queue, BFS, renderer, player movement and UI integration.
- Both: tests, bug fixes, documentation and review. Optional extensions are equally divided.

See [TASKS.md](../TASKS.md) for individual acceptance criteria and dependencies.
