package geometry;

import algorithm.HShape;
import generator.HTreeController;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import model.InputValidator;

/** Boundary between recursive shape generation and the drawing surface. */
public final class Drawing {
    private final HTreeController controller = new HTreeController();

    public void generate(double x, double y, double length, int depth, Consumer<List<Segment>> target) {
        if (target == null) throw new IllegalArgumentException("Missing drawing target");
        InputValidator.validateLength(length);
        var center = new Point(x, y);
        // An empty drawing is valid. User parameters still require positive depth.
        if (depth == 0) {
            target.accept(List.of());
            return;
        }
        InputValidator.validateDepth(depth);
        new Geometry(center, length);
        controller.render(x, y, length, depth, shapes -> target.accept(segments(shapes)));
    }

    public static List<Segment> segments(List<HShape> shapes) {
        var lines = new ArrayList<Segment>();
        for (var shape : shapes) {
            InputValidator.validateDepth(shape.depth());
            lines.addAll(new Geometry(new Point(shape.x(), shape.y()), shape.length()).segments());
        }
        return List.copyOf(lines);
    }
}
