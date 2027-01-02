package algorithm;

import geometry.Geometry;
import geometry.Point;
import model.InputValidator;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.function.BiConsumer;

public final class HTreeGenerator {
    public List<HShape> generate(double x, double y, double length, int depth) {
        InputValidator.validateLength(length);
        var center = new Point(x, y);
        if (depth == 0) return List.of();
        InputValidator.validateDepth(depth);
        var result = new ArrayList<HShape>();
        generateRecursive(new Geometry(center, length), depth, result);
        return List.copyOf(result);
    }

    private void generateRecursive(Geometry h, int depth, List<HShape> shapes) {
        shapes.add(new HShape(h.center().x(), h.center().y(), h.side(), depth));
        if (depth > 1) {
            for (var child : h.children()) generateRecursive(child, depth - 1, shapes);
        }
    }
}
