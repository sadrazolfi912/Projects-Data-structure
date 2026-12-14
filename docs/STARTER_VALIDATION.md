# Starter validation

- Pure Java model and solver/generator contracts compiled using JDK 21 (`javac --release 21`).
- Core Java smoke check passed (wall validation, bounds, defensive copy, solver result).
- POM and FXML parsed as XML; shell scripts passed `bash -n`; relative Markdown links and task IDs/dependencies checked.
- Maven is not installed in the packaging environment. Maven dependency resolution, JUnit execution, JavaFX compilation/launch and GitHub Actions were **not run**. Verify locally with `mvn verify` and `mvn javafx:run`.
- H-Tree and Gas-Station are placeholders pending scope/stack agreement.
- No repository writes, commits, pushes or issues were created.

## Equal-team revision

- Task IDs and dependencies validated (unique IDs, all prerequisites exist, no cycles).
- Main task counts and points are exactly balanced per project; optional Maze tasks are balanced separately.
- Java source, resources, build files and scripts are unchanged from the previous starter. Previous runtime limitations still apply; no new Maven/JavaFX execution is claimed.
