package com.killfx.render;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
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

    public static RenderType renderType(Object skinId, boolean opaque) {
        if (!(skinId instanceof Identifier id)) {
            return null;
        }
        return opaque ? RenderTypes.entityCutout(id) : RenderTypes.entityTranslucent(id);
    }

    private static Object skinOf(LivingEntity e) {
        try {
            Identifier rl;
            AbstractClientPlayer p;
            PlayerSkin skin;
            if (e instanceof AbstractClientPlayer && (skin = (p = (AbstractClientPlayer)e).getSkin()) != null && (rl = skin.body().texturePath()) != null) {
                return rl;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return null;
    }
}

