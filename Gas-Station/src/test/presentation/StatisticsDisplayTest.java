package presentation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// Tests the simulation statistics display.
class StatisticsDisplayTest {

    // Tests that all statistics are displayed correctly.
    @Test
    void shouldDisplayStatistics() {
        StatisticsDisplay display = new StatisticsDisplay();

        String result = display.render(10, 35, 200);

        assertTrue(result.contains("Completed vehicles: 10"));
        assertTrue(result.contains("Total waiting time: 35 seconds"));
        assertTrue(result.contains("Average waiting time: 3.50 seconds"));
        assertTrue(result.contains("Total pump busy time: 200 seconds"));
    }

    // Tests that average waiting time is zero when no vehicles are completed.
    @Test
    void shouldDisplayZeroAverageWhenNoVehiclesAreCompleted() {
        StatisticsDisplay display = new StatisticsDisplay();

        String result = display.render(0, 0, 0);

        assertTrue(result.contains("Average waiting time: 0.00 seconds"));
    }

    // Tests that average waiting time is calculated correctly.
    @Test
    void shouldCalculateAverageWaitingTime() {
        StatisticsDisplay display = new StatisticsDisplay();

        String result = display.render(4, 10, 100);

        assertTrue(result.contains("Average waiting time: 2.50 seconds"));
    }

    // Tests that negative statistics are rejected.
    @Test
    void shouldRejectNegativeStatistics() {
        StatisticsDisplay display = new StatisticsDisplay();

        assertAll(
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> display.render(-1, 0, 0)
                ),
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> display.render(1, -1, 0)
                ),
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> display.render(1, 0, -1)
                )
        );
    }
}
