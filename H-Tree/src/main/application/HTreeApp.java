package application;

import geometry.Point;
import geometry.Fractal;
import geometry.Camera;
import renderer.*;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.*;

import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;
import static renderer.Plot.n;
import static renderer.Plot.pair;

/** UI state is confined to the JavaFX thread. Workers receive immutable scenes. */
public final class HTreeApp extends Application {
    Dashboard ui;
    Stage window;
    Fractal tree;
    Camera camera=Camera.initial(606,487,null);
    Plot.Options options=Plot.Options.defaults();
    Export.Preferences prefs=Export.Preferences.defaults();
    Point selected;
    Picture.Frame frame;
    double generationMs,progress=1;
    boolean generating,exporting,animating,invalid,closed;
    private boolean syncing,dragMap,dragged;
    private model.Parameters pending;
    private double lastX,lastY;
    private String notice="";
    private long lastPulse;
    private Task<?> generation,raster;
    private Task<?> export;
    private final ExecutorService pool=Executors.newFixedThreadPool(3,r -> {
        Thread t=new Thread(r,"H-Tree worker");
        t.setDaemon(true);
        return t;
    });
    private final AnimationTimer animation=new AnimationTimer() {
        public void handle(long now) {
            if (lastPulse==0) lastPulse=now;
            if (now-lastPulse<30_000_000L || raster!=null) return;
            double seconds=(now-lastPulse)/1e9;
            lastPulse=now;
            progress=Math.min(1,progress+seconds*ui.speed.getValue()/(tree.depth()*.85));
            if (progress>=1) stopAnimation();
            update();
        }
    };

    @Override public void start(Stage stage) {
        window=stage;
        ui=new Dashboard();
        new WindowFrame(stage,ui,this::resize);
        theme(stage.getScene().getRoot());
        var logo=Icons.icon("tree",32);
        var logoRoot=new StackPane(logo);
        logoRoot.setStyle("-glyph:#8bc5f3; -fx-background-color:#193d62;");
        new Scene(logoRoot,40,40);
        logoRoot.getStylesheets().add(css("components"));
        stage.getIcons().add(logoRoot.snapshot(null,null));
        ui.depth.textProperty().addListener(obs -> validate());
        ui.length.textProperty().addListener(obs -> validate());
        ui.levels.valueProperty().addListener(obs -> {
            if (!syncing) ui.depth.setText(Long.toString(Math.round(ui.levels.getValue())));
            tint(ui.levels);
        });
        ui.speed.valueProperty().addListener(obs -> {
            tint(ui.speed);
            ui.speedTitle.setText("Animation Speed     "+n(ui.speed.getValue())+"×");
        });
        ui.animated.setOnAction(e -> {
            if (animating && !ui.animated.isSelected()) cancel();
            else refresh();
        });
        ui.draw.setOnAction(e -> { if (generating || animating) cancel(); else generate(); });
        ui.reset.setOnAction(e -> {
            if (generating || animating) cancel();
            camera=Camera.initial(camera.width(),camera.height(),tree);
            selected=null;update();
        });
        ui.in.setOnAction(e -> zoom(1.25,camera.width()/2,camera.height()/2));
        ui.out.setOnAction(e -> zoom(.8,camera.width()/2,camera.height()/2));
        ui.fit.setOnAction(e -> {
            camera=Camera.fit(camera.width(),camera.height(),tree);selected=null;update();
        });
        ui.settings.setOnAction(e -> settings());
        ui.help.setOnAction(e -> help());
        ui.png.setOnAction(e -> choose(false));
        ui.svg.setOnAction(e -> choose(true));
        gestures();
        stage.setOnHidden(e -> stop());
        validate();
        stage.show();
        tint(ui.levels);tint(ui.speed);
    }

    private void tint(Slider slider) {
        var track=slider.lookup(".track");
        if (track==null) return;
        String filled=options.dark()?"#3889ed":"#2365a0";
        String empty=options.dark()?"#354258":"#dbe0e6";
        String pos=n(100*(slider.getValue()-slider.getMin())/(slider.getMax()-slider.getMin()))+"%";
        track.setStyle("-fx-background-color: linear-gradient(to right,"+filled+" "+pos+","+empty+" "+pos+");");
    }

    private void resize() {
        camera=camera.resize(ui.tree.getWidth(),ui.tree.getHeight());
        if (!closed) render();
    }

    void zoom(double factor,double x,double y) {
        camera=camera.zoomAt(factor,x,y);
        update();
    }
    void press(double x,double y) {
        dragged=false;lastX=x;lastY=y;
        dragMap=tree!=null && tree.depth()>0 && camera.mapHit(x,y);
        if (dragMap) {camera=camera.at(camera.mapTarget(x,y));update();}
    }
    void drag(double x,double y) {
        dragged=true;
        camera=dragMap?camera.at(camera.mapTarget(x,y)):camera.pan(x-lastX,y-lastY);
        lastX=x;lastY=y;update();
    }
    void release(double x,double y) {
        if (!dragged && !dragMap && !animating && options.vertices()) {
            selected=Plot.pick(tree,camera,x,y);
            update();
        }
        dragMap=false;
    }
    private void gestures() {
        var canvas=ui.tree;
        canvas.setCursor(Cursor.CROSSHAIR);
        canvas.setOnScroll(e -> {
            if (!invalid) zoom(Math.pow(1.2,Math.clamp(e.getDeltaY()/40,-3,3)),e.getX(),e.getY());
            e.consume();
        });
        canvas.setOnMousePressed(e -> press(e.getX(),e.getY()));
        canvas.setOnMouseDragged(e -> drag(e.getX(),e.getY()));
        canvas.setOnMouseReleased(e -> release(e.getX(),e.getY()));
    }

    private void validate() {
        if (syncing) return;
        if (generating || animating) cancel();
        boolean bd=false,bl=false;
        int depth=0;double length=0;
        try { depth=model.Parameters.parseDepth(ui.depth.getText()); }
        catch (IllegalArgumentException ex) {bd=true;}
        try { length=model.Parameters.parseLength(ui.length.getText()); }
        catch (IllegalArgumentException ex) {bl=true;}
        if (!bd) {
            syncing=true;
            ui.levels.setValue(depth);
            syncing=false;
        }
        notice="";
        ui.form(bd,bl);
        invalid=bd || bl;
        pending=invalid?null:new model.Parameters(depth,length);
        update();
    }

    private <T> Task<T> submit(Callable<T> work,Consumer<T> success,Consumer<Throwable> failure) {
        Task<T> task=new Task<>() { protected T call() throws Exception { return work.call(); } };
        task.setOnSucceeded(e -> { if (!closed) success.accept(task.getValue()); });
        task.setOnFailed(e -> { if (!closed) failure.accept(task.getException()); });
        pool.execute(task);
        return task;
    }
    private record Result(Fractal fractal,double millis) {}
    private long generationId,renderId;

    void generate() {
        if (pending==null || closed) return;
        if (generating || animating) cancel();
        long token=++generationId;
        var params=pending;
        generating=true;notice="";
        update();
        generation=submit(() -> {
            long start=System.nanoTime();
            var value=new Fractal(params);
            return new Result(value,(System.nanoTime()-start)/1e6);
        },result -> {
            if (token!=generationId) return;
            generating=false;
            tree=result.fractal();generationMs=result.millis();
            selected=null;
            camera=Camera.initial(camera.width(),camera.height(),tree);
            if (ui.animated.isSelected() && tree.depth()>0) {
                progress=0;animating=true;lastPulse=0;
                animation.start();
            }
            update();
        },error -> {
            if (token==generationId) { generating=false;notice="Generation failed • "+error;update(); }
        });
    }

    private void stopAnimation() {
        animation.stop();animating=false;lastPulse=0;progress=1;
    }
    private void cancel() {
        generationId++;
        if (generation!=null) generation.cancel(true);
        generating=false;
        notice=animating?"Animation cancelled":"Generation cancelled";
        stopAnimation();update();
    }

    Plot.Scene scene() {
        Camera view=invalid?Camera.initial(camera.width(),camera.height(),null):camera;
        return new Plot.Scene(invalid?null:tree,view,options,selected,progress);
    }

    boolean settled() { return !generating && !animating && !exporting && raster==null; }
    boolean terminated() { return pool.isTerminated(); }

    private void render() {
        if (closed) return;
        if (raster!=null) raster.cancel(true);
        long token=++renderId;
        var request=scene();
        double ratio=Math.clamp(ui.density,1,3);
        raster=submit(() -> Picture.render(request,ratio,true),result -> {
            if (token!=renderId) return;
            raster=null;
            frame=result;
            ui.tree.present(frame);
            footer();
        },error -> {
            if (token!=renderId) return;
            raster=null;notice="Render failed • "+error;
            stopAnimation();refresh();
        });
    }

    private static String count(int number) { return String.format(Locale.US,"%,d",number); }
    private void update() { refresh();render(); }
    private void refresh() {
        var shown=invalid?null:tree;
        String depth=shown==null?"—":Integer.toString(shown.depth());
        boolean pendingEdit=shown!=null && !shown.spec().equals(pending);
        var displayed=scene().camera();
        boolean zoomed=displayed.zoom()!=1;
        boolean busy=generating || animating;
        String zoom=n(100*displayed.zoom())+"%";
        ui.current.setText("CURRENT DEPTH: "+depth+(zoomed?"   (Zoom: "+zoom+")":""));
        ui.current.resizeRelocate(zoomed?879:978,28,zoomed?250:142,29);
        String badge,style="success";
        if (invalid) { badge="INVALID INPUT ("+ui.errorCount.getText()+")";style="bad"; }
        else if (generating) badge="GENERATING (DEPTH "+pending.depth()+")";
        else if (animating) badge="DRAWING LEVEL "+Math.min(tree.depth(),1+(int)(progress*tree.depth()))+" / "+depth;
        else if (notice.contains("cancelled")) { badge=notice.toUpperCase(Locale.ROOT);style="ready"; }
        else if (pendingEdit) { badge="INPUT CHANGED • SHOWING "+depth;style="ready"; }
        else if (tree==null) {badge="READY (NOT GENERATED)";style="ready";}
        else badge=(zoomed?"ZOOMED":"GENERATED")+" (DEPTH "+depth+")";
        ui.status.setText("STATUS: "+badge);
        ui.status.getStyleClass().setAll("label","badge",style);
        ui.status.setGraphic(style.equals("bad")?Icons.icon("alert",14):style.equals("success")?Icons.icon("dot",11):null);
        int width=invalid || pendingEdit?265:busy || notice.contains("cancelled")?245:226;
        ui.status.resizeRelocate((zoomed?875:971)-width,29,width,28);
        ui.canvasTitle.setText("FRACTAL VISUALIZATION CANVAS"+(zoomed?" (ZOOMED VIEW)":""));
        ui.draw.setDisable(invalid);
        ui.draw.setText(busy?"Cancel":"Generate H-Tree");
        ui.animated.setDisable(generating);
        ui.speed.setDisable(!ui.animated.isSelected());
        ui.speedTitle.setDisable(ui.speed.isDisabled());
        ui.zoomText.setText(zoomed || !displayed.center().equals(Camera.ORIGIN)?
            "Zoom: "+zoom+"     Center: "+pair(displayed.center()):"DRAWING & EXPORT");
        ui.in.setDisable(invalid || camera.zoom()>=Camera.MAX);
        ui.out.setDisable(invalid || camera.zoom()<=Camera.MIN);
        ui.tree.setDisable(invalid);
        ui.fit.setDisable(invalid);
        boolean disabled=shown==null || shown.segments()==0 || busy || exporting;
        ui.png.setDisable(disabled);ui.svg.setDisable(disabled);
        ui.values[0].setText(depth);
        ui.values[1].setText(count(shown==null?0:shown.shapes()));
        ui.values[2].setText(count(shown==null?0:shown.segments()));
        ui.values[3].setText(invalid?"—":n(shown==null?pending.length():shown.spec().length())+" px");
        ui.values[4].setText("1 / √2  (≈ 0.7071)");
        ui.values[5].setText(shown==null?"—":String.format(Locale.ROOT,"%.3f ms",generationMs));
        ui.stack.setText(shown==null?"O(d)":"O(d)   •   d = "+depth);
        ui.stored.setText(shown==null?"Θ(4ᵈ) segments":count(shown.segments())+" segments");
        if (invalid) ui.message("CONFIGURATION ERROR — Unable to Render","Resolve the highlighted fields in Configuration.",true);
        else if (generating) ui.message("GENERATING H-TREE","Building recursive geometry at depth "+pending.depth()+"…",false);
        else if (shown==null) ui.message("FRACTAL CANVAS READY","Click ‘Generate H-Tree’ to draw the recursive fractal.\nDepth: "+pending.depth()+"   •   Length: "+n(pending.length())+" px   •   Scale: 1 / √2",false);
        else if (shown.depth()==0) ui.message("DEPTH ZERO • BASE CASE","Recursion stops before drawing the first H.",false);
        else ui.message("","",false);
        footer();
    }

    private void footer() {
        var displayed=scene().camera();
        var runtime=Runtime.getRuntime();
        var counts=frame==null?new Plot.Counts(0,0):frame.counts();
        String message=exporting?"Exporting…":notice;
        ui.footer.setText("JavaFX "+System.getProperty("javafx.version")+"   •   "+
            (message.isBlank()?ui.status.getText().replace("STATUS: ",""):message)+"   •   Canvas: "+
            (int)camera.width()+" × "+(int)camera.height()+" px   •   Visible: "+count(counts.visible())+
            "   •   Rendered: "+count(counts.rendered())+"   •   Zoom: "+n(100*displayed.zoom())+
            "%   •   Center: "+pair(displayed.center())+"   •   "+(options.dark()?"Dark":"Light")+
            "   •   Heap: "+(runtime.totalMemory()-runtime.freeMemory())/1048576+" MiB");
    }

    private String css(String name) { return getClass().getResource("/styles/"+name+".css").toExternalForm(); }
    private void theme(Parent node) {
        node.getStylesheets().setAll(css("components"),css(options.dark()?"dark":"light"));
    }
    private Dialog<ButtonType> dialog(String title,Node content,ButtonType... actions) {
        var d=new Dialog<ButtonType>();
        d.initOwner(window);d.setTitle(title);
        var pane=d.getDialogPane();
        theme(pane);pane.setContent(content);pane.getButtonTypes().addAll(actions);
        return d;
    }
    private CheckBox option(String id,String text,boolean value) {
        var b=new CheckBox(text);b.setSelected(value);b.setId(id);return b;
    }
    private void settings() {
        var dark=option("dark","Dark theme",options.dark());
        var grid=option("grid","Coordinate grid",options.grid());
        var axes=option("axes","Cartesian axes",options.axes());
        var markers=option("vertices","Vertex markers",options.vertices());
        var labels=option("labels","Coordinates and lengths",options.labels());
        var motion=option("motion","Animate drawing",ui.animated.isSelected());
        var viewport=option("viewport","Current viewport instead of full tree",prefs.viewport());
        var lines=option("lines","Grid and axes",prefs.grid());
        var notes=option("notes","Markers and labels",prefs.annotations());
        var paper=option("paper","Background",prefs.background());
        var high=option("high","High-resolution PNG (4×)",prefs.highResolution());
        var display=new VBox(12,new Label("APPEARANCE"),dark,grid,axes,markers,labels,motion);
        var files=new VBox(12,new Label("EXPORT"),viewport,lines,notes,paper,high);
        var d=dialog("H-Tree settings",new HBox(32,display,files),ButtonType.APPLY,ButtonType.CANCEL);
        d.setOnHidden(e -> {
            if (d.getResult()!=ButtonType.APPLY) return;
            options=new Plot.Options(dark.isSelected(),grid.isSelected(),axes.isSelected(),markers.isSelected(),labels.isSelected(),true);
            prefs=new Export.Preferences(viewport.isSelected(),lines.isSelected(),notes.isSelected(),paper.isSelected(),high.isSelected());
            ui.animated.setSelected(motion.isSelected());
            if (!motion.isSelected() && animating) cancel();
            theme(window.getScene().getRoot());tint(ui.levels);tint(ui.speed);
            update();
        });
        d.show();
    }

    private void help() {
        dialog("H-Tree • Help",new Label("""
            An H-tree repeats an H at its four outer endpoints.
            Each child has length L / √2. Depth zero stops the recursion.
            Enter depth 0–10 and length 50–800 world pixels, then Generate.
            Metrics describe the displayed tree until you generate again.

            Scroll to zoom at the cursor. Drag the canvas to pan.
            Click a marker to inspect it. Click or drag the minimap at 150% or above.
            Fit uses the exact bounds. Reset restores the initial framing.
            Enable Animated Drawing to reveal levels at 1×–5×. Cancel stops playback.
            Settings controls the theme and full-tree or viewport PNG / SVG export.

            Generation and full drawing take Θ(4ᵈ) time. The stack uses O(d).
            Stored geometry takes Θ(4ᵈ) space. Dense previews limit fine detail.
            Visible counts intersecting segments. Rendered counts drawn strokes."""),
            ButtonType.CLOSE).show();
    }

    java.util.function.Function<FileChooser,java.io.File> picker=chooser -> chooser.showSaveDialog(window);

    private void choose(boolean svg) {
        String suffix=svg?".svg":".png";
        var chooser=new FileChooser();
        chooser.setTitle("Export "+(prefs.viewport()?"current viewport":"full tree"));
        chooser.setInitialFileName("h-tree-depth-"+tree.depth()+suffix);
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(svg?"SVG vector":"PNG image","*"+suffix));
        var file=picker.apply(chooser);
        if (file==null) return;
        var path=file.toPath();
        if (!file.getName().toLowerCase(Locale.ROOT).endsWith(suffix)) path=path.resolveSibling(file.getName()+suffix);
        boolean replace=Files.exists(path);
        if (replace && dialog("Confirm replacement",new Label("Replace "+path.getFileName()+"?"),
                ButtonType.YES,ButtonType.NO).showAndWait().orElse(ButtonType.NO)!=ButtonType.YES) return;
        save(path,svg,replace);
    }

    private void save(Path path,boolean svg,boolean replace) {
        if (exporting) return;
        var source=scene();
        var preferences=prefs;
        exporting=true;refresh();
        export=submit(() -> Export.save(path,svg,source,preferences,replace),counts -> {
            exporting=false;notice="Export complete • "+path.getFileName();refresh();
        },ex -> {
            exporting=false;notice="Export failed • "+ex.getClass().getSimpleName();refresh();
        });
    }

    @Override public void stop() {
        if (closed) return;
        closed=true;stopAnimation();
        for (Task<?> task:new Task<?>[]{generation,raster,export}) if (task!=null) task.cancel(true);
        pool.shutdownNow();
    }
    public static void main(String[] args) { launch(args); }
}
