package ir.maze.view;

import javafx.animation.*;
import javafx.util.Duration;

/** JavaFX clock adapter. The cursor owns all progress, including pause and single steps. */
public final class Playback {
  private final Timeline timer;
  private final Replay replay;
  private final Runnable render;

  public Playback(Replay replay, Runnable render) {
    this.replay = replay;
    this.render = render;
    timer = new Timeline(new KeyFrame(Duration.millis(100), e -> tick()));
    timer.setCycleCount(Animation.INDEFINITE);
  }

  private void tick() {
    replay.tick();
    if (replay.finished()) timer.stop();
    render.run();
  }

  public void play() {
    if (replay.finished()) return;
    replay.play();
    timer.play();
    render.run();
  }

  public void pause() {
    timer.pause();
    replay.pause();
    render.run();
  }

  public void step() {
    replay.step();
    render.run();
  }

  public void speed(double rate) {
    if (!Double.isFinite(rate) || rate <= 0) throw new IllegalArgumentException();
    timer.setRate(rate);
  }

  public void reset() {
    timer.stop();
    replay.reset();
    render.run();
  }
}
