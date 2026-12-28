package generator;

import algorithm.HTreeGenerator;
import algorithm.HShape;
import model.InputValidator;

import java.util.List;
import java.util.function.Consumer;

// Control H-Tree generation and send shapes to the renderer.
public class HTreeController {

    private final HTreeGenerator generator;

    // Create the controller with a generator.
    public HTreeController() {
        this.generator = new HTreeGenerator();
    }

    // Generate shapes and send them to the renderer.
    public void render(
            double x,
            double y,
            double length,
            int depth,
            Consumer<List<HShape>> renderer) {

        if (renderer == null) {
            throw new IllegalArgumentException("Renderer cannot be null.");
        }

        InputValidator.validateDepth(depth);
        InputValidator.validateLength(length);

        List<HShape> shapes = generator.generate(x, y, length, depth);
        renderer.accept(shapes);
    }
}