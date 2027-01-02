package service;

import datastructure.VehicleQueue;
import model.Event;
import model.FuelPump;
import model.Vehicle;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Tests vehicle assignment to available pumps.
class DispatcherTest {

    // Tests that vehicles are assigned in FIFO order.
    @Test
    void shouldAssignVehiclesInFifoOrder() {
        FuelPump firstPump = new FuelPump(1);
        FuelPump secondPump = new FuelPump(2);
        Dispatcher dispatcher = new Dispatcher(List.of(secondPump, firstPump));

        VehicleQueue queue = new VehicleQueue();
        Vehicle first = new Vehicle(1, 0, 10);
        Vehicle second = new Vehicle(2, 0, 20);

        queue.enqueue(first);
        queue.enqueue(second);

        List<Event> events = dispatcher.dispatch(queue, 5);

        assertEquals(2, events.size());
        assertEquals(first, events.get(0).vehicle());
        assertEquals(1, events.get(0).pumpId());
        assertEquals(second, events.get(1).vehicle());
        assertEquals(2, events.get(1).pumpId());
        assertTrue(queue.isEmpty());
    }

    // Tests that a busy pump is skipped.
    @Test
    void shouldSkipBusyPumps() {
        FuelPump firstPump = new FuelPump(1);
        FuelPump secondPump = new FuelPump(2);

        firstPump.start(new Vehicle(10, 0, 100), 0);

        Dispatcher dispatcher = new Dispatcher(List.of(firstPump, secondPump));
        VehicleQueue queue = new VehicleQueue();
        Vehicle waiting = new Vehicle(11, 1, 20);

        queue.enqueue(waiting);

        List<Event> events = dispatcher.dispatch(queue, 5);

        assertEquals(1, events.size());
        assertEquals(2, events.get(0).pumpId());
        assertEquals(waiting, events.get(0).vehicle());
        assertTrue(queue.isEmpty());
        assertTrue(firstPump.isBusy());
        assertTrue(secondPump.isBusy());
    }

    // Tests that vehicles remain waiting when all pumps are busy.
    @Test
    void shouldKeepVehiclesWhenAllPumpsAreBusy() {
        FuelPump firstPump = new FuelPump(1);
        FuelPump secondPump = new FuelPump(2);

        firstPump.start(new Vehicle(10, 0, 100), 0);
        secondPump.start(new Vehicle(11, 0, 100), 0);

        Dispatcher dispatcher = new Dispatcher(List.of(firstPump, secondPump));
        VehicleQueue queue = new VehicleQueue();
        Vehicle waiting = new Vehicle(12, 1, 20);

        queue.enqueue(waiting);

        List<Event> events = dispatcher.dispatch(queue, 5);

        assertTrue(events.isEmpty());
        assertEquals(1, queue.size());
        assertEquals(waiting, queue.peek().orElseThrow());
    }

    // Tests that an empty queue does not start any service.
    @Test
    void shouldDoNothingWhenQueueIsEmpty() {
        FuelPump pump = new FuelPump(1);
        Dispatcher dispatcher = new Dispatcher(List.of(pump));

        List<Event> events = dispatcher.dispatch(new VehicleQueue(), 0);

        assertTrue(events.isEmpty());
        assertFalse(pump.isBusy());
    }

    // Tests that pumps are selected by ascending ID.
    @Test
    void shouldSelectPumpsByAscendingId() {
        FuelPump pumpThree = new FuelPump(3);
        FuelPump pumpOne = new FuelPump(1);
        FuelPump pumpTwo = new FuelPump(2);

        Dispatcher dispatcher = new Dispatcher(
                List.of(pumpThree, pumpOne, pumpTwo)
        );

        VehicleQueue queue = new VehicleQueue();
        queue.enqueue(new Vehicle(1, 0, 10));
        queue.enqueue(new Vehicle(2, 0, 10));
        queue.enqueue(new Vehicle(3, 0, 10));

        List<Event> events = dispatcher.dispatch(queue, 0);

        assertEquals(List.of(1, 2, 3),
                events.stream().map(Event::pumpId).toList());
    }

    // Tests that invalid dispatcher arguments are rejected.
    @Test
    void shouldRejectInvalidArguments() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Dispatcher(null)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Dispatcher(List.of())
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Dispatcher(
                        java.util.Arrays.asList(new FuelPump(1), null)
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Dispatcher(
                        List.of(new FuelPump(1), new FuelPump(1))
                )
        );
    }

    // Tests that invalid dispatch calls do not change the queue or pumps.
    @Test
    void shouldRejectInvalidDispatchWithoutChangingState() {
        FuelPump pump = new FuelPump(1);
        Dispatcher dispatcher = new Dispatcher(List.of(pump));

        VehicleQueue queue = new VehicleQueue();
        Vehicle vehicle = new Vehicle(1, 0, 10);
        queue.enqueue(vehicle);

        assertThrows(
                IllegalArgumentException.class,
                () -> dispatcher.dispatch(queue, -1)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> dispatcher.dispatch(null, 0)
        );

        assertEquals(1, queue.size());
        assertFalse(pump.isBusy());
    }

    // Tests that a vehicle is not removed if its service cannot start.
    @Test
    void shouldKeepVehicleWhenDispatchTimeIsBeforeArrival() {
        FuelPump pump = new FuelPump(1);
        Dispatcher dispatcher = new Dispatcher(List.of(pump));

        VehicleQueue queue = new VehicleQueue();
        Vehicle vehicle = new Vehicle(1, 10, 20);
        queue.enqueue(vehicle);

        assertThrows(
                IllegalArgumentException.class,
                () -> dispatcher.dispatch(queue, 5)
        );

        assertEquals(1, queue.size());
        assertFalse(pump.isBusy());
    }

    @Test void invalidSecondAssignmentLeavesBothPumpsIdle() {
        for (Vehicle second : List.of(new Vehicle(2, 6, 1), new Vehicle(2, 0, Long.MAX_VALUE))) {
            var dispatcher = new Dispatcher(List.of(new FuelPump(1), new FuelPump(2)));
            var queue = new VehicleQueue();
            queue.enqueue(new Vehicle(1, 0, 2));
            queue.enqueue(second);
            var before = queue.snapshot();
            Class<? extends RuntimeException> error = second.arrivalTime() > 5 ? IllegalArgumentException.class : ArithmeticException.class;
            assertThrows(error,
                    () -> dispatcher.dispatch(queue, 5));
            assertEquals(before, queue.snapshot());
            assertFalse(dispatcher.pumps().stream().anyMatch(model.Pump::isBusy));
        }
    }
}
