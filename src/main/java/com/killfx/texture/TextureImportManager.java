package com.killfx.texture;


import com.killfx.render.SpriteTextures;
import com.killfx.util.KillFX;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import net.fabricmc.loader.api.FabricLoader;

public final class TextureImportManager {
    private final Path dir;
    private final List<String> imported = new ArrayList<String>();

    public TextureImportManager() {
        this.dir = FabricLoader.getInstance().getConfigDir().resolve("killfx").resolve("textures");
    }

    public Path directory() {
        return this.dir;
    }

    public List<String> list() {
        return Collections.unmodifiableList(this.imported);
    }

    public void load() {
        this.imported.clear();
        try {
            Files.createDirectories(this.dir, new FileAttribute[0]);
            try (Stream<Path> s = Files.list(this.dir);){
                s.filter(p -> p.toString().toLowerCase().endsWith(".png")).forEach(p -> this.imported.add(p.getFileName().toString()));
            }
        }
        catch (IOException e) {
            KillFX.LOGGER.warn("[KillFX] Failed to scan imported textures", (Throwable)e);
        }
    }

    public Object textureId(String fileName) {
        return SpriteTextures.idFor(fileName, this.dir.resolve(fileName));
    }

    public boolean importPng(Path source) {
        try {
            Files.createDirectories(this.dir, new FileAttribute[0]);
            Files.copy(source, this.dir.resolve(source.getFileName()), StandardCopyOption.REPLACE_EXISTING);
            this.load();
            return true;
        }
        catch (IOException e) {
            KillFX.LOGGER.warn("[KillFX] Failed to import texture {}", (Object)source, (Object)e);
            return false;
        }
    }
}

