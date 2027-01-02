package renderer;

import geometry.Segment;
import geometry.Viewport;
import java.util.List;
import javafx.scene.canvas.Canvas;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;

public final class TreeCanvas extends Region {
    private final Canvas canvas = new Canvas();
    private List<Segment> lines = List.of();
    private int rendered;

    public TreeCanvas() {
        getChildren().add(canvas);
        setMinSize(0, 0);
    }

    public void display(List<Segment> input) {
        var candidate = List.copyOf(input);
        // Reject unrepresentable extents before replacing the last valid drawing.
        new Viewport(256, 256, 16).fit(candidate);
        lines = candidate;
        requestLayout();
    }

    public int renderedCount() { return rendered; }

    @Override protected void layoutChildren() {
        double width = getWidth(), height = getHeight();
        canvas.setWidth(width);
        canvas.setHeight(height);
        var g = canvas.getGraphicsContext2D();
        g.setFill(Color.web("#f5f9fa"));
        g.fillRect(0, 0, width, height);
        rendered = 0;
        if (Math.min(width, height) <= 32) return;
        var fitted = new Viewport(width, height, 16).fit(lines);
        g.setStroke(Color.web("#075c70"));
        g.setLineWidth(lines.size() > 1000 ? 0.65 : 1.6);
        for (var line : fitted) {
            g.strokeLine(line.a().x(), line.a().y(), line.b().x(), line.b().y());
            rendered++;
        }
    }
}
