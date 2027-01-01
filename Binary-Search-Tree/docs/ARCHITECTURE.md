# Architecture

## Layering

The data-structure layer owns node links, ordering invariants and traversal algorithms; tests validate public behavior and structure.

## Source layout

- `src/main/model`: domain objects and core representations, when applicable.
- `src/main/datastructure`: manually implemented data structures.
- `src/main/service`: algorithms and application-independent operations.
- `src/main/presentation`: user-interface components, when applicable.
- `src/main/application`: command-line entry points and utilities, when applicable.
- `src/test`: tests grouped by the layer under test.

Only relevant layers are created for each project; empty layers are not required.
