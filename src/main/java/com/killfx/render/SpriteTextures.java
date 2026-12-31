package com.killfx.render;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;

import com.killfx.render.GhostGraphics;
import com.killfx.util.KillFX;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public final class SpriteTextures {
    private static final Map<String, Object> CACHE = new HashMap<String, Object>();

    private SpriteTextures() {
    }

    public static Object idFor(String name, Path png) {
        return SpriteTextures.idFor(name, "imported/" + SpriteTextures.sanitize(name), png);
    }

    public static Object idFor(String cacheKey, String idPath, Path png) {
        if (CACHE.containsKey(cacheKey)) {
            return CACHE.get(cacheKey);
        }
        Object id = SpriteTextures.load(idPath, png);
        CACHE.put(cacheKey, id);
        return id;
    }

    public static void clear() {
        CACHE.clear();
    }

    public static void invalidate(String cacheKey) {
        CACHE.remove(cacheKey);
    }

    private static Object load(String idPath, Path png) {
        String safePath = SpriteTextures.sanitize(idPath);
        try {
            NativeImage img;
            if (png == null || !Files.exists(png, new LinkOption[0])) {
                return null;
            }
            try (InputStream in = Files.newInputStream(png, new OpenOption[0]);){
                img = NativeImage.read((InputStream)in);
            }
            AbstractTexture tex = SpriteTextures.newDynamicTexture(safePath, img);
            if (tex == null) {
                img.close();
                return null;
            }
            Object id = GhostGraphics.makeId("killfx", safePath);
            if (id == null || !GhostGraphics.registerTexture(id, tex)) {
                return null;
            }
            return id;
        }
        catch (Throwable t) {
            KillFX.LOGGER.warn("[KillFX] Could not load texture '{}'", (Object)safePath, (Object)t);
            return null;
        }
    }

    private static AbstractTexture newDynamicTexture(String name, NativeImage img) {
        try {
            Constructor c = DynamicTexture.class.getConstructor(Supplier.class, NativeImage.class);
            Supplier<String> label = () -> "killfx/" + name;
            return (AbstractTexture)c.newInstance(label, img);
        }
        catch (NoSuchMethodException c) {
        }
        catch (Throwable t) {
            return null;
        }
        try {
            Constructor c = DynamicTexture.class.getConstructor(NativeImage.class);
            return (AbstractTexture)c.newInstance(img);
        }
        catch (Throwable ignored) {
            return null;
        }
    }

    private static String sanitize(String s) {
        return s.toLowerCase().replaceAll("[^a-z0-9/._-]", "_");
    }
}

