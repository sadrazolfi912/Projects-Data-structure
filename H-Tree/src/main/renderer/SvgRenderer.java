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

  public Plot.Counts write(Plot.Scene scene,java.io.Writer out) throws java.io.IOException {
    var c=scene.camera();
    var ink=new VectorInk(out);
    var plot=new Plot(scene,ink);
    out.write("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\""+c.width()+"\" height=\""+c.height()+
        "\" viewBox=\"0 0 "+c.width()+" "+c.height()+"\" stroke-linecap=\"round\">\n");
    if (scene.options().background())
      out.write("<rect width=\"100%\" height=\"100%\" fill=\""+VectorInk.rgb(plot.paper)+"\"/>\n");
    out.write("<g id=\"construction\">\n");
    try {
      var counts=plot.draw(false);
      ink.flush();
      out.write("</g>\n</svg>\n");
      return counts;
    } catch (java.io.UncheckedIOException ex) {
      throw ex.getCause();
    }
  }
}
