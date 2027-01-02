package application;

import geometry.Drawing;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import model.InputValidator;
import renderer.TreeCanvas;

public final class HTreeApp extends Application {
    @Override public void start(Stage stage) {
        var drawing = new Drawing();
        var canvas = new TreeCanvas();
        canvas.setId("tree");
        var depth = field("depth", "4");
        var length = field("length", "100");
        var draw = new Button("Draw");
        draw.setId("draw");
        draw.setDefaultButton(true);
        var clear = new Button("Reset");
        clear.setId("reset");
        var status = new Label();
        clear.setOnAction(event -> {
            depth.setText("4");
            length.setText("100");
            canvas.display(java.util.List.of());
            status.setText("Canvas cleared. Press Draw to generate.");
        });
        draw.setStyle("-fx-background-color: #07695e; -fx-text-fill: white; -fx-padding: 7 22;");

        status.setId("status");
        status.setPadding(new Insets(12, 18, 12, 18));
        var bar = new HBox(12, new Label("H–TREE"), new Label("Depth 1–7"), depth,
                new Label("Length"), length, draw, clear);
        bar.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        bar.setPadding(new Insets(16));
        var root = new BorderPane(canvas, bar, null, status, null);
        root.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 15px; -fx-background-color: white;");
        draw.setOnAction(event -> {
            try {
                int levels = Integer.parseInt(depth.getText().strip());
                InputValidator.validateDepth(levels);
                double size = Double.parseDouble(length.getText().strip());
                drawing.generate(0, 0, size, levels, lines -> {
                    canvas.display(lines);
                    status.setText(lines.size() / 3 + " H shapes    /    " + lines.size() + " segments");
                });
            } catch (IllegalArgumentException ex) {
                status.setText("Invalid input. Use depth 1–7 and a representable positive length.");
            }
        });
        stage.setTitle("H-Tree | Recursive geometry");
        stage.setMinWidth(780);
        stage.setMinHeight(320);
        stage.setScene(new Scene(root, 920, 680));
        draw.fire();
        stage.show();
    }

    private static TextField field(String id, String initial) {
        var field = new TextField(initial);
        field.setId(id);
        field.setPrefColumnCount(6);
        return field;
    }

    public static void main(String[] args) { launch(args); }
}
