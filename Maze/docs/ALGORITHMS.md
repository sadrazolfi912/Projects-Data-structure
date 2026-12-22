# Solver contracts

- Positions use zero-based row/column coordinates. Four orthogonal neighbors only; no wall crossing.
- `MazeSolver.solve` returns a `SolverResult` with start and goal included on success; empty path on failure. Start=goal returns one position. `visitOrder` records first expansion order. Define tie-breaking consistently (e.g. up, right, down, left).
- DFS uses a custom stack; BFS uses a custom FIFO queue. BFS returns shortest path by edge count in an unweighted grid.
- Generator uses a fixed seed for deterministic tests; document handling of dimensions and connectivity.
- Weighted algorithms require explicit nonnegative costs and a suitable heuristic; do not pretend the unweighted model already supports weights.

Implementation and evidence: TODO (M02–M07).

## M11 — ارائه
DFS در ترتیب بالا، راست، پایین و چپ پیش می‌رود. رأس در اولین بازدید علامت می‌خورد. با بن‌بست، پشته یک عضو از دست می‌دهد و در مقصد، معکوس ترتیب خروج از پشته مسیر است. مسیر الزاماً کوتاه‌ترین نیست. برای شبکه R×C با درجه حداکثر چهار، زمان و حافظه بدترین حالت O(RC) است.
Backtracker از خانه صفر با جهش دو خانه‌ای و حذف دیوار بین آن‌ها درخت می‌سازد. در ابعاد زوج از آخرین خانه زوج به راست و سپس پایین تا مقصد می‌رسد. ابعاد مثبت، حتی ۱×۱، مجازند. زمان و حافظه O(RC) است.
Step ابتدا بازدیدها و سپس مسیر را می‌دهد. هر تیک O(1) است. Comparison.run(maze,bfs) فقط solve را زمان‌گیری می‌کند. طول مسیر تعداد یال است و در نبود مسیر مقدار داخلی منفی یک است. برای M10 نتیجه را به show(maze, comparison.dfs(), comparison) یا معادل BFS بدهید. برای ورودی بزرگ محاسبه را در Task پس‌زمینه و show را در نخ JavaFX اجرا کنید.
Optional M15 v1: walls is an array of equal length strings (1 wall, 0 open), coordinates [row,col], seed decimal long string, speed positive finite multiplier. M13 charges destination cell entry, start free. Grid with N cells: heap solver O(N log N), O(N) space, export O(N) time and space.
