package ir.maze.view;

import ir.maze.algorithm.*;
import java.util.function.Consumer;
import javafx.animation.*;
import javafx.util.Duration;

public final class Playback {
  private final Timeline timer = new Timeline();
  private final Runnable clear;
  private int index;

  public Playback(SolverResult result, Consumer<Step> paint, Runnable clear) {
    this.clear = clear;
    var steps = Step.sequence(result);
    if (!steps.isEmpty()) {
      timer
          .getKeyFrames()
          .add(new KeyFrame(Duration.millis(80), e -> paint.accept(steps.get(index++))));
      timer.setCycleCount(steps.size());
      timer.setOnFinished(e -> index = 0);
    }
  }

  public void play() {
    if (index == 0 && timer.getStatus() == Animation.Status.STOPPED) clear.run();
    timer.play();
  }

  public void pause() {
    timer.pause();
  }

  public void speed(double rate) {
    if (!Double.isFinite(rate) || rate <= 0) throw new IllegalArgumentException();
    timer.setRate(rate);
  }

  public void reset() {
    timer.stop();
    index = 0;
    clear.run();
  }
}
