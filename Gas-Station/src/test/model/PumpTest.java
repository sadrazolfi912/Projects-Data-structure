
package model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// Tests the pump behavior.
class PumpTest {

    // Tests pump creation.
    @Test
    void shouldCreateFreePump() {
        Pump pump = new Pump(1);

        assertEquals(1, pump.getId());
        assertFalse(pump.isBusy());
        assertNull(pump.getCurrentVehicleId());
    }

    // Tests service start.
    @Test
    void shouldStartService() {
        Pump pump = new Pump(1);

        pump.startService("V01", 100, 300);

        assertTrue(pump.isBusy());
        assertEquals("V01", pump.getCurrentVehicleId());
        assertEquals(100, pump.getServiceStartTime());
        assertEquals(400, pump.getServiceEndTime());
    }

    // Tests service completion.
    @Test
    void shouldFinishService() {
        Pump pump = new Pump(1);

        pump.startService("V01", 100, 300);
        pump.finishService(400);

        assertFalse(pump.isBusy());
        assertNull(pump.getCurrentVehicleId());
    }

    // Tests invalid pump ID.
    @Test
    void shouldRejectInvalidPumpId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Pump(0)
        );
    }

    // Tests starting service on a busy pump.
    @Test
    void shouldRejectSecondService() {
        Pump pump = new Pump(1);

        pump.startService("V01", 100, 300);

        assertThrows(
                IllegalStateException.class,
                () -> pump.startService("V02", 200, 300)
        );
    }

    // Tests finishing service too early.
    @Test
    void shouldRejectEarlyFinish() {
        Pump pump = new Pump(1);

        pump.startService("V01", 100, 300);

        assertThrows(
                IllegalArgumentException.class,
                () -> pump.finishService(399)
        );
    }
}
