package com.killfx.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import com.killfx.util.KillFX;

public final class GhostGraphics {
    private GhostGraphics() {
    }

    public static Object makeId(String namespace, String path) {
        try {
            return Identifier.fromNamespaceAndPath((String)namespace, (String)path);
        }
        catch (Throwable t) {
            return null;
        }
    }

    public static Object defaultSkinId() {
        try {
            return DefaultPlayerSkin.getDefaultTexture();
        }
        catch (Throwable t) {
            return null;
        }
    }

    public static Object resolveSkinId(LivingEntity victim) {
        Object id = GhostGraphics.skinOf(victim);
        if (id != null) {
            return id;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && (id = GhostGraphics.skinOf((LivingEntity)mc.player)) != null) {
            return id;
        }
        return GhostGraphics.defaultSkinId();
    }

    public static VertexConsumer translucentBuffer(MultiBufferSource buffers, Object skinId) {
        return GhostGraphics.entityBuffer(buffers, skinId, false);
    }

    public static VertexConsumer entityBuffer(MultiBufferSource buffers, Object skinId, boolean opaque) {
        if (buffers == null || !(skinId instanceof Identifier)) {
            return null;
        }
        Identifier id = (Identifier)skinId;
        try {
            return buffers.getBuffer(opaque ? RenderType.entityCutoutNoCull((Identifier)id) : RenderType.entityTranslucent((Identifier)id));
        }
        catch (Throwable t) {
            KillFX.LOGGER.warn("[KillFX] entity render type unavailable", t);
            return null;
        }
    }

    public static boolean registerTexture(Object id, AbstractTexture tex) {
        if (tex == null || !(id instanceof Identifier)) {
            return false;
        }
        Identifier rl = (Identifier)id;
        try {
            Minecraft.getInstance().getTextureManager().register(rl, tex);
            return true;
        }
        catch (Throwable t) {
            return false;
        }
    }

    public static Vec3 cameraPos(Object camera) {
        try {
            if (camera instanceof Camera) {
                Camera c = (Camera)camera;
                return c.getPosition();
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return null;
    }

    private static Object skinOf(LivingEntity e) {
        try {
            Identifier rl;
            AbstractClientPlayer p;
            PlayerSkin skin;
            if (e instanceof AbstractClientPlayer && (skin = (p = (AbstractClientPlayer)e).getSkin()) != null && (rl = skin.texture()) != null) {
                return rl;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return null;
    }
}

