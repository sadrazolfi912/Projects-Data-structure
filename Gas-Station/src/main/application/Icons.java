package application;

import javafx.scene.Group;
import javafx.scene.shape.SVGPath;
import javafx.scene.layout.StackPane;

final class Icons {
    private Icons() {}

    static StackPane icon(String name,double size) {
        String d = switch(name) {
            case "pump" -> "M2 21H16 M4 21V4Q4 2 6 2H12Q14 2 14 4V21 M4 10H14 M14 13Q18 12 18 15V17Q18 21 21 19V8L17 4 M20 7L18 9L21 12";
            case "settings" -> "M12 2V5 M12 19V22 M2 12H5 M19 12H22 M5 5L7 7 M17 17L19 19 M5 19L7 17 M17 7L19 5 M12 5A7 7 0 1 1 11.99 5 M12 10A2 2 0 1 1 11.99 10";
            case "help" -> "M12 2A10 10 0 1 1 11.99 2 M9 9C9 4 18 6 15 11L12 14 M12 17V17.3";
            case "config" -> "M2 5H5 M10 5H22 M2 12H13 M18 12H22 M2 19H6 M11 19H22 M8 3A2 2 0 1 1 7.99 3 M16 10A2 2 0 1 1 15.99 10 M9 17A2 2 0 1 1 8.99 17";
            case "chart" -> "M2 2V21H22 M6 14L11 9L15 12L22 4";
            case "log" -> "M5 2H14L20 8V22H5Z M14 2V8H20 M9 12H16 M9 16H16";
            case "reset" -> "M4 10A9 9 0 1 1 6 18 M4 3V10H11";
            case "pause" -> "M5 3H9V21H5ZM15 3H19V21H15Z";
            case "resume" -> "M2 3L12 12L2 21ZM12 3L22 12L12 21Z";
            case "step" -> "M3 3L16 12L3 21ZM18 3H21V21H18Z";
            case "play" -> "M4 2L21 12L4 22Z";
            case "up" -> "M4 16L12 8L20 16";
            case "down" -> "M4 8L12 16L20 8";
            case "close" -> "M4 4L20 20M4 20L20 4";
            case "min" -> "M3 12H21";
            case "max" -> "M4 4H20V20H4Z";
            case "alert" -> "M2 21L12 3L22 21Z M12 10V14 M12 17V17.1";
            default -> "M12 4A8 8 0 1 1 11.99 4";
        };
        var shape = new SVGPath();
        shape.setContent(d);
        boolean solid = java.util.Set.of("play","pause","resume","step","dot").contains(name);
        shape.getStyleClass().add(solid?"solid-icon":"line-icon");
        shape.setScaleX(size/24);
        shape.setScaleY(size/24);
        var box = new StackPane(new Group(shape));
        box.setMinSize(size,size);
        box.setPrefSize(size,size);
        box.setMaxSize(size,size);
        box.setMouseTransparent(true);
        return box;
    }
}
