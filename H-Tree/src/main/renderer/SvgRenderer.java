package renderer;

import geometry.Point;
import geometry.Segment;
import geometry.Viewport;

import java.util.List;

public final class SvgRenderer {
  public String render(List<Segment> lines, int width, int height, int padding) {
    var fitted = new Viewport(width, height, padding).fit(lines);
    var out =
        new StringBuilder(
            "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\""
                + width
                + "\" height=\""
                + height
                + "\" stroke=\"#174869\" stroke-width=\"1.5\">\n");
    for (Segment line : fitted) {
      out.append("<line");
      int i = 1;
      for (Point point : List.of(line.a(), line.b())) {
        out.append(" x").append(i).append("=\"").append(point.x()).append("\"")
           .append(" y").append(i).append("=\"").append(point.y()).append("\"");
        i++;
      }
      out.append("/>\n");
    }
    return out.append("</svg>").toString();
  }
}
