package application;

import javafx.application.Platform;
import javafx.stage.*;
import javafx.scene.control.*;
import javafx.scene.image.PixelFormat;
import javafx.scene.SnapshotParameters;
import javafx.geometry.Rectangle2D;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.nio.file.*;
import java.util.concurrent.*;
import presentation.*;

public final class VisualCheck {
    private static Path out;
    private static Stage window;
    private static StationApp app;
    private static Dashboard ui;
    private static boolean hidpi;
    private static volatile Throwable failure;

    public static void main(String[] args) throws Exception {
        out=Path.of(args[0]);
        hidpi=Double.parseDouble(args[1])>1;
        Thread.setDefaultUncaughtExceptionHandler((t,e) -> { failure=e; e.printStackTrace(); });
        Platform.startup(() -> Platform.setImplicitExit(false));
        try {
            fx(() -> {
                app=new StationApp();
                window=new Stage();
                app.start(window);
                ui=app.ui;
                System.out.println("JavaFX "+System.getProperty("javafx.runtime.version")+" scale "+window.getOutputScaleX());
                check(window.isShowing() && ui.start.getScene()!=null,"production window");
                check(window.getOutputScaleX()==Double.parseDouble(args[1]),"output scale");
                check(app.getClass().getResource("/styles/dark.css").getProtocol().equals("jar"),"packaged CSS");
                check(!ui.start.isDisabled() && ui.pause.isDisabled() && ui.reset.isDisabled(),"ready controls");
                if (!hidpi) shot("01-ready-light");
                for (int[] size:new int[][]{{1050,590},{1366,768},{1600,900},{1920,1080}}) {
                    int w=size[0],h=size[1];
                    capture("evidence/windows/"+args[1]+"-"+w+"x"+h,w,h);
                    var b=ui.reset.localToScene(ui.reset.getBoundsInLocal());
                    var right=ui.stats.localToScene(ui.stats.getBoundsInLocal());
                    check(b.getMinX()>=0 && b.getMaxY()<h && right.getMaxX()<=w,"bounds "+w+"x"+h);
                }
                ui.maximize.fire();
            });
            Thread.sleep(650);
            fx(() -> {check(window.isMaximized(),"maximize");ui.maximize.fire();});
            Thread.sleep(650);
            fx(() -> {
                check(!window.isMaximized(),"restore");
                ui.help.fire();
                var help=dialog();
                check(help.getContent()!=null,"help");
                ((Button)help.lookupButton(ButtonType.CLOSE)).fire();
                ui.fields[2].setText("3");ui.fields[3].setText("3");
                ui.fields[4].setText("15");ui.fields[5].setText("18");
                ui.start.fire();
                check(ui.start.isDisabled() && !ui.pause.isDisabled() && ui.fields[1].isDisabled(),"running controls");
                app.advance(18.38);
                check(app.run.arrived()==7 && app.run.snapshot().active().size()==3,"real arrivals and active pumps");
                var before=app.run.snapshot();
                if (!hidpi) shot("02-running-light");
                settings("dark");
                check(before.equals(app.run.snapshot()) && ui.getScene().getRoot().getStylesheets().get(1).endsWith("dark.css"),"dark theme keeps state");
                if (!hidpi) shot("03-running-dark");
                else capture("evidence/windows/high-dpi-dark",1344,756);
                settings("dark");
                app.advance(2.31);
                ui.pause.fire();
                check(ui.pause.isDisabled() && !ui.resume.isDisabled() && !ui.step.isDisabled(),"pause controls");
                if (!hidpi) shot("04-paused-light");
                check(ui.resume.prefWidth(-1)<=ui.resume.getWidth(),"resume label fits");
                check(ui.table.getItems().getLast().type().equals("Simulation Paused"),"pause audit");
                check(ui.table.getItems().stream().filter(e -> !e.audit()).count()==23,"simulation history before step");
                double f=app.run.fraction();
                app.advance(40);
                check(app.run.seconds()==20 && app.run.fraction()==f,"frozen fraction and time");
                ui.step.fire();
                check(app.run.seconds()==21 && app.run.mode()==Playback.Mode.PAUSED,"one second step");
                ui.resume.fire();
                app.advance(27.1);
                check(app.run.heavy() && ui.badge.getText().contains("HEAVY"),"heavy traffic");
                if (!hidpi) shot("05-heavy-traffic");
                else capture("evidence/windows/high-dpi-heavy",1344,756);
                check(app.run.snapshot().waiting().stream().allMatch(v -> ui.view.drawnIds().contains(v.id())),
                    "all eight waiting vehicles drawn");
                var waiting=app.run.snapshot().waiting();
                check(((Label)ui.tags.getChildren().get(2)).getText().equals(Playback.id(waiting.getFirst().id()))
                        && ui.queueNote.getText().startsWith(waiting.size()+" waiting"),"FIFO labels and length");
                for (var target:java.util.List.of(ui.tags,ui.table)) {
                    var click=new javafx.scene.input.MouseEvent(javafx.scene.input.MouseEvent.MOUSE_CLICKED,
                        1,1,1,1,javafx.scene.input.MouseButton.PRIMARY,2,false,false,false,false,
                        false,false,false,false,false,false,null);
                    target.fireEvent(click);
                    var pane=dialog();
                    check(target==ui.tags ? pane.getContent() instanceof TextArea : pane.getContent() instanceof ListView,
                        "FIFO and history mouse dialog "+target.getId());
                    ((Button)pane.lookupButton(ButtonType.CLOSE)).fire();
                }
                app.advance(2000);
                if (!hidpi) shot("06-completed");
                else capture("evidence/windows/high-dpi-completed",1344,756);
                check(app.run.snapshot().stats().completed()==50 && ui.view.drawnIds().isEmpty()
                    && ui.start.isDisabled() && !ui.reset.isDisabled() && ui.step.isDisabled(),"completion");
                check(ui.table.getItems().size()==253,"full history with UI audit entries");
                ui.reset.fire();
                check(app.run==null && ui.clock.getText().equals("00:00:00") && ui.table.getItems().size()==1,"reset");
                ui.fields[0].setText("0");ui.fields[1].setText("-5");
                ui.fields[2].setText("12");ui.fields[3].setText("4");ui.fields[6].setText("abc");
                ui.start.fire();
                check(ui.start.isDisabled() && app.run==null && ui.errorCount.getText().equals("4 ERRORS")
                    && ui.table.getItems().stream().allMatch(Playback.Entry::audit),"four validation errors only");
                if (!hidpi) shot("07-invalid-configuration");
                ui.reset.fire();
                check(!ui.start.isDisabled() && ui.fields[6].getText().equals("42"),"restore defaults");
                settings("manual");
                ui.fields[0].setText("2");
                ui.script.setText("1:0:5\n2:0:5\n3:1:2\n4:5:3");
                ui.start.fire();ui.pause.fire();
                check(app.run.snapshot().active().size()==2,"R03 parallel dispatch");
                ui.next.fire();
                check(app.run.snapshot().waiting().getFirst().id()==3 &&
                    app.run.snapshot().stats().busySeconds()==2,"R03 FIFO and elapsed service");
                ui.next.fire();
                check(app.run.snapshot().active().get(1).id()==3,"R03 queued car wins tie");
                ui.resume.fire();app.advance(10);
                var stats=app.run.snapshot().stats();
                check(stats.completed()==4 && stats.totalWait()==4 && stats.busySeconds()==15 &&
                    app.run.seconds()==8 && app.run.utilization()==.9375,"R03 totals");
                ui.reset.fire();ui.script.clear();ui.start.fire();
                check(app.run.mode()==Playback.Mode.COMPLETED && app.run.utilization()==0,"empty input");
                ui.reset.fire();
                for (String bad:new String[]{"1:0:1 2:0:2","1:0:1\n1:2:1"}) {
                    ui.script.setText(bad);
                    check(ui.start.isDisabled(),"manual input rejected");
                }
                ui.fields[0].setText("1");
                ui.script.setText("42:10:4\n27:11:2");
                ui.start.fire();ui.pause.fire();ui.next.fire();
                check(app.run.seconds()==10 && app.run.snapshot().active().get(1).id()==42,"manual next event");
                ui.reset.fire();
                settings("manual");
                ui.fields[0].setText("64");ui.fields[1].setText("500");
                ui.fields[2].setText("0");ui.fields[3].setText("0");
                long start=System.nanoTime();
                ui.start.fire();ui.pan.setValue(ui.pan.getMax());app.advance(2);
                capture("evidence/windows/large-"+args[1],1344,756);
                check(app.run.snapshot().waiting().size()==436 && ui.meters.size()==64 &&
                    ui.view.drawnIds().contains(64) && ui.pan.isVisible(),"500 arrivals, 64 pumps and last bay");
                System.out.println("Stress start incl. capture (ms) "+(System.nanoTime()-start)/1e6);
                ui.speed.setValue(5);
                ui.pause.fire();ui.resume.fire();
            });
            Thread.sleep(900);
            fx(() -> {
                check(app.run.seconds()>2,"live timer at 5x");
                ui.pause.fire();
            });
            double frozen=app.run.seconds()+app.run.fraction();
            Thread.sleep(400);
            fx(() -> {
                check(frozen==app.run.seconds()+app.run.fraction(),"real pause");
                for(int i=0;i<5;i++) {ui.reset.fire();ui.start.fire();}
                ui.reset.fire();
                check(app.run==null && ui.table.getItems().size()==1,"repeated reset");
                ui.close.fire();check(!window.isShowing(),"close");
            });
            if(failure!=null) throw new AssertionError(failure);
        } catch(Throwable ex) {
            ex.printStackTrace();
            System.exit(1);
        } finally {Platform.exit();}
    }

    private static DialogPane dialog() {
        return Window.getWindows().stream().filter(w -> w.isShowing() && w!=window)
            .map(w -> w.getScene().getRoot()).filter(DialogPane.class::isInstance)
            .map(DialogPane.class::cast).findFirst().orElseThrow();
    }
    private static void settings(String option) {
        ui.settings.fire();
        var pane=dialog();
        ((CheckBox)pane.lookup("#"+option)).fire();
        ((Button)pane.lookupButton(ButtonType.APPLY)).fire();
    }
    private static void check(boolean ok,String name) {
        if (!ok) throw new AssertionError(name);
        System.out.println("PASS "+name);
    }
    private static void fx(Runnable r) throws Exception {
        var task=new FutureTask<Void>(r,null);
        Platform.runLater(task);
        task.get(45,TimeUnit.SECONDS);
    }
    private static void shot(String name) {
        capture("screenshots/"+name,1920,1080);
        capture("comparisons/"+name,1344,756);
        System.out.println(name+" "+ui.badge.getText().replace("•","-")+" "+ui.clock.getText()+" "+ui.queueNote.getText()
            +" "+ui.view.drawnIds()+" "+(app.run==null?"":app.run.snapshot().stats()));
    }
    private static void capture(String name,int width,int height) {
        try {
            var root=window.getScene().getRoot();
            root.resize(width,height);
            root.applyCss();root.layout();
            var params=new SnapshotParameters();
            params.setViewport(new Rectangle2D(0,0,width,height));
            var image=root.snapshot(params,null);
            int[] rgb=new int[width*height];
            image.getPixelReader().getPixels(0,0,width,height,PixelFormat.getIntArgbInstance(),rgb,0,width);
            var buffer=new BufferedImage(width,height,BufferedImage.TYPE_INT_RGB);
            buffer.setRGB(0,0,width,height,rgb,0,width);
            Path file=out.resolve(name+".png");
            Files.createDirectories(file.getParent());
            ImageIO.write(buffer,"png",file.toFile());
        } catch(Exception e) {throw new RuntimeException(e);}
    }
}
