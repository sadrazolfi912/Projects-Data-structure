# P07 — Stack Calculator GUI

A Java Swing calculator using two manually implemented array-backed stacks: one for operands and one for operators. It supports decimal infix expressions, `+ - * / ^`, nested parentheses, unary signs, precedence and right-associative exponentiation. The evaluator records every stack push and operator reduction, including both stack snapshots, and produces a complete postfix expression.

The GUI shows the two stack states side-by-side and supports **Next Step** and **Auto Play** with adjustable playback speed.

- Run tests: `mvn test`
- Launch: run `calculator.CalculatorFrame` from an IDE or use `java -cp target/classes calculator.CalculatorFrame` after compilation.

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
