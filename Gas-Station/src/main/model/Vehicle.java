package model;

// Represents an immutable vehicle waiting for fuel service.
public record Vehicle(int id, long arrivalTime, long serviceDuration) {

    // Validates the vehicle data when a vehicle is created.
    public Vehicle {
        if (id <= 0) {
            throw new IllegalArgumentException("Vehicle ID must be positive.");
        }
        if (arrivalTime < 0) {
            throw new IllegalArgumentException("Arrival time cannot be negative.");
        }
        if (serviceDuration > Long.MAX_VALUE - arrivalTime) {
            throw new IllegalArgumentException("No representable completion time.");
        }
        if (serviceDuration <= 0) {
            throw new IllegalArgumentException("Service duration must be positive.");
        }
    }
}
