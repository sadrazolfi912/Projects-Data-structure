package presentation;

import javafx.geometry.VPos;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.*;
import javafx.scene.text.*;
import javafx.scene.shape.StrokeLineCap;

/** Original vector artwork. Coordinates are in the 628 by 310 station drawing. */
public final class Art {
    private static final String[] PALETTE = {
        "#229ea4","#697887","#e47c36","#b5c3cc","#eeeeef","#3470b5","#edbb35","#56a45d","#df4d4a","#9060ac"
    };
    public static Color paint(int id) { return Color.web(PALETTE[(id-1)%PALETTE.length]); }
    static final Color INK = Color.web("#233344"), WHITE = Color.WHITE;
    final GraphicsContext g;
    final boolean dark;
    final Color paper, border, text, blue, road;

    Art(GraphicsContext g, boolean dark) {
        this.g = g;
        this.dark = dark;
        paper = Color.web(dark ? "#1d2737" : "#f6f8fa");
        border = Color.web(dark ? "#506078" : "#adb9c4");
        text = dark ? WHITE : Color.web("#101923");
        blue = Color.web(dark ? "#4dbdff" : "#347fc7");
        road = Color.web(dark ? "#242e3b" : "#697580");
        g.setLineCap(StrokeLineCap.ROUND);
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.CENTER);
    }
    static LinearGradient metal(Color a,Color b) {
        return new LinearGradient(0,0,0,1,true,CycleMethod.NO_CYCLE,
            new Stop(0,a),new Stop(.42,b),new Stop(1,a.darker()));
    }
    void box(double x,double y,double w,double h,double r,Paint fill,Color edge) {
        g.setFill(fill);
        g.fillRoundRect(x,y,w,h,r*2,r*2);
        if (edge != null) {
            g.setLineWidth(.9);
            g.setStroke(edge);
            g.strokeRoundRect(x,y,w,h,r*2,r*2);
        }
    }
    void line(double x,double y,double u,double v,double width,Color color) {
        g.setStroke(color); g.setLineWidth(width); g.strokeLine(x,y,u,v);
    }
    void caption(String s,double x,double y,double size,Color color,double width) {
        g.setFill(color);
        g.setFont(Font.font("Segoe UI",size>=13 ? FontWeight.BOLD : FontWeight.SEMI_BOLD,size));
        g.fillText(s,x,y,width);
    }
    void path(String path,Paint fill,Color edge) {
        g.beginPath(); g.appendSVGPath(path);
        if (fill!=null) {g.setFill(fill);g.fill();}
        if (edge!=null) {g.setStroke(edge);g.setLineWidth(.9);g.stroke();}
    }
    void arrow(double x,double y,double angle) {
        g.save(); g.translate(x,y); g.rotate(angle);
        path("M-12 -3 H1 V-8 L13 0 L1 8 V3 H-12 Z",Color.rgb(240,245,249,.63),null);
        g.restore();
    }

    void road(int count, boolean heavy,boolean active) {
        double w = Traffic.width(count);
        var pavement = Color.web(dark ? "#3a4655" : "#e1e5e9");
        Color marking = Color.rgb(228,234,240,.79);
        box(0,0,w,310,0,pavement,null);
        // The entrance stays fixed as the canopy and exit stretch to fit more pumps.
        g.beginPath();
        g.moveTo(18,-5);g.lineTo(72,-5);g.lineTo(72,78);
        g.quadraticCurveTo(72,97,89,97);g.quadraticCurveTo(106,97,106,78);
        g.lineTo(106,45);g.quadraticCurveTo(106,19,133,19);
        g.lineTo(w+5,19);g.lineTo(w+5,72);g.lineTo(w-50,72);
        g.quadraticCurveTo(w-79,72,w-79,100);g.lineTo(w-79,264);
        g.quadraticCurveTo(w-79,293,w-108,293);g.lineTo(133,293);
        g.quadraticCurveTo(106,293,106,264);g.lineTo(106,211);
        g.quadraticCurveTo(106,192,89,192);g.quadraticCurveTo(72,192,72,211);
        g.lineTo(72,316);g.lineTo(18,316);g.closePath();
        g.setFill(road);g.fill();
        g.setStroke(Color.rgb(10,24,36,.48));g.setLineWidth(6);g.stroke();
        g.setStroke(Color.web(dark ? "#707e90" : "#b7c1ca"));g.setLineWidth(4);g.stroke();
        g.setLineDashes(11,10); line(45,0,45,95,2,marking); line(45,176,45,310,2,marking);
        g.beginPath();g.moveTo(29,183);g.quadraticCurveTo(47,145,91,144);g.stroke();
        g.setLineDashes();
        g.beginPath();g.moveTo(50,191);g.quadraticCurveTo(64,165,94,166);g.setLineWidth(3);g.stroke();
        arrow(98,166,0);arrow(102,124,0);arrow(w-23,45,0);arrow(w-106,146,-90);
        caption("ENTRANCE",56,124,11,WHITE,61);
        caption("EXIT LANE",w-67,45,11,WHITE,63);
        caption(count==3 ? "THREE FUEL PUMPS" : count+" FUEL PUMP"+(count==1?"":"S"),w/2+10,34,11,WHITE,162);

        double left = Traffic.bay(count,1)-60, right = Traffic.bay(count,count)+60;
        var steel = metal(Color.web("#99a7b3"),Color.web("#f5f8fa"));
        for (int i=0;i<5;i++) line(right-15+i*8,143,right+i*8,123,1,marking);
        box(left+8,177,right-left-3,24,12,steel,INK);
        box(left+12,181,right-left-11,16,8,pavement,border);
        box(left+9,131,right-left-18,11,2,steel,INK);
        box(left,48,right-left,10,1,steel,INK);
        box(left+10,58,right-left-20,6,0,Color.web("#97a6b3"),INK);
        for (int i=0;i<=count;i++) {
            double x = i==count ? right-21 : left+15+i*96;
            box(x,62,9,71,1,steel,INK);
        }
        caption("FIFO VEHICLE QUEUE LANE",324,225,11,WHITE,195);
        if (heavy) box(111,235,398,55,9,Color.rgb(238,180,51,.35),Color.GOLDENROD);
        caption("[REAR]",139,261,11,WHITE,43);
        caption("[FRONT]",512,261,11,WHITE,46);
        for(int i=0;i<=5;i++) {
            int x = 166 + i*63;
            line(x,242,x,281,1,marking);
            line(x-7,242,x+7,242,1,marking);
            line(x-7,281,x+7,281,1,marking);
            if(active && i<5)arrow(x+32,261,0);
        }
    }

    void pump(double x,int id,EventInfo info,boolean paused) {
        g.save();g.translate(x,0);
        var steel = metal(Color.web("#99a8b5"),Color.web("#f4f6f8"));
        box(-15,77,30,55,2,steel,INK);
        box(-17,73,34,8,1,Color.web("#e2e8ef"),INK);
        box(-12,82,24,10,1,Color.web("#465363"),INK);
        box(-10,95,20,20,1,Color.web("#566272"),INK);
        box(-8,97,16,7,1,Color.web("#a2beb8"),INK);
        for (int j=0;j<3;j++) box(-7+j*5.5,107,4,5,0,new Color[]{Color.SEAGREEN,Color.GOLD,Color.TOMATO}[j],null);
        box(-9,118,18,11,1,steel,INK);
        box(-30,103,7,30,1,steel,INK);box(-29,105,5,6,1,Color.DARKSLATEGRAY,null);
        g.beginPath();g.moveTo(15,86);g.bezierCurveTo(25,82,30,143,17,125);
        g.setLineWidth(3);g.setStroke(INK);g.stroke();
        line(18,91,21,99,3,Color.INDIANRED);
        caption("P"+id,0,87,8,WHITE,22);
        if (info != null) {
            box(-18,51,36,11,3,Color.web(info.busy?"#279956":"#57778a"),WHITE);
            caption(info.busy?"ACTIVE":"IDLE",0,56,7.5,WHITE,33);
            if(info.busy) {
                box(-44,176,88,34,4,paper,border);
                caption(Playback.id(info.vehicle)+"  •  "+info.percent+"%",0,182,9,text,82);
                box(-38,189,76,4,2,border,null);
                if (info.percent>0) box(-38,189,.76*info.percent,4,2,paused?Color.GOLDENROD:blue,null);
                String left=info.remaining>999999 ? String.format(java.util.Locale.ROOT,"%.1e",(double)info.remaining)
                    : Long.toString(info.remaining);
                caption("P"+id+"   "+(paused?"Paused": "Fueling")+"   "+left+"s",0,201,8.6,text,82);
            }
        }
        g.restore();
    }

    record EventInfo(boolean busy,int vehicle,int percent,long remaining) {}

    void car(int id, Traffic.Pose pos) {
        Color c = paint(id);
        g.save();g.translate(pos.x(),pos.y());g.rotate(pos.angle());
        Color window = Color.web("#34485b");
        var glass = metal(window,Color.web("#8293a5"));
        if (pos.phase()==Traffic.Phase.FUELING) {
            box(-34,8,71,5,3,Color.rgb(0,0,0,.24),null);
            path("M-34 7 L-33 -3 L-21 -5 Q-14 -14 -3 -14 L7 -13 L19 -5 Q35 -4 35 4 L34 9 H-32 Z",metal(c,c.brighter()),INK);
            path("M-18 -5 Q-12 -12 -3 -12 H4 L16 -5 Z",glass,INK);
            line(-2,-12,-2,7,.8,INK);line(14,-4,14,7,.65,INK);
            line(4,-2,7,-2,1.3,INK);line(31,-1,34,1,2,WHITE);
            for (int x : new int[]{-21,22}) {
                box(x-6,1,12,12,6,INK,null);box(x-3.5,3.5,7,7,4,steel(),null);
                box(x-1.6,5.4,3.2,3.2,2,INK,null);
            }
        } else {
            box(-24,-10,52,24,9,Color.rgb(0,0,0,.28),null);
            for(int x : new int[]{-18,11})for(int y : new int[]{-12,9}) box(x,y,9,3,1,INK,null);
            box(-25,-11,50,22,6,metal(c,c.brighter()),INK);
            box(-18,-10,33,20,6,glass,INK);
            box(-13,-8,20,16,3,metal(c,c.brighter()),c.darker());
            line(-11,-9,4,-9,1,WHITE.deriveColor(0,1,1,.6));
            line(17,-7,21,-6,1,c.darker());line(17,7,21,6,1,c.darker());
            for(int y : new int[]{-8,5}) {
                box(22,y,2,4,1,Color.LIGHTYELLOW,null);
                box(-25,y,2.4,4,1,Color.CRIMSON,null);
                box(9,y<0?-13:10,3,3,1,c,INK);
            }
        }
        g.restore();
        if (pos.phase()!=Traffic.Phase.FUELING) {
            boolean shoulder = pos.x()<85 && pos.y()>204;
            if (shoulder) box(pos.x()+13,pos.y()-7,50,14,4,INK,null);
            caption(Playback.id(id),pos.x()+(shoulder?38:0),pos.y()+(shoulder?0:
                Math.abs(Math.sin(Math.toRadians(pos.angle())))>.6?32:21),
                9.5,WHITE,51);
        }
    }

    private Paint steel() { return metal(Color.GRAY,Color.WHITESMOKE); }
}
