# Architecture

## Layering

Data structures contain the manual stack; the service evaluates expressions and records snapshots; presentation renders the trace.

## Source layout

- `src/main/model`: domain objects and core representations, when applicable.
- `src/main/datastructure`: manually implemented data structures.
- `src/main/service`: algorithms and application-independent operations.
- `src/main/presentation`: user-interface components, when applicable.
- `src/main/application`: command-line entry points and utilities, when applicable.
- `src/test`: tests grouped by the layer under test.

Only relevant layers are created for each project; empty layers are not required.
