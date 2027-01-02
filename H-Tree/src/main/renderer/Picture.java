package renderer;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import geometry.Camera;
import geometry.Point;
import java.util.Locale;
import static java.lang.Math.*;

/** All rasterization is off the JavaFX thread. A frame is published only after drawing finishes. */
public final class Picture implements Plot.Ink {
    public record Frame(BufferedImage image,Plot.Counts counts,double millis) {}
    private final Graphics2D g;
    private final Line2D.Double line=new Line2D.Double();
    private Picture(Graphics2D g) { this.g=g; }
    public static Frame render(Plot.Scene scene,double density,boolean preview) {
        long start=System.nanoTime();
        Camera c=scene.camera();
        if (!(density>=.25 && density<=6 && c.width()*c.height()*density*density<=16_000_000))
            throw new IllegalArgumentException("Invalid raster size");
        int w=(int)round(c.width()*density), h=(int)round(c.height()*density);
        var image=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB_PRE);
        var g=image.createGraphics();
        try {
            g.scale(density,density);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS,RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL,RenderingHints.VALUE_STROKE_PURE);
            var picture=new Picture(g);
            var plot=new Plot(scene,picture);
            if (scene.options().background()) {
                g.setColor(new Color(plot.paper));g.fillRect(0,0,(int)ceil(c.width()),(int)ceil(c.height()));
            }
            var counts=plot.draw(preview);
            if (preview) picture.overlay(scene,plot);
            return new Frame(image,counts,(System.nanoTime()-start)/1e6);
        } finally { g.dispose(); }
    }

    public void style(int rgb,double thickness) {
        g.setColor(new Color(rgb));g.setStroke(new BasicStroke((float)thickness,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
    }
    public void line(double x,double y,double u,double v) {
        line.setLine(x,y,u,v);g.draw(line);
    }
    public void circle(double x,double y,double r,int fill,int outline) {
        var shape=new Ellipse2D.Double(x-r,y-r,2*r,2*r);
        g.setColor(new Color(fill));g.fill(shape);
        style(outline,1.5);g.draw(shape);
    }
    public void text(String label,double x,double y,double size,int color,int paper) {
        g.setFont(new Font("Segoe UI",Font.PLAIN,(int)round(size)));
        var metrics=g.getFontMetrics();
        int width=metrics.stringWidth(label);
        if (paper>=0) {
            g.setColor(new Color(paper));
            g.fillRoundRect((int)(x-width/2.-2),(int)y-7,width+4,15,4,4);
        }
        g.setColor(new Color(color));
        g.drawString(label,(float)(x-width/2.),(float)(y+(metrics.getAscent()-metrics.getDescent())/2.));
    }
    private void panel(int x,int y,int w,int h,Plot p) {
        g.setColor(new Color(p.oDark()?0x202c40:0xf9fafc));
        g.fillRoundRect(x,y,w,h,10,10);
        style(p.oDark()?0x34445b:0xcad2dc,1);
        g.drawRoundRect(x,y,w,h,10,10);
    }

    private void overlay(Plot.Scene scene,Plot plot) {
        Camera c=scene.camera();
        var tree=scene.tree();
        if (tree==null) {
            style(plot.axis,.85);
            g.setStroke(new BasicStroke(.9f,0,0,10,new float[]{3,3},0));
            double r=c.scale()*200;
            g.draw(new Rectangle2D.Double(c.sx(0)-r,c.sy(0)-r,2*r,2*r));
        }
        String info="Zoom: "+Plot.n(100*c.zoom())+"%   |   Center: "+Plot.pair(c.center())+
            "   |   Scale: "+String.format(Locale.ROOT,"%.3f",c.scale())+(tree==null?"":"   |   Depth: "+tree.depth());
        g.setFont(new Font("Segoe UI",Font.PLAIN,11));
        int width=g.getFontMetrics().stringWidth(info)+19, right=(int)c.width()-10;
        panel(right-width,9,width,23,plot);
        text(info,right-width/2.,20,11,plot.text,-1);
        if (tree==null || tree.depth()==0 || c.zoom()<1.5) return;
        panel(Camera.MAP_X,Camera.MAP_Y,Camera.MAP_W,Camera.MAP_H,plot);
        var map=c.overview();
        g.translate(Camera.MAP_X,Camera.MAP_Y);
        g.clipRect(1,1,Camera.MAP_W-2,Camera.MAP_H-2);
        // Keep only the first four levels for a legible 138 px overview.
        style(scene.options().dark()?0x59acff:0x325fc7,.65);
        for(int l=0;l<min(4,tree.depth());l++) for (int i=0;i<tree.count(l);i++) {
            double x=map.sx(tree.x(l,i)),y=map.sy(tree.y(l,i)),r=map.scale()*tree.length(l)/2;
            line(x-r,y,x+r,y);line(x-r,y-r,x-r,y+r);line(x+r,y-r,x+r,y+r);
        }
        Point a=map.screen(c.world(0,0)), b=map.screen(c.world(c.width(),c.height()));
        var rect=new Rectangle2D.Double(a.x(),a.y(),b.x()-a.x(),b.y()-a.y());
        g.setColor(new Color(244,82,70,42));g.fill(rect);
        style(0xe35b50,1.4);g.draw(rect);
    }
}
