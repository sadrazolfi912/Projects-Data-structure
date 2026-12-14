# Contributing

1. Read the assignment and [TASKS.md](TASKS.md); confirm scope with both teammates.
2. Start from the updated `main` branch. Create a short-lived branch for one task, e.g. `feature/maze-m04-bfs`, `feature/h-tree-h02-recursion`, `feature/gas-g03-queue`.
3. Work only in the relevant project directory. Keep core algorithms independent of UI. Do not introduce root-level shared libraries without agreement.
4. Add tests and complexity analysis alongside implementation. Run project tests and document the exact commands/results.
5. Commit with a scoped message (`feat(maze): implement BFS`, `test(gas-station): cover FIFO order`).
6. Push the branch, open a pull request against `main` and request the other teammate's review. Resolve findings before merging. Do not rewrite shared history or commit credentials, IDE files or build artifacts.

## Definition of done

- Acceptance criteria from the task board satisfied.
- Source and tests committed; relevant README and reports updated.
- No fabricated test results; note any unexecuted tests explicitly.
- Other teammate reviews; merge only after approval and passing applicable checks.
- Mark task done in TASKS.md in the PR and link the PR/issue.

GitHub Issues are optional; mirror the task ID in issue and PR titles. No issues or repository settings are created by this starter.

## Equal participation

Both teammates contribute implementation, tests and documentation to every project. Re-estimate tasks together and rebalance within the affected project if necessary. Keep optional scope balanced too. Coordinate changes to shared contracts and files before editing.
