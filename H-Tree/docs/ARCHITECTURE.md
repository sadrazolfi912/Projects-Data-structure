# H-Tree Architecture

## Technology

- Java 21
- Maven
- JavaFX
- JUnit 5

## Packages

- algorithm: Recursive H-Tree generation and shape data.
- model: Input validation.
- generator: Generation controller.
- renderer: Graphical rendering.
- application: Application interface.

## Main Components

- HTreeGenerator generates shapes recursively.
- HShape stores shape information.
- InputValidator validates depth and length.
- HTreeController sends generated shapes to a renderer.

## Separation of Responsibilities

The algorithm is independent of JavaFX.
The renderer receives generated shapes through the controller.