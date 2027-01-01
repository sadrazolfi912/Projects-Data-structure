# P09 Technical Report — Huffman Coding

1. **Goal:** Losslessly compress and extract arbitrary binary files and measure archive size.
2. **Data structures:** Frequency table of 256 byte values, Huffman binary tree and manually implemented min-heap.
3. **Algorithm:** Count byte frequencies; repeatedly merge two minimum-frequency nodes; generate prefix-free codes; pack code bits into bytes. Header stores original length, padding and frequencies. Decompression rebuilds the tree and decodes exactly the original byte count.
4. **Complexity:** Tree construction O(σ log σ), code generation O(σ), encoding/decoding O(n·maxCodeLength), with σ≤256. Frequency/header memory O(σ); payload O(n) in current implementation.
5. **Input/output:** Any file path; custom `.huf` archive; decompressed output is byte-identical. Savings = (1 - compressed/original) × 100% (zero for empty input).
6. **Tests:** Empty file, single-symbol file, text, repeated text, all 256 byte values, compression-size accounting, and exact round-trip checks. `CompressionBenchmark` reports at least four supplied files in a comparison table.
7. **Compression-ratio experiment:** Measured with the included `CompressionBenchmark` and sample files (archive includes header bytes).

| Sample file | Original bytes | Archive bytes | Archive/original | Savings |
|---|---:|---:|---:|---:|
| repeated-text.txt | 9,120 | 6,939 | 76.09% | 23.91% |
| source-code.java | 6,440 | 5,556 | 86.27% | 13.73% |
| random-bytes.bin | 4,096 | 6,153 | 150.22% | -50.22% |
| small-text.txt | 24 | 2,077 | 8,654.17% | -8,554.17% |

The negative savings for random and tiny inputs demonstrate the fixed-header overhead. **Visual output:** `Stats` and `CompressionBenchmark` provide the values for this table.
8. **Limitations:** The simple archive header stores all 256 frequencies and can make small/random files larger. The implementation reads complete files into memory and is intended for coursework-sized inputs.


## Implementation notes

See the source packages and the focused design documents in this `docs/` directory.
