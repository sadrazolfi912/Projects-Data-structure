# Algorithms

## Core approach

A bounded directed-graph crawler that collects same-language Wikipedia article links and compares iterative DFS and BFS discovery.

## Complexity

Graph traversal is O(V+E); crawling is bounded by configured node, depth and link limits.

## Correctness considerations

The implementation should preserve its defining invariants after every public operation. Tests cover edge cases and operation sequences, not only single examples.
