package simulation;

import datastructure.VehicleQueue;
import java.util.*;
import model.*;
import presentation.*;
import service.Dispatcher;

/** Independent integration driver for G09. Kept in test scope for the G06 handoff. */
public final class StationDemo implements Simulation {
  private final Scheduler clock = new Scheduler();
  private final VehicleQueue queue = new VehicleQueue();
  private final Dispatcher dispatcher;
  private Snapshot state = Snapshot.initial();
  private long wait, busy;
  private int completed;

  public StationDemo(List<Vehicle> input, List<Pump> pumps) {
    dispatcher = new Dispatcher(pumps);
    if (pumps.stream().anyMatch(Pump::isBusy)) throw new IllegalArgumentException("Expected idle pumps");
    var ids = new HashSet<Integer>();
    for (Vehicle car : input) {
      if (!ids.add(car.id())) throw new IllegalArgumentException("Duplicate vehicle");
      clock.schedule(Event.arrival(car));
    }
    if (input.isEmpty())
      state = new Snapshot(0, List.of(), List.of(), Map.of(), state.stats(), Phase.COMPLETED);
  }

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
    Map<Integer, Vehicle> active = new TreeMap<>();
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

  public static void main(String[] args) {
    if (args.length == 0) throw new IllegalArgumentException("Expected id:arrival:duration arguments");
    var input = new ArrayList<Vehicle>();
    for (String arg : args) {
      var parts = arg.split(":", -1);
      if (parts.length != 3) throw new IllegalArgumentException("Invalid vehicle");
      input.add(new Vehicle(Integer.parseInt(parts[0]), Long.parseLong(parts[1]), Long.parseLong(parts[2])));
    }
    var demo = new StationDemo(input, List.of(new FuelPump(2), new FuelPump(1)));
    var view = new QueueView();
    System.out.println(view.render(demo.snapshot()));
    while (demo.hasNext()) {
      System.out.println(view.render(demo.step()));
      System.out.print(new PumpDisplay().render(demo.dispatcher.pumps()));
    }
    var stats = demo.snapshot().stats();
    System.out.print(new StatisticsDisplay().render(stats.completed(), stats.totalWait(), stats.busySeconds()));
    System.out.println("Utilization: " + stats.utilization(demo.snapshot().now(), 2));
  }
}
