package application;

import java.util.ArrayList;
import java.util.Locale;
import javafx.animation.*;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import model.*;
import presentation.*;
import simulation.Station;

public final class StationApp extends Application {
    private final TextField count = new TextField("2");
    private final TextArea input = new TextArea("1:0:5\n2:0:5\n3:1:2\n4:5:3");
    private final Label status = new Label(), queue = new Label(), summary = new Label();
    private final Label pumps = new Label(), stats = new Label();
    private final Button start = new Button("Start"), pause = new Button("Pause");
    private final Button step = new Button("Step"), reset = new Button("Reset");
    private final Timeline timer = new Timeline(new KeyFrame(Duration.millis(850), e -> advance()));
    private Station station;

    @Override public void start(Stage stage) {
        count.setId("count");
        input.setId("input");
        status.setId("status");
        queue.setId("queue");
        pumps.setId("pumps");
        stats.setId("stats");
        summary.setId("summary");
        start.setId("start");
        pause.setId("pause");
        step.setId("step");
        reset.setId("reset");
        timer.setCycleCount(Animation.INDEFINITE);
        start.setOnAction(e -> {
            boolean first = station == null;
            if (prepare() && station.hasNext()) {
                timer.play();
                if (first) advance();
                else refresh();
            }
        });
        step.setOnAction(e -> { if (prepare()) advance(); });
        pause.setOnAction(e -> { timer.pause(); refresh(); });
        reset.setOnAction(e -> {
            timer.stop();
            station = null;
            refresh();
            input.requestFocus();
        });

        input.setStyle("-fx-font-family: Consolas; -fx-font-size: 17px;");
        var title = new Label("Gas Station   /   Event simulator");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        var editor = new VBox(10, new Label("Pumps   (1–64)"), count,
                new Label("ID : arrival : duration   (seconds)"), input,
                new Label("One vehicle per line"), new HBox(7, start, pause, step, reset));
        editor.setPrefWidth(346);
        VBox.setVgrow(input, Priority.ALWAYS);
        start.setStyle("-fx-background-color: #086c62; -fx-text-fill: white;");
        queue.setWrapText(true);
        var results = new VBox(15, summary, queue, pumps, stats);
        results.setPadding(new Insets(20));
        results.setStyle("-fx-background-color: #ffffff; -fx-font-family: Consolas; -fx-font-size: 16px;");
        summary.setStyle("-fx-text-fill: #086c62; -fx-font-weight: bold;");
        var scroll = new ScrollPane(results);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        HBox.setHgrow(scroll, Priority.ALWAYS);
        var body = new HBox(20, editor, scroll);
        VBox.setVgrow(body, Priority.ALWAYS);
        var page = new VBox(18, title, body, status);
        page.setPadding(new Insets(24));
        page.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 15px; -fx-background-color: #edf4f6;");
        status.setWrapText(true);
        stage.setScene(new Scene(page, 1010, 620));
        stage.setMinWidth(930);
        stage.setMinHeight(540);
        stage.setTitle("Gas Station");
        refresh();
        stage.show();
    }

    private boolean prepare() {
        if (station != null) return true;
        try {
            int n = Integer.parseInt(count.getText().strip());
            if (n < 1 || n > 64) throw new IllegalArgumentException("Use 1–64 pumps.");
            var fleet = new ArrayList<Vehicle>();
            for (var row : input.getText().lines().toList()) {
                if (row.isBlank()) continue;
                String[] parts = row.strip().split("\\s*:\\s*", -1);
                if (parts.length != 3) throw new IllegalArgumentException("Use ID:arrival:duration.");
                fleet.add(new Vehicle(Integer.parseInt(parts[0]), Long.parseLong(parts[1]), Long.parseLong(parts[2])));
            }
            var units = new ArrayList<Pump>();
            for (int i = 1; i <= n; i++) units.add(new FuelPump(i));
            station = new Station(fleet, units);
            refresh();
            return true;
        } catch (NumberFormatException | ArithmeticException ex) {
            status.setText("Invalid numbers or time overflow. Use whole seconds and positive integer IDs.");
        } catch (IllegalArgumentException ex) {
            status.setText(ex.getMessage());
        }
        return false;
    }

    private void advance() {
        if (station.hasNext()) station.step();
        if (!station.hasNext()) timer.stop();
        refresh();
    }

    private void refresh() {
        boolean editing = station == null;
        boolean running = timer.getStatus() == Animation.Status.RUNNING;
        boolean done = !editing && !station.hasNext();
        count.setEditable(editing);
        input.setEditable(editing);
        start.setDisable(done || running);
        start.setText(editing || done || running ? "Start" : "Resume");
        pause.setDisable(!running);
        step.setDisable(done || running);
        status.setText(editing ? "Ready. Edit the scenario or run the example."
                : done ? "Completed" : running ? "Running" : "Paused");
        var state = editing ? simulation.Simulation.Snapshot.initial() : station.snapshot();
        queue.setText(new QueueView().render(state));
        pumps.setText(editing ? "Pumps will be assigned on start." : new PumpDisplay().renderStates(station.pumpStates()));
        var s = state.stats();
        stats.setText(new StatisticsDisplay().render(s.completed(), s.totalWait(), s.busySeconds()));
        summary.setText(editing ? "Station idle" : String.format(Locale.ROOT,
                "%d vehicles  /  %d s elapsed  /  %.2f%% utilization",
                station.totalVehicles(), state.now(), 100 * s.utilization(state.now(), station.pumpStates().size())));
    }

    @Override public void stop() { timer.stop(); }
    public static void main(String[] args) { launch(args); }
}
