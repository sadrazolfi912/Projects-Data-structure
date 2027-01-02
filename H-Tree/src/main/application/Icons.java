package application;

import javafx.scene.Group;
import javafx.scene.shape.SVGPath;
import javafx.scene.layout.StackPane;

final class Icons {
    private Icons() {}

    static StackPane icon(String name,double size) {
        String d = switch(name) {
            case "tree" -> "M2 3V9M2 6H8M8 3V9M16 3V9M16 6H22M22 3V9M2 15V21M2 18H8M8 15V21M16 15V21M16 18H22M22 15V21M5 6V18M19 6V18M5 12H19";
            case "generate" -> "M12 1L15 8L23 9L17 15L19 23L12 19L5 23L7 15L1 9L9 8Z";
            case "folder" -> "M1 6H9L11 8H21V10H6L2 20H1ZM7 11H24L19 21H3Z";
            case "in","out" -> "M10 2A8 8 0 1 1 9.99 2 M16 16L22 22 M6 10H14"+(name.equals("in")?"M10 6V14":"");
            case "fit" -> "M3 9V3H9 M15 3H21V9 M3 15V21H9 M15 21H21V15";
            case "reset" -> "M3 11A9 9 0 0 1 19 6L21 8M21 2V8H15 M21 13A9 9 0 0 1 5 18L3 16M3 22V16H9";
            case "settings" -> "M12 2V5 M12 19V22 M2 12H5 M19 12H22 M5 5L7 7 M17 17L19 19 M5 19L7 17 M17 7L19 5 M12 5A7 7 0 1 1 11.99 5 M12 10A2 2 0 1 1 11.99 10";
            case "help" -> "M12 2A10 10 0 1 1 11.99 2 M9 9C9 4 18 6 15 11L12 14 M12 17V17.3";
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
        boolean solid = java.util.Set.of("generate","folder","dot").contains(name);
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
