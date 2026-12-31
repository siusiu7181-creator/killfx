package com.killfx.texture;


import com.killfx.render.SpriteTextures;
import com.killfx.util.KillFX;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import javax.imageio.ImageIO;
import net.fabricmc.loader.api.FabricLoader;

public final class CritTextureManager {
    private final Path dir;
    private final List<String> files = new ArrayList<String>();
    private final Map<String, int[]> dimensions = new HashMap<String, int[]>();

    public CritTextureManager() {
        this.dir = FabricLoader.getInstance().getConfigDir().resolve("killfx").resolve("crit");
    }

    public Path directory() {
        return this.dir;
    }

    public List<String> list() {
        return Collections.unmodifiableList(this.files);
    }

    public void load() {
        this.files.clear();
        this.dimensions.clear();
        try {
            Files.createDirectories(this.dir, new FileAttribute[0]);
            try (Stream<Path> s = Files.list(this.dir);){
                s.filter(p -> p.toString().toLowerCase().endsWith(".png")).sorted().forEach(p -> {
                    String name = p.getFileName().toString();
                    this.files.add(name);
                    this.readDimensions(name, (Path)p);
                });
            }
        }
        catch (IOException e) {
            KillFX.LOGGER.warn("[KillFX] Failed to scan crit textures", (Throwable)e);
        }
    }

    public int[] dimensions(String fileName) {
        return fileName == null ? null : this.dimensions.get(fileName);
    }

    public float aspect(String fileName) {
        int[] d = this.dimensions(fileName);
        if (d == null || d[1] == 0) {
            return 1.0f;
        }
        return (float)d[0] / (float)d[1];
    }

    public Object textureId(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return null;
        }
        return SpriteTextures.idFor("crit:" + fileName, "crit/" + fileName, this.dir.resolve(fileName));
    }

    public String importPng(Path source) {
        try {
            Files.createDirectories(this.dir, new FileAttribute[0]);
            Path dest = this.dir.resolve(source.getFileName());
            Files.copy(source, dest, StandardCopyOption.REPLACE_EXISTING);
            SpriteTextures.invalidate("crit:" + String.valueOf(dest.getFileName()));
            this.load();
            return dest.getFileName().toString();
        }
        catch (IOException e) {
            KillFX.LOGGER.warn("[KillFX] Failed to import crit texture {}", (Object)source, (Object)e);
            return null;
        }
    }

        public String installBundledVanilla() {
        String name = "vanilla_crit.png";
        try {
            Files.createDirectories(this.dir, new FileAttribute[0]);
            Path dest = this.dir.resolve("vanilla_crit.png");
            if (!Files.exists(dest, new LinkOption[0])) {
                try (InputStream in = CritTextureManager.class.getResourceAsStream("/assets/killfx/crit/vanilla_crit.png");){
                    if (in == null) {
                        KillFX.LOGGER.warn("[KillFX] bundled vanilla crit texture not found on the classpath");
                        String string = null;
                        return string;
                    }
                    Files.copy(in, dest, new CopyOption[0]);
                }
            }
            SpriteTextures.invalidate("crit:vanilla_crit.png");
            this.load();
            return "vanilla_crit.png";
        }
        catch (IOException e) {
            KillFX.LOGGER.warn("[KillFX] failed to install bundled vanilla crit texture", (Throwable)e);
            return null;
        }
    }

    public void reload(String fileName) {
        if (fileName != null && !fileName.isEmpty()) {
            SpriteTextures.invalidate("crit:" + fileName);
        }
        this.load();
    }

    private void readDimensions(String name, Path png) {
        try {
            BufferedImage img = ImageIO.read(png.toFile());
            if (img != null) {
                this.dimensions.put(name, new int[]{img.getWidth(), img.getHeight()});
            }
        }
        catch (Throwable t) {
            KillFX.LOGGER.warn("[KillFX] Could not read dimensions of crit texture {}", (Object)name, (Object)t);
        }
    }
}

