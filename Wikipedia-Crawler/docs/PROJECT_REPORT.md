# P04 Technical Report — Wikipedia Crawler

1. **Goal:** Crawl internal Wikipedia article links from Battle of Waterloo and compare DFS/BFS discovery.
2. **Data structures:** Directed adjacency map, visited set, manually controlled iterative DFS stack and BFS queue. Insertion-ordered adjacency makes output reproducible.
3. **Algorithm:** Fetch each bounded page, extract eligible `/wiki/` links, add directed edges, then traverse the collected graph using DFS and BFS.
4. **Complexity:** Graph traversal is O(V+E) time and O(V) auxiliary space. HTML extraction is O(page bytes); crawl work is bounded by maxNodes and linksPerPage.
5. **Input/output:** Host, start article, max depth, max nodes, links per page and request delay; output is an adjacency-list graph and traversal order.
6. **Tests:** Cyclic/diamond graph, traversal order, depth/node limits, invalid start. Live HTTP is intentionally not part of unit tests.
7. **Visual output:** Graph adjacency can be exported from `snapshot()` for a graph renderer; no third-party graph dependency is required.
8. **Limitations:** Wikipedia markup may evolve; regex extraction is intentionally lightweight and should be replaced by MediaWiki API parsing for production. Respect robots policy and rate limits.


## Implementation notes

See the source packages and the focused design documents in this `docs/` directory.
