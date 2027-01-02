# P09 — Huffman Zip / Unzip

Byte-oriented lossless Huffman compression with a manually implemented binary min-heap. The archive header stores a magic number, original byte count, padding count and 256 byte frequencies; this reconstructs the Huffman tree. Payload bits are packed most-significant-bit first. Empty and one-symbol inputs are supported.

- `mvn test` — run JUnit tests.
- `java -cp target/classes huffman.HuffmanCodec zip input.bin output.huf`
- `java -cp target/classes huffman.HuffmanCodec unzip output.huf restored.bin`
- `java -cp target/classes huffman.CompressionBenchmark file1 file2 file3 file4` — print a compression-ratio table for four or more files.

The fixed frequency header can make small or high-entropy files larger. Compression ratio is archive size / original size × 100%; savings is 100% − ratio.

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
