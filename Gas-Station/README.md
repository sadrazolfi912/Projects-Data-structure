# Gas Station

The queue simulation follows the proposed [contract](docs/CONTRACT.md) from [issue #1](https://github.com/sadrazolfi912/Projects-Data-structure/issues/1). This branch depends on PR #6. It supplies G01, G03, G05, G07 and G09. Final G06/G08 orchestration and controls remain separate.

## Verify and demonstrate

Use JDK 21 and Maven 3.9+ from Gas-Station. On Windows PowerShell run

~~~powershell
mvn clean verify
java -cp "target/classes;target/test-classes" simulation.StationDemo 1:0:5 2:0:5 3:1:2 4:5:3
~~~

Use a colon between classpath entries on Linux or macOS. Each argument is id:arrival:duration in seconds. The two-pump driver lives in test sources. It consumes actual arrivals, scheduler batches, pump events and immutable snapshots. Run it again for a fresh station. The example finishes at 8 seconds with four completions, 4 seconds total waiting and 15 busy pump-seconds.

[Simulation](docs/SIMULATION.md) · [Data structures](docs/DATA_STRUCTURES.md) · [Complexity](docs/TIME_COMPLEXITY.md) · [Team responsibilities](../TASKS.md)

## Equal team contribution

- Alireza: vehicle/event contract, FIFO queue, event scheduler and queue display.
- Sadra: pump model, fueling logic, dispatcher and pump/statistics display.
- Both: tests, bug fixes, documentation and review.

See [TASKS.md](../TASKS.md) for individual acceptance criteria and dependencies.
