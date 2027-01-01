# P06 — Persistent B+ Tree

Java 21 B+ tree with configurable maximum fan-out, internal separator keys, sorted key/value leaves, and linked leaves for range scans. It supports insert/update, point search, range search, deletion with **local borrowing and merging** at both leaf and internal levels, and persistent file storage. Reopening a file reconstructs the tree; writes use a temporary file and atomic replacement when supported.

- `mvn test` — run the JUnit 5 tests.
- `new BPlusTree(4, Path.of("records.bpt"))` — open/create a persistent tree.
- `isValid()` — check ordering, occupancy, parent links, separator keys, equal leaf depth, and record count.

Deletion no longer rebuilds the complete tree. The on-disk format is an educational record format and rewrites all records after each mutation.

## Project structure

```text
project/
├── docs/                 # requirements, architecture, algorithms and report
├── examples/             # optional input examples
├── screenshots/          # UI or output captures
├── scripts/              # helper scripts
├── src/
│   ├── main/              # model / datastructure / service / presentation / application
│   └── test/              # JUnit tests grouped by responsibility
├── pom.xml
└── README.md
```

## Build

```bash
mvn test
```

See `docs/` for the requirements, architecture, data structures, algorithms, API contract, complexity analysis and full technical report.
