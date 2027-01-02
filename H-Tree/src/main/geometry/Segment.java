package geometry;

import java.util.Objects;

public record Segment(Point a, Point b) {
  public Segment {
    Objects.requireNonNull(a);
    Objects.requireNonNull(b);
  }
}
