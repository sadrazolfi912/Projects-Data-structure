# Architecture

## Model Layer

- `Vehicle`: Represents an immutable vehicle with an ID, arrival time, and service duration.
- `Event`: Represents vehicle arrival and service completion events.
- `Pump`: Defines the common behavior of a fuel pump.
- `FuelPump`: Implements pump service operations and validates service completion events.

## Data Structure Layer

- `VehicleQueue`: Implements an unbounded FIFO queue for waiting vehicles.
- Vehicles are added at the end and removed from the front.
- Queue snapshots are immutable.

## Service Layer

- `Dispatcher`: Assigns waiting vehicles to available pumps.
- Pumps are selected in ascending ID order.
- Vehicles are assigned in FIFO order.
- Completion events are returned to the caller.

## Presentation Layer

- `PumpDisplay`: Displays pump IDs, availability, current vehicle IDs, and service completion times.
- `StatisticsDisplay`: Displays completed vehicles, total waiting time, average waiting time, and total pump busy time.


StationApp runs Station with the manual queue, Scheduler and Dispatcher. Pump snapshots are already ordered. See [production behavior and costs](PROJECT_REPORT_FA.md).


### R04 desktop

`Scenario` validates generated or manual inputs. `Playback` consumes complete batches from Station, tracks fractional time and records audit entries separately. `Traffic` projects each vehicle onto a route. `StationView` draws a static road canvas and a dynamic canvas through `Art`. `Dashboard` owns the controls and `StationApp` drives a single JavaFX timer. The older text presenters remain available for the R03 contracts. See [R04](R04.md).
