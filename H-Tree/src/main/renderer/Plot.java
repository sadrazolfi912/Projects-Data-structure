package renderer;

import geometry.Camera;
import geometry.Fractal;
import geometry.Point;
import java.util.*;
import java.util.concurrent.CancellationException;

import static java.lang.Math.*;

/** Screen and both file formats share clipping, geometry, grid and label placement. */
public final class Plot {
    public record Options(boolean dark,boolean grid,boolean axes,boolean vertices,boolean labels,boolean background) {
        public static Options defaults() { return new Options(false,true,true,true,true,true); }
    }
    public record Scene(Fractal tree,Camera camera,Options options,Point selection,double progress) {
        public Scene {
            Objects.requireNonNull(camera);
            Objects.requireNonNull(options);
            if (!(progress>=0 && progress<=1)) throw new IllegalArgumentException("Invalid progress");
        }
    }
    public record Counts(int visible,int rendered) {}
    interface Ink {
        void style(int rgb,double thickness);
        void line(double x,double y,double u,double v);
        void circle(double x,double y,double r,int fill,int outline);
        void text(String label,double x,double y,double size,int color,int paper);
    }
    private final Scene scene;
    private final Ink ink;
    private final Camera c;
    private final Fractal t;
    private final Options o;
    final int paper,axis,text,minor,major;
    private final double w,h;
    private int visible,rendered;
    private final List<Runnable> ticks=new ArrayList<>();
    private final List<double[]> reserved=new ArrayList<>();

    Plot(Scene scene,Ink ink) {
        this.scene=scene;this.ink=ink;
        t=scene.tree();c=scene.camera();o=scene.options();
        w=c.width();h=c.height();
        paper=o.dark()?0x151d2b:0xffffff;
        axis=o.dark()?0x63748b:0x98a5b4;
        text=o.dark()?0xc4d4e8:0x334256;
        minor=o.dark()?0x222e40:0xeff1f4;
        major=o.dark()?0x303f54:0xdce1e8;
    }

    public static String n(double x) {
        if (abs(x)<.005) return "0";
        return String.format(Locale.ROOT,"%.2f",x).replaceFirst("\\.?0+$","");
    }
    public static String pair(Point p) { return "("+n(p.x())+", "+n(p.y())+")"; }

    boolean oDark() { return o.dark(); }

    Counts draw(boolean preview) {
        if (preview) {
            reserve(w-321,4,320,34);
            if (c.zoom()>=1.5) reserve(6,5,148,116);
        }
        grid();
        if (t!=null && t.depth()>0) {
            // Paint parents last to preserve the construction at dense intersections.
            int limit=preview ? min(t.depth(),7+(int)floor(log(max(1,c.zoom()))/log(2))) : t.depth();
            for (int l=t.depth()-1;l>=0;l--) level(l,limit);
            annotate();
        }
        ticks.forEach(Runnable::run);
        return new Counts(visible,rendered);
    }

    private void level(int l,int limit) {
        double scale=c.scale(), half=scale*t.length(l)/2;
        double reveal=Math.clamp(scene.progress()*t.depth()-l,0,1);
        // Sample one H per block beyond the live detail budget. File exports use limit == depth.
        int stride=l<limit?1:1 << (2*(l-limit+1));
        int count=t.count(l), shown=(int)ceil(count*reveal);
        int[] light={0x193994,0x2454c1,0x3268df,0x4e80e8,0x8faef0,0xb1c9f8,0xc9dcfb,0xc3d7fa,0xd4e3fa,0xdeeafa};
        int[] dark={0x55caff,0x397bf0,0x388dea,0x2989ce,0x266099,0x224e7e,0x203e68,0x203856,0x1c304c,0x1b2b42};
        double thickness=switch(l) {
            case 0 -> 3; case 1 -> 2.6; case 2 -> 1.95; case 3 -> 1.25;
            default -> max(.36,1.05-.14*(l-3));
        };
        ink.style((o.dark()?dark:light)[l],thickness*min(1.45,max(.7,sqrt(c.zoom()))));
        for (int i=0;i<count;i++) {
            if ((i&1023)==0) check();
            double x=w/2+(t.x(l,i)-c.center().x())*scale;
            double y=h/2-(t.y(l,i)-c.center().y())*scale;
            double a=x-half,b=x+half,top=y-half,bottom=y+half;
            if (b<0 || a>w || bottom<0 || top>h) continue;
            boolean paint=i<shown && (stride==1 || i%stride==Integer.remainderUnsigned(
                    Integer.rotateLeft((i/stride)*0x9e3779b9,13),stride));
            if (y>=0 && y<=h) stroke(a,y,b,y,paint);
            if (a>=0 && a<=w) stroke(a,bottom,a,top,paint);
            if (b>=0 && b<=w) stroke(b,bottom,b,top,paint);
        }
    }
    static void check() { if (Thread.currentThread().isInterrupted()) throw new CancellationException(); }
    private void stroke(double a,double b,double x,double y,boolean paint) {
        visible++;
        if (paint) { ink.line(a,b,x,y);rendered++; }
    }

    private void tick(String value,double x,double y) {
        ticks.add(() -> label(value,x,y,11));
    }

    private void grid() {
        boolean dense=t!=null && t.depth()>=3;
        reserve(10,h-70,65,66);
        double x0=c.sx(0), y0=c.sy(0);
        double rough=105/c.scale();
        double unit=pow(10,floor(log10(rough)));
        double ratio=rough/unit;
        double step=unit*(ratio<1.6?1:ratio<2.8?2:ratio<4?2.5:ratio<7?5:10);
        double spacing=c.scale()*step/5;
        for (int axisIndex=0;axisIndex<2;axisIndex++) {
            boolean vertical=axisIndex==0;
            double origin=vertical?x0:y0, end=vertical?w:h;
            long first=(long)ceil(-origin/spacing);
            for (long i=first;i<=(long)floor((end-origin)/spacing);i++) {
                double pos=origin+i*spacing;
                boolean big=i%5==0;
                if (o.grid()) {
                    ink.style(big?major:minor,big?1:.8);
                    if (vertical) ink.line(pos,0,pos,h); else ink.line(0,pos,w,pos);
                }
                if (!big || i==0 || !o.axes()) continue;
                ink.style(axis,1);
                if (vertical) {
                    ink.line(pos,y0-4,pos,y0+4);
                    if (t==null || dense || Math.abs(pos-x0)>c.scale()*t.radius()+12)
                        tick(n(i*step/5),pos,dense?h-11:Math.clamp(y0+14,13,h-11));
                } else {
                    ink.line(x0-4,pos,x0+4,pos);
                    tick(n(-i*step/5),dense?24:Math.clamp(x0-18,24,w-26),pos);
                }
            }
        }
        if (!o.axes()) return;
        ink.style(axis,1.25);
        ink.line(0,y0,w,y0);ink.line(x0,0,x0,h);
        arrow(w-2,y0,true);arrow(x0,2,false);
        ink.circle(x0,y0,2,axis,axis);
        ink.line(27,h-27,55,h-27);ink.line(27,h-27,27,h-55);
        arrow(55,h-27,true);arrow(27,h-55,false);
        ink.text("X",66,h-27,11,text,-1);ink.text("Y",27,h-66,11,text,-1);
    }
    private void arrow(double x,double y,boolean right) {
        for(int i=1;i<=7;i++) {
            double r=i*.52;
            if (right) ink.line(x-i,y-r,x-i,y+r);
            else ink.line(x-r,y+i,x+r,y+i);
        }
    }

    private void reserve(double x,double y,double width,double height) {
        reserved.add(new double[]{x,y,x+width,y+height});
    }
    private void label(String s,double x,double y,double size) {
        double r=s.length()*size*.265+5;
        if (x<r || x>w-r || y<10 || y>h-9) return;
        for (var b:reserved)
            if (x+r>b[0] && x-r<b[2] && y+8>b[1] && y-8<b[3]) return;
        reserve(x-r,y-8,2*r,16);
        ink.text(s,x,y,size,text,o.background()?paper:-1);
    }

    /** Pick from the same pedagogical levels as the displayed markers. */
    public static Point pick(Fractal tree,Camera camera,double x,double y) {
        if (tree==null) return null;
        Point best=null;
        double distance=10;
        for (var point:vertices(tree,camera,1)) {
            double d=hypot(camera.sx(point.x())-x,camera.sy(point.y())-y);
            if (d<distance) { best=point;distance=d; }
        }
        return best;
    }
    private static Set<Point> vertices(Fractal tree,Camera camera,double progress) {
        var result=new LinkedHashSet<Point>();
        int levels=min(tree.depth(),camera.zoom()>=2?3:2);
        for (int l=0;l<levels;l++) {
            int shown=(int)ceil(tree.count(l)*Math.clamp(progress*tree.depth()-l,0,1));
            for(int i=0;i<shown;i++) {
                var shape=tree.shape(l,i);
                result.add(shape.center());
                for(var line:shape.segments()) { result.add(line.a());result.add(line.b()); }
            }
        }
        return result;
    }

    private void annotate() {
        if (scene.progress()==0) return;
        if (o.vertices()) for (var p:vertices(t,c,scene.progress())) {
            boolean selected=p.equals(scene.selection());
            ink.circle(c.sx(p.x()),c.sy(p.y()),selected?6:c.zoom()>=2?5:4,
                    selected?0xf9ad39:o.dark()?0x5ed3ff:0x477cee,o.dark()?0x2e80e9:0x153992);
        }
        if (!o.labels()) return;
        var selected=scene.selection();
        if (selected!=null) {
            double x=c.sx(selected.x()),y=c.sy(selected.y());
            label("Vertex "+pair(selected),x,y-20,12);
        }
        boolean zoom=c.zoom()>=1.5;
        for (int l=0;l<min(t.depth(),zoom?3:1);l++) {
            if (scene.progress()*t.depth()<=l) break;
            for (int i=0;i<t.count(l);i++) {
                var p=t.shape(l,i).center();
                double x=c.sx(p.x()),y=c.sy(p.y());
                if (l==0) {
                    label(pair(p),x,y-14,11.5);
                    label("L = "+n(t.length(l)),x,y+16,11.5);
                } else if (x>=0 && x<w && y>=0 && y<h && (l==1 || c.zoom()>=3)) {
                    label("L"+(l+1)+" = "+n(t.length(l))+" px",x+(x>w-120?-58:58),y+14,11.5);
                }
                if (l<2) for (var child:t.shape(l,i).children()) {
                    var q=child.center();
                    double cy=c.sy(q.y()),cx=c.sx(q.x());
                    if (q.equals(selected) || cy<0 || cy>h || cx<0 || cx>w) continue;
                    double offset=cy<52?17:cy>h-46?-17:q.y()>p.y()?-15:16;
                    label(pair(q),cx,cy+offset,11.5);
                }
            }
        }
    }
}
