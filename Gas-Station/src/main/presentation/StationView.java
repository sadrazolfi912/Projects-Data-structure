package presentation;

import javafx.scene.canvas.Canvas;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import java.util.*;

import static presentation.Playback.*;
import static presentation.Traffic.Phase.*;

/** Two drawing layers with a scrollable virtual forecourt. Only the top layer changes per pulse. */
public final class StationView extends Region {
    private final Canvas base = new Canvas(), live = new Canvas();
    private final Rectangle clip = new Rectangle();
    private final Tooltip tip = new Tooltip();
    private double density = 1, pan, scale, dy;
    private boolean dark, invalid, dirty = true;
    private int count = 3;
    private Playback run;
    private final Set<Integer> drawn = new HashSet<>();

    public StationView() {
        getChildren().addAll(base,live);
        clip.setArcWidth(15);clip.setArcHeight(15);
        setClip(clip);
        tip.setShowDelay(Duration.millis(150));
        Tooltip.install(this,tip);
        setOnMouseMoved(e -> {
            double x = e.getX()/scale + pan;
            int id = (int)Math.round((x - Traffic.bay(count,1))/96)+1;
            if (id < 1 || id > count || e.getY() > dy+scale*214) {
                tip.setText("Entrance on left   /   Queue front on right   /   Exit at top right");
                return;
            }
            String text = "Pump " + id + "   •   Idle";
            if (run != null) {
                var end = run.pumps().get(id-1).end();
                if (end.isPresent()) {
                    var service = end.get();
                    text = "Pump " + id + "   •   " + Playback.id(service.vehicle().id()) +
                        "\nStart " + time(Playback.start(service)) + "   /   End " + time(service.time())
                        + "\nRemaining " + (service.time()-run.seconds()) + " s";
                }
                text += String.format(Locale.ROOT,"\nUtilization %.1f%%",100*run.utilization(id-1));
            }
            tip.setText(text);
        });
    }

    public void update(Playback run,int pumps,boolean dark,boolean invalid,double pan,double density) {
        this.run = run;
        this.invalid = invalid;
        this.dark = dark;
        this.pan = pan;
        this.count = pumps;
        this.density = density;
        tip.setStyle("-fx-background-color:"+(dark?"#35455b":"#102f50")+"; -fx-text-fill:white;");
        dirty = true;
        if (run==null || run.mode()==Mode.COMPLETED) drawn.clear();
        requestLayout();
    }

    @Override protected void layoutChildren() {
        clip.setWidth(getWidth());clip.setHeight(getHeight());
        for (var canvas : List.of(base, live)) {
            canvas.setWidth(Math.ceil(getWidth()*density));
            canvas.setHeight(Math.ceil(getHeight()*density));
            canvas.setScaleX(1/density);canvas.setScaleY(1/density);
            canvas.relocate((getWidth()-canvas.getWidth())/2,(getHeight()-canvas.getHeight())/2);
        }
        scale = Math.min(getWidth()/628, getHeight()/310);
        dy = (getHeight()-310*scale)/2;
        dirty = true;
        draw();
    }

    private Art begin(Canvas layer) {
        var g = layer.getGraphicsContext2D();
        g.setTransform(1,0,0,1,0,0);
        g.clearRect(0,0,layer.getWidth(),layer.getHeight());
        double zoom = scale*density;
        g.setTransform(zoom,0,0,zoom,-pan*zoom,dy*density);
        return new Art(g,dark);
    }

    public Set<Integer> drawnIds() { return Set.copyOf(drawn); }

    public void draw() {
        if (scale<=0) return;
        boolean paused = run!=null && run.mode()==Mode.PAUSED;
        boolean heavy = run!=null && run.heavy();
        if (dirty) {
            var a = begin(base);
            a.road(count,heavy,run!=null && run.mode()!=Mode.COMPLETED);
            dirty = false;
        }
        var a = begin(live);
        for (int i=1;i<=count;i++) {
            double x = Traffic.bay(count,i);
            if (x<pan-80 || x>pan+710) continue;
            Art.EventInfo info = null;
            if (run!=null) {
                var end = run.pumps().get(i-1).end();
                info = end.map(e -> new Art.EventInfo(true,e.vehicle().id(),
                    (int)(run.progress(e)*100), e.time()-run.seconds()))
                    .orElse(new Art.EventInfo(false,0,0,0));
            }
            a.pump(x,i,info,paused);
        }
        drawn.clear();
        if (run!=null) {
            int inTransit = 0;
            List<Traffic.Pose> positions = new ArrayList<>();
            var tracks = run.traffic();
            for (int id : tracks.ids()) {
                if (!tracks.visible(id)) continue;
                var pose = tracks.pose(id,run.seconds(),run.fraction());
                if (pose.phase()==COMPLETED || pose.x()<pan-36 || pose.x()>pan+670 || pose.y()>334) continue;
                // Count occluded in-transit sprites when several pumps share the same approach.
                if (pose.phase()==ENTERING || pose.phase()==MOVING_TO_PUMP) {
                    if (positions.stream().anyMatch(p -> Math.abs(p.x()-pose.x())<46 && Math.abs(p.y()-pose.y())<27)) {
                        inTransit++;
                        continue;
                    }
                }
                a.car(id,pose);
                drawn.add(id);
                positions.add(pose);
            }
            if (inTransit>0) {
                a.box(19,40,103,19,5,a.paper,a.border);
                a.caption("+"+inTransit+" in transit",70,49,10,a.text,99);
            }
            int more = run.snapshot().waiting().size()-Traffic.VISIBLE;
            if (more>0) {
                a.box(19,66,103,19,5,a.paper,a.border);
                a.caption("+"+more+" beyond lane",70,75,10,a.text,100);
            }
        }
        a.g.translate(pan,0);
        if (invalid) {
            overlay(a,402,59,155,"CONFIGURATION ERROR — Simulation cannot start",
                "Resolve the highlighted fields in the configuration panel.","",true);
        } else if (run==null) {
            overlay(a,263,76,155,"READY TO START","Press 'Start Simulation' to begin vehicle",
                    "generation and queue processing.",false);
        } else if (run.mode()==Mode.COMPLETED) {
            var s=run.snapshot().stats();
            overlay(a,462,108,155,"SIMULATION COMPLETED SUCCESSFULLY",
                "All "+s.completed()+" vehicles have been processed.   Duration "+time(run.seconds()),
                String.format(Locale.ROOT,"Avg. wait %.1f s   /   Max queue %d   /   Press Reset to start again.",s.meanWait(),run.peak()),false);
        } else {
            if (paused) {
                a.box(115,11,398,27,6,Color.web(dark?"#4c391e":"#fff2d6"),Color.web("#e3bb6e"));
                a.box(128,18,3,11,1,Color.DARKGOLDENROD,null);
                a.box(134,18,3,11,1,Color.DARKGOLDENROD,null);
                a.caption("SIMULATION PAUSED — Press Resume or Step Forward to continue",
                    324,24,11.5,Color.web(dark?"#ffe09a":"#614415"),382);
            }
            if (heavy) {
                a.box(219,291,205,17,4,Color.web(dark?"#493218":"#ffedc1"),Color.ORANGE);
                a.caption("QUEUE WARNING • HEAVY CONGESTION",321,299,9,Color.web(dark?"#ffe2a0":"#503500"),197);
            }
        }
    }

    private void overlay(Art a,double width,double height,double y,String title,String first,String second,boolean error) {
        double left = 314-width/2, top = y-height/2;
        a.box(left+1,top+3,width,height,7,Color.rgb(0,0,0,.18),null);
        a.box(left,top,width,height,7,error?(dark?Color.web("#4d2530"):Color.web("#fff0ed")):a.paper,
            error?Color.INDIANRED:a.border);
        var color = error?(dark?Color.LIGHTPINK:Color.DARKRED):a.text;
        if (error) {
            a.g.save();a.g.translate(left+21,top+20);
            a.path("M-8 7 L0 -8 L8 7Z",color,null);
            a.line(0,-3,0,1,1.8,a.paper);a.line(0,4,0,4.2,1.8,a.paper);
            a.g.restore();
        } else if (height>100) {
            a.line(left+69,top+22,left+73,top+26,2,Color.SEAGREEN);
            a.line(left+73,top+26,left+81,top+17,2,Color.SEAGREEN);
        }
        a.caption(title,314+(error?10:height>100?9:0),top+21,14,color,height>100?292:width-46);
        a.caption(first,314,y+5+(second.isEmpty()?7:0),11.8,color,width-16);
        if (!second.isEmpty()) a.caption(second,314,y+22,11.8,color,width-16);
    }
}
