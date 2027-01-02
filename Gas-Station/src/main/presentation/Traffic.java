package presentation;

import model.*;
import simulation.Simulation.Snapshot;
import simulation.Station;
import java.util.*;

/** Render tracks are projections of a snapshot. No queue or dispatch decisions live here. */
public final class Traffic {
    public enum Phase {
        NOT_ARRIVED, ENTERING, MOVING_TO_QUEUE, WAITING, MOVING_TO_PUMP,
        FUELING, LEAVING_PUMP, EXITING, COMPLETED
    }
    public record Pose(double x, double y, double angle, Phase phase) {}
    private record Point(double x, double y) {}
    private record Track(long changed, double duration, Phase target, int slot, Point[] route) {
        Pose sample(long now, double part) {
            double elapsed = (now - changed) + part;
            if (elapsed < 0 || target == Phase.NOT_ARRIVED)
                return new Pose(45,340,-90,Phase.NOT_ARRIVED);
            if (elapsed >= duration) {
                Point p = route[route.length - 1];
                double angle = target == Phase.WAITING ? switch (slot) {
                    case 5 -> 62;
                    case 6 -> 27;
                    case 7 -> -42;
                    case 8,9 -> -90;
                    default -> 0;
                } : 0;
                return new Pose(p.x, p.y, angle, target);
            }
            double t = elapsed / duration;
            double offset = t * (route.length - 1);
            int i = Math.min((int)offset, route.length - 2);
            Point a = route[i], b = route[i+1];
            double f = offset - i;
            double angle = Math.toDegrees(Math.atan2(b.y-a.y, b.x-a.x));
            boolean fromRoad = route[0].y > 310;
            Phase status = switch (target) {
                case WAITING -> fromRoad && i < 2 ? Phase.ENTERING : Phase.MOVING_TO_QUEUE;
                case FUELING -> fromRoad && i < 2 ? Phase.ENTERING : Phase.MOVING_TO_PUMP;
                case COMPLETED -> i < 2 ? Phase.LEAVING_PUMP : Phase.EXITING;
                default -> target;
            };
            return new Pose(a.x + (b.x-a.x)*f, a.y + (b.y-a.y)*f, angle, status);
        }
    }

    private final Map<Integer,Track> tracks = new LinkedHashMap<>();
    private final int pumps;
    // Snapshot index zero is the front. Five marked spaces and five on the approach.
    private static final Point[] LANE = {
        new Point(450,259),new Point(387,259),new Point(324,259),new Point(261,259),new Point(198,259),
        new Point(142,213),new Point(110,162),new Point(55,179),new Point(45,235),new Point(45,289)
    };
    public static final int VISIBLE = LANE.length;
    public static final double EXIT_TIME = 4.0;

    public Traffic(Scenario scenario) {
        pumps = scenario.pumps();
        for (var v : scenario.cars())
            tracks.put(v.id(), new Track(0,0,Phase.NOT_ARRIVED,-1,new Point[]{new Point(45,340)}));
    }

    public static double width(int pumps) { return 628 + Math.max(0,pumps-3)*96; }
    public static double bay(int count,int id) {
        return 228 + (id-1)*96 + (3-Math.min(3,count))*48;
    }

    public Pose pose(int id, long time, double fraction) {
        return tracks.get(id).sample(time, fraction);
    }
    public Set<Integer> ids() { return Collections.unmodifiableSet(tracks.keySet()); }

    public void accept(Snapshot s, List<Station.PumpState> states) {
        double exit = width(pumps) - 106;
        int leaving = 0;
        for (var event : s.arrivalsAndEnds()) {
            if (event.type() != Event.Type.SERVICE_END) continue;
            double x = bay(pumps,event.pumpId());
            double delay = Math.min(1.9,.65 * leaving++);
            tracks.put(event.vehicle().id(), new Track(s.now(), EXIT_TIME + delay, Phase.COMPLETED,-1,
                new Point[]{new Point(x,159),new Point(x+40,158),new Point(x+68,141),
                    new Point(exit,126),new Point(exit,83),new Point(exit+8,59),
                    new Point(exit+33,45),new Point(exit+130,45)}));
        }
        for (var pump : states) pump.end().ifPresent(end -> {
            if (Playback.start(end) != s.now()) return;
            int id = end.vehicle().id();
            var old = pose(id,s.now(),0);
            double x = bay(pumps,pump.id());
            Point[] route;
            if (old.phase() == Phase.NOT_ARRIVED) {
                route = new Point[]{new Point(45,333 + 54*Math.min(4,pump.id()-1)),new Point(45,235),
                    new Point(50,187),new Point(72,164),new Point(110,159),new Point(x,159)};
            } else {
                route = new Point[]{new Point(old.x,old.y),new Point(Math.max(455,old.x),259),
                    new Point(489,237),new Point(493,195),new Point(462,159),new Point(x,159)};
            }
            tracks.put(id,new Track(s.now(),Math.min(1.35,end.vehicle().serviceDuration()*.72),
                Phase.FUELING,pump.id(),route));
        });
        int arrivals = 0;
        for (int i = 0; i < s.waiting().size(); i++) {
            int id = s.waiting().get(i).id();
            var previous = tracks.get(id);
            if (previous.target == Phase.WAITING && previous.slot == i) continue;
            var old = previous.sample(s.now(),0);
            if (i>=VISIBLE) {
                tracks.put(id,new Track(s.now(),0,Phase.WAITING,i,new Point[]{new Point(45,350)}));
                continue;
            }
            // Follow every intervening bend, including when several pumps free together.
            boolean entering = previous.target == Phase.NOT_ARRIVED || previous.slot >= VISIBLE;
            int first = entering ? VISIBLE : previous.slot;
            var route = new ArrayList<Point>();
            route.add(new Point(old.x,old.y));
            // Keep a full slot of distance between simultaneous arrivals.
            if (entering) {
                for (int j=0;j<arrivals;j++) route.add(new Point(45,340));
                arrivals++;
            }
            for (int j=first-1;j>=i;j--) {
                // A new batch may arrive while the last motion is still in progress.
                if (!entering && old.phase!=Phase.WAITING && LANE[j].x<old.x) continue;
                route.add(LANE[j]);
            }
            if (route.size()==1) route.add(LANE[i]);
            double duration = entering ? .17*(route.size()-1) : .48;
            tracks.put(id,new Track(s.now(),duration,Phase.WAITING,i,route.toArray(Point[]::new)));
        }
    }

    public boolean visible(int id) {
        var t = tracks.get(id);
        return t.target != Phase.NOT_ARRIVED && (t.target != Phase.WAITING || t.slot < VISIBLE);
    }

    public void finish() {
        tracks.replaceAll((id,old) -> new Track(0,0,Phase.COMPLETED,-1,new Point[]{new Point(width(pumps)+30,45)}));
    }
}
