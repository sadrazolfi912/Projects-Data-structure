# H-Tree

A recursive fractal H-Tree project implemented in Java 21.

## Technologies

- Java 21
- Maven
- JavaFX
- JUnit 5

## Project Structure

- `src/main/algorithm`: Recursive H-Tree algorithm.
- `src/main/model`: Project data models.
- `src/main/generator`: Fractal generation.
- `src/main/renderer`: Graphical rendering.
- `src/main/application`: Application entry point.
- `src/test`: Automated tests.
- `docs`: Requirements, architecture and reports.

## Build and Test

Run all tests:

`mvn clean test`

Build the project:

`mvn clean package`

## H05 geometry preview

Use JDK 21 and Maven 3.9+ in H-Tree. After `mvn clean verify`, launch the preview from PowerShell with the JavaFX modules already resolved by Maven on Windows.

~~~powershell
$fx = (Get-ChildItem "$HOME/.m2/repository/org/openjfx" -Recurse -Filter '*21.0.6-win.jar').FullName -join ';'
java --module-path "$fx" --add-modules javafx.controls -cp target/classes application.RendererDemo
~~~

For a custom Maven cache replace the repository path. On other platforms use the corresponding JavaFX 21.0.6 modules. Enter depth 1–7 and a finite positive length, press Draw and resize. Depth 4 yields 85 shapes and 255 segments. Automatic fit preserves proportions, so changing only the length need not change the on-screen footprint. Invalid inputs retain the last drawing. The standalone preview uses HTreeController and leaves final H06 controls to the team.

[Geometry and examples](docs/ALGORITHMS.md) · [Rendering cost](docs/TIME_COMPLEXITY.md) · [Persian report](docs/PROJECT_REPORT_FA.md)

## Tasks

See [TASKS.md](../TASKS.md) for team responsibilities.

## Team Contributions

- Alireza: Geometry calculations and renderer.
- Sadra: Build setup, validation, recursive algorithm and depth controls.
- Both: Testing, documentation and review.
