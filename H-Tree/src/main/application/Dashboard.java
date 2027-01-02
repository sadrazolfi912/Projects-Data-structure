package application;

import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;
import renderer.TreeCanvas;
import static application.Icons.icon;

/** Layout units follow the 1344 x 756 reference. The plot absorbs extra height. */
final class Dashboard extends Pane {
    final Pane frame=new Pane(), head=new Pane(), left=new Pane(), middle=new Pane();
    final Pane stats=new Pane(), lesson=new Pane(), tools=new Pane(), extras=new Pane();
    final Label status, current, canvasTitle, footer, errorCount, depthError, lengthError, warning;
    final Label[] values=new Label[6];
    final Label stored, stack, speedTitle, zoomText, action, summary, hint;
    final Pane depthBox=new Pane(), lengthBox=new Pane(), overlay=new Pane();
    final TextField depth=new TextField("4"), length=new TextField("400");
    final Slider levels=new Slider(0,10,4), speed=new Slider(1,5,2.25);
    final ToggleButton animated=new ToggleButton();
    final Button minimize,maximize,close,settings,help,draw,reset,in,out,fit,png,svg;
    final TreeCanvas tree=new TreeCanvas();
    final Rectangle clip=new Rectangle();
    private final Region rim;
    private final Label lengthTitle,depthTitle,unit,low,high;
    double density=1;

    private static <T extends Region> T place(Pane p,T n,double x,double y,double w,double h,String style) {
        n.setManaged(false);n.resizeRelocate(x,y,w,h);
        if (!style.isBlank()) n.getStyleClass().add(style);
        p.getChildren().add(n);
        return n;
    }
    private static Label label(Pane p,String s,double x,double y,double w,double h,String style) {
        return place(p,new Label(s),x,y,w,h,style);
    }
    private static Button button(Pane p,String id,String name,String symbol,double x,double y,double w,double h) {
        var b=place(p,new Button(name,icon(symbol,h>32?17:14)),x,y,w,h,"");
        b.setId(id);b.setAccessibleText(name.isEmpty()?id:name);
        return b;
    }
    private Label card(Pane p,String name,double x,double y,double w,double h) {
        place(this,p,x,y,w,h,"card");
        return label(p,name,0,0,w,44,"section");
    }
    private void number(Pane box,TextField field,String id,double width) {
        place(box,field,0,0,width,32,"numeric").setId(id);
        field.setAccessibleText(id);
        for (int step:new int[]{1,-1}) {
            String arrow=step>0?"up":"down";
            var b=button(box,id+arrow,"",arrow,width-24,step>0?1:16,21,15);
            b.getStyleClass().add("arrow-btn");b.setFocusTraversable(false);
            b.setOnAction(e -> {
                try {
                    String s=field.getText().strip();
                    if (field==depth) field.setText(Integer.toString(Math.addExact(Integer.parseInt(s),step)));
                    else {
                        if (s.length()>32) throw new NumberFormatException();
                        var value=new java.math.BigDecimal(s);
                        if (Math.abs((long)value.scale())>40) throw new NumberFormatException();
                        field.setText(value.add(java.math.BigDecimal.valueOf(step)).stripTrailingZeros().toPlainString());
                    }
                } catch (ArithmeticException | NumberFormatException bad) {
                    field.requestFocus();field.selectAll();
                }
            });
        }
    }

    Dashboard() {
        place(this,frame,0,0,1344,30,"frame");
        label(frame,"H-Tree Visualizer v1.0   —   JavaFX Data Structures Project",8,0,580,29,"")
            .setGraphic(icon("tree",16));
        minimize=button(frame,"minimize","","min",1198,0,47,30);
        maximize=button(frame,"maximize","","max",1245,0,48,30);
        close=button(frame,"close","","close",1293,0,51,30);
        place(this,head,0,30,1344,84,"header");
        place(head,icon("tree",45),23,20,45,45,"logo");
        label(head,"H-TREE VISUALIZER",82,16,450,33,"title");
        label(head,"Recursive Fractal Visualization • Data Structures Project",82,47,532,22,"subtitle");
        status=label(head,"",707,29,260,28,"badge");
        status.setAlignment(Pos.CENTER);status.setId("status");
        current=label(head,"",977,28,139,29,"current");
        current.setAlignment(Pos.CENTER);
        settings=button(head,"settings","Settings","settings",1136,25,98,35);
        help=button(head,"help","Help","help",1245,25,76,35);

        card(left,"CONFIGURATION",23,136,309,564);
        canvasTitle=card(middle,"FRACTAL VISUALIZATION CANVAS",353,136,638,564);
        card(stats,"FRACTAL METRICS",1012,136,309,242);
        card(lesson,"EDUCATIONAL ALGORITHM",1012,398,309,302);
        errorCount=label(left,"",201,11,91,22,"error-count");
        errorCount.setAlignment(Pos.CENTER);errorCount.setGraphic(icon("alert",14));
        depthTitle=label(left,"Recursion Depth (d)",16,60,195,31,"");
        place(left,depthBox,221,60,71,32,"");
        number(depthBox,depth,"depth",71);
        low=label(left,"0",16,95,16,23,"muted");
        high=label(left,"10",279,95,20,23,"muted");
        place(left,levels,30,93,243,29,"").setId("levels");
        levels.setBlockIncrement(1);levels.setMajorTickUnit(1);levels.setMinorTickCount(0);levels.setSnapToTicks(true);
        depthError=label(left,"",16,121,276,34,"error");
        depthError.setWrapText(true); depthError.setGraphic(icon("alert",13));
        lengthTitle=label(left,"Initial Length (L)",16,129,205,26,"");
        place(left,lengthBox,16,157,253,32,"");
        number(lengthBox,length,"length",253);
        unit=label(left,"px",278,157,28,32,"");
        lengthError=label(left,"",16,236,277,30,"error");
        lengthError.setWrapText(true);lengthError.setGraphic(icon("alert",13));
        warning=label(left,"VALIDATION ERROR   Invalid parameters\nFix the highlighted fields to generate.",16,270,276,49,"warning");
        warning.setGraphic(icon("alert",16));
        draw=button(left,"draw","Generate H-Tree","generate",16,210,276,37);
        draw.getStyleClass().add("primary");draw.setDefaultButton(true);
        hint=label(left,"Disabled due to errors",16,377,276,23,"muted");
        hint.setAlignment(Pos.CENTER);
        reset=button(left,"reset","Reset View","reset",16,256,276,37);
        place(left,tools,16,309,276,61,"tools");
        label(tools,"VIEWPORT CONTROLS",0,1,266,25,"small");
        in=button(tools,"zoomIn","Zoom In","in",0,30,80,29);
        out=button(tools,"zoomOut","Zoom Out","out",88,30,89,29);
        fit=button(tools,"fit","Fit to View","fit",186,30,90,29);
        place(left,extras,16,376,276,172,"extras");
        zoomText=label(extras,"",0,0,276,30,"muted");
        zoomText.setAlignment(Pos.CENTER);
        label(extras,"Animated Drawing",0,36,207,31,"");
        place(extras,animated,238,41,38,21,"switch").setId("animated");
        animated.setAccessibleText("Animated Drawing");
        animated.setGraphic(new javafx.scene.shape.Circle(8));
        speedTitle=label(extras,"Animation Speed",0,71,265,24,"");
        label(extras,"1x",0,97,23,24,"muted");
        label(extras,"5x",263,97,19,24,"muted");
        place(extras,speed,19,95,239,29,"").setId("speed");
        speed.setBlockIncrement(.25);
        png=button(extras,"png","Export PNG","folder",0,142,133,29);
        svg=button(extras,"svg","Export SVG","folder",143,142,133,29);

        place(middle,tree,16,60,606,487,"").setId("tree");
        clip.setArcWidth(16);clip.setArcHeight(16);tree.setClip(clip);
        rim=place(middle,new Pane(),16,60,606,487,"rim");
        rim.setMouseTransparent(true);rim.setId("rim");
        place(middle,overlay,139,254,360,98,"overlay");
        overlay.setMouseTransparent(true);
        action=label(overlay,"",8,14,344,26,"overlay-title");
        summary=label(overlay,"",8,40,344,48,"overlay-text");
        action.setAlignment(Pos.CENTER);summary.setAlignment(Pos.CENTER);
        summary.setWrapText(true);
        String[] titles={"Current Depth","Total H Shapes","Total Line Segments","Initial Length (L)","Scaling Factor","Generation Time"};
        for (int i=0;i<6;i++) {
            double y=56+29.2*i;
            label(stats,titles[i],16,y,154,26,"");
            values[i]=label(stats,"",150,y,142,26,"value");
            values[i].setId("metric"+i);values[i].setAlignment(Pos.CENTER_RIGHT);
        }
        label(lesson,"RECURSIVE ALGORITHM",16,55,276,24,"small");
        label(lesson,"H_Tree(x, y, L, depth)\n    if depth = 0 return\n    Draw horizontal of length L at (x, y)\n    Draw verticals of length L at both ends\n    For each of the four outer endpoints p\n        H_Tree(p.x, p.y, L / √2, depth − 1)",16,79,279,100,"code");
        place(lesson,new Pane(),16,189,276,1,"line");
        String[] names={"Generation / draw","Recursive stack","Geometry stored","Child length"};
        Label[] fields=new Label[4];
        for (int i=0;i<4;i++) {
            label(lesson,names[i],16,200+i*22,133,22,"small");
            fields[i]=label(lesson,"",147,200+i*22,145,22,"code");
            fields[i].setAlignment(Pos.CENTER_RIGHT);
        }
        fields[0].setText("Θ(4ᵈ)  /  Θ(4ᵈ)");
        stack=fields[1];stored=fields[2];
        fields[3].setText("Parent length / √2");
        footer=label(this,"",0,722,1344,34,"footer");
        footer.setId("footer");
        layoutPage(756,1);
    }

    void form(boolean badDepth,boolean badLength) {
        int n=(badDepth?1:0)+(badLength?1:0);
        boolean invalid=n!=0;
        errorCount.setVisible(invalid);errorCount.setText(n==1?"1 ERROR":"2 ERRORS");
        warning.setVisible(invalid);hint.setVisible(invalid);
        depthError.setVisible(badDepth);lengthError.setVisible(badLength);
        depthError.setText(model.Parameters.DEPTH);lengthError.setText(model.Parameters.LENGTH);
        depth.pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("invalid"),badDepth);
        length.pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("invalid"),badLength);
        depthBox.resizeRelocate(invalid?16:221,invalid?84:60,invalid?276:71,32);
        lengthBox.resizeRelocate(16,invalid?201:157,invalid?276:253,32);
        for (var box:new Pane[]{depthBox,lengthBox}) {
            ((Region)box.getChildren().getFirst()).resize(box.getWidth(),32);
            for (int i=1;i<=2;i++) box.getChildren().get(i).setLayoutX(box.getWidth()-24);
        }
        depthTitle.setLayoutY(invalid?54:60);lengthTitle.setLayoutY(invalid?174:129);
        levels.setVisible(!invalid);low.setVisible(!invalid);high.setVisible(!invalid);
        unit.setVisible(!invalid);extras.setVisible(!invalid);
        draw.setLayoutY(invalid?340:210);reset.setLayoutY(invalid?413:256);
        tools.setLayoutY(invalid?488:309);
    }

    void message(String title,String detail,boolean error) {
        overlay.setVisible(!title.isEmpty());
        overlay.getStyleClass().setAll("overlay",error?"failure":"neutral");
        action.setText(title);summary.setText(detail);
        action.setGraphic(error?icon("alert",16):null);
        int width=error?389:360,height=error?78:98;
        overlay.resizeRelocate((638-width)/2.,60+(tree.getHeight()-height)/2,width,height);
        action.resizeRelocate(8,14,width-16,26);
        summary.resizeRelocate(8,40,width-16,error?24:48);
    }

    void layoutPage(double height,double ratio) {
        density=ratio;
        resize(1344,height);
        double extra=height-756;
        middle.resize(638,564+extra);
        tree.resize(606,487+extra);
        clip.setWidth(606);clip.setHeight(487+extra);
        rim.resize(606,487+extra);
        overlay.setLayoutY(60+(tree.getHeight()-overlay.getHeight())/2);
        footer.setLayoutY(height-34);
    }
}
