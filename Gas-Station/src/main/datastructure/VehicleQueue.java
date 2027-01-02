package datastructure;

import model.Vehicle;

import java.util.List;
import java.util.Optional;

// Implements an unbounded FIFO queue for waiting vehicles.
public class VehicleQueue {

    private final Fifo<Vehicle> vehicles = new Fifo<>();

    // Adds a vehicle to the end of the queue.
    public void enqueue(Vehicle vehicle) {
        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle cannot be null.");
        }
        vehicles.enqueue(vehicle);
    }

    // Removes and returns the first vehicle in the queue.
    public Optional<Vehicle> dequeue() {
        return vehicles.dequeue();
    }

    // Returns the first vehicle without removing it.
    public Optional<Vehicle> peek() {
        return vehicles.peek();
    }

    // Checks whether the queue is empty.
    public boolean isEmpty() {
        return vehicles.isEmpty();
    }

    // Returns the number of waiting vehicles.
    public int size() {
        return vehicles.size();
    }

    // Returns an immutable snapshot of the queue.
    public List<Vehicle> snapshot() {
        return vehicles.snapshot();
    }
}
