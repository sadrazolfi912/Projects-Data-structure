package datastructure;

import model.Vehicle;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Implements an unbounded FIFO queue for waiting vehicles.
public class VehicleQueue {

    private final ArrayDeque<Vehicle> vehicles = new ArrayDeque<>();

    // Adds a vehicle to the end of the queue.
    public void enqueue(Vehicle vehicle) {
        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle cannot be null.");
        }
        vehicles.addLast(vehicle);
    }

    // Removes and returns the first vehicle in the queue.
    public Optional<Vehicle> dequeue() {
        return Optional.ofNullable(vehicles.pollFirst());
    }

    // Returns the first vehicle without removing it.
    public Optional<Vehicle> peek() {
        return Optional.ofNullable(vehicles.peekFirst());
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
        return List.copyOf(vehicles);
    }
}
