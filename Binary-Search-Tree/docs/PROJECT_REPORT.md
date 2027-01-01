# P08 Technical Report — Binary Search Tree

1. **Goal:** Implement the standard ordered binary search tree and its core operations.
2. **Data structures:** Nodes hold an integer key and left/right child references.
3. **Algorithm:** Compare keys while descending; deletion handles zero, one or two children using the inorder successor; breadth-first traversal uses a queue.
4. **Complexity:** Search/insert/delete O(h); average expected h=O(log n) for reasonably distributed insertion orders, worst-case h=O(n) for sorted input. Traversals and validation O(n); auxiliary recursion O(h).
5. **Input/output:** Integer keys; operations return booleans/optional extrema and immutable traversal lists.
6. **Tests:** All deletion cases, duplicates, integer extremes, all traversals, predecessor/successor and invariant validation.
7. **Visual output:** `levelOrder()` and traversals provide data for optional tree visualization; no GUI is required by this project brief.
8. **Limitations:** This is not a self-balancing AVL/Red-Black tree; sorted input can create a chain. The height method uses edge height (empty=-1, leaf=0).


## Implementation notes

See the source packages and the focused design documents in this `docs/` directory.
