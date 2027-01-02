package application;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.transform.Scale;
import javafx.stage.*;
import java.util.*;
import java.util.stream.Collectors;
import presentation.*;
import static application.Dashboard.style;
import static presentation.Playback.*;

public final class StationApp extends Application {
    Dashboard ui;
    Playback run;
    private Stage stage;
    private Scenario config;
    private boolean manual, dark, changing;
    private long last;
    private double refresh;
    private final AnimationTimer timer = new AnimationTimer() {
        public void handle(long now) {
            if (last!=0) advance(Math.max(0,now-last)/1e9);
            last=now;
        }
    };

    @Override public void start(Stage window) {
        stage=window;
        ui=new Dashboard();
        ui.setManaged(false);
        var zoom = new Scale();
        ui.getTransforms().add(zoom);
        var host = new Pane(ui) {
            @Override protected void layoutChildren() {
                double unit=Math.min(getWidth()/1344,getHeight()/756);
                if (unit<=0) return;
                zoom.setX(unit);zoom.setY(unit);
                ui.relocate((getWidth()-1344*unit)/2,0);
                double density=unit*stage.getOutputScaleX();
                boolean changed=ui.density!=density;
                ui.layoutPage(getHeight()/unit,density);
                if (changed) sceneUpdate();
            }
        };
        stage.outputScaleXProperty().addListener(obs -> host.requestLayout());
        stage.initStyle(StageStyle.UNDECORATED);
        stage.setTitle("Gas Station Simulator v1.0 — JavaFX Data Structures Project");
        var bounds=Screen.getPrimary().getVisualBounds();
        double unit=Math.min(1,Math.min(bounds.getWidth()/1344,bounds.getHeight()/756));
        stage.setMinWidth(Math.min(1050,bounds.getWidth()));
        stage.setMinHeight(Math.min(590,bounds.getHeight()));
        stage.setScene(new Scene(host,1344*unit,756*unit));
        theme(host);
        windowActions(host);
        for (var field:ui.fields) field.textProperty().addListener(obs -> validate());
        ui.script.textProperty().addListener(obs -> validate());
        ui.speed.valueProperty().addListener(obs -> ui.rate.setText(format("Speed: %.1fx",speed())));
        ui.pan.valueProperty().addListener(obs -> sceneUpdate());
        ui.start.setOnAction(e -> {
            if (config==null || run!=null) return;
            ui.table.getItems().clear();
            run=new Playback(config,ui.table.getItems()::add);
            sync();
        });
        ui.pause.setOnAction(e -> { run.pause(); sync(); });
        ui.resume.setOnAction(e -> { run.resume(); sync(); });
        ui.next.setOnAction(e -> { run.nextEvent(); sync(); });
        ui.step.setOnAction(e -> { run.step(); sync(); });
        ui.reset.setOnAction(e -> reset());
        ui.settings.setOnAction(e -> settings());
        ui.help.setOnAction(e -> help());
        ui.tags.setCursor(Cursor.HAND);
        ui.tags.setOnMouseClicked(e -> queueDetails());
        ui.table.setOnMouseClicked(e -> { if(e.getClickCount()==2) history(); });
        ui.metrics[0].setTooltip(new Tooltip("Vehicles that have arrived so far"));
        ui.metrics[5].setTooltip(new Tooltip());
        ui.metrics[7].setTooltip(new Tooltip());
        ui.metrics[4].setTooltip(new Tooltip("Mean wait of completed vehicles"));
        stage.setOnHidden(e -> timer.stop());
        validate();
        stage.show();
    }

    private void windowActions(Pane host) {
        ui.minimize.setOnAction(e -> stage.setIconified(true));
        ui.maximize.setOnAction(e -> stage.setMaximized(!stage.isMaximized()));
        ui.close.setOnAction(e -> stage.close());
        double[] offset=new double[2];
        ui.frame.setOnMousePressed(e -> {
            offset[0]=e.getScreenX()-stage.getX();
            offset[1]=e.getScreenY()-stage.getY();
        });
        ui.frame.setOnMouseDragged(e -> {
            if (!stage.isMaximized()) {
                stage.setX(e.getScreenX()-offset[0]);
                stage.setY(e.getScreenY()-offset[1]);
            }
        });
        ui.frame.setOnMouseClicked(e -> { if (e.getClickCount()==2) ui.maximize.fire(); });
        host.addEventFilter(MouseEvent.MOUSE_MOVED,e -> host.setCursor(
            !stage.isMaximized() && e.getSceneX()>host.getWidth()-18 && e.getSceneY()>host.getHeight()-18
            ? Cursor.SE_RESIZE : Cursor.DEFAULT));
        host.addEventFilter(MouseEvent.MOUSE_DRAGGED,e -> {
            if (host.getCursor()==Cursor.SE_RESIZE) {
                stage.setWidth(Math.max(stage.getMinWidth(),e.getScreenX()-stage.getX()));
                stage.setHeight(Math.max(stage.getMinHeight(),e.getScreenY()-stage.getY()));
                e.consume();
            }
        });
    }

    private void reset() {
        timer.stop();
        if (config==null) {
            changing=true;
            manual=false;
            for (int i=0;i<ui.fields.length;i++) ui.fields[i].setText(Scenario.DEFAULTS.get(i));
            ui.script.setText("1:0:5\n2:0:5\n3:1:2\n4:5:3");
            ui.speed.setValue(1);
            changing=false;
        }
        run=null;
        ui.pan.setValue(0);
        validate();
    }

    private void validate() {
        if (changing || run!=null) return;
        var values=Arrays.stream(ui.fields).map(TextField::getText).toList();
        var result=Scenario.validate(values,manual?ui.script.getText():null);
        config=result.scenario();
        ui.form(manual,result.errors());
        style(ui.script,"bad",result.errors().containsKey(7));
        ui.table.getItems().clear();
        if (config!=null) {
            ui.table.getItems().add(new Entry(0,"System",null,null,"Simulation initialized. Ready to start.",true));
        } else {
            result.errors().forEach((index,message) -> ui.table.getItems().add(new Entry(0,
                "Validation Error",null,null,(index==7?"Manual input":ui.fields[index].getId())+" — "+message,true)));
        }
        int count=count();
        ui.pan.setMax(Traffic.width(count)-628);
        if (ui.pan.getValue()>ui.pan.getMax()) ui.pan.setValue(ui.pan.getMax());
        ui.pan.setVisible(count>3);
        ui.pan.setVisibleAmount(628);
        ui.pan.setUnitIncrement(32);
        ui.pan.setBlockIncrement(288);
        ui.bars(count);
        sync();
    }

    private int count() {
        if (config!=null) return config.pumps();
        try {
            int number=Integer.parseInt(ui.fields[0].getText().strip());
            if (number>=1 && number<=64) return number;
        } catch (NumberFormatException ignored) {
            // Invalid pump input uses the three-pump preview only.
        }
        return 3;
    }
    private double speed() { return Math.round(ui.speed.getValue()*10)/10.; }
    private static String format(String s,Object... args) { return String.format(Locale.ROOT,s,args); }

    void advance(double dt) {
        if (run==null || run.mode()!=Mode.RUNNING) return;
        int revision=run.revision();
        run.tick(dt,speed());
        refresh+=dt;
        if (run.mode()!=Mode.RUNNING) { sync(); return; }
        if (run.revision()!=revision) content();
        else if (refresh>=.1) metrics();
        ui.view.draw();
    }

    private void sync() {
        boolean ready=run==null, invalid=config==null;
        boolean running=!ready && run.mode()==Mode.RUNNING;
        boolean paused=!ready && run.mode()==Mode.PAUSED;
        boolean done=!ready && run.mode()==Mode.COMPLETED;
        for (Pane input:ui.inputs) input.setDisable(!ready);
        ui.script.setDisable(!ready);
        ui.start.setDisable(!ready || invalid);
        ui.pause.setDisable(!running);
        ui.resume.setDisable(!paused);
        ui.step.setDisable(!paused);
        ui.next.setDisable(!paused);
        ui.reset.setDisable(ready && !invalid);
        ui.reset.setText(invalid?"Reset to Defaults":done?"Reset Simulation":"Reset");
        style(ui.step,"stepping",paused);
        ui.resume.setText(paused?"Resume Simulation":"Resume");
        for (Button b:List.of(ui.start,ui.pause,ui.resume,ui.reset))
            style(b,"primary",b==ui.reset?done || invalid:!b.isDisabled());
        if (running) { last=0; timer.start(); }
        else timer.stop();
        content();
    }

    private void content() {
        if (config==null) ui.badge("STATUS: INVALID CONFIGURATION","danger","alert",247,31);
        else if (run==null) ui.badge("STATUS: READY (NOT STARTED)","pending",null,211,31);
        else if (run.mode()==Mode.PAUSED) ui.badge("STATUS: PAUSED","pending","pause",146,31);
        else if (run.mode()==Mode.COMPLETED) ui.badge("STATUS: COMPLETED","success","dot",174,31);
        else if (run.heavy()) ui.badge("RUNNING  •  HEAVY TRAFFIC\n"+run.snapshot().waiting().size()+
            " waiting   /   "+LANE_CAPACITY+" lane spaces","danger","alert",251,47);
        else ui.badge("STATUS: RUNNING","success","dot",153,31);
        ui.queue(run,config==null,dark);
        ui.table.scrollTo(Math.max(0,ui.table.getItems().size()-1));
        sceneUpdate();
        metrics();
    }

    private void sceneUpdate() {
        ui.view.update(run,count(),dark,config==null,ui.pan.getValue(),ui.density);
    }

    private void metrics() {
        refresh=0;
        var snapshot=run==null?simulation.Simulation.Snapshot.initial():run.snapshot();
        var stats=snapshot.stats();
        long t=run==null?0:run.seconds();
        String full=time(t);
        ui.clock.setText(full.length()>9?format("%.2e s",(double)t):full);
        ui.clock.setStyle(full.length()>8?"-fx-font-size: 13px;":"");
        ui.metric(0,Integer.toString(run==null?0:run.arrived()));
        ui.metric(1,stats.completed()+" / "+(config==null?"—":config.cars().size()));
        ui.metric(2,snapshot.waiting().size()+(run!=null && run.heavy()?" (Peak "+run.peak()+")":""));
        ui.metric(3,snapshot.active().size()+" / "+(config==null?"—":count()));
        ui.metric(4,duration(stats.meanWait()));
        ui.metric(5,duration(stats.totalWait()));
        ui.metric(6,format("%.1f%%",run==null?0:100*run.utilization()));
        ui.metric(7,full.length()>16?format("%.3e s",(double)t):full);
        for (int i=0;i<ui.meters.size();i++) {
            double ratio=run==null?0:run.utilization(i);
            ui.meters.get(i).setProgress(ratio);
            ui.values.get(i).setText(ratio==0?"0%":format("%.1f%%",100*ratio));
        }
        var runtime=Runtime.getRuntime();
        long heap=(runtime.totalMemory()-runtime.freeMemory())/1048576;
        ui.metrics[5].getTooltip().setText(stats.totalWait()+" s");
        ui.metrics[7].getTooltip().setText(full);
        ui.summary.setText("JavaFX "+System.getProperty("javafx.version")+"   •   Data Structures Project   •   Heap: "
            +heap+" MB   •   "+ui.badge.getText().replace('\n',' ')+"   •   "+full+
            (dark?"   •   Dark Theme":"")+"   •   Double-click log for history");
    }

    private String duration(double seconds) {
        return format(seconds>=1e9?"%.3e s":"%.1f s",seconds);
    }

    private void theme(Parent node) {
        node.getStylesheets().setAll(getClass().getResource("/styles/components.css").toExternalForm(),
            getClass().getResource(dark?"/styles/dark.css":"/styles/light.css").toExternalForm());
    }

    private Dialog<ButtonType> dialog(String title,Node content,ButtonType... actions) {
        var dialog=new Dialog<ButtonType>();
        dialog.initOwner(stage);
        dialog.setTitle(title);
        var pane=dialog.getDialogPane();
        theme(pane);
        pane.setContent(content);
        pane.getButtonTypes().addAll(actions);
        return dialog;
    }

    private void settings() {
        var night=new CheckBox("Dark theme");
        night.setId("dark"); night.setSelected(dark);
        var explicit=new CheckBox("Manual vehicle input  •  id:arrival:duration");
        explicit.setId("manual"); explicit.setSelected(manual); explicit.setDisable(run!=null);
        var box=new VBox(14,night,explicit,new Label("Reset before changing the input mode."));
        var dialog=dialog("Simulation settings",box,ButtonType.APPLY,ButtonType.CANCEL);
        dialog.setOnHidden(e -> {
            if (dialog.getResult()!=ButtonType.APPLY) return;
            dark=night.isSelected();
            manual=explicit.isSelected();
            theme(stage.getScene().getRoot());
            if (run==null) validate(); else content();
        });
        dialog.show();
    }

    private void help() {
        dialog("Gas Station Simulator • Help",new Label("""
            Run 1–64 pumps with 1–500 generated vehicles. Intervals are in seconds.
            The first arrival is at zero. Both ends of each random range are included.
            Use Settings for manual rows or to change the theme during playback.

            Pause to step by one simulated second. Next event skips idle time in manual mode.
            Reset keeps valid inputs. Reset to Defaults clears configuration errors.

            The lane warns at 8 of 10 spaces. The linked FIFO continues beyond the lane.
            Click FRONT for the full queue. Hover over a pump for timing and utilization.
            Scroll below the station to reach more pumps. Double-click the log for history.
            Waiting times include completed vehicles. Total Vehicles counts arrivals.
            Drag the bottom-right corner to resize the window."""),
            ButtonType.CLOSE).show();
    }

    private void queueDetails() {
        var list=run==null?List.<model.Vehicle>of():run.snapshot().waiting();
        var text=new TextArea(list.stream().map(v -> id(v.id())).collect(Collectors.joining(" → ","FRONT → ",list.isEmpty()?"REAR":" → REAR")));
        text.setEditable(false);
        text.setWrapText(true);
        dialog("FIFO snapshot • "+list.size()+" waiting",text,ButtonType.CLOSE).show();
    }

    private void history() {
        var list=new ListView<Entry>(ui.table.getItems());
        list.setPrefSize(800,380);
        list.setCellFactory(view -> new ListCell<>() {
            protected void updateItem(Entry e,boolean empty) {
                super.updateItem(e,empty);
                setText(empty?null:time(e.time())+"    "+(e.audit()?"[UI] ":"")+e.type()+"    "+
                    (e.vehicle()==null?"":id(e.vehicle())+"    ")+(e.pump()==null?"":"Pump "+e.pump()+"    ")+e.description());
            }
        });
        list.scrollTo(list.getItems().size()-1);
        dialog("Event history",list,ButtonType.CLOSE).show();
    }

    @Override public void stop() { timer.stop(); }
    public static void main(String[] args) { launch(args); }
}
