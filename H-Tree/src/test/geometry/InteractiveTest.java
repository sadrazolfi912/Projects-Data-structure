package geometry;

import model.Parameters;
import renderer.*;
import algorithm.HTreeGenerator;
import java.util.*;
import java.util.concurrent.*;
import java.nio.file.*;
import javax.imageio.ImageIO;
import javax.xml.parsers.DocumentBuilderFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class InteractiveTest {
    private static Fractal tree(int d) { return new Fractal(new Parameters(d,400)); }
    private static Camera view(Fractal tree) { return Camera.fit(606,487,tree); }
    private static Plot.Scene scene(Fractal tree) {
        return new Plot.Scene(tree,view(tree),Plot.Options.defaults(),null,1);
    }
    private static void same(Point p,Point q) {
        assertEquals(p.x(),q.x(),1e-8);
        assertEquals(p.y(),q.y(),1e-8);
    }

    @Test void allElevenDepthsMatchRecurrence() {
        int expected=0;
        for (int d=0;d<=10;d++) {
            Fractal t=tree(d);
            assertEquals(expected,t.shapes());
            assertEquals(3*expected,t.segments());
            assertEquals(Parameters.expectedSegments(d),t.segments());
            if (d==10) assertEquals(1048575,t.segments());
            expected=4*expected+1;
        }
    }

    @Test void depthTenFiniteSymmetricAndBounded() {
        var t=tree(10);
        var c=view(t);
        for (int l=0;l<t.depth();l++) {
            for(int i=0;i<t.count(l);i++) {
                int opposite=t.count(l)-1-i;
                assertEquals(-t.x(l,i),t.x(l,opposite),1e-10);
                assertEquals(-t.y(l,i),t.y(l,opposite),1e-10);
                double half=t.length(l)/2;
                assertTrue(c.sx(t.x(l,i)-half)>=21.99 && c.sx(t.x(l,i)+half)<=c.width()-21.99);
                assertTrue(c.sy(t.y(l,i)+half)>=21.99 && c.sy(t.y(l,i)-half)<=c.height()-21.99);
            }
        }
    }
    @Test void levelStorageMatchesDepthFirstEngineAndChildScale() {
        var t=tree(7);
        int[] index=new int[7];
        for(var h:new HTreeGenerator().generate(0,0,400,7)) {
            int l=7-h.depth();
            var g=t.shape(l,index[l]++);
            assertEquals(h.length(),g.side());
            assertEquals(new Point(h.x(),h.y()),g.center());
        }
        assertEquals(400/Math.sqrt(2),t.length(1),1e-12);
        assertEquals(200,t.length(2),1e-12);
        for(int i=0;i<4;i++) assertEquals(t.shape(0,0).children().get(i),t.shape(1,i));
    }

    @Test void generationIsDeterministic() {
        var a=tree(7);var b=tree(7);
        for(int l=0;l<a.depth();l++) for(int i=0;i<a.count(l);i++)
            assertEquals(a.shape(l,i),b.shape(l,i));
    }

    @Test void validAndInvalidFields() {
        for(String bad:List.of("","-1","11","1.1","NaN","1000000000000"))
            assertThrows(IllegalArgumentException.class,() -> Parameters.parseDepth(bad));
        for(String bad:List.of("","0","-50","49.9","800.01","NaN","Infinity","-Infinity","1e9999"))
            assertThrows(IllegalArgumentException.class,() -> Parameters.parseLength(bad));
        assertEquals(0,Parameters.parseDepth("0"));
        assertEquals(10,Parameters.parseDepth("10"));
        assertEquals(50,Parameters.parseLength("50"));
        assertEquals(800,Parameters.parseLength("8e2"));
        assertThrows(IllegalArgumentException.class,()->Parameters.expectedSegments(32));
        assertThrows(IllegalArgumentException.class,()->new HTreeGenerator().visit(0,0,Double.MAX_VALUE,4,(g,d)->{}));
    }

    @Test void interruptedTraversalExits() {
        int[] visited={0};
        try {
            assertThrows(CancellationException.class,()->new HTreeGenerator().visit(0,0,400,10,(g,d)->{
                if (++visited[0]==100) Thread.currentThread().interrupt();
            }));
            assertEquals(100,visited[0]);
        } finally {Thread.interrupted();}
    }

    @Test void coordinatesAndInverse() {
        var v=view(tree(4));
        same(new Point(303,243.5),v.screen(Camera.ORIGIN));
        for (double n:new double[]{-420,-1,0,1.35,400}) {
            var p=new Point(n,-n);var s=v.screen(p);
            same(p,v.world(s.x(),s.y()));
        }
        assertTrue(v.sy(100)<v.sy(0) && v.sx(100)>v.sx(0));
    }
    @Test void anchorPanResizeAndReset() {
        var v=view(tree(7));var p=v.world(46,111);
        var zoom=v.zoomAt(3.5,46,111);
        same(p,zoom.world(46,111));
        var pan=zoom.pan(75,-40);
        same(p,pan.world(121,71));
        assertEquals(v,pan.reset());
        var resized=pan.resize(800,400);
        same(pan.center(),resized.world(400,200));
        assertEquals(resized.sx(100)-resized.sx(0),resized.sy(0)-resized.sy(100),1e-8);
        assertEquals(Camera.MAX,pan.zoomAt(100,10,10).zoom());
    }
    @Test void minimapAndSelection() {
        var t=tree(4);var v=view(t).zoomAt(3.5,303,243.5);
        var target=new Point(200,200);
        var map=v.overview().screen(target);
        var moved=v.at(v.mapTarget(Camera.MAP_X+map.x(),Camera.MAP_Y+map.y()));
        same(target,moved.center());
        same(target,Plot.pick(t,moved,303,243.5));
        assertTrue(moved.mapHit(50,50));
        assertFalse(moved.mapHit(250,300));
    }
    @Test void rejectsUnsafeProjection() {
        var v=view(tree(0));
        for(double bad:new double[]{0,Double.POSITIVE_INFINITY,-1,Double.NaN}) {
            assertThrows(IllegalArgumentException.class,()->v.resize(bad,800));
            assertThrows(IllegalArgumentException.class,()->v.zoomAt(bad,0,0));
            assertThrows(IllegalArgumentException.class,()->Picture.render(scene(tree(1)),bad,false));
        }
    }

    @Test void previewAndFileCounts() {
        var t=tree(8);
        var preview=Picture.render(scene(t),1,true);
        assertEquals(t.segments(),preview.counts().visible());
        assertTrue(preview.counts().rendered()<t.segments());
        var full=Picture.render(scene(t),1,false);
        assertEquals(t.segments(),full.counts().rendered());
    }
    @Test void transparentExportsAndOverwriteGuard(@TempDir Path temp) throws Exception {
        var a=scene(tree(4));
        var prefs=new Export.Preferences(false,false,false,false,false);
        Path svg=temp.resolve("sample.svg"),png=temp.resolve("sample.png");
        assertEquals(255,Export.save(svg,true,a,prefs,false).rendered());
        var doc=DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(svg.toFile());
        assertEquals("0 0 606.0 487.0",doc.getDocumentElement().getAttribute("viewBox"));
        assertEquals(0,doc.getElementsByTagName("image").getLength());
        assertEquals(0,doc.getElementsByTagName("rect").getLength());
        assertEquals(255,Files.readString(svg).chars().filter(i -> i=='M').count());
        assertThrows(FileAlreadyExistsException.class,()->Export.save(svg,true,a,prefs,false));
        Export.save(png,false,a,prefs,false);
        var image=ImageIO.read(png.toFile());
        assertEquals(1212,image.getWidth());
        assertEquals(0,image.getRGB(1,1)>>>24);
        assertTrue((image.getRGB(606,487)>>>24)>0);
        assertThrows(IllegalArgumentException.class,()->Export.save(png,false,scene(tree(0)),prefs,true));
        assertEquals(974,ImageIO.read(png.toFile()).getHeight());
    }
    @Test void viewportExportCullsOffscreenStrokes(@TempDir Path temp) throws Exception {
        var t=tree(4);
        var camera=view(t).zoomAt(3.5,303,243.5).at(new Point(200,200));
        var scene=new Plot.Scene(t,camera,Plot.Options.defaults(),null,1);
        var prefs=new Export.Preferences(true,false,false,true,false);
        var svg=Export.save(temp.resolve("detail.svg"),true,scene,prefs,false);
        var png=Export.save(temp.resolve("detail.png"),false,scene,prefs,false);
        assertEquals(svg,png);
        assertTrue(svg.rendered()>0 && svg.rendered()<t.segments());
        var outside=new Plot.Scene(t,camera.at(new Point(5000,5000)),scene.options(),null,1);
        assertEquals(0,Picture.render(outside,1,true).counts().visible());
    }
}
