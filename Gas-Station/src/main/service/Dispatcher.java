package service;

import datastructure.VehicleQueue;
import model.Event;
import model.Pump;
import model.Vehicle;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// Assigns waiting vehicles to available pumps.
public class Dispatcher {

    private final List<Pump> pumps;

    // Creates a dispatcher with pumps ordered by their IDs.
    public Dispatcher(List<? extends Pump> pumps) {
        if (pumps == null || pumps.isEmpty()) {
            throw new IllegalArgumentException("At least one pump is required.");
        }

        List<Pump> sortedPumps = new ArrayList<>(pumps);

        if (sortedPumps.stream().anyMatch(pump -> pump == null)) {
            throw new IllegalArgumentException("Pump list cannot contain null.");
        }

        sortedPumps.sort(Comparator.comparingInt(Pump::id));

        for (int i = 1; i < sortedPumps.size(); i++) {
            if (sortedPumps.get(i - 1).id() == sortedPumps.get(i).id()) {
                throw new IllegalArgumentException("Pump IDs must be unique.");
            }
        }

        this.pumps = List.copyOf(sortedPumps);
    }

    // Assigns waiting vehicles to free pumps in FIFO order.
    public List<Event> dispatch(VehicleQueue queue, long now) {
        if (queue == null) {
            throw new IllegalArgumentException("Vehicle queue is required.");
        }
        if (now < 0) {
            throw new IllegalArgumentException("Current time cannot be negative.");
        }

        // Validate the entire affected prefix before mutating any FuelPump or queue node.
        if (queue.isEmpty()) return List.of();
        var candidates = queue.snapshot().iterator();
        for (Pump pump : pumps) {
            if (!candidates.hasNext()) break;
            if (!pump.isBusy()) Event.end(candidates.next(), pump.id(), now);
        }

        List<Event> completionEvents = new ArrayList<>();

        for (Pump pump : pumps) {
            if (queue.isEmpty()) {
                break;
            }

            if (!pump.isBusy()) {
                Vehicle nextVehicle = queue.peek().orElseThrow();

                Event completionEvent = pump.start(nextVehicle, now);

                queue.dequeue();
                completionEvents.add(completionEvent);
            }
        }

        return List.copyOf(completionEvents);
    }

    // Returns the pumps in ascending ID order.
    public List<Pump> pumps() {
        return pumps;
    }
}
