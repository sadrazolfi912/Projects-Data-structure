package geometry;

import algorithm.HTreeGenerator;
import model.Parameters;

/** Immutable after construction. A center and the level side encode three exact segments. */
public final class Fractal {
    private final Parameters spec;
    private final double[][] coords;
    private final double[] side;
    private int shapes;
    private double radius;

    public Fractal(Parameters spec) {
        this.spec=spec;
        int depth=spec.depth();
        int expected=Parameters.expectedSegments(depth);
        long bytes=16L*(expected/3);
        if (bytes>Runtime.getRuntime().maxMemory()/4)
            throw new IllegalArgumentException("Insufficient heap for geometry");
        coords=new double[depth][];
        side=new double[depth];
        int[] used=new int[depth];
        for (int level=0;level<depth;level++) coords[level]=new double[2 << (2*level)];
        new HTreeGenerator().visit(0,0,spec.length(),depth,(h,d) -> {
            int level=depth-d;
            int k=used[level];
            double x=h.center().x(), y=h.center().y();
            coords[level][k]=x;
            coords[level][k+1]=y;
            used[level]+=2;
            side[level]=h.side();
            radius=Math.max(radius,Math.max(Math.abs(x),Math.abs(y))+h.side()/2);
            shapes++;
        });
        if (segments()!=expected) throw new IllegalStateException("Tree size mismatch");
        for (int i=0;i<depth;i++) if (used[i]!=coords[i].length)
            throw new IllegalStateException("Incomplete level");
    }

    public Parameters spec() { return spec; }
    public int shapes() { return shapes; }
    public int segments() { return Math.multiplyExact(shapes,3); }
    public int depth() { return spec.depth(); }
    public double radius() { return radius; }
    public int count(int level) { return coords[level].length/2; }
    public double x(int level,int index) { return coords[level][2*index]; }
    public double y(int level,int index) { return coords[level][2*index+1]; }
    public double length(int level) { return side[level]; }
    public Geometry shape(int level,int index) {
        return new Geometry(new Point(x(level,index),y(level,index)),side[level]);
    }
}
