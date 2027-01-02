# P04 — Wikipedia Crawler (DFS and BFS)

Java 21 crawler starting at the Wikipedia Battle of Waterloo article. `WikipediaCrawler` fetches pages with `HttpClient`, extracts same-language `/wiki/` links, filters namespaces/external links/fragments, sets a descriptive User-Agent, and applies configurable depth, node, per-page link and delay limits. `DirectedGraph` stores the directed page graph. `GraphSearch` provides iterative DFS and BFS.

## Run
`mvn test` (no network required). Example live crawl from JShell/application: `new WikipediaCrawler("https://en.wikipedia.org", Duration.ofMillis(250)).crawl("/wiki/Battle_of_Waterloo", 2, 50, 10)`.

## Notes
Live crawling depends on network availability and Wikipedia policy. The graph fixture tests are deterministic. The crawl frontier uses a queue to manage bounded downloads; DFS/BFS comparison is performed on the resulting graph.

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
