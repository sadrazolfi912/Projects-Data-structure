package geometry;

import algorithm.HShape;
import algorithm.HTreeGenerator;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import renderer.SvgRenderer;
import static org.junit.jupiter.api.Assertions.*;

class GeometryTest {
    private final Drawing drawing = new Drawing();
    private final Geometry root = new Geometry(new Point(10, -5), 100);

    @Test void exactEndpointsAndSymmetry() {
        assertEquals(List.of(
            new Segment(new Point(-40,-5), new Point(60,-5)),
            new Segment(new Point(-40,-55), new Point(-40,45)),
            new Segment(new Point(60,-55), new Point(60,45))), root.segments());
        assertThrows(NullPointerException.class, () -> new Segment(root.center(), null));
        assertThrows(IllegalArgumentException.class, () -> new Point(0, Double.NaN));
    }

    @Test void hScaleAndCentersMatchGeneratorRecursively() {
        var shapes = new HTreeGenerator().generate(10,-5,100,3);
        assertEquals(21, shapes.size());
        for (int i=0; i<4; i++) {
            var child = root.children().get(i);
            assertEquals(100 / Math.sqrt(2), child.side(), 1e-12);
            assertEquals(50, Math.abs(child.center().x() - 10));
            assertEquals(50, Math.abs(child.center().y() + 5));
            int index = 1 + i * 5;
            assertShape(child, shapes.get(index));
            for (int j=0; j<4; j++) assertShape(child.children().get(j), shapes.get(index+j+1));
        }
    }

    private void assertShape(Geometry model, HShape shape) {
        assertEquals(model.center(), new Point(shape.x(), shape.y()));
        assertEquals(model.side(), shape.length(), 1e-12);
    }

    @Test void hZeroIsEmptyAtDrawingBoundary() {
        drawing.generate(0,0,10,0, lines -> assertTrue(lines.isEmpty()));
        assertThrows(IllegalArgumentException.class, () -> model.InputValidator.validateDepth(0));
        for (int depth : new int[]{-1,8})
            assertThrows(IllegalArgumentException.class, () -> drawing.generate(0,0,10,depth, lines -> fail()));
    }

    @Test void hFiniteRejectsBeforeDelivery() {
        for (double size : new double[]{0, -1, Double.NaN, Double.POSITIVE_INFINITY,
                Double.MIN_VALUE, Double.MAX_VALUE})
            assertThrows(IllegalArgumentException.class, () -> drawing.generate(0,0,size,4, lines -> fail()));
        assertThrows(IllegalArgumentException.class,
                () -> drawing.generate(Double.MAX_VALUE,0,10,1, lines -> fail()));
        assertThrows(IllegalArgumentException.class,
                () -> Drawing.segments(List.of(new HShape(0,Double.NaN,10,1))));
    }

    @Test void allDepthsFitWideAndNarrowViews() {
        for (int d=1; d<=7; d++) {
            var result = new AtomicReference<List<Segment>>();
            drawing.generate(0,0,d * 0.125,d,result::set);
            assertEquals((1 << (2*d)) - 1, result.get().size());
            for (int width : new int[]{90, 400, 900}) {
                var fit = new Viewport(width, 400, 12).fit(result.get());
                for (var line : fit) {
                    for (var p : List.of(line.a(), line.b())) {
                        assertTrue(p.x() >= 12-1e-8 && p.x() <= width-12+1e-8);
                        assertTrue(p.y() >= 12-1e-8 && p.y() <= 388+1e-8);
                    }
                }
            }
        }
    }

    @Test void projectionKeepsCenterAndUniformScale() {
        var lines = new Viewport(200,100,10).fit(root.segments());
        assertEquals(new Segment(new Point(60,50), new Point(140,50)), lines.getFirst());
        assertEquals(new Segment(new Point(60,10), new Point(60,90)), lines.get(1));
        assertThrows(IllegalArgumentException.class, () -> new Viewport(20,20,10));
        assertThrows(IllegalArgumentException.class, () -> new Viewport(20,Double.NaN,1));
    }

    @Test void tinyFiniteShapeSurvivesResize() {
        var lines = new Geometry(new Point(0,0), 1e-307).segments();
        var wide = new Viewport(2000, 1000, 10).fit(lines);
        assertEquals(510, wide.getFirst().a().x(), 1e-9);
        assertEquals(1490, wide.getFirst().b().x(), 1e-9);
        assertTrue(new Viewport(60,60,10).fit(List.of()).isEmpty());
    }

    @Test void svgSharesFitAndHandlesEmptyDrawing() {
        var r = new SvgRenderer();
        assertTrue(r.render(root.segments(),200,100,10).contains("x1=\"60.0\" y1=\"10.0\""));
        assertFalse(r.render(List.of(),20,20,1).contains("<line"));
    }
}
