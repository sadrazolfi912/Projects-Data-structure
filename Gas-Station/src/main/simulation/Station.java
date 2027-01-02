package simulation;

import datastructure.VehicleQueue;
import java.util.*;
import model.*;
import service.Dispatcher;

/** One run. Only immutable snapshots leave the engine. */
public final class Station implements Simulation {
  private final List<Vehicle> input;
  private Scheduler clock;
  private VehicleQueue queue;
  private Dispatcher dispatcher;
  private Snapshot state = Snapshot.initial();
  private long wait, busy;
  private int completed;

  public Station(List<Vehicle> input, List<Pump> pumps) {
    if (input == null || input.stream().anyMatch(Objects::isNull))
      throw new IllegalArgumentException("Expected vehicle records");
    this.input = List.copyOf(input);
    var configured = new Dispatcher(pumps);
    if (pumps.stream().anyMatch(Pump::isBusy)) throw new IllegalArgumentException("Expected idle pumps");
    // Own the live pumps so callers cannot mutate a run between steps.
    dispatcher = new Dispatcher(configured.pumps().stream().map(p -> new FuelPump(p.id())).toList());
    validateCapacity(input, pumps.size());
    initialize();
  }

  // Arrival order is stable. Only release times matter for checking long arithmetic.
  // This check never allocates vehicles or schedules events.
  private static void validateCapacity(List<Vehicle> input, int count) {
    var ids = new HashSet<Integer>();
    var free = new PriorityQueue<Long>();
    for (int i = 0; i < count; i++) free.add(0L);
    long waiting = 0, busy = 0;
    for (var v : input.stream().sorted(Comparator.comparingLong(Vehicle::arrivalTime)).toList()) {
      if (!ids.add(v.id())) throw new IllegalArgumentException("Duplicate vehicle ID " + v.id());
      long start = Math.max(free.remove(), v.arrivalTime());
      free.add(Math.addExact(start, v.serviceDuration()));
      waiting = Math.addExact(waiting, start - v.arrivalTime());
      busy = Math.addExact(busy, v.serviceDuration());
    }
  }

  public void reset() {
    dispatcher = new Dispatcher(dispatcher.pumps().stream().map(p -> new FuelPump(p.id())).toList());
    initialize();
  }

  private void initialize() {
    clock = new Scheduler();
    queue = new VehicleQueue();
    state = Snapshot.initial();
    wait = busy = completed = 0;
    for (Vehicle car : input) clock.schedule(Event.arrival(car));
    if (input.isEmpty())
      state = new Snapshot(0, List.of(), List.of(), Map.of(), state.stats(), Phase.COMPLETED);
  }

  public long nextTime() { return clock.nextTime(); }
  public boolean hasNext() { return clock.hasNext(); }
  public Snapshot snapshot() { return state; }

  public Snapshot step() {
    var events = clock.step();
    long now = clock.now();
    Map<Integer, Pump> pumps = new HashMap<>();
    for (var p : dispatcher.pumps()) pumps.put(p.id(), p);
    for (Event e : events) {
      if (e.type() == Event.Type.SERVICE_END) {
        Vehicle v = pumps.get(e.pumpId()).finish(e);
        wait = Math.addExact(wait, now - v.serviceDuration() - v.arrivalTime());
        busy = Math.addExact(busy, v.serviceDuration());
        completed++;
      } else {
        queue.enqueue(e.vehicle());
      }
    }
    for (Event end : dispatcher.dispatch(queue, now)) clock.schedule(end);
    Map<Integer, Vehicle> active = new HashMap<>();
    long elapsed = busy;
    for (Pump pump : dispatcher.pumps()) {
      if (pump.isBusy()) {
        Event end = pump.pendingEnd().orElseThrow();
        active.put(pump.id(), end.vehicle());
        elapsed = Math.addExact(elapsed, end.vehicle().serviceDuration() - (end.time() - now));
      }
    }
    state = new Snapshot(now, queue.snapshot(), events, active,
        new Statistics(completed, wait, elapsed), hasNext() ? Phase.RUNNING : Phase.COMPLETED);
    return state;
  }

  public int totalVehicles() { return input.size(); }

  public List<PumpState> pumpStates() {
    return dispatcher.pumps().stream().map(p -> new PumpState(p.id(), p.pendingEnd())).toList();
  }

  public record PumpState(int id, Optional<Event> end) {}
}
