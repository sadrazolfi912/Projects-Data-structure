> سند تاریخی پیش از R03. برای دامنه و کد فعلی [تصمیم](REQUIREMENTS.md) و [گزارش فنی](PROJECT_REPORT_FA.md) را بخوانید.

# Space complexity

The grid and the visited or weight arrays take O(N) space. DFS holds at most V positions in its linked stack. Dijkstra stores distances, predecessor links, and up to O(E+1) heap entries. On this grid E=O(V). Storage for one recording, validation sets, replay state and the current transfer path is O(N). The UI keeps a bounded number of recordings and two canvas buffers. No quadratic transfer sequence is materialized. JSON output uses O(N) space.
