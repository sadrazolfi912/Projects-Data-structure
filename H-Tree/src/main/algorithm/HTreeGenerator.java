package algorithm;

import geometry.Geometry;
import geometry.Point;
import model.InputValidator;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.function.BiConsumer;

public final class HTreeGenerator {
    public static final int MAX_STREAM_DEPTH = 10;

    /** Preserve the R03 object-list API and its memory limit. */
    public List<HShape> generate(double x, double y, double length, int depth) {
        if (depth != 0) InputValidator.validateDepth(depth);
        var result = new ArrayList<HShape>();
        visit(x,y,length,depth,(h,d) ->
            result.add(new HShape(h.center().x(), h.center().y(), h.side(), d)));
        return List.copyOf(result);
    }

    /** The second visitor argument is remaining depth, including the current H. */
    public void visit(double x, double y, double length, int depth, BiConsumer<Geometry,Integer> visitor) {
        InputValidator.validateLength(length);
        var center = new Point(x,y);
        if (depth < 0 || depth > MAX_STREAM_DEPTH) throw new IllegalArgumentException("Invalid depth");
        if (depth != 0) generateRecursive(new Geometry(center,length),depth,visitor);
    }

    private void generateRecursive(Geometry h, int depth, BiConsumer<Geometry,Integer> visitor) {
        if (Thread.currentThread().isInterrupted()) throw new CancellationException();
        visitor.accept(h,depth);
        if (depth > 1) {
            for (var child : h.children()) generateRecursive(child,depth-1,visitor);
        }
    }
}
