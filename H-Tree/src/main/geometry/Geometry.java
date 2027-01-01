package geometry;

import java.util.List;

public record Geometry(Point center, double side) {
  public Geometry {
    java.util.Objects.requireNonNull(center);
    if (!Double.isFinite(side) || side <= 0) throw new IllegalArgumentException();
    double half = side / 2;
    checkAxis(center.x(), half);
    checkAxis(center.y(), half);
  }

  private static void checkAxis(double origin, double half) {
    if (!Double.isFinite(origin - half) || !Double.isFinite(origin + half)
        || origin - half >= origin || origin + half <= origin)
      throw new IllegalArgumentException("Unrepresentable segment endpoints");
  }

  private Point corner(int x, int y) {
    return new Point(center.x() + x * side / 2, center.y() + y * side / 2);
  }

  public List<Segment> segments() {
    return List.of(
        new Segment(corner(-1, 0), corner(1, 0)),
        new Segment(corner(-1, -1), corner(-1, 1)),
        new Segment(corner(1, -1), corner(1, 1)));
  }

  public List<Geometry> children() {
    return List.of(corner(-1, -1), corner(-1, 1), corner(1, -1), corner(1, 1)).stream()
        .map(p -> new Geometry(p, side / Math.sqrt(2.0)))
        .toList();
  }
}
