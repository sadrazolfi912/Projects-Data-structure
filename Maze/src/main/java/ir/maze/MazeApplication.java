package ir.maze;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.util.Objects;

public final class MazeApplication extends Application {
    @Override public void start(Stage stage) throws Exception {
        var loader = new FXMLLoader(Objects.requireNonNull(
                getClass().getResource("/ir/maze/fxml/main.fxml")));
        var scene = new Scene(loader.load(), 740, 520);
        scene.getStylesheets().add(Objects.requireNonNull(
                getClass().getResource("/ir/maze/css/main.css")).toExternalForm());
        stage.setTitle("Maze | Data Structures Starter");
        stage.setScene(scene);
        stage.show();
    }
}
