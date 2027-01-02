# R02 | Demonstration guide

These are three independently tested review revisions. This documentation branch has no bundled project source. Open the linked revision for each demo. Use Java 21 and Maven 3.9 or later and run `mvn clean verify` in the relevant project directory. Verification used Temurin 21.0.13 and Maven 3.10.0 on Windows. The [Persian notes](PRESENTATION-FA.md) explain what remains open.

| Review branch | Tested source | JUnit | Remaining acceptance |
|---|---|---:|---|
| feature/alireza-gas-station-complete | [Gas-Station](https://github.com/sadrazolfi912/Projects-Data-structure/tree/15eb023316e2e20697b233a8eec0ebcfc32907fb/Gas-Station) | 44 | Based on merged [#6](https://github.com/sadrazolfi912/Projects-Data-structure/pull/6). Pending #1 sign-off and G06/G08 |
| feature/alireza-h-tree-complete | [H-Tree](https://github.com/sadrazolfi912/Projects-Data-structure/tree/50b64f98ae8d61ed5f2350abd8f6286ec04e6f2c/H-Tree) | 19 | H02/H03 numeric contract and H06 final controls |
| feature/alireza-maze-complete-r02 | [Maze](https://github.com/sadrazolfi912/Projects-Data-structure/tree/8be6907910653ae1f185cb19bc27795bbaa99dea/Maze) | 30 | M04 traced BFS and team UI integration |

## Gas Station

G01/G03/G05/G07/G09. From Gas-Station on Windows run

~~~powershell
java -cp "target/classes;target/test-classes" simulation.StationDemo 1:0:5 2:0:5 3:1:2 4:5:3
~~~

Check [captured output](gas-run.txt). Vehicle 3 waits from t=1 to t=5. Two pumps finish before vehicle 4 arrives at t=5. Allocation preserves FIFO and ascending pump IDs. At t=8 the four vehicles are complete. This uses the test-scope integration driver with real pump, queue and scheduler instances. Joint confirmation of the issue #1 contract and production controls is pending.

## H-Tree

H01/H04/H05/H07. Follow the [launch instructions](https://github.com/sadrazolfi912/Projects-Data-structure/blob/50b64f98ae8d61ed5f2350abd8f6286ec04e6f2c/H-Tree/README.md). Try depth 2 with length 0.125 and depth 4 with length 100. Resize the window. Depth 7 draws 16,383 lines. Try zero, NaN and oversized values. Invalid form input keeps the last drawing. At the geometry adapter zero is an empty drawing. The original controller still requires a positive depth. Confirm this distinction with the team.

[Depth 2](tree-2.png) · [Depth 4](tree-4.png)

## Maze

M08/M09/M11/M13. Run `mvn javafx:run`. Generate 15 rows and 27 columns with seed 42. Pause, step and resume. Select each recording and compare completed paths. DFS visits 73 cells and Dijkstra visits 89. Both paths have 64 edges on this grid. Use Manual Play with board focus and reset. Export JSON and compare against [sample output](maze-42.json) with speed 8. The automated export check used the serializer directly. No native save-dialog interaction is claimed.

[Paused](maze-paused.png) · [DFS](maze-DFS.png) · [Dijkstra](maze-Dijkstra.png)

No product BFS is present in the tested revisions. M09 needs the real M04 solver. M13 still needs that unit-cost comparison. The older test oracle and the trace fixture do not supply a product solver.

## R03 acceptance

The three independent demos and regression checks are reproducible. The final combined revision, instructor requirements, team approval and R04 clean-room run remain open. No task has been marked DONE by this evidence update.
