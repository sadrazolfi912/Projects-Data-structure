# P06 Technical Report — B+ Tree

1. **Goal:** Maintain sorted key/value records with point and range queries and persistent storage.
2. **Data structures:** Multiway internal nodes, sorted leaf arrays, and a linked leaf chain. Degree m controls fan-out.
3. **Algorithm:** Descend separator keys to a leaf; binary-search the leaf; split overflowing leaves/internal nodes and promote separators. Range scan follows leaf links. Deletion repairs underflow locally: it first borrows from a sibling with surplus keys/children, otherwise merges with a sibling and recursively repairs the parent; a one-child root is collapsed.
4. **Complexity:** Search O(log_m n) tree levels (plus in-node linear separator scan); range O(log_m n+k). Insert O(log_m n) plus split propagation. Deletion repairs underflow locally by borrowing from siblings or merging nodes, with propagation up the tree; tree work is O(log_m n) levels (plus in-node operations). Persistent writes currently serialize the records to a replacement file, so file I/O remains O(n). Memory O(n).
5. **Input/output:** Integer keys and UTF-8 strings; optional file path persists records across process runs.
6. **Tests:** Ascending/descending insertions, point misses/hits, ranges, updates, deletes, validity and reopen persistence.
7. **Visual output:** Not required; `entries()` returns ordered records for visualization.
8. **Limitations:** File format is educational and rewrites the full record set on each mutation; production database pages, checksums, crash recovery and local deletion rebalancing are future improvements.


## Implementation notes

See the source packages and the focused design documents in this `docs/` directory.
