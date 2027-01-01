package model;

import java.util.Optional;

// Defines the common behavior of a fuel pump.
public interface Pump {

    // Returns the unique pump ID.
    int id();

    // Returns the pending service completion event, if the pump is busy.
    Optional<Event> pendingEnd();

    // Checks whether the pump is currently serving a vehicle.
    boolean isBusy();

    // Starts serving a vehicle and returns its completion event.
    Event start(Vehicle vehicle, long now);

    // Finishes the service represented by the given completion event.
    Vehicle finish(Event end);
}