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
    future.get(90,TimeUnit.SECONDS);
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
    for(int i=0;i<1000;i++){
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
      check(stage.getOutputScaleX()==Double.parseDouble(System.getProperty("glass.win.uiScale","1")),"DPI");
      shot("ready");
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
    var path=Files.createTempDirectory(out,"roundtrip-").resolve("demo.json");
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
      check(node("randomSeed")!=null,"seed button");
      click("randomSeed");
      check(label("notice").contains("Generate"),"random seed");
      input("rows","61");input("cols","61");input("seed","42");
      click("generateButton");
    });
    idle();
    fx(()->{
      check(label("details").contains("61 × 61"),"large maze");
      shot("large");
    });
    var blocked=out.resolve("blocked.json");
    Files.writeString(blocked,"{\"version\":1,\"walls\":[\"010\"],\"start\":[0,0],\"goal\":[0,2],\"seed\":\"1\",\"speed\":1}");
    fx(()->file("importButton",blocked));
    idle();
    fx(()->{
      click("stepButton");check(label("statusLabel").equals("No path"),"unreachable");
      shot("unreachable");
      stage.setMaximized(true);
    });
    Thread.sleep(500);
    fx(()->{check(stage.isMaximized(),"maximize");stage.setMaximized(false);});
    Thread.sleep(500);
    fx(()->{
      check(!stage.isMaximized(),"restore");
      var root=stage.getScene().getRoot();
      for(int[] size:new int[][]{{930,650},{1366,768},{1600,900},{1920,1080}}){
        root.resize(size[0],size[1]);root.applyCss();root.layout();
        var board=node("board");
        check(board.getBoundsInParent().getHeight()>0 && node("generateButton").localToScene(
              node("generateButton").getBoundsInLocal()).getMaxY()<=size[1],"layout "+size[0]);
      }
      var rt=Runtime.getRuntime();
      System.out.println("Heap bytes "+(rt.totalMemory()-rt.freeMemory()));
    });
  }
  public static void main(String[] args)throws Exception{
    out=Path.of(args[1]);
    Files.createDirectories(out);Files.createDirectories(out.resolveSibling("demonstrations"));
    Platform.startup(()->Platform.setImplicitExit(false));
    try{
      fx(()->{try{
        stage=new Stage();
        app=(Application)Class.forName(args[0]).getConstructor().newInstance();
        app.init();app.start(stage);
        check(stage.isShowing(),args[0]+" launched");
      }catch(Exception e){throw new RuntimeException(e);}});
      maze();
    } finally {
      try {
        fx(()->{
          if (stage!=null) {
            stage.close();
            check(!stage.isShowing(),"shutdown");
          }
          if (app!=null) try { app.stop(); } catch(Exception e) { throw new RuntimeException(e); }
        });
      } finally { Platform.exit(); }
    }
  }
}
