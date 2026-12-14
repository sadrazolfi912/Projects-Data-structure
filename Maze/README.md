# Maze

A Java 21 / JavaFX 21 university project for learning data structures and maze pathfinding. The starter contains a minimal interactive-independent grid preview and a pure Java model; solvers, generators, player movement and statistics are not implemented yet.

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
- `src/test/java/ir/maze`: JUnit tests, initially model-only.
- `docs`: requirements, algorithm contracts, architecture and report templates.
- `examples`: input examples; no parser yet.
- `scripts`: local launch/build helpers.

## Development scope

Planned: custom stack/queue, DFS, BFS, generation, manual movement and algorithm visualization. Dijkstra, A*, JSON persistence, 3D and multiplayer are optional unless required by the instructor. See [task board](../TASKS.md) for ownership and acceptance.

## Current limitations

The fixed preview grid is not a playable game; no path search or animation exists. Actual GUI execution and Maven tests must be confirmed by teammates. See [architecture](docs/ARCHITECTURE.md) and [requirements](docs/REQUIREMENTS.md).

## Equal team contribution

- Alireza: model, custom stack, DFS, generator, animation and statistics.
- Sadra: JavaFX setup, custom queue, BFS, renderer, player movement and UI integration.
- Both: tests, bug fixes, documentation and review. Optional extensions are equally divided.

See [TASKS.md](../TASKS.md) for individual acceptance criteria and dependencies.
