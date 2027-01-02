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
    private final javafx.scene.image.ImageView surface = new javafx.scene.image.ImageView();
    private javafx.scene.image.WritableImage pixels;

    /** Publish the latest completed worker frame on the FX thread. */
    public void present(Picture.Frame frame) {
        var image=frame.image();
        int w=image.getWidth(),h=image.getHeight();
        if (pixels==null || pixels.getWidth()!=w || pixels.getHeight()!=h) {
            pixels=new javafx.scene.image.WritableImage(w,h);
            surface.setImage(pixels);
        }
        var data=(java.awt.image.DataBufferInt)image.getRaster().getDataBuffer();
        pixels.getPixelWriter().setPixels(0,0,w,h,javafx.scene.image.PixelFormat.getIntArgbPreInstance(),
            data.getData(),0,w);
        rendered=frame.counts().rendered();
        surface.setVisible(true);
        canvas.setVisible(false);
        requestLayout();
    }

    public TreeCanvas() {
        surface.setVisible(false);
        surface.setManaged(false);
        getChildren().addAll(canvas,surface);
        setMinSize(0, 0);
    }

    public void display(List<Segment> input) {
        var candidate = List.copyOf(input);
        // Reject unrepresentable extents before replacing the last valid drawing.
        new Viewport(256, 256, 16).fit(candidate);
        canvas.setVisible(true);
        surface.setVisible(false);
        lines = candidate;
        requestLayout();
    }

    public int renderedCount() { return rendered; }

    @Override protected void layoutChildren() {
        double width = getWidth(), height = getHeight();
        if (surface.isVisible()) {
            surface.setFitWidth(width);
            surface.setFitHeight(height);
            surface.setPreserveRatio(true);
            return;
        }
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
