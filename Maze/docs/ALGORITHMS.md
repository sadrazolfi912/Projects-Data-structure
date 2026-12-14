# Solver contracts

- Positions use zero-based row/column coordinates. Four orthogonal neighbors only; no wall crossing.
- `MazeSolver.solve` returns a `SolverResult` with start and goal included on success; empty path on failure. Start=goal returns one position. `visitOrder` records first expansion order. Define tie-breaking consistently (e.g. up, right, down, left).
- DFS uses a custom stack; BFS uses a custom FIFO queue. BFS returns shortest path by edge count in an unweighted grid.
- Generator uses a fixed seed for deterministic tests; document handling of dimensions and connectivity.
- Weighted algorithms require explicit nonnegative costs and a suitable heuristic; do not pretend the unweighted model already supports weights.

Implementation and evidence: TODO (M02–M07).
