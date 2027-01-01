package geometry;

import java.util.List;

/** Uniform fit with a fixed screen-space margin, shared by Canvas and SVG. */
public record Viewport(double width, double height, double padding) {
    public Viewport {
        if (!Double.isFinite(width) || !Double.isFinite(height) || !Double.isFinite(padding)
                || padding < 1 || Math.min(width, height) <= 2 * padding)
            throw new IllegalArgumentException("Invalid viewport");
    }

    public List<Segment> fit(List<Segment> lines) {
        if (lines.isEmpty()) return List.of();
        double minX = Double.POSITIVE_INFINITY, minY = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY, maxY = Double.NEGATIVE_INFINITY;
        for (var line : lines) {
            for (var point : List.of(line.a(), line.b())) {
                minX = Math.min(minX, point.x());
                minY = Math.min(minY, point.y());
                maxX = Math.max(maxX, point.x());
                maxY = Math.max(maxY, point.y());
            }
        }
        double dx = maxX - minX, dy = maxY - minY;
        double span = Math.max(dx, dy);
        if (!Double.isFinite(span)) throw new IllegalArgumentException("Unrepresentable extent");
        double unit = span == 0 ? 1 : span;
        double scale = span == 0 ? 1 :
                Math.min((width - 2 * padding) / (dx / unit), (height - 2 * padding) / (dy / unit));
        Point origin = new Point(minX + dx / 2, minY + dy / 2);
        return lines.stream().map(line -> new Segment(
                project(line.a(), origin, unit, scale), project(line.b(), origin, unit, scale))).toList();
    }

    private Point project(Point p, Point origin, double unit, double scale) {
        return new Point(width / 2 + (p.x() - origin.x()) / unit * scale,
                         height / 2 + (p.y() - origin.y()) / unit * scale);
    }
}
