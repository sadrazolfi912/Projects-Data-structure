package model;

// Represents an arrival event or a service completion event.
public record Event(long time, Type type, Vehicle vehicle, Integer pumpId) {

    // Defines the supported simulation event types.
    public enum Type {
        ARRIVAL,
        SERVICE_END
    }

    // Validates the event data when an event is created.
    public Event {
        if (time < 0) {
            throw new IllegalArgumentException("Event time cannot be negative.");
        }
        if (type == null) {
            throw new IllegalArgumentException("Event type is required.");
        }
        if (vehicle == null) {
            throw new IllegalArgumentException("Event vehicle is required.");
        }

        if (type == Type.ARRIVAL && time != vehicle.arrivalTime()) {
            throw new IllegalArgumentException("Arrival must match the vehicle timestamp.");
        }
        // Subtract only after checking time >= arrival. The difference cannot overflow.
        if (type == Type.SERVICE_END && (time < vehicle.arrivalTime()
                || time - vehicle.arrivalTime() < vehicle.serviceDuration())) {
            throw new IllegalArgumentException("Service completion is too early.");
        }
        if (type == Type.ARRIVAL && pumpId != null) {
            throw new IllegalArgumentException("Arrival events cannot have a pump ID.");
        }
        if (type == Type.SERVICE_END && (pumpId == null || pumpId <= 0)) {
            throw new IllegalArgumentException("Service end events need a positive pump ID.");
        }
    }

    // Creates an arrival event for a vehicle.
    public static Event arrival(Vehicle vehicle) {
        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle is required.");
        }
        return new Event(vehicle.arrivalTime(), Type.ARRIVAL, vehicle, null);
    }

    // Creates a service completion event for a pump.
    public static Event end(Vehicle vehicle, int pumpId, long startTime) {
        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle is required.");
        }
        if (pumpId <= 0) {
            throw new IllegalArgumentException("Pump ID must be positive.");
        }
        if (startTime < vehicle.arrivalTime()) {
            throw new IllegalArgumentException("Service cannot start before vehicle arrival.");
        }

        long finishTime = Math.addExact(startTime, vehicle.serviceDuration());
        return new Event(finishTime, Type.SERVICE_END, vehicle, pumpId);
    }
}
