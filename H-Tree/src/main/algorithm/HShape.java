package algorithm;

import geometry.Geometry;
import geometry.Point;
import model.InputValidator;

/** An emitted H always has three representable segments and positive remaining depth. */
public record HShape(double x, double y, double length, int depth) {
    public HShape {
        InputValidator.validateDepth(depth);
        new Geometry(new Point(x, y), length);
    }
}
