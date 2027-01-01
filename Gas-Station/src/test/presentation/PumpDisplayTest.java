package presentation;

import model.FuelPump;
import model.Vehicle;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Tests the pump status display.
class PumpDisplayTest {

    // Tests that free pumps are displayed correctly.
    @Test
    void shouldDisplayFreePump() {
        PumpDisplay display = new PumpDisplay();
        FuelPump pump = new FuelPump(1);

        String result = display.render(List.of(pump));

        assertTrue(result.contains("Pump 1: FREE"));
    }

    // Tests that busy pump details are displayed correctly.
    @Test
    void shouldDisplayBusyPumpDetails() {
        PumpDisplay display = new PumpDisplay();
        FuelPump pump = new FuelPump(2);
        Vehicle vehicle = new Vehicle(10, 0, 30);

        pump.start(vehicle, 5);

        String result = display.render(List.of(pump));

        assertTrue(result.contains("Pump 2: BUSY"));
        assertTrue(result.contains("Vehicle: 10"));
        assertTrue(result.contains("Finish time: 35"));
    }

    // Tests that pumps are displayed in ascending ID order.
    @Test
    void shouldDisplayPumpsInAscendingOrder() {
        PumpDisplay display = new PumpDisplay();

        String result = display.render(
                List.of(new FuelPump(3), new FuelPump(1), new FuelPump(2))
        );

        assertTrue(
                result.indexOf("Pump 1") < result.indexOf("Pump 2")
        );
        assertTrue(
                result.indexOf("Pump 2") < result.indexOf("Pump 3")
        );
    }

    // Tests that null pump lists are rejected.
    @Test
    void shouldRejectNullPumpList() {
        PumpDisplay display = new PumpDisplay();

        assertThrows(
                IllegalArgumentException.class,
                () -> display.render(null)
        );
    }

    // Tests that null elements in the pump list are rejected.
    @Test
    void shouldRejectNullPump() {
        PumpDisplay display = new PumpDisplay();

        assertThrows(
                IllegalArgumentException.class,
                () -> display.render(
                        java.util.Arrays.asList(new FuelPump(1), null)
                )
        );
    }
}
