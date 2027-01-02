package geometry;

/** Logical pixels. World Y increases upward, screen Y downward. */
public record Camera(double width,double height,double extent,double zoom,Point center) {
    public static final double MIN=.25, MAX=32;
    public static final int MAP_X=10, MAP_Y=10, MAP_W=138, MAP_H=105;
    public static final Point ORIGIN=new Point(0,0);

    public Camera {
        if (center==null || !(width>32 && width<=16384 && height>32 && height<=16384)
                || !(extent>=1 && extent<=1e8) || !(zoom>=MIN && zoom<=MAX)
                || Math.abs(center.x())>1e9 || Math.abs(center.y())>1e9)
            throw new IllegalArgumentException("Unsafe view dimensions or scale");
    }
    public static Camera fit(double w,double h,Fractal tree) {
        double radius=tree==null || tree.depth()==0 ? 0 : tree.radius();
        return new Camera(w,h,radius==0?400:radius,1,ORIGIN);
    }
    public static Camera initial(double w,double h,Fractal tree) {
        var fit=fit(w,h,tree);
        return new Camera(w,h,tree==null?fit.extent:Math.max(tree.spec().length(),fit.extent*1.12),1,ORIGIN);
    }
    public double scale() { return (Math.min(width,height)-Math.min(44,Math.min(width,height)*.12))/(2*extent)*zoom; }
    public double sx(double x) { return width/2+(x-center.x())*scale(); }
    public double sy(double y) { return height/2-(y-center.y())*scale(); }
    public Point screen(Point p) { return new Point(sx(p.x()),sy(p.y())); }
    public Point world(double x,double y) {
        return new Point(center.x()+(x-width/2)/scale(),center.y()-(y-height/2)/scale());
    }
    public Camera resize(double w,double h) { return new Camera(w,h,extent,zoom,center); }
    public Camera reset() { return new Camera(width,height,extent,1,ORIGIN); }
    public Camera at(Point p) { return new Camera(width,height,extent,zoom,p); }
    public Camera pan(double dx,double dy) { return at(world(width/2-dx,height/2-dy)); }
    public Camera zoomAt(double factor,double x,double y) {
        if (!Double.isFinite(factor) || factor<=0) throw new IllegalArgumentException("Invalid zoom");
        var anchor=world(x,y);
        var next=new Camera(width,height,extent,Math.clamp(zoom*factor,MIN,MAX),center);
        return next.pan(x-next.sx(anchor.x()),y-next.sy(anchor.y()));
    }
    public Camera overview() { return new Camera(MAP_W,MAP_H,extent,1,ORIGIN); }
    public Point mapTarget(double x,double y) { return overview().world(x-MAP_X,y-MAP_Y); }
    public boolean mapHit(double x,double y) {
        return zoom>=1.5 && x>=MAP_X && x<=MAP_X+MAP_W && y>=MAP_Y && y<=MAP_Y+MAP_H;
    }
}
