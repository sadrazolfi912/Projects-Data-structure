# P05 — SHA-256 from scratch

`hash.Sha256` implements FIPS 180-4 SHA-256: 512-bit block padding, 64-bit big-endian message length, 64-word schedule, 64 compression rounds, modular 32-bit arithmetic and a 256-bit digest. No platform hashing API is used by production code. Java `MessageDigest` appears only as a test oracle.

Run `mvn test`. API: `new Sha256().hex("abc")` or `digest(byte[])`.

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
