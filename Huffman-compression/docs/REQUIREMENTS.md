# Requirements

## Objective

A byte-oriented lossless file compressor with a manual min-heap, archive header and exact decompression.

## Functional requirements

- Provide a clear public API for the core data-structure or algorithm.
- Validate invalid arguments and report errors consistently.
- Keep the implementation deterministic where practical.
- Include focused unit tests for normal, boundary and invalid cases.
- Keep the implementation independent of the other mini-projects.

## Implementation scope

Main implementation classes: `MinHeap, HuffmanCodec, CompressionBenchmark`.

## Build requirements

- Java 21
- Maven
- JUnit 5 for automated tests
