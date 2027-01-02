package presentation;

import model.Event;
import model.Vehicle;
import simulation.Simulation.Snapshot;
import simulation.Station;
import java.util.*;
import java.util.function.Consumer;

/** Exact integer event boundaries and a fractional clock for the display between events. */
public final class Playback {
    public enum Mode { RUNNING, PAUSED, COMPLETED }
    public record Entry(long time, String type, Integer vehicle, Integer pump, String description, boolean audit) {}
    public static final int LANE_CAPACITY = 10;
    private final Station engine;
    private final long[] busy;
    private final Consumer<Entry> log;
    private final Traffic traffic;
    private List<Station.PumpState> pumps;
    private Mode mode = Mode.RUNNING;
    private long seconds;
    private double fraction;
    private int peak;
    private int revision;

    public Playback(Scenario config, Consumer<Entry> log) {
        this.log = log;
        engine = config.station();
        busy = new long[config.pumps()];
        pumps = engine.pumpStates();
        traffic = new Traffic(config);
        advanceTo(0, 0);
    }

    public Mode mode() { return mode; }
    public long seconds() { return seconds; }
    public double fraction() { return fraction; }
    public int peak() { return peak; }
    public int revision() { return revision; }
    public Snapshot snapshot() { return engine.snapshot(); }
    public List<Station.PumpState> pumps() { return pumps; }
    public Traffic traffic() { return traffic; }
    public int arrived() {
        var s = snapshot();
        return s.stats().completed() + s.waiting().size() + s.active().size();
    }
    public boolean heavy() { return snapshot().waiting().size() * 5 >= LANE_CAPACITY * 4; }

    public void pause() {
        if (mode != Mode.RUNNING) return;
        mode = Mode.PAUSED;
        audit("Simulation Paused", "Simulation paused by user");
    }

    public void resume() {
        if (mode != Mode.PAUSED) return;
        mode = Mode.RUNNING;
        audit("Simulation Resumed", "Playback resumed");
    }

    public void step() {
        if (mode == Mode.PAUSED) advanceTo(seconds + 1, fraction);
    }

    public void nextEvent() {
        if (mode == Mode.PAUSED) advanceTo(engine.nextTime(), 0);
    }

    public void tick(double wallSeconds, double speed) {
        if (!Double.isFinite(speed) || speed < .5 || speed > 5 || wallSeconds < 0
                || !Double.isFinite(wallSeconds)) throw new IllegalArgumentException("Invalid playback rate or time");
        if (mode != Mode.RUNNING) return;
        double delta = fraction + wallSeconds * speed;
        long whole = (long)delta;
        if (whole >= Long.MAX_VALUE - seconds) advanceTo(Long.MAX_VALUE, 0);
        else advanceTo(seconds + whole, delta - whole);
    }

    private void advanceTo(long target, double part) {
        while (engine.hasNext() && engine.nextTime() <= target) {
            var state = engine.step();
            seconds = state.now();
            fraction = 0;
            pumps = engine.pumpStates();
            for (var event : state.arrivalsAndEnds()) {
                var v = event.vehicle();
                if (event.type() == Event.Type.SERVICE_END) {
                    busy[event.pumpId()-1] += v.serviceDuration();
                    record("Service Completed", v, event.pumpId(), "Service finished after " + v.serviceDuration() + " s");
                    record("Vehicle Departure", v, event.pumpId(), "Released pump and departed");
                } else {
                    record("Vehicle Arrival", v, null, "Arrived at the entrance");
                    record("Queue Entry", v, null, "Joined FIFO before dispatch");
                }
            }
            for (var pump : pumps) pump.end().ifPresent(end -> {
                if (start(end) == seconds)
                    record("Service Started", end.vehicle(), pump.id(), "Fueling until " + time(end.time()));
            });
            peak = Math.max(peak, state.waiting().size());
            traffic.accept(state, pumps);
            revision++;
        }
        if (!engine.hasNext()) {
            mode = Mode.COMPLETED;
            traffic.finish();
            log.accept(new Entry(seconds,"Simulation Completed",null,null,
                "All " + engine.totalVehicles() + " vehicles processed",false));
        } else {
            seconds = target;
            fraction = part;
        }
    }

    private void record(String type, Vehicle v, Integer pump, String message) {
        log.accept(new Entry(seconds, type, v.id(), pump, message, false));
    }
    private void audit(String type, String message) {
        log.accept(new Entry(seconds, type, null, null, message, true));
    }

    public static long start(Event end) { return end.time() - end.vehicle().serviceDuration(); }

    public double progress(Event end) {
        double elapsed = (seconds - start(end)) + fraction;
        return Math.clamp(elapsed / end.vehicle().serviceDuration(), 0, 1);
    }

    public double utilization(int index) {
        double now = seconds + fraction;
        if (now == 0) return 0;
        var end = pumps.get(index).end();
        double extra = end.isEmpty() ? 0 : (seconds - start(end.get())) + fraction;
        return (busy[index] + extra) / now;
    }

    public double utilization() {
        double total = 0;
        for (int i = 0; i < busy.length; i++) total += utilization(i);
        return total / busy.length;
    }

    public static String time(long seconds) {
        return String.format(Locale.ROOT,"%02d:%02d:%02d",seconds / 3600, seconds / 60 % 60, seconds % 60);
    }

    public static String id(int id) { return "V-" + (id < 10 ? "0" : "") + id; }
}
