
package presentation;

import model.Event;
import model.Pump;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// Displays the current status of all fuel pumps.
public class PumpDisplay {

    // Creates a formatted text representation of pump statuses.
    public String render(List<? extends Pump> pumps) {
        if (pumps == null) {
            throw new IllegalArgumentException("Pump list is required.");
        }

        List<Pump> sortedPumps = new ArrayList<>(pumps);

        if (sortedPumps.stream().anyMatch(pump -> pump == null)) {
            throw new IllegalArgumentException("Pump list cannot contain null.");
        }

        sortedPumps.sort(Comparator.comparingInt(Pump::id));

        StringBuilder output = new StringBuilder();
        output.append("Pump Status\n");
        output.append("-----------\n");

        for (Pump pump : sortedPumps) {
            output.append("Pump ").append(pump.id()).append(": ");

            if (pump.isBusy()) {
                Event end = pump.pendingEnd().orElseThrow();

                output.append("BUSY")
                        .append(" | Vehicle: ").append(end.vehicle().id())
                        .append(" | Finish time: ").append(end.time());
            } else {
                output.append("FREE");
            }

            output.append(System.lineSeparator());
        }

        return output.toString();
    }
}
