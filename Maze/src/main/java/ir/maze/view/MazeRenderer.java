package ir.maze.view;

import ir.maze.model.Maze;
import ir.maze.model.Position;
import javafx.scene.canvas.Canvas;
import javafx.scene.paint.Color;

public final class MazeRenderer {
    private MazeRenderer() {}
    public static void draw(Canvas canvas, Maze maze) {
        var gc = canvas.getGraphicsContext2D();
        double size = Math.min(canvas.getWidth()/maze.cols(), canvas.getHeight()/maze.rows());
        double x0 = (canvas.getWidth()-size*maze.cols())/2;
        double y0 = (canvas.getHeight()-size*maze.rows())/2;
        gc.clearRect(0,0,canvas.getWidth(),canvas.getHeight());
        for (int r=0;r<maze.rows();r++) {
            for (int c=0;c<maze.cols();c++) {
                var p = new Position(r,c);
                Color fill = !maze.isWalkable(p) ? Color.web("#334155") : Color.web("#e2e8f0");
                if (p.equals(maze.start())) fill = Color.web("#22c55e");
                if (p.equals(maze.goal())) fill = Color.web("#f59e0b");
                gc.setFill(fill);
                gc.fillRect(x0+c*size+1,y0+r*size+1,size-2,size-2);
            }
        }
    }
}
