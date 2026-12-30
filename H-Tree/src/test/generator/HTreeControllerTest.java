package generator;

import algorithm.HShape;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

// Test the H-Tree controller.
class HTreeControllerTest {

    // Check that generated shapes reach the renderer.
    @Test
    void sendsGeneratedShapesToRenderer() {
        HTreeController controller = new HTreeController();
        AtomicReference<List<HShape>> received = new AtomicReference<>();

        controller.render(0, 0, 100, 2, received::set);

        assertNotNull(received.get());
        assertEquals(5, received.get().size());
    }

    // Reject a missing renderer.
    @Test
    void rejectsNullRenderer() {
        HTreeController controller = new HTreeController();

        assertThrows(
                IllegalArgumentException.class,
                () -> controller.render(0, 0, 100, 2, null)
        );
    }

    // Reject invalid depth.
    @Test
    void rejectsInvalidDepth() {
        HTreeController controller = new HTreeController();

        assertThrows(
                IllegalArgumentException.class,
                () -> controller.render(0, 0, 100, 8, shapes -> {})
        );
    }
}