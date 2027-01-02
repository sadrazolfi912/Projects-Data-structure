# Algorithms

## Core approach

A from-scratch SHA-256 implementation following the FIPS 180-4 message schedule and compression rounds.

## Complexity

For n input bytes, processing is O(n) time; fixed working state is O(1), excluding the padded message buffer.

## Correctness considerations

The implementation should preserve its defining invariants after every public operation. Tests cover edge cases and operation sequences, not only single examples.
