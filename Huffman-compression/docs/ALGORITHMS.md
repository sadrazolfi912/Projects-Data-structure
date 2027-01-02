# Algorithms

## Core approach

A byte-oriented lossless file compressor with a manual min-heap, archive header and exact decompression.

## Complexity

Tree construction is O(σ log σ), where σ≤256; encoding and decoding are linear in input/payload size.

## Correctness considerations

The implementation should preserve its defining invariants after every public operation. Tests cover edge cases and operation sequences, not only single examples.
