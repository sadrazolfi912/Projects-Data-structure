package presentation;

import java.util.*;
import model.Vehicle;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static presentation.Playback.*;
import static presentation.Traffic.Phase.*;

class PlaybackTest {
    private static Scenario manual(int count,String input) {
        return Scenario.validate(List.of(Integer.toString(count)),input).scenario();
    }
    private static Playback run(Scenario config) { return new Playback(config,e -> {}); }

    @Test void manualSpacingIsBoundedAndEmptyPartsAreInvalid() {
        assertNull(manual(1,"1:"+" ".repeat(32000)+"2"));
        assertNull(manual(1,"1:2:"));
        assertNull(manual(1,"1:2:3:4"));
        assertEquals(manual(1,"1:2:3"),manual(1,"1  :  2\t: 3"));
    }

    @Test void allInvalidGroupsAreCounted() {
        var invalid=Scenario.validate(List.of("0","-5","12","4","5","15","abc"),null);
        assertNull(invalid.scenario());
        assertEquals(Set.of(0,1,2,6),invalid.errors().keySet());
    }

    @Test void strictBoundsAndOverflow() {
        String[] invalid={"65","501","-1","86401","0","999999999999999999999","9223372036854775808"};
        for (int i=0;i<7;i++) {
            var fields=new ArrayList<>(Scenario.DEFAULTS);
            fields.set(i,invalid[i]);
            assertTrue(Scenario.validate(fields,null).errors().containsKey(i));
        }
        assertNull(manual(1,"1:0:1\n1:1:2"));
        assertNull(manual(1,"1:0:9223372036854775807\n2:0:1"));
        assertNull(manual(1," ".repeat(32769)));
        assertNull(Scenario.validate(List.of("2","1","0","0","4","3","0"),null).scenario());
    }

    @Test void generatorIsReproducibleAndBounded() {
        var a=Scenario.validate(Scenario.DEFAULTS,null).scenario();
        assertEquals(a,Scenario.validate(Scenario.DEFAULTS,null).scenario());
        assertEquals(50,a.cars().size());
        assertEquals(0,a.cars().getFirst().arrivalTime());
        long previous=0;
        for(var car:a.cars()) {
            long interval=car.arrivalTime()-previous;
            if (car.id()>1) assertTrue(interval>=2 && interval<=8);
            assertTrue(car.serviceDuration()>=5 && car.serviceDuration()<=15);
            previous=car.arrivalTime();
        }
        var max=Scenario.validate(List.of("64","500","0","0","86400","86400","-9223372036854775808"),null);
        assertEquals(new Vehicle(500,0,86400),max.scenario().cars().getLast());
    }

    @Test void playbackSpeedCannotChangeHistory() {
        var config=Scenario.validate(Scenario.DEFAULTS,null).scenario();
        var reference=config.station();
        while (reference.hasNext()) reference.step();
        List<Entry> baseline=null;
        for(double speed:new double[]{.5,1,2.7,5}) {
            var log=new ArrayList<Entry>();
            var p=new Playback(config,log::add);
            for (int i=0;i<5000 && p.mode()==Mode.RUNNING;i++) p.tick(.25,speed);
            assertEquals(Mode.COMPLETED,p.mode());
            assertEquals(reference.snapshot(),p.snapshot());
            assertEquals(reference.snapshot().now(),p.seconds());
            assertEquals(p.snapshot().stats().utilization(p.seconds(),3),p.utilization(),1e-12);
            assertEquals(251,log.size());
            if (baseline!=null) assertEquals(baseline,log);
            baseline=log;
        }
    }

    @Test void timelineOnlyPeeksAndStepKeepsFraction() {
        var scenario=manual(1,"1:10:4\n2:11:6");
        var station=scenario.station();
        assertEquals(10,station.nextTime());
        assertEquals(10,station.nextTime());
        assertEquals(0,station.snapshot().now());
        var p=run(scenario);
        p.tick(9.75,1);
        p.pause();p.tick(100,5);
        assertEquals(0,p.arrived());
        p.step();
        assertEquals(10,p.seconds());
        assertEquals(.75,p.fraction());
        assertEquals(Mode.PAUSED,p.mode());
        assertEquals(.75/4,p.progress(p.pumps().getFirst().end().orElseThrow()));
        p.nextEvent();
        assertEquals(11,p.seconds());
        assertEquals(0,p.fraction());
        p.resume();p.tick(1.5,2);
        assertEquals(1,p.snapshot().stats().completed());
        assertEquals(2,p.snapshot().active().get(1).id());
    }

    @Test void utilizationIncludesPartialServices() {
        var p=run(manual(2,"1:0:5\n2:0:5\n3:1:2\n4:5:3"));
        assertEquals(0,p.utilization());
        p.tick(2.5,1);
        assertEquals(1,p.utilization());
        assertEquals(.5,p.progress(p.pumps().getFirst().end().orElseThrow()));
        p.tick(5.5,1);
        assertEquals(4,p.snapshot().stats().totalWait());
        assertEquals(1,p.snapshot().stats().meanWait());
        assertEquals(7./8,p.utilization(0));
        assertEquals(1,p.utilization(1));
        assertEquals(15./16,p.utilization());
    }

    @Test void everyPhaseFollowsRealEvents() {
        var p=run(manual(1,"1:0:5\n2:1:4\n3:2:5"));
        var t=p.traffic();
        assertEquals(NOT_ARRIVED,t.pose(2,0,0).phase());
        p.tick(1,1);
        assertEquals(ENTERING,t.pose(2,1,.1).phase());
        assertEquals(MOVING_TO_QUEUE,t.pose(2,2,.1).phase());
        assertEquals(WAITING,t.pose(2,4,0).phase());
        p.tick(4,1);
        assertEquals(MOVING_TO_PUMP,t.pose(2,5,.3).phase());
        assertEquals(FUELING,t.pose(2,8,0).phase());
        p.tick(4,1);
        assertEquals(LEAVING_PUMP,t.pose(2,9,.05).phase());
        assertEquals(EXITING,t.pose(2,10,.5).phase());
        assertEquals(COMPLETED,t.pose(2,13,0).phase());
        p.tick(5,1);
        assertTrue(t.ids().stream().allMatch(id -> t.pose(id,14,0).phase()==COMPLETED));
    }

    @Test void thresholdAndOrderedOverflow() {
        var p=run(Scenario.validate(List.of("1","15","1","1","20","20","0"),null).scenario());
        p.tick(7,1);
        assertFalse(p.heavy());
        p.tick(1,1);
        assertTrue(p.heavy());
        p.tick(10,1);
        assertEquals(14,p.peak());
        assertEquals(15,p.arrived());
        var list=p.snapshot().waiting();
        var points=new HashSet<Traffic.Pose>();
        for(int i=0;i<list.size();i++) {
            int id=list.get(i).id();
            assertEquals(i+2,id);
            assertEquals(i<LANE_CAPACITY,p.traffic().visible(id));
            if (i<LANE_CAPACITY) assertTrue(points.add(p.traffic().pose(id,18,0)));
        }
        p.tick(2,1);
        assertEquals(2,p.snapshot().active().get(1).id());
        assertEquals(3,p.snapshot().waiting().getFirst().id());
        assertTrue(p.traffic().visible(12));
    }

    @Test void allPumpCountsKeepTheirAssignedIds() {
        for(int n:new int[]{1,2,3,4,10,64}) {
            var p=run(Scenario.validate(List.of(""+n,"500","0","0","5","5","42"),null).scenario());
            p.tick(2,1);
            assertEquals(n,p.pumps().size());
            for(var pump:p.pumps()) {
                int id=pump.end().orElseThrow().vehicle().id();
                assertEquals(Traffic.bay(n,pump.id()),p.traffic().pose(id,2,0).x());
            }
            p.tick(3000,1);
            assertEquals(500,p.snapshot().stats().completed());
            assertEquals(2500,p.snapshot().stats().busySeconds());
            assertTrue(p.snapshot().waiting().isEmpty());
        }
    }

    @Test void emptyAndLongBoundary() {
        var p=run(manual(1,""));
        assertEquals(Mode.COMPLETED,p.mode());
        assertEquals(0,p.utilization());
        var last=run(manual(1,"42:9223372036854775806:1"));
        last.pause();last.nextEvent();last.step();
        assertEquals(Long.MAX_VALUE,last.seconds());
        assertEquals(Mode.COMPLETED,last.mode());
        assertEquals(1,last.snapshot().stats().busySeconds());
    }

    @Test void invalidPlaybackRatesAreRejected() {
        var p=run(manual(1,"1:0:5"));
        for(double rate:new double[]{.49,5.1,Double.NaN,Double.POSITIVE_INFINITY})
            assertThrows(IllegalArgumentException.class,() -> p.tick(1,rate));
        assertThrows(IllegalArgumentException.class,() -> p.tick(-1,1));
    }
}
