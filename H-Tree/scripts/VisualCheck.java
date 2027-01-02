package application;

import geometry.Camera;
import geometry.Point;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.*;
import javafx.scene.image.PixelFormat;
import javafx.geometry.Rectangle2D;
import javafx.stage.*;
import renderer.*;
import java.util.concurrent.*;
import java.util.*;
import java.nio.file.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

/** Runs the packaged production application on a desktop. No test-only view or geometry. */
public final class VisualCheck {
    private static Path out;
    private static String scale;
    private static boolean primary;
    private static HTreeApp app;
    private static Dashboard ui;
    private static Stage win;
    private static volatile Throwable failure;

    public static void main(String[] args) throws Exception {
        out=Path.of(args[0]);scale=args[1];primary=scale.equals("1");
        Thread.setDefaultUncaughtExceptionHandler((t,e) -> {failure=e;e.printStackTrace();});
        Platform.startup(() -> Platform.setImplicitExit(false));
        try {
            fx(() -> {
                app=new HTreeApp();
                app.start(win=new Stage());
                ui=app.ui;
                check(win.isShowing() && win.getOutputScaleX()==Double.parseDouble(scale),"production launch and DPI");
                check(HTreeApp.class.getResource("/styles/dark.css").getProtocol().equals("jar"),"packaged resources");
            });
            settle();
            references();
            exercise();
            fx(() -> { ui.depth.setText("10");ui.draw.fire();ui.close.fire(); });
            for(int i=0;i<200 && !app.terminated();i++) Thread.sleep(25);
            check(app.closed && app.terminated() && !app.animating,"close terminates workers and timer");
            if (failure!=null) throw new AssertionError(failure);
        } catch(Throwable ex) {
            ex.printStackTrace();System.exit(1);
        } finally {Platform.exit();}
    }

    private static void references() throws Exception {
        fx(() -> {
            check(ui.png.isDisabled() && ui.svg.isDisabled() && !ui.draw.isDisabled() && app.tree==null,"ready");
            shot("01-ready-light");
            ui.levels.setValue(2);check(ui.depth.getText().equals("2"),"slider writes input");
            ui.length.setText("50");ui.draw.fire();
        });
        settle();
        fx(() -> {
            check(app.tree.spec().length()==50,"length input");
            ui.length.setText("400");
            check(ui.status.getText().contains("CHANGED") && app.tree.spec().length()==50,"pending configuration");
        });
        String[] names={"02-depth-01-light","03-depth-02-light","04-depth-04-light","05-depth-07-light"};
        int j=0;
        for(int depth:new int[]{1,2,4,7}) {
            generate(depth);
            String name=names[j++];
            fx(() -> {
                check(ui.levels.getValue()==depth && app.tree.segments()==(1<<(2*depth))-1 &&
                    ui.tree.renderedCount()==app.tree.segments() && !ui.svg.isDisabled(),"depth "+depth);
                shot(name);
            });
        }
        generate(4);
        var original=app.tree;
        fx(() -> {
            app.zoom(3.5,303,243.5);
            Camera map=app.camera.overview();
            app.press(Camera.MAP_X+map.sx(200),Camera.MAP_Y+map.sy(200));
            app.drag(Camera.MAP_X+map.sx(200),Camera.MAP_Y+map.sy(200));
            app.release(0,0);
            app.press(303,243.5);app.release(303,243.5);
        });
        settle();
        fx(() -> {
            check(app.camera.zoom()==3.5 && Math.abs(app.camera.center().x()-200)<1e-8 &&
                new Point(200,200).equals(app.selected),"minimap and vertex pick");
            shot("06-zoomed-350-percent");
            ui.reset.fire();
            check(app.camera.zoom()==1 && app.tree==original,"reset retains geometry");
            ui.in.fire();
            ui.depth.setText("-1");ui.length.setText("-50");ui.draw.fire();
        });
        settle();
        fx(() -> {
            check(app.invalid && ui.errorCount.getText().equals("2 ERRORS") && ui.draw.isDisabled()
                && ui.png.isDisabled() && app.tree==original,"invalid inputs blocked");
            check(ui.footer.getText().contains("Zoom: 100%") && !ui.canvasTitle.getText().contains("ZOOMED"),
                "invalid state uses displayed camera");
            shot("07-invalid-input");
            ui.depth.setText("4");
            for (String invalid:new String[]{"NaN", Double.toString(Double.MAX_VALUE)}) {
                ui.length.setText(invalid);
                check(ui.draw.isDisabled() && app.tree==original,"invalid length retains tree "+invalid);
            }
            ui.depth.setText("4");ui.length.setText("400");
            check(app.camera.zoom()>1,"valid input restores zoom");
            ui.reset.fire();
            settings("dark");
        });
        settle();
        fx(() -> {
            check(app.tree==original && app.options.dark(),"theme switch retains geometry");
            shot("08-depth-04-dark");
            settings("dark");
        });
        settle();
    }
    private static void generate(int d) throws Exception {
        fx(() -> {ui.depth.setText(""+d);ui.draw.fire();});
        settle();
        fx(() -> check(app.tree!=null && app.tree.depth()==d && app.generationMs>=0,"generated "+d));
    }
    private static DialogPane pane() {
        return Window.getWindows().stream().filter(w -> w.isShowing() && w!=win)
            .map(w -> w.getScene().getRoot()).filter(DialogPane.class::isInstance)
            .map(DialogPane.class::cast).findFirst().orElseThrow();
    }
    private static void settings(String... options) {
        ui.settings.fire();
        var dialog=pane();
        for(String id:options) ((CheckBox)dialog.lookup("#"+id)).fire();
        ((Button)dialog.lookupButton(ButtonType.APPLY)).fire();
    }
    private static void check(boolean ok,String name) {
        if (!ok) throw new AssertionError(name);
        System.out.println("PASS "+name);
    }
    private static void fx(Runnable r) throws Exception {call(() -> {r.run();return null;});}
    private static <T> T call(Callable<T> work) throws Exception {
        var task=new FutureTask<T>(work);
        Platform.runLater(task);
        return task.get(25,TimeUnit.SECONDS);
    }
    private static void settle() throws Exception {
        for(int i=0;i<3000;i++) {
            Thread.sleep(12);
            if (call(app::settled)) return;
        }
        throw new AssertionError("Worker timeout");
    }
    private static void shot(String name) {
        if (primary) capture("screenshots/"+name,win.getScene().getRoot(),1344,756);
        else if(name.contains("dark")) extra("dark-150");
    }
    private static void extra(String name) {
        capture("additional-screenshots/"+name,win.getScene().getRoot(),1344,756);
    }
    private static void capture(String name,Parent root,int w,int h) {
        try {
            root.resize(w,h);root.applyCss();root.layout();
            var params=new SnapshotParameters();params.setViewport(new Rectangle2D(0,0,w,h));
            var image=root.snapshot(params,null);
            int[] rgb=new int[w*h];
            image.getPixelReader().getPixels(0,0,w,h,PixelFormat.getIntArgbInstance(),rgb,0,w);
            var buffer=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);
            buffer.setRGB(0,0,w,h,rgb,0,w);
            Path file=out.resolve(name+".png");
            Files.createDirectories(file.getParent());
            ImageIO.write(buffer,"png",file.toFile());
        } catch(Exception e) {throw new RuntimeException(e);}
    }

    private static void dialogShot(String name) {
        var p=pane();
        capture("additional-screenshots/"+name,p,(int)Math.ceil(p.getWidth()),(int)Math.ceil(p.getHeight()));
    }
    private static void exercise() throws Exception {
        fx(() -> {
            ui.settings.fire();if (primary) dialogShot("settings");
            ((Button)pane().lookupButton(ButtonType.CANCEL)).fire();
            ui.help.fire();if (primary) dialogShot("help");
            ((Button)pane().lookupButton(ButtonType.CLOSE)).fire();
            settings("grid","axes","vertices","labels","viewport","lines","notes","paper","high");
            check(!app.options.grid() && !app.options.axes() && !app.options.vertices() && !app.options.labels()
                && app.prefs.viewport() && !app.prefs.background(),"settings and export preferences");
            settings("grid","axes","vertices","labels","lines","notes","paper","high");
            ui.in.fire();check(app.camera.zoom()>1,"zoom button");ui.out.fire();
            app.zoom(3.5,303,243.5);
            app.press(303,243);app.drag(233,202);app.release(233,202);
            check(!app.camera.center().equals(Camera.ORIGIN),"drag pans");
        });
        settle();
        if (primary) { write("viewport",false);write("viewport",true); }
        fx(() -> {
            settings("viewport");
            for(int i=0;i<10;i++) {
                ui.in.fire();app.press(250,250);app.drag(241,201);app.release(241,201);ui.fit.fire();
            }
            check(app.camera.equals(Camera.fit(606,app.camera.height(),app.tree)),"repeated zoom, pan and fit");
            for(int i=0;i<4;i++) settings("dark");
            check(!app.options.dark(),"repeated theme changes");
            app.press(210,247);app.drag(1310,247);app.release(1310,247);
        });
        settle();
        fx(() -> {
            check(app.frame.counts().visible()==0,"empty viewport");
            if(primary) extra("empty-viewport");
            ui.reset.fire();
            ui.depth.setText("10");ui.draw.fire();
            check(app.generating,"generating status");
            if(primary) extra("generating");
            ui.draw.fire();
            check(!app.generating && ui.status.getText().contains("CANCELLED"),"generation cancellation");
        });
        settle();
        fx(() -> {
            if(primary) extra("cancelled");
            ui.depth.setText("4");ui.animated.fire();ui.speed.setValue(1);ui.draw.fire();
        });
        for(int i=0;i<200 && !call(() -> app.animating && app.progress>.32);i++) Thread.sleep(20);
        fx(() -> {
            check(app.animating && app.progress>0 && app.progress<1 && ui.png.isDisabled(),"animation in progress");
            if(primary) extra("animation");
            ui.speed.setValue(5);
            check(!ui.speed.isDisabled() && ui.speed.getValue()==5,"speed control");
            ui.reset.fire();
            check(!app.animating && app.progress==1,"reset terminates animation");
            ui.draw.fire();
        });
        settle();
        fx(() -> {
            check(ui.tree.renderedCount()==255 && app.tree.segments()==255,"completed animation");
            ui.animated.fire();
            ui.maximize.fire();
        });
        Thread.sleep(700);
        fx(() -> {check(win.isMaximized(),"maximize");ui.maximize.fire();});
        Thread.sleep(600);
        fx(() -> check(!win.isMaximized(),"restore"));
        for(int[] size:new int[][]{{1050,590},{1366,768},{1600,900},{1920,1080}}) {
            int w=size[0],h=size[1];
            fx(() -> {
                var root=win.getScene().getRoot();
                root.resize(w,h);root.applyCss();root.layout();
            });
            settle();
            fx(() -> {
                capture("additional-screenshots/"+scale+"-"+w+"x"+h,win.getScene().getRoot(),w,h);
                var b=ui.png.localToScene(ui.png.getBoundsInLocal());
                var right=ui.stats.localToScene(ui.stats.getBoundsInLocal());
                check(b.getMinX()>=0 && b.getMaxY()<=h && right.getMaxX()<=w,"bounds "+w+"x"+h);
            });
        }
        fx(() -> {
            var root=win.getScene().getRoot();
            root.resize(1344,756);root.applyCss();root.layout();
        });
        settle();
        generate(0);
        fx(() -> {
            check(app.tree.shapes()==0 && ui.png.isDisabled() && ui.svg.isDisabled(),"depth zero");
            if(primary) extra("depth-zero");
        });
        generate(10);
        fx(() -> {
            check(app.tree.segments()==1048575 && app.frame.counts().visible()==1048575
                && ui.tree.renderedCount()>0 && ui.tree.renderedCount()<1048575,"maximum depth with preview counts");
            if(primary) extra("depth-ten");
        });
        if (primary) performance();
    }

    private static double write(String name,boolean vector) throws Exception {
        String suffix=vector?".svg":".png";
        var path=out.resolve(vector?"exported-svg":"exported-png").resolve(name+suffix);
        Files.createDirectories(path.getParent());
        // Substitute only the native save dialog. Every run gets a fresh test destination.
        Path dir=Files.createTempDirectory(out.resolve("evidence"),"export-");
        Path fresh=dir.resolve(name+suffix);
        long start=System.nanoTime();
        fx(() -> {
            app.picker=chooser -> {
                if (!chooser.getInitialFileName().endsWith(suffix)) throw new AssertionError("Wrong filter");
                return fresh.toFile();
            };
            (vector?ui.svg:ui.png).fire();
        });
        settle();
        double elapsed=(System.nanoTime()-start)/1e6;
        check(Files.size(fresh)>120 && call(() -> ui.footer.getText().contains("Export complete")),"export "+name+suffix);
        Files.move(fresh,path,StandardCopyOption.REPLACE_EXISTING);
        Files.delete(dir);
        if (!vector) {
            var image=ImageIO.read(path.toFile());
            check(image.getWidth()==2424 && image.getHeight()==1948,"PNG resolution");
        }
        return elapsed;
    }

    private static void performance() throws Exception {
        var stats=new ArrayList<String>();
        stats.add("depth,generate_ms,preview_ms,generated,stored,visible,rendered,heap_bytes,fx_probes,max_fx_response_ms,png_ms,svg_ms,animation_ms,animation_frames");
        for (int d:new int[]{0,1,2,4,7,8,9,10}) {
            generate(d);
            long heap=Runtime.getRuntime().totalMemory()-Runtime.getRuntime().freeMemory();
            var counts=app.frame.counts();
            String row=d+","+app.generationMs+","+app.frame.millis()+","+app.tree.segments()+","+
                (3*app.tree.shapes())+","+counts.visible()+","+counts.rendered()+","+heap;
            double png=0,svg=0,animationMs=0,maxMs=0;
            int samples=0,frames=0;
            if (d!=0) {
                png=write("depth-"+d,false);
                svg=write("depth-"+d,true);
                if (d==4) fx(() -> {
                    extra("export-success");
                    app.picker=chooser -> out.resolve("missing-parent/file.svg").toFile();
                    ui.svg.fire();
                });
                settle();
                if (d==4) fx(() -> {
                    check(ui.footer.getText().contains("Export failed"),"export failure feedback");
                    extra("export-failure");
                });
            }
            var expected=app.frame.image();
            long start=System.nanoTime();
            fx(() -> {
                ui.reset.fire();ui.speed.setValue(5);
                if (!ui.animated.isSelected()) ui.animated.fire();
                ui.draw.fire();
            });
            Picture.Frame prev=null;
            while (true) {
                long t=System.nanoTime();
                boolean done=call(app::settled);
                maxMs=Math.max(maxMs,(System.nanoTime()-t)/1e6);
                samples++;
                var next=call(() -> app.frame);
                if (next!=prev) {frames++;prev=next;}
                if (done) break;
                if (System.nanoTime()-start>35_000_000_000L) throw new AssertionError("animation stalled");
                Thread.sleep(16);
            }
            animationMs=(System.nanoTime()-start)/1e6;
            var actual=app.frame.image();
            check(Arrays.equals(((java.awt.image.DataBufferInt)expected.getRaster().getDataBuffer()).getData(),
                ((java.awt.image.DataBufferInt)actual.getRaster().getDataBuffer()).getData()),"identical final pixels "+d);
            fx(() -> {ui.animated.fire();ui.reset.fire();});
            settle();
            stats.add(row+","+samples+","+maxMs+","+png+","+svg+","+animationMs+","+frames);
            Files.write(out.resolve("performance/results.csv"),stats);
        }
    }
}
