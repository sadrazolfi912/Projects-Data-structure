# G09 integration example

StationDemo implements Simulation in test scope. Each step reads the earliest batch, finishes services, enqueues arrivals, calls Dispatcher once, schedules returned end events and publishes one Snapshot. PumpDisplay and StatisticsDisplay run on the same station. QueueView prints second, event deltas, phase, size and FIFO IDs. A null snapshot renders an unavailable message. A new driver supplies a fresh initial state.

Only arrived vehicles enter the queue. Do not mix future arrivals in a dispatch call. Dispatcher can partially advance a batch if a later service throws. G06 must decide how to preflight delayed-service overflow and handle such errors before production use.

StationIntegrationTest checks tied releases and arrival, reset via a new instance, duplicate IDs, empty input, immutable views, elapsed occupancy, reproducible execution and conservation over 10,000 vehicles. The final student-facing simulation and interactive controls still require G06/G08.
