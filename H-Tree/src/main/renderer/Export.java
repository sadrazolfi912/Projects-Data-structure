package renderer;

import geometry.Camera;
import java.nio.file.*;
import java.io.*;
import javax.imageio.ImageIO;

public final class Export {
    private Export() {}
    public record Preferences(boolean viewport, boolean grid, boolean annotations,
                              boolean background,boolean highResolution) {
        public static Preferences defaults() { return new Preferences(false,true,true,true,true); }
    }

    public static Plot.Counts save(Path file,boolean svg,Plot.Scene source,Preferences settings,
                                   boolean replace) throws IOException {
        var tree=source.tree();
        if (tree==null || tree.segments()==0 || source.progress()!=1)
            throw new IllegalArgumentException("Generate a nonempty tree first.");
        var c=source.camera();
        var camera=settings.viewport()?c:Camera.fit(c.width(),c.height(),tree);
        var o=source.options();
        var options=new Plot.Options(o.dark(),settings.grid(),settings.grid(),settings.annotations(),
            settings.annotations(),settings.background());
        var scene=new Plot.Scene(tree,camera,options,settings.viewport()?source.selection():null,1);
        Path target=file.toAbsolutePath();
        if (Files.exists(target,LinkOption.NOFOLLOW_LINKS) && (!replace || !Files.isRegularFile(target,LinkOption.NOFOLLOW_LINKS)))
            throw new FileAlreadyExistsException(target.toString());
        Path temp=Files.createTempFile(target.getParent(),".htree-", ".tmp");
        try {
            Plot.Counts counts;
            if (svg) {
                try (var writer=Files.newBufferedWriter(temp)) {
                    counts=new SvgRenderer().write(scene,writer);
                }
            } else {
                var frame=Picture.render(scene,settings.highResolution()?4:2,false);
                if (!ImageIO.write(frame.image(),"png",temp.toFile())) throw new IOException("Missing PNG encoder");
                counts=frame.counts();
            }
            Plot.check();
            if (replace) Files.move(temp,target,StandardCopyOption.REPLACE_EXISTING);
            else Files.move(temp,target);
            return counts;
        } finally { Files.deleteIfExists(temp); }
    }
}
