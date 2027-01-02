package application;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.beans.property.ReadOnlyStringWrapper;
import java.util.*;
import java.util.function.Function;
import presentation.*;
import static application.Icons.icon;
import static presentation.Playback.*;

/** Reference coordinates are logical pixels. The host adapts the scale and the log height. */
final class Dashboard extends Pane {
    final Pane frame = new Pane(), header = new Pane(), config = new Pane(), center = new Pane();
    final Pane stats = new Pane(), events = new Pane(), footer = new Pane();
    final StationView view = new StationView();
    final ScrollBar pan = new ScrollBar();
    final TableView<Entry> table = new TableView<>();
    final Slider speed = new Slider(.5,5,1);
    final TextField[] fields = new TextField[7];
    final Label[] errors = new Label[7], metrics = new Label[8];
    final List<ProgressBar> meters = new ArrayList<>();
    final List<Label> values = new ArrayList<>();
    final VBox meterBox = new VBox(4);
    final Label errorCount, clock, rate, badge, summary, queueNote, alert;
    final Button start, pause, resume, step, reset, settings, help, close, minimize, maximize;
    final HBox tags = new HBox(6);
    final Pane speedPanel = new Pane();
    final Label[] captions = new Label[5];
    final Label[] bounds = new Label[4];
    final Pane[] inputs = new Pane[7];
    final TextArea script = new TextArea("1:0:5\n2:0:5\n3:1:2\n4:5:3");
    final Label manualTitle, manualError;
    final Button next;
    double density = 1;

    private static <T extends Region> T place(Pane parent,T node,double x,double y,double w,double h) {
        node.setManaged(false);
        node.resizeRelocate(x,y,w,h);
        parent.getChildren().add(node);
        return node;
    }
    private static Label label(Pane p,String text,String style,double x,double y,double w,double h) {
        var l = place(p,new Label(text),x,y,w,h);
        if (!style.isEmpty()) l.getStyleClass().add(style);
        return l;
    }
    private static Button button(Pane p,String id,String name,String symbol,double x,double y,double w,double h) {
        var b = place(p,new Button(name,icon(symbol,14)),x,y,w,h);
        b.setId(id);
        b.setAccessibleText(name.isEmpty()?id:name);
        return b;
    }
    private static void title(Pane p,String name,String symbol) {
        label(p,name,"section",15,11,p.getWidth()-28,24).setGraphic(icon(symbol,16));
    }

    Dashboard() {
        setId("dashboard");
        place(this,frame,0,0,1344,27).getStyleClass().add("frame");
        label(frame,"Gas Station Simulator v1.0   —   JavaFX Data Structures Project","",8,0,600,26)
            .setGraphic(icon("pump",13));
        minimize = button(frame,"minimize","","min",1217,0,42,27);
        maximize = button(frame,"maximize","","max",1259,0,42,27);
        close = button(frame,"close","","close",1301,0,43,27);
        close.getStyleClass().add("close");
        place(this,header,0,27,1344,81).getStyleClass().add("heading");
        place(header,icon("pump",41),15,19,41,41);
        label(header,"GAS STATION SIMULATOR","title",65,15,365,31);
        label(header,"Data Structures & Queue Simulation Project","subtitle",65,44,375,20);
        badge = label(header,"","badge",506,25,290,31);
        badge.setId("status");
        badge.setAlignment(Pos.CENTER);
        label(header,"SIMULATION TIME:","time-title",819,24,128,32);
        clock = label(header,"00:00:00","clock",946,23,96,34);
        clock.setId("clock");
        place(header,new Region(),1044,29,1,23).setStyle("-fx-background-color: #ffffff50;");
        rate = label(header,"Speed: 1.0x","time-title",1058,24,94,32);
        rate.setId("rate");
        settings = button(header,"settings","Settings","settings",1154,26,91,29);
        help = button(header,"help","Help","help",1256,26,72,29);

        place(this,config,16,122,312,592);
        place(this,center,343,122,658,472);
        place(this,stats,1015,122,313,472);
        place(this,events,343,609,985,105);
        place(this,footer,0,729,1344,27).getStyleClass().add("footer");
        for (var card : List.of(config,center,stats,events)) card.getStyleClass().add("card");
        title(config,"SIMULATION CONFIGURATION","config");
        title(center,"GAS STATION VISUALIZATION (TOP-DOWN 2D)","pump");
        title(stats,"SIMULATION STATISTICS","chart");
        title(events,"SIMULATION EVENT LOG","log");
        summary = label(footer,"","",15,0,1310,27);
        summary.setId("footer");

        errorCount = label(config,"","warning",237,14,61,19);
        errorCount.setAlignment(Pos.CENTER);
        errorCount.setId("errorCount");
        String[] names = {"Number of Fuel Pumps","Total Vehicles to Simulate","Arrival Interval (sec)",
            "Service Duration (sec)","Random Seed"};
        for (int i=0;i<5;i++) captions[i]=label(config,names[i],"field-label",15,46+65*i,275,19);
        for (int i=0;i<4;i++) bounds[i]=label(config,i%2==0?"Min:":"Max:","",i%2==0?15:161,0,33,30);
        String[] ids = {"count","total","arrivalMin","arrivalMax","serviceMin","serviceMax","seed"};
        for (int i=0;i<7;i++) {
            boolean pair = i>=2 && i<=5;
            double width = pair?104:282;
            Pane input = inputs[i]=place(config,new Pane(),pair?(i%2==0?46:193):15,0,width,29);
            TextField field = fields[i] = place(input,new TextField(Scenario.DEFAULTS.get(i)),0,0,width,29);
            field.setId(ids[i]);
            field.setAccessibleText(ids[i]);
            if (i<6) {
                field.getStyleClass().add("numeric");
                for (int sign : new int[]{1,-1}) {
                    String arrow = sign>0?"up":"down";
                    var b = button(input,ids[i]+arrow,"",arrow,width-24,sign>0?1:14,22,14);
                    b.setFocusTraversable(false);
                    b.getStyleClass().add("arrow-btn");
                    b.setOnAction(e -> {
                        try {
                            field.setText(Long.toString(Math.addExact(Long.parseLong(field.getText().strip()),sign)));
                        } catch (RuntimeException bad) { field.requestFocus(); field.selectAll(); }
                    });
                }
            }
            errors[i]=label(config,"","error",15,0,282,16);
            errors[i].setGraphic(icon("alert",12));
        }
        manualTitle = label(config,"Manual input   •   ID : arrival : duration","field-label",15,121,282,24);
        place(config,script,15,148,282,170).setId("input");
        manualError = label(config,"","error",15,320,282,42);
        manualError.setWrapText(true);
        place(config,speedPanel,15,368,282,53);
        label(speedPanel,"Simulation Speed","field-label",0,0,200,20);
        label(speedPanel,"0.5x","",0,21,32,24);
        label(speedPanel,"5.0x","",260,21,27,24);
        place(speedPanel,speed,29,19,225,28).setId("speed");
        speed.setBlockIncrement(.1);
        alert = label(config,"VALIDATION ERROR\nFix the highlighted inputs to start.","warning",15,384,282,44);
        alert.setGraphic(icon("alert",16));
        place(config,new Region(),15,424,282,1).getStyleClass().add("line");
        start=button(config,"start","Start Simulation","play",15,439,282,29);
        pause=button(config,"pause","Pause","pause",15,475,137,29);
        resume=button(config,"resume","Resume","resume",160,475,137,29);
        step=button(config,"step","Step Forward (1s)","step",15,511,282,29);
        reset=button(config,"reset","Reset","reset",15,547,282,29);
        next=button(config,"next","Next event","step",15,511,128,29);
        place(center,view,15,47,628,310).setId("station");
        place(center,pan,15,357,628,13).setId("pan");
        var strip = place(center,new Pane(),15,372,628,85);
        strip.getStyleClass().add("strip");
        label(strip,"FIFO QUEUE DATA STRUCTURE VISUALIZATION","small-title",12,9,430,23)
            .setGraphic(icon("config",13));
        place(strip,new Region(),12,35,604,1).getStyleClass().add("line");
        label(strip,"FIFO Queue:","small-title",12,44,79,31);
        tags.setAlignment(Pos.CENTER_LEFT);tags.setId("fifo");
        place(strip,tags,92,42,391,36);
        queueNote=label(strip,"","",487,39,137,42);
        queueNote.setStyle("-fx-font-size: 11.5px;");
        queueNote.setId("queue");
        queueNote.setWrapText(true);

        String[] titles = {"Total Vehicles","Completed","Waiting Vehicles","Active Pumps",
            "Avg. Waiting Time","Total Waiting Time","Pump Utilization","Elapsed Time"};
        for(int i=0;i<8;i++) {
            var tile = place(stats,new Pane(),15+147*(i%2),47+74.5*(i/2),136,64);
            tile.getStyleClass().add("tile");
            label(tile,titles[i],"muted",10,8,121,20);
            metrics[i]=label(tile,"0","metric",10,27,119,29);
            metrics[i].setId("metric"+i);
        }
        var meterPanel = place(stats,new Pane(),15,345,283,112);
        meterPanel.getStyleClass().add("meters");
        label(meterPanel,"Pump Utilization","field-label",10,9,200,20);
        var scroll=place(meterPanel,new ScrollPane(meterBox),10,31,264,75);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setId("utilization");
        place(events,table,15,44,955,50);
        table.setId("events");
        table.setFixedCellSize(20);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        column("Sim Time",86,e->time(e.time()));
        column("Event Type",152,Entry::type);
        column("Vehicle ID",88,e->e.vehicle()==null?(e.audit()?"UI":"—"):Playback.id(e.vehicle()));
        column("Pump ID",80,e->e.pump()==null?"—":"Pump "+e.pump());
        column("Event Description",540,Entry::description);
        table.setPlaceholder(new Label("No events"));
    }

    private void column(String title,int width,Function<Entry,String> mapper) {
        var col = new TableColumn<Entry,String>(title);
        col.setSortable(false);col.setReorderable(false);col.setPrefWidth(width);
        col.setCellValueFactory(v -> new ReadOnlyStringWrapper(mapper.apply(v.getValue())));
        table.getColumns().add(col);
    }

    void form(boolean manual,Map<Integer,String> issues) {
        style(config,"invalid",!issues.isEmpty());
        int y = 46;
        for (int row=0;row<5;row++) {
            int from = new int[]{0,1,2,4,6}[row];
            boolean pair = row==2 || row==3;
            boolean show = row==0 || !manual;
            captions[row].setVisible(show);
            captions[row].setLayoutY(y);
            boolean issue = false;
            for (int i=from; i<=from+(pair?1:0);i++) {
                inputs[i].setVisible(show);inputs[i].setLayoutY(y+23);
                if (pair) {
                    bounds[i-2].setLayoutY(y+23);bounds[i-2].setVisible(show);
                }
                boolean bad = issues.containsKey(i);
                style(fields[i],"bad",bad || (pair && i==from+1 &&
                    issues.getOrDefault(from,"").startsWith("Minimum")));
                errors[i].setVisible(bad);
                if (bad) {
                    issue = true;
                    errors[i].setLayoutY(y+53);
                    boolean both = pair && issues.containsKey(from) && issues.containsKey(from+1);
                    errors[i].resizeRelocate(both && i==from+1?163:15,y+53,both?136:282,16);
                    errors[i].setText(both ? (i==from?"Min: ":"Max: ")+(from==2?"0–86400":"1–86400") : issues.get(i));
                }
            }
            y+=issues.isEmpty()?65:(issue?69:56);
        }
        script.setVisible(manual);manualTitle.setVisible(manual);manualError.setVisible(manual);
        manualError.setText(issues.getOrDefault(7,""));
        speedPanel.setVisible(issues.isEmpty());
        alert.setVisible(!issues.isEmpty());errorCount.setVisible(!issues.isEmpty());
        errorCount.setText(issues.size()+(issues.size()==1?" ERROR":" ERRORS"));
        next.setVisible(manual);
        step.resizeRelocate(manual?149:15,511,manual?148:282,29);
    }

    void bars(int count) {
        if (meters.size()==count) return;
        meters.clear(); values.clear();meterBox.getChildren().clear();
        for(int i=1;i<=count;i++) {
            var name = new Label("Pump "+i);
            name.setMinWidth(55);name.getStyleClass().add("muted");
            var value = new Label("0%");
            value.setMinWidth(44);value.setAlignment(Pos.CENTER_RIGHT);
            value.getStyleClass().add("muted");
            var bar=new ProgressBar(0);bar.setPrefSize(150,10);bar.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(bar,Priority.ALWAYS);
            var row=new HBox(4,name,bar,value);row.setAlignment(Pos.CENTER_LEFT);row.setMinHeight(20);
            meters.add(bar);values.add(value);meterBox.getChildren().add(row);
        }
    }

    static void style(Node n,String key,boolean active) {
        if (active && !n.getStyleClass().contains(key)) n.getStyleClass().add(key);
        if (!active) n.getStyleClass().remove(key);
    }

    void metric(int i,String s) {
        metrics[i].setText(s);
        style(metrics[i],"long",s.length()>9);
        style(metrics[i],"wide",s.length()>13);
    }

    void badge(String name,String style,String symbol,int width,int height) {
        badge.getStyleClass().setAll("label","badge",style);
        badge.resizeRelocate(798-width,(81-height)/2.,width,height);
        badge.setText(name);
        badge.setGraphic(symbol==null?null:icon(symbol,14));
    }

    private Label tag(String s,String style) {
        var item = new Label(s);
        item.getStyleClass().add(style);
        tags.getChildren().add(item);
        return item;
    }

    void queue(Playback run,boolean invalid,boolean dark) {
        tags.getChildren().clear();
        var list = run==null?List.<model.Vehicle>of():run.snapshot().waiting();
        int n = list.size();
        tags.setSpacing(n>3?3:7);
        tag("FRONT","queue-tag");
        tag("→","muted");
        if (list.isEmpty()) tag(invalid?"Uninitialized":"Empty Queue","queue-tag");
        int limit=0,space=245;
        for(var v : list) {
            String id = Playback.id(v.id());
            int cost = 18+id.length()*7+(limit==0?0:18);
            if (space<cost) break;
            space-=cost;
            if (limit++>0) tag("→","muted");
            var item=tag(id,"queue-id");
            var color=Art.paint(v.id());
            var fill=color.interpolate(dark?Color.web("#142238"):Color.WHITE,.73);
            item.setStyle("-fx-background-color: #"+fill.toString().substring(2,8)
                +"; -fx-border-color: #"+color.toString().substring(2,8)+";");
        }
        if (n>limit) tag("+"+(n-limit),"queue-tag");
        tag("→","muted");tag("REAR","queue-tag");
        queueNote.setText(invalid?"Requires valid inputs":n==0?"Queue is empty\n0 vehicles":
            n+" waiting in FIFO\nLane: "+Math.min(n,LANE_CAPACITY)+" / "+LANE_CAPACITY+(n>LANE_CAPACITY?" +"+(n-LANE_CAPACITY):""));
    }

    void layoutPage(double height,double density) {
        this.density=density;
        resize(1344,height);
        footer.setLayoutY(height-27);
        config.resize(312,height-164);
        events.resize(985,height-651);
        table.resize(955,height-706);
    }
}
