package renderer;

import java.io.*;
import java.util.Locale;

/** Streaming SVG. Only the current path chunk and output buffer are retained. */
final class VectorInk implements Plot.Ink {
    private final Writer out;
    private String stroke;
    private int pending;
    VectorInk(Writer writer) { out=writer; }
    private void emit(String line) {
        try { out.write(line); } catch (IOException e) { throw new UncheckedIOException(e); }
    }
    static String rgb(int value) { return String.format(Locale.ROOT,"#%06x",value); }
    private static String num(double x) { return Double.toString(Math.rint(x*1e6)/1e6); }
    void flush() {
        if (pending>0) emit("\"/>\n");
        pending=0;
    }
    public void style(int color,double thickness) {
        flush();
        stroke="<path stroke=\""+rgb(color)+"\" stroke-width=\""+num(thickness)+"\" fill=\"none\" d=\"";
    }
    public void line(double x,double y,double u,double v) {
        if (pending==0) emit(stroke);
        emit("M"+num(x)+" "+num(y)+(x==u?"V"+num(v):"H"+num(u)));
        if (++pending==512) flush();
    }
    public void circle(double x,double y,double r,int fill,int outline) {
        flush();
        emit("<circle cx=\""+num(x)+"\" cy=\""+num(y)+"\" r=\""+r+"\" stroke=\""+rgb(outline)+
            "\" stroke-width=\"1.5\" fill=\""+rgb(fill)+"\"/>\n");
    }
    public void text(String s,double x,double y,double size,int color,int paper) {
        flush();
        String edge=paper<0?"":" paint-order=\"stroke\" stroke=\""+rgb(paper)+"\" stroke-width=\"3\"";
        emit("<text x=\""+num(x)+"\" y=\""+num(y)+"\" text-anchor=\"middle\" dominant-baseline=\"central\""+
            edge+" font-family=\"Segoe UI,sans-serif\" font-size=\""+size+"\" fill=\""+rgb(color)+"\">"+
            s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;")+"</text>\n");
    }
}
