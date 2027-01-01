package datastructure;

import model.Vehicle;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Tests the FIFO vehicle queue.
class VehicleQueueTest {

    // Tests that a new queue is empty.
    @Test
    void shouldCreateEmptyQueue() {
        VehicleQueue queue = new VehicleQueue();

        assertTrue(queue.isEmpty());
        assertEquals(0, queue.size());
        assertTrue(queue.peek().isEmpty());
        assertTrue(queue.dequeue().isEmpty());
    }

    // Tests that vehicles are removed in FIFO order.
    @Test
    void shouldFollowFifoOrder() {
        VehicleQueue queue = new VehicleQueue();

        Vehicle first = new Vehicle(1, 0, 10);
        Vehicle second = new Vehicle(2, 1, 20);
        Vehicle third = new Vehicle(3, 2, 30);

        queue.enqueue(first);
        queue.enqueue(second);
        queue.enqueue(third);

        assertEquals(first, queue.dequeue().orElseThrow());
        assertEquals(second, queue.dequeue().orElseThrow());
        assertEquals(third, queue.dequeue().orElseThrow());
        assertTrue(queue.isEmpty());
    }

    // Tests that peek does not remove the first vehicle.
    @Test
    void shouldPeekWithoutRemoving() {
        VehicleQueue queue = new VehicleQueue();
        Vehicle vehicle = new Vehicle(1, 0, 10);

        queue.enqueue(vehicle);

        assertEquals(vehicle, queue.peek().orElseThrow());
        assertEquals(1, queue.size());
        assertEquals(vehicle, queue.dequeue().orElseThrow());
    }

    // Tests that null vehicles are rejected.
    @Test
    void shouldRejectNullVehicle() {
        VehicleQueue queue = new VehicleQueue();

        assertThrows(
                IllegalArgumentException.class,
                () -> queue.enqueue(null)
        );

        assertTrue(queue.isEmpty());
    }

    // Tests that snapshot cannot modify the queue.
    @Test
    void shouldReturnImmutableSnapshot() {
        VehicleQueue queue = new VehicleQueue();
        Vehicle vehicle = new Vehicle(1, 0, 10);

        queue.enqueue(vehicle);

        List<Vehicle> snapshot = queue.snapshot();

        assertEquals(List.of(vehicle), snapshot);
        assertThrows(
                UnsupportedOperationException.class,
                () -> snapshot.add(new Vehicle(2, 1, 20))
        );

        assertEquals(1, queue.size());
    }
}
