package com.killfx.render;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.client.renderer.texture.TextureProvider;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.client.renderer.texture.TextureResources;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.AddressMode;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.blaze3d.systems.RenderSystem;

import com.mojang.blaze3d.platform.NativeImage;

import com.killfx.render.GhostGraphics;
import com.killfx.util.KillFX;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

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
        if (png == null || !Files.exists(png)) {
            return null;
        }
        try {
            Identifier id = Identifier.fromNamespaceAndPath("killfx", sanitize(idPath));
            Minecraft.getInstance().getTextureManager().registerProvider(id, new PngTexture(png));
            return id;
        }
        catch (Throwable t) {
            KillFX.LOGGER.warn("[KillFX] Could not load texture '{}'", idPath, t);
            return null;
        }
    }

    private static String sanitize(String s) {
        return s.toLowerCase().replaceAll("[^a-z0-9/._-]", "_");
    }

    private record PngTexture(Path png) implements TextureProvider<TextureContents, TextureResources> {
        @Override
        public TextureContents prepareState(ResourceManager manager, Identifier id) throws IOException {
            try (InputStream in = Files.newInputStream(png)) {
                return new TextureContents(NativeImage.read(in), null);
            }
        }

        @Override
        public TextureContents missingState() {
            return TextureContents.createMissing();
        }

        @Override
        public TextureResources createTexture(TextureContents state, Identifier id) {
            GpuSampler sampler = RenderSystem.getSamplerCache().getSampler(AddressMode.CLAMP_TO_EDGE,
                    AddressMode.CLAMP_TO_EDGE, FilterMode.NEAREST, FilterMode.NEAREST, false);
            return TextureResources.from2dImage(id::toString, state.image(), sampler);
        }

        @Override
        public void dumpContents(Identifier id, Path directory, TextureResources texture) {
            texture.dumpContents(id, directory);
        }

        @Override
        public void releaseTexture(TextureResources texture) {
            texture.close();
        }
    }
}
