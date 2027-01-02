package simulation;

import datastructure.VehicleQueue;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import model.Event;
import model.Vehicle;
import org.junit.jupiter.api.Test;
import presentation.QueueView;
import simulation.Simulation.*;
import static org.junit.jupiter.api.Assertions.*;

class ContractsTest {
  private final Vehicle car = new Vehicle(1, 5, 4);

  @Test void arrivalMustMatchVehicle() {
    for (long time : new long[]{0, 4, 6})
      assertThrows(IllegalArgumentException.class, () -> new Event(time, Event.Type.ARRIVAL, car, null));
    assertEquals(5, Event.arrival(car).time());
    assertThrows(IllegalArgumentException.class, () -> new Event(5, Event.Type.ARRIVAL, car, 1));
  }

  @Test void endRequiresEnoughTimeAndValidPump() {
    for (long time : new long[]{1, 5, 8})
      assertThrows(IllegalArgumentException.class, () -> new Event(time, Event.Type.SERVICE_END, car, 1));
    assertThrows(IllegalArgumentException.class, () -> new Event(9, Event.Type.SERVICE_END, car, null));
    assertEquals(9, Event.end(car, 1, 5).time());
    assertEquals(12, Event.end(car, 1, 8).time());
    assertThrows(IllegalArgumentException.class, () -> new Vehicle(1, Long.MAX_VALUE, 1));
    assertThrows(ArithmeticException.class, () -> Event.end(car, 1, Long.MAX_VALUE));
  }

  @Test void genericQueueContractSupportsEmptyAndReuse() {
    datastructure.Queue<Integer> q = new datastructure.Fifo<>();
    assertTrue(q.dequeue().isEmpty());
    assertTrue(q.peek().isEmpty());
    assertThrows(NullPointerException.class, () -> q.enqueue(null));
    q.enqueue(5);
    assertEquals(q.peek(), q.dequeue());
    assertTrue(q.isEmpty());
    q.enqueue(7);
    assertEquals(List.of(7), q.snapshot());
  }

  @Test void linkedQueueSurvivesLargeDrainAndReuse() {
    var queue = new VehicleQueue();
    for (int i=1; i<=50000; i++) queue.enqueue(new Vehicle(i, 0, 1));
    var old = queue.snapshot();
    for (int i=1; i<=50000; i++) assertEquals(i, queue.dequeue().orElseThrow().id());
    queue.enqueue(car);
    assertEquals(car, queue.peek().orElseThrow());
    assertEquals(50000, old.size());
    assertEquals(1, queue.size());
    assertThrows(UnsupportedOperationException.class, old::clear);
  }

  @Test void simultaneousBatchesHaveExplicitStableOrder() {
    var scheduler = new Scheduler();
    var first = Event.arrival(new Vehicle(2, 0, 5));
    var second = Event.arrival(new Vehicle(3, 5, 1));
    var end1 = Event.end(first.vehicle(), 2, 0);
    var end2 = Event.end(new Vehicle(4, 1, 4), 1, 1);
    var arrival = Event.arrival(car);
    for (var e : List.of(arrival, end1, first, second, end2)) scheduler.schedule(e);
    assertEquals(List.of(first), scheduler.step());
    assertEquals(List.of(end1, end2, arrival, second), scheduler.step());
    assertEquals(5, scheduler.now());
    assertFalse(scheduler.hasNext());
    assertThrows(NoSuchElementException.class, scheduler::step);
    assertThrows(IllegalArgumentException.class, () -> scheduler.schedule(first));
    assertThrows(IllegalArgumentException.class, () -> scheduler.schedule(second));
    assertThrows(NullPointerException.class, () -> scheduler.schedule(null));
  }

  @Test void snapshotCopiesAndValidatesState() {
    var waiting = new ArrayList<>(List.of(car));
    var stats = new Statistics(0, 0, 0);
    var s = new Snapshot(5, waiting, List.of(Event.arrival(car)), Map.of(), stats);
    waiting.clear();
    assertEquals(List.of(car), s.waiting());
    assertThrows(UnsupportedOperationException.class, () -> s.waiting().clear());
    assertThrows(IllegalArgumentException.class, () -> new Snapshot(4, s.waiting(), List.of(), Map.of(), stats));
    assertThrows(IllegalArgumentException.class, () -> new Snapshot(5, s.waiting(), List.of(), Map.of(2, car), stats));
    assertThrows(IllegalArgumentException.class, () -> new Snapshot(6, List.of(), s.arrivalsAndEnds(), Map.of(), stats));
    assertThrows(IllegalArgumentException.class, () -> new Snapshot(5, s.waiting(), List.of(), Map.of(), stats, Phase.COMPLETED));
    assertEquals(0, stats.utilization(0, 2));
    assertEquals(0, stats.meanWait());
  }

  @Test void viewSupportsInitialEmptyAndUnavailable() {
    var view = new QueueView();
    assertEquals("t=0s INITIAL size=0 FIFO=[]", view.render(Snapshot.initial()));
    assertEquals("Queue unavailable", view.render(null));
  }
}
