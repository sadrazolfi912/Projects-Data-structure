# H-Tree R05

Java 21, Maven, JavaFX 21.0.13 and JUnit 5.12.2.

* The R03 Drawing, HTreeController and object-list HTreeGenerator API remain available. The list adapter uses the same recursive visitor as the larger R05 viewer. Geometry validates finite, distinct endpoints and supplies child centers.
* Parameters validates the interactive range. Fractal packs double center pairs into arrays indexed by generation. Counts are verified against the recurrence before publishing. The generator runs on a cancellable worker.
* Camera maps world coordinates to the Cartesian viewport. Plot applies that transform to the grid, labels, points and strokes. Picture uses Java2D for a background frame. TreeCanvas.present publishes completed pixels in a JavaFX ImageView. The minimap uses up to four levels with full-model bounds. Legacy downward-Y Viewport and TreeCanvas.display remain available.
* HTreeApp owns the state and a single AnimationTimer. Dashboard, WindowFrame, Icons and the three CSS files provide the controls, themes and original vector artwork. Each new job supersedes stale generation or preview jobs. Closing the window stops the timer and shuts down the worker pool.
* Export takes an immutable scene snapshot. It uses the same Plot with full detail and either Picture or SvgRenderer.write with a streaming VectorInk. The file is completed in a temporary sibling before moving to the selected destination.

See [the reproducible desktop test](R05.md).
