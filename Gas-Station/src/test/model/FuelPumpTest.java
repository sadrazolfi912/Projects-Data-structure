package model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// Tests the fuel pump behavior and its validation rules.
class FuelPumpTest {

    // Tests that a new pump is free.
    @Test
    void shouldCreateFreePump() {
        FuelPump pump = new FuelPump(1);

        assertEquals(1, pump.id());
        assertFalse(pump.isBusy());
        assertTrue(pump.pendingEnd().isEmpty());
    }

    // Tests that a pump starts service and creates the correct end event.
    @Test
    void shouldStartService() {
        FuelPump pump = new FuelPump(2);
        Vehicle vehicle = new Vehicle(10, 100, 300);

        Event end = pump.start(vehicle, 150);

        assertTrue(pump.isBusy());
        assertEquals(new Event(450, Event.Type.SERVICE_END, vehicle, 2), end);
        assertEquals(end, pump.pendingEnd().orElseThrow());
    }

    // Tests that a valid completion event frees the pump.
    @Test
    void shouldFinishService() {
        FuelPump pump = new FuelPump(1);
        Vehicle vehicle = new Vehicle(10, 100, 300);
        Event end = pump.start(vehicle, 150);

        Vehicle finished = pump.finish(end);

        assertEquals(vehicle, finished);
        assertFalse(pump.isBusy());
        assertTrue(pump.pendingEnd().isEmpty());
    }

    // Tests that a pump rejects a non-positive ID.
    @Test
    void shouldRejectInvalidPumpId() {
        assertThrows(IllegalArgumentException.class, () -> new FuelPump(0));
    }

    // Tests that a vehicle rejects invalid values.
    @Test
    void shouldRejectInvalidVehicleData() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Vehicle(0, 0, 10)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Vehicle(1, -1, 10)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new Vehicle(1, 0, 0))
        );
    }

    // Tests that a busy pump cannot start another service.
    @Test
    void shouldRejectStartingOnBusyPumpWithoutChangingState() {
        FuelPump pump = new FuelPump(1);
        Vehicle first = new Vehicle(10, 0, 20);
        Vehicle second = new Vehicle(11, 0, 30);

        Event originalEnd = pump.start(first, 0);

        assertThrows(IllegalStateException.class, () -> pump.start(second, 1));

        assertTrue(pump.isBusy());
        assertEquals(originalEnd, pump.pendingEnd().orElseThrow());
    }

    // Tests that a pump rejects a start time before vehicle arrival.
    @Test
    void shouldRejectStartingBeforeArrivalWithoutChangingState() {
        FuelPump pump = new FuelPump(1);
        Vehicle vehicle = new Vehicle(10, 20, 30);

        assertThrows(IllegalArgumentException.class, () -> pump.start(vehicle, 19));

        assertFalse(pump.isBusy());
        assertTrue(pump.pendingEnd().isEmpty());
    }

    // Tests that a pump rejects a null vehicle without changing state.
    @Test
    void shouldRejectNullVehicleWithoutChangingState() {
        FuelPump pump = new FuelPump(1);

        assertThrows(IllegalArgumentException.class, () -> pump.start(null, 0));

        assertFalse(pump.isBusy());
        assertTrue(pump.pendingEnd().isEmpty());
    }

    // Tests that a pump rejects a completion event from another pump.
    @Test
    void shouldRejectCompletionFromAnotherPumpWithoutChangingState() {
        FuelPump firstPump = new FuelPump(1);
        FuelPump secondPump = new FuelPump(2);
        Vehicle vehicle = new Vehicle(10, 0, 30);

        Event firstEnd = firstPump.start(vehicle, 0);
        Event secondEnd = secondPump.start(vehicle, 0);

        assertThrows(IllegalArgumentException.class, () -> firstPump.finish(secondEnd));

        assertTrue(firstPump.isBusy());
        assertEquals(firstEnd, firstPump.pendingEnd().orElseThrow());
    }

    // Tests that a pump rejects an incorrect completion event without changing state.
    @Test
    void shouldRejectModifiedCompletionEventWithoutChangingState() {
        FuelPump pump = new FuelPump(1);
        Vehicle vehicle = new Vehicle(10, 0, 30);

        Event correctEnd = pump.start(vehicle, 0);
        Event incorrectEnd = new Event(31, Event.Type.SERVICE_END, vehicle, 1);

        assertThrows(IllegalArgumentException.class, () -> pump.finish(incorrectEnd));

        assertTrue(pump.isBusy());
        assertEquals(correctEnd, pump.pendingEnd().orElseThrow());
    }

    // Tests that a free pump cannot finish a service.
    @Test
    void shouldRejectFinishWhenPumpIsFree() {
        FuelPump pump = new FuelPump(1);
        Vehicle vehicle = new Vehicle(10, 0, 30);

        Event end = Event.end(vehicle, 1, 0);

        assertThrows(IllegalStateException.class, () -> pump.finish(end));

        assertFalse(pump.isBusy());
    }
    // Tests that time overflow does not change the pump state.
@Test
void shouldRejectTimeOverflowWithoutChangingState() {
    FuelPump pump = new FuelPump(1);
    Vehicle vehicle = new Vehicle(10, 0, Long.MAX_VALUE);

    assertThrows(
            ArithmeticException.class,
            () -> pump.start(vehicle, 1)
    );

    assertFalse(pump.isBusy());
    assertTrue(pump.pendingEnd().isEmpty());
}
}