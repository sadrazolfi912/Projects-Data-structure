package model;

import java.util.Optional;

// Implements the service behavior of one fuel pump.
public class FuelPump implements Pump {

    private final int id;
    private Vehicle currentVehicle;
    private Event pendingEnd;

    // Creates a free fuel pump with a positive ID.
    public FuelPump(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Pump ID must be positive.");
        }
        this.id = id;
    }

    // Returns the pump ID.
    @Override
    public int id() {
        return id;
    }

    // Returns the pending completion event when the pump is busy.
    @Override
    public Optional<Event> pendingEnd() {
        return Optional.ofNullable(pendingEnd);
    }

    // Checks whether the pump is serving a vehicle.
    @Override
    public boolean isBusy() {
        return currentVehicle != null;
    }

    // Starts a new service and stores its completion event.
    @Override
    public Event start(Vehicle vehicle, long now) {
        if (isBusy()) {
            throw new IllegalStateException("Pump is already busy.");
        }
        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle is required.");
        }
        if (now < 0) {
            throw new IllegalArgumentException("Current time cannot be negative.");
        }
        if (now < vehicle.arrivalTime()) {
            throw new IllegalArgumentException("Service cannot start before vehicle arrival.");
        }

        Event completionEvent = Event.end(vehicle, id, now);
        currentVehicle = vehicle;
        pendingEnd = completionEvent;

        return completionEvent;
    }

    // Finishes only the exact completion event stored by this pump.
    @Override
    public Vehicle finish(Event end) {
        if (!isBusy()) {
            throw new IllegalStateException("Pump is not busy.");
        }
        if (end == null || !end.equals(pendingEnd)) {
            throw new IllegalArgumentException(
                    "Invalid service completion event for this pump."
            );
        }

        Vehicle finishedVehicle = currentVehicle;

        currentVehicle = null;
        pendingEnd = null;

        return finishedVehicle;
    }
}