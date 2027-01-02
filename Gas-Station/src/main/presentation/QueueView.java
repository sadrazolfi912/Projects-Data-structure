package presentation;

import simulation.Simulation;
import model.Vehicle;
import model.Event;

public final class QueueView {
  public String render(Simulation.Snapshot s) {
    if (s == null) return "Queue unavailable";
    var out = new StringBuilder("t=" + s.now() + "s");
    for (var e : s.arrivalsAndEnds())
      out.append(e.type() == Event.Type.ARRIVAL ? " +" : " -").append(e.vehicle().id());
    return out + " " + s.phase() + " size=" + s.waiting().size() + " FIFO=" + s.waiting().stream().map(Vehicle::id).toList();
  }
}
