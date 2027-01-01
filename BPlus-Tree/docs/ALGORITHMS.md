# Algorithms

## Core approach

A B+ tree supporting ordered key/value records, range queries, deletion rebalancing and file persistence.

## Complexity

Search and insertion traverse logarithmic tree height; range scans are O(log n + k).

## Correctness considerations

The implementation should preserve its defining invariants after every public operation. Tests cover edge cases and operation sequences, not only single examples.
