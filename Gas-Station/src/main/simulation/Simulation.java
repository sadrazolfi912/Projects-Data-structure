package simulation;

import model.Event;
import model.Vehicle;

import java.util.*;

public interface Simulation {
  enum Phase { INITIAL, RUNNING, COMPLETED }

  boolean hasNext();

  Snapshot step();

  Snapshot snapshot();

  record Statistics(int completed, long totalWait, long busySeconds) {
    public Statistics {
      if (completed < 0 || totalWait < 0 || busySeconds < 0) throw new IllegalArgumentException();
    }

    public double meanWait() {
      return completed == 0 ? 0 : (double) totalWait / completed;
    }

    public double utilization(long now, int pumps) {
      if (now < 0 || pumps <= 0) throw new IllegalArgumentException();
      return now == 0 ? 0 : busySeconds / ((double) now * pumps);
    }
  }

  record Snapshot(
      long now,
      List<Vehicle> waiting,
      List<Event> arrivalsAndEnds,
      Map<Integer, Vehicle> active,
      Statistics stats,
      Phase phase) {
    public Snapshot(long now, List<Vehicle> waiting, List<Event> arrivalsAndEnds,
                    Map<Integer, Vehicle> active, Statistics stats) {
      this(now, waiting, arrivalsAndEnds, active, stats, Phase.RUNNING);
    }

    public static Snapshot initial() {
      return new Snapshot(0, List.of(), List.of(), Map.of(), new Statistics(0, 0, 0), Phase.INITIAL);
    }

    public Snapshot {
      if (now < 0) throw new IllegalArgumentException();
      waiting = List.copyOf(waiting);
      arrivalsAndEnds = List.copyOf(arrivalsAndEnds);
      active = Map.copyOf(active);
      Objects.requireNonNull(stats);
      Objects.requireNonNull(phase);
      if (phase == Phase.INITIAL && (now != 0 || !arrivalsAndEnds.isEmpty()
          || !stats.equals(new Statistics(0, 0, 0)))) throw new IllegalArgumentException("Invalid initial state");
      if (phase != Phase.RUNNING && (!waiting.isEmpty() || !active.isEmpty()))
        throw new IllegalArgumentException("Unexpected vehicles outside running state");
      var ids = new HashSet<Integer>();
      for (var v : waiting) checkVehicle(v, now, ids);
      for (var entry : active.entrySet()) {
        if (entry.getKey() <= 0) throw new IllegalArgumentException("Invalid pump");
        checkVehicle(entry.getValue(), now, ids);
      }
      for (var event : arrivalsAndEnds)
        if (event.time() != now) throw new IllegalArgumentException("Wrong event batch");
    }

    private static void checkVehicle(Vehicle v, long now, Set<Integer> ids) {
      if (v.arrivalTime() > now || !ids.add(v.id()))
        throw new IllegalArgumentException("Future or duplicate vehicle");
    }
  }
}
