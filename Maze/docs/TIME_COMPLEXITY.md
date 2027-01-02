> سند تاریخی پیش از R03. برای دامنه و کد فعلی [تصمیم](REQUIREMENTS.md) و [گزارش فنی](PROJECT_REPORT_FA.md) را بخوانید.

# Time complexity

Let N count grid cells, V walkable cells and E neighbor edges. The degree is at most four. Grid validation, generation by explicit stack, DFS and JSON export take O(N). LinkedStack operations cost O(1). MinHeap insertion and removal cost O(log(V+1)) on this grid. Dijkstra initializes costs and can insert improved distances, skipping stale entries, in O(N+(V+E)log(V+1)). Unit cost is used for comparison. Traced BFS is pending M04.

Recording and validation are expected linear in events and path length. Transit follows the predecessor tree in time proportional to the transfer. Across a heap playback transfers can reach O(V²) steps. Overlay repaint costs O(V) per frame. Animation time is excluded from solver measurements.
