package algorithm;

import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Test recursive H-Tree generation.
class HTreeGeneratorTest {

    private final HTreeGenerator generator = new HTreeGenerator();

    // Check the number of generated H shapes.
    @Test
    void generatesCorrectShapeCount() {
        assertEquals(1, generator.generate(0, 0, 100, 1).size());
        assertEquals(5, generator.generate(0, 0, 100, 2).size());
        assertEquals(21, generator.generate(0, 0, 100, 3).size());
        assertEquals(85, generator.generate(0, 0, 100, 4).size());
    }

    // Check the root H shape.
    @Test
    void generatesCorrectRootShape() {
        List<HShape> shapes = generator.generate(10, 20, 80, 3);

        HShape root = shapes.get(0);

        assertEquals(10, root.x());
        assertEquals(20, root.y());
        assertEquals(80, root.length());
        assertEquals(3, root.depth());
    }

    // Check child depth and length.
    @Test
    void generatesSmallerChildren() {
        List<HShape> shapes = generator.generate(0, 0, 100, 2);

        for (int i = 1; i < shapes.size(); i++) {
            assertEquals(1, shapes.get(i).depth());
            assertEquals(100 / Math.sqrt(2), shapes.get(i).length(), 0.000001);
        }
    }

    // Reject invalid depth.
    @Test
    void rejectsInvalidDepth() {
        assertThrows(
                IllegalArgumentException.class,
                () -> generator.generate(0, 0, 100, 0)
        );
    }
}