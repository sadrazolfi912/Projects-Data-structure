package simulation;

import java.util.*;
import model.*;
import org.junit.jupiter.api.Test;
import presentation.QueueView;
import static org.junit.jupiter.api.Assertions.*;

class StationIntegrationTest {
  private StationDemo sample() {
    return new StationDemo(List.of(new Vehicle(1,0,5), new Vehicle(2,0,5),
        new Vehicle(3,1,2), new Vehicle(4,5,3)), List.of(new FuelPump(2), new FuelPump(1)));
  }

  @Test void simultaneousReleaseArrivalAndDispatch() {
    var demo = sample();
    var view = new QueueView();
    var initial = demo.snapshot();
    assertEquals(1, demo.step().active().get(1).id());
    var queued = demo.step();
    assertEquals("t=1s +3 RUNNING size=1 FIFO=[3]", view.render(queued));
    assertEquals(2, queued.stats().busySeconds());
    var tie = demo.step();
    assertEquals("t=5s -1 -2 +4 RUNNING size=0 FIFO=[]", view.render(tie));
    assertEquals(3, tie.active().get(1).id());
    assertEquals(4, tie.active().get(2).id());
    assertEquals(7, demo.step().now());
    var last = demo.step();
    assertEquals("t=8s -4 COMPLETED size=0 FIFO=[]", view.render(last));
    assertEquals(4, last.stats().completed());
    assertEquals(1.0, last.stats().meanWait());
    assertEquals(15.0/16, last.stats().utilization(8, 2));
    assertEquals(initial, sample().snapshot());
    assertEquals(3, queued.waiting().getFirst().id());
  }

  @Test void longRunsAreRepeatableAndConserveVehicles() {
    var cars = new ArrayList<Vehicle>();
    for (int i=0; i<10000; i++) cars.add(new Vehicle(i+1, 3L*i, 1+i%4));
    var a = new StationDemo(cars, List.of(new FuelPump(1), new FuelPump(2)));
    var b = new StationDemo(cars, List.of(new FuelPump(2), new FuelPump(1)));
    int arrived = 0;
    while (a.hasNext()) {
      var before = a.snapshot();
      var after = a.step();
      assertEquals(after, b.step());
      assertTrue(after.now() >= before.now());
      for (var event : after.arrivalsAndEnds()) if (event.type() == Event.Type.ARRIVAL) arrived++;
      assertEquals(arrived, after.stats().completed() + after.active().size() + after.waiting().size());
    }
    assertEquals(cars.size(), a.snapshot().stats().completed());
    assertTrue(a.snapshot().active().isEmpty());
    assertFalse(b.hasNext());
  }

  @Test void emptyAndDuplicateInputs() {
    var empty = new StationDemo(List.of(), List.of(new FuelPump(1)));
    assertFalse(empty.hasNext());
    assertEquals(Simulation.Phase.COMPLETED, empty.snapshot().phase());
    assertThrows(NoSuchElementException.class, empty::step);
    Vehicle a = new Vehicle(1, 0, 1);
    assertThrows(IllegalArgumentException.class, () -> new StationDemo(List.of(a,a), List.of(new FuelPump(1))));
  }
}
