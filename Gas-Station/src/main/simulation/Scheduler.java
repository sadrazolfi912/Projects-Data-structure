package simulation;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.TreeMap;
import model.Event;

/** One step consumes the entire earliest second. Dispatch only after the step. */
public final class Scheduler {
  private static final class Batch {
    final List<Event> ends = new ArrayList<>();
    final List<Event> arrivals = new ArrayList<>();

    void add(Event event) {
      switch (event.type()) {
        case SERVICE_END -> ends.add(event);
        case ARRIVAL -> arrivals.add(event);
      }
    }

    List<Event> ordered() {
      ends.addAll(arrivals);
      return List.copyOf(ends);
    }
  }

  private final TreeMap<Long, Batch> calendar = new TreeMap<>();
  private long clock = -1;

  public long now() { return Math.max(0, clock); }
  public long nextTime() { return calendar.firstKey(); }
  public boolean hasNext() { return !calendar.isEmpty(); }

  public void schedule(Event event) {
    Objects.requireNonNull(event);
    if (event.time() <= clock) throw new IllegalArgumentException("Timestamp already processed");
    calendar.computeIfAbsent(event.time(), time -> new Batch()).add(event);
  }

  public List<Event> step() {
    var entry = calendar.pollFirstEntry();
    if (entry == null) throw new NoSuchElementException("No scheduled events");
    clock = entry.getKey();
    return entry.getValue().ordered();
  }
}
