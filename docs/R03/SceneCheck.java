import javafx.application.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.input.*;
import javafx.stage.Stage;
import javafx.event.Event;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.util.concurrent.*;
import java.nio.file.*;

class SceneCheck {
  static Stage stage;
  static Application app;
  static Path out;
  static void fx(Runnable r)throws Exception {
    var future = new FutureTask<Void>(r,null);
    Platform.runLater(future);
    future.get(25,TimeUnit.SECONDS);
  }
  static Node node(String id){return stage.getScene().lookup("#"+id);}
  static void click(String id){((Button)node(id)).fire();}
  static void input(String id,String text){((TextField)node(id)).setText(text);}
  static String label(String id){return ((Label)node(id)).getText();}
  static void check(boolean ok,String name){if(!ok)throw new AssertionError(name);System.out.println("PASS "+name);}
  static void shot(String id) {
    try {
      var scene=stage.getScene();
      scene.getRoot().applyCss();scene.getRoot().layout();
      var image=scene.snapshot(null);
      var buffer=new BufferedImage((int)image.getWidth(),(int)image.getHeight(),BufferedImage.TYPE_INT_RGB);
      var pixels=image.getPixelReader();
      for(int y=0;y<buffer.getHeight();y++) for(int x=0;x<buffer.getWidth();x++)
        buffer.setRGB(x,y,pixels.getArgb(x,y));
      ImageIO.write(buffer,"png",out.resolve(id+".png").toFile());
    } catch(Exception e){throw new RuntimeException(e);}
  }
  static void mode(String id){((ComboBox<?>)node("recordings")).getSelectionModel().select(
      ((ComboBox<?>)node("recordings")).getItems().indexOf(id));}
  static void key(){Event.fireEvent(node("board"),new KeyEvent(KeyEvent.KEY_PRESSED,"","",KeyCode.RIGHT,false,false,false,false));}
  static void waitReady()throws Exception{
    var latch=new CountDownLatch(1);
    fx(()->{
      Label label=(Label)node("statusLabel");
      if(label.getText().equals("Ready"))latch.countDown();
      else label.textProperty().addListener((o,b,c)->{if("Ready".equals(c))latch.countDown();});
    });
    if(!latch.await(10,TimeUnit.SECONDS))throw new AssertionError("Ready timeout");
  }
  static void file(String button, Path file) {
    Platform.runLater(() -> {
      var dialog=(DialogPane)javafx.stage.Window.getWindows().stream()
          .filter(win->win!=stage && win.isShowing()).findFirst().orElseThrow().getScene().getRoot();
      ((TextField)dialog.lookup("#filePath")).setText(file.toString());
      ((Button)dialog.lookupButton(ButtonType.OK)).fire();
    });
    click(button);
  }

  static void idle()throws Exception{
    for(int i=0;i<200;i++){
      var ready=new java.util.concurrent.atomic.AtomicBoolean();
      fx(()->ready.set(!node("settings").isDisabled()));
      if(ready.get())return;
      Thread.sleep(25);
    }
    throw new AssertionError("Operation timed out");
  }

  static void maze()throws Exception{
    waitReady();
    fx(()->{
      System.out.println(label("dfsStats"));
      check(label("dfsStats").contains("64 edges")&&label("dfsStats").contains("73 visited"),"seed42");
      check(((ComboBox<?>)node("recordings")).getItems().equals(java.util.List.of("DFS","Manual Play")),"DFS only");
      ((Slider)node("speed")).setValue(8);
      check(label("rate").startsWith("8.00"),"speed");
      click("playButton"); click("pauseButton"); click("stepButton");
      check(label("visited").endsWith("1")&&label("statusLabel").contains("Paused"),"pause step");
      click("playButton");
    });
    Thread.sleep(250);
    fx(()->{
      click("pauseButton");
      check(!label("visited").endsWith(" 1"),"live timeline");
      shot("maze-paused");
      click("resetButton");
      check(label("statusLabel").equals("Ready"),"reset");
      stage.setWidth(1230);stage.setHeight(810);
    });
    Thread.sleep(250);
    for(String name:new String[]{"DFS"})fx(()->{
      mode(name);
      for(int i=0;i<2000 && !label("statusLabel").equals("Solved");i++)click("stepButton");
      check(label("statusLabel").equals("Solved")&&label("length").endsWith("64"),name+" playback complete");
      shot("maze-"+name);
    });
    var path=Files.createTempDirectory("maze-ui").resolve("demo.json");
    fx(()->file("exportButton",path));
    idle();
    check(Files.readString(path).contains("\"speed\":8.0"),"JSON exported");
    Files.copy(path,out.resolveSibling("demonstrations").resolve("maze-42.json"),StandardCopyOption.REPLACE_EXISTING);
    fx(()->{
      input("seed","1.5");click("generateButton");check(label("notice").contains("64-bit"),"non-integer seed");
      input("seed","42");
      input("rows","0");click("generateButton");check(label("notice").contains("61"),"invalid input");
      mode("DFS");input("rows","1");input("cols","2");click("generateButton");
      check(node("exportButton").isDisabled(),"busy export");
    });
    waitReady();
    fx(()->{
      mode("Manual Play");
      node("rows").requestFocus();key();check(label("statusLabel").equals("Manual Play"),"keyboard focus");
      node("board").requestFocus();key();check(label("statusLabel").contains("won"),"manual win");
      check(label("length").endsWith("1"),"manual moves");
      shot("maze-manual");
      click("resetButton");check(label("statusLabel").equals("Manual Play"),"manual reset");
      mode("DFS");
      ((Slider)node("speed")).setValue(1);
      file("importButton", path);
    });
    idle();
    fx(()->{
      check(label("details").contains("15 × 27") && label("rate").startsWith("8.00") &&
            label("dfsStats").contains("64 edges"),"round trip import");
      for(int i=0;i<200&&!label("statusLabel").contains("Backtracking");i++)click("stepButton");
      check(label("statusLabel").contains("Backtracking"),"visible backtrack");
      shot("maze-backtrack");
      click("resetButton");click("stepButton");
      check(label("visited").endsWith("1"),"replay after reset");
      file("importButton",path.resolveSibling("missing.json"));
    });
    idle();
    fx(()->{
      check(label("notice").contains("Check") && label("visited").endsWith("1"),"failed import preserves progress");
    });
  }
  static void gas() throws Exception {
    fx(()->{
      check(label("queue").contains("INITIAL"),"initial");
      input("count","0");click("start");check(label("status").contains("64"),"invalid pumps");
      input("count","2");click("step");
      check(label("queue").contains("t=0s +1 +2") && label("pumps").contains("Pump 2: BUSY"),"parallel dispatch");
      click("step");
      check(label("queue").equals("t=1s +3 RUNNING size=1 FIFO=[3]"),"FIFO and clock");
      check(label("stats").contains("busy time: 2 seconds"),"partial occupancy");
      shot("gas-queue");
      click("step");click("start");click("pause");
      check(label("status").equals("Paused") && label("queue").contains("-1 -2 +4"),"pause at simultaneous batch");
      check(label("pumps").contains("Pump 1: BUSY | Vehicle: 3"),"queued first");
      shot("gas-tie");
      click("start");
    });
    Thread.sleep(2400);
    fx(()->{
      System.out.println(label("summary")+"\n"+label("stats"));
      check(label("status").equals("Completed") && label("summary").contains("93.75%"),"resume to finish");
      check(label("queue").contains("t=8s") && label("stats").contains("Completed vehicles: 4")
          && label("stats").contains("waiting time: 4 seconds") && label("stats").contains("busy time: 15 seconds"),"R02 totals");
      shot("gas-complete");
      click("reset");check(label("queue").contains("INITIAL") && ((TextArea)node("input")).isEditable(),"reset");
      ((TextArea)node("input")).clear();click("start");
      check(label("status").equals("Completed") && label("summary").contains("0.00%"),"empty input");
      click("reset");
      ((TextArea)node("input")).setText("1:0:1 2:0:2");click("start");
      check(label("status").contains("ID"),"invalid vehicle");
      ((TextArea)node("input")).setText("1:0:1\n1:2:1");click("start");
      check(label("status").contains("Duplicate"),"duplicate vehicle");
    });
  }

  static void tree()throws Exception{
    for(int depth:new int[]{1,2,4,7}) {
      fx(()->{stage.setWidth(depth==2?700:925);stage.setHeight(depth==2?760:680);
        input("depth",String.valueOf(depth));input("length",depth==2?"0.125":"100");click("draw");});
      Thread.sleep(250);
      fx(()->{
        shot("tree-"+depth);
        try {
          int count=(int)node("tree").getClass().getMethod("renderedCount").invoke(node("tree"));
          check(count==(1<<(depth*2))-1,"canvas depth "+depth+" segments "+count);
        }catch(Exception e){throw new RuntimeException(e);}
      });
    }
    fx(()->{
      input("depth","0");click("draw");check(label("status").contains("Invalid"),"UI positive depth");
      input("depth","4");input("length",Double.toString(Double.MAX_VALUE));click("draw");
      check(label("status").contains("Invalid"),"UI overflow");
      input("length","NaN");click("draw");check(label("status").contains("Invalid"),"UI NaN");
      check(label("status").contains("Invalid"),"retained error state");
      shot("tree-invalid");
      click("reset");
      shot("tree-reset");
      check(label("status").contains("cleared"),"tree reset");
      click("draw");check(label("status").contains("255"),"redraw defaults");
    });
  }
  public static void main(String[] args)throws Exception{
    out=Path.of(args[1]);
    Platform.startup(()->{});
    try{
      fx(()->{try{
        stage=new Stage();
        app=(Application)Class.forName(args[0]).getConstructor().newInstance();
        app.init();app.start(stage);
        check(stage.isShowing(),args[0]+" launched");
      }catch(Exception e){throw new RuntimeException(e);}});
      if(args[0].startsWith("ir."))maze();else if(args[0].contains("Station"))gas();else tree();
    } finally {fx(()->{stage.close();try{app.stop();}catch(Exception e){throw new RuntimeException(e);}});Platform.exit();}
  }
}
