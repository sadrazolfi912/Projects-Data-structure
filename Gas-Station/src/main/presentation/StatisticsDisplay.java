package presentation;

import java.util.Locale;

// Displays simulation statistics in a readable format.
public class StatisticsDisplay {

    // Creates a formatted report of simulation statistics.
    public String render(
            long completedVehicles,
            long totalWaitingTime,
            long totalPumpBusyTime
    ) {
        if (completedVehicles < 0
                || totalWaitingTime < 0
                || totalPumpBusyTime < 0) {
            throw new IllegalArgumentException(
                    "Statistics values cannot be negative."
            );
        }

        double averageWaitingTime = completedVehicles == 0
                ? 0.0
                : (double) totalWaitingTime / completedVehicles;

        StringBuilder output = new StringBuilder();

        output.append("Simulation Statistics\n");
        output.append("---------------------\n");

        output.append("Completed vehicles: ")
                .append(completedVehicles)
                .append(System.lineSeparator());

        output.append("Total waiting time: ")
                .append(totalWaitingTime)
                .append(" seconds")
                .append(System.lineSeparator());

        output.append("Average waiting time: ")
                .append(String.format(Locale.ROOT, "%.2f", averageWaitingTime))
                .append(" seconds")
                .append(System.lineSeparator());

        output.append("Total pump busy time: ")
                .append(totalPumpBusyTime)
                .append(" seconds")
                .append(System.lineSeparator());

        return output.toString();
    }
}
