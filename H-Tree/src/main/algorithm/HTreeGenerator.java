package algorithm;

import model.InputValidator;
import java.util.ArrayList;
import java.util.List;

// Generate H-Tree shapes using recursion.
public class HTreeGenerator {

    // Generate all H shapes for the given input.
    public List<HShape> generate(double x, double y, double length, int depth) {
        InputValidator.validateLength(length);
        InputValidator.validateDepth(depth);

        List<HShape> shapes = new ArrayList<>();
        generateRecursive(x, y, length, depth, shapes);
        return shapes;
    }

    // Generate the current H and its four children.
    private void generateRecursive(
            double x, double y, double length,
            int depth, List<HShape> shapes) {

        if (depth == 0) {
            return;
        }

        shapes.add(new HShape(x, y, length, depth));

        double offset = length / 2.0;
        double childLength = length / Math.sqrt(2.0);

        // Generate the four child H shapes.
        generateRecursive(x - offset, y - offset, childLength, depth - 1, shapes);
        generateRecursive(x - offset, y + offset, childLength, depth - 1, shapes);
        generateRecursive(x + offset, y - offset, childLength, depth - 1, shapes);
        generateRecursive(x + offset, y + offset, childLength, depth - 1, shapes);
    }
}