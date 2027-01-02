# G01 event and snapshot contract

Basis: [issue #1](https://github.com/sadrazolfi912/Projects-Data-structure/issues/1) and the model in PR #6. Joint sign-off and instructor scope remain open.

* One immutable model.Vehicle per positive ID. Arrival is a nonnegative long in simulation seconds, duration is positive, and the earliest possible completion must fit in long. Enforce uniqueness at input.
* Event.arrival(v) occurs exactly at v.arrivalTime(), with no pump. Event.end(v,pump,start) requires a positive pump and start at or after arrival. Math.addExact rejects overflow. A direct SERVICE_END cannot precede arrival + duration. Only FuelPump.finish can verify the exact pending event for a particular service.
* Scheduler groups one timestamp per step. Process completions, then arrivals in input order, then dispatch by ascending pump ID. Preserve insertion order inside each event group. Once a timestamp is consumed it cannot be rescheduled.
* Simulation.Snapshot holds now, immutable waiting order, the current events, active pump-to-car assignments, Statistics and phase. A five-argument constructor defaults to RUNNING. Use Snapshot.initial() on reset. COMPLETED requires no waiting or active vehicles. UI reads snapshots without mutating state.
* Statistics counts waiting time of completed vehicles. Busy seconds include the elapsed part of active services in the demo. Divide by elapsed seconds times pump count for utilization. Zero elapsed time yields zero. Aggregate long overflow must fail explicitly.
