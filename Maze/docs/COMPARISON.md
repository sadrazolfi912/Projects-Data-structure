> سند تاریخی پیش از R03. برای دامنه و کد فعلی [تصمیم](REQUIREMENTS.md) و [گزارش فنی](PROJECT_REPORT_FA.md) را بخوانید.

# Comparison and playback contract

Comparison.capture shares one immutable Maze between DFS, optional traced BFS and unit-entry-cost Dijkstra. Recording.capture measures solve plus event collection with System.nanoTime. Validation, presentation-only return steps, animation, rendering and generation are outside that duration. Warm-up and solver order affect individual timings.

Measure expansions by unique VISIT events, length by path vertices minus one, and failure by an empty path (internal −1). DFS returns count BACKTRACK events. Offers count emitted FRONTIER events, excluding the initial insertion. They describe different operations. Identical endpoints yield zero edges. DFS need not be shortest. Compare unweighted BFS length with Dijkstra only for unit entry costs. Weighted costs exclude the start.

For M04 supply a TracedSolver through MainController(Optional.of(provider)) in the FXMLLoader controller factory. Emit one VISIT per expanded vertex, then its discovered FRONTIER children immediately, including adjacent ones. Expand parents first, finish at the goal and return the complete path and expansion order. Replay follows parent links for jumps. Search events cannot contain presentation steps. Without an injected solver no BFS recording, option or statistic is created.

ComparisonTest exercises this interface with a trace fixture. WeightedTest.bfsReference is an independent test oracle. Both are separate from product acceptance. When M04 lands, test the real provider with disconnected, cyclic, single-cell and seeded grids, compare unit-cost lengths, then run playback and verify reported visits and goal.
