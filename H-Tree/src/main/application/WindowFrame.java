package application;

import javafx.scene.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.transform.Scale;
import javafx.stage.*;

final class WindowFrame {
    private final Stage stage;
    private final Dashboard ui;

    WindowFrame(Stage stage,Dashboard ui,Runnable resize) {
        this.stage=stage;
        this.ui=ui;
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
                boolean changed=ui.density!=density || ui.getHeight()!=getHeight()/unit;
                ui.layoutPage(getHeight()/unit,density);
                if (changed) resize.run();
            }
        };
        stage.outputScaleXProperty().addListener(obs -> host.requestLayout());
        stage.initStyle(StageStyle.UNDECORATED);
        stage.setTitle("H-Tree Visualizer v1.0 — JavaFX Data Structures Project");
        var bounds=Screen.getPrimary().getVisualBounds();
        double unit=Math.min(1,Math.min(bounds.getWidth()/1344,bounds.getHeight()/756));
        stage.setMinWidth(Math.min(1050,bounds.getWidth()));
        stage.setMinHeight(Math.min(590,bounds.getHeight()));
        stage.setScene(new Scene(host,1344*unit,756*unit));
        windowActions(host);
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

}
