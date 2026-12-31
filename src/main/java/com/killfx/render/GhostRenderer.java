package com.killfx.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;

import com.killfx.compat.ClientCompat;
import com.killfx.render.GhostGraphics;
import com.killfx.util.KillFX;
import com.killfx.util.KillFXStatus;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class GhostRenderer {
    private static final int MAX_GHOSTS = 24;
    private static final double FEET_OFFSET = -1.501;
    private final List<Ghost> ghosts = new ArrayList<Ghost>();
    private ModelPart root;
    private boolean bakeFailed;
    private boolean loggedBufferNull;
    private boolean loggedDrew;

    public void spawn(double x, double y, double z, Object skinId, int color, boolean rainbow, float riseSpeed, int durationTicks, float scale, float spinDeg, float baseAlpha, float sway, float baseYaw, float flyDistance, float flySpeed, boolean opaque) {
        if (skinId == null) {
            KillFXStatus.ghostDraw = "SKIPPED: skin id null (no model spawned)";
            return;
        }
        if (this.ghosts.size() >= 24) {
            this.ghosts.remove(0);
        }
        Ghost g = new Ghost();
        g.x = x;
        g.y = y;
        g.z = z;
        g.skin = skinId;
        g.color = color;
        g.rainbow = rainbow;
        g.riseSpeed = riseSpeed;
        g.durationTicks = Math.max(4, durationTicks);
        g.scale = Math.max(0.1f, scale);
        g.spinDeg = spinDeg;
        g.baseAlpha = GhostRenderer.clamp01(baseAlpha);
        g.sway = sway;
        g.baseYaw = baseYaw;
        g.flyDist = Math.max(0.0f, flyDistance);
        g.flySpeed = Math.max(0.0f, flySpeed);
        g.opaque = opaque;
        float yawRad = (float)Math.toRadians(baseYaw);
        g.flyDirX = -Math.sin(yawRad);
        g.flyDirZ = Math.cos(yawRad);
        this.ghosts.add(g);
        ++KillFXStatus.ghostsSpawned;
    }

    public void tick(Minecraft client) {
        if (client.level == null) {
            this.ghosts.clear();
            return;
        }
        Iterator<Ghost> it = this.ghosts.iterator();
        while (it.hasNext()) {
            Ghost g = it.next();
            ++g.ageTicks;
            if (g.ageTicks < g.durationTicks) continue;
            it.remove();
        }
    }

    public void render(PoseStack ps, Vec3 cam, MultiBufferSource buffers) {
        if (this.ghosts.isEmpty()) {
            return;
        }
        ModelPart model = this.root();
        if (model == null || ps == null || cam == null || buffers == null) {
            return;
        }
        float partial = GhostRenderer.partialTick();
        for (Ghost g : this.ghosts) {
            float age = (float)g.ageTicks + partial;
            float t = age / (float)g.durationTicks;
            if (t < 0.0f || t >= 1.0f) continue;
            float fade = t < 0.15f ? t / 0.15f : 1.0f - (t - 0.15f) / 0.85f;
            int a = g.opaque ? 255 : (int)(GhostRenderer.clamp01(g.baseAlpha * fade) * 255.0f);
            if (a < 4) continue;
            VertexConsumer vc = GhostGraphics.entityBuffer(buffers, g.skin, g.opaque);
            if (vc == null) {
                KillFXStatus.ghostDraw = "FAILED: render type / buffer null";
                if (this.loggedBufferNull) continue;
                this.loggedBufferNull = true;
                KillFX.LOGGER.warn("[KillFX] ghost translucent buffer is null (RenderType resolution failed) - ghosts won't draw.");
                continue;
            }
            KillFXStatus.ghostDraw = "ok (drawing)";
            if (!this.loggedDrew) {
                this.loggedDrew = true;
                KillFX.LOGGER.debug("[KillFX] in-world ghost render path reached OK (drawing a ghost now).");
            }
            double ageSec = (double)age / 20.0;
            double travel = g.flySpeed > 0.0f ? Math.min((double)g.flyDist, (double)g.flySpeed * ageSec) : 0.0;
            double yNow = g.y + (double)g.riseSpeed * ageSec;
            double sx = g.x + g.flyDirX * travel + Math.sin(age * 0.18f) * (double)g.sway;
            double sz = g.z + g.flyDirZ * travel + Math.cos(age * 0.15f) * (double)g.sway;
            float spin = 180.0f - g.baseYaw + g.spinDeg * (age / 20.0f);
            int rgb = g.rainbow ? GhostRenderer.hsvToRgb(age * 4.0f % 360.0f) : g.color & 0xFFFFFF;
            int argb = a << 24 | rgb & 0xFFFFFF;
            ps.pushPose();
            ps.translate(sx - cam.x, yNow - cam.y, sz - cam.z);
            ps.mulPose(Axis.YP.rotationDegrees(spin));
            ps.scale(-g.scale, -g.scale, g.scale);
            ps.translate(0.0, -1.501, 0.0);
            model.render(ps, vc, 0xF000F0, OverlayTexture.NO_OVERLAY, argb);
            ps.popPose();
        }
        if (buffers instanceof MultiBufferSource.MultiBufferSource.BufferSource) {
            MultiBufferSource.MultiBufferSource.BufferSource bs = (MultiBufferSource.MultiBufferSource.BufferSource)buffers;
            try {
                bs.endBatch();
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
    }

    private ModelPart root() {
        if (this.root != null) {
            return this.root;
        }
        if (this.bakeFailed) {
            return null;
        }
        try {
            this.root = Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.PLAYER);
            KillFXStatus.modelBaked = this.root != null;
        }
        catch (Throwable t) {
            this.bakeFailed = true;
            KillFXStatus.ghostDraw = "FAILED: model bake error";
            KillFX.LOGGER.warn("[KillFX] Could not bake ghost model; the 3D ghost effect is disabled this session", t);
        }
        return this.root;
    }

    private static float partialTick() {
        try {
            return ClientCompat.partialTick();
        }
        catch (Throwable t) {
            return 0.0f;
        }
    }

    private static float clamp01(float v) {
        return v < 0.0f ? 0.0f : (v > 1.0f ? 1.0f : v);
    }

    private static int hsvToRgb(float hue) {
        float g;
        float r;
        float h = hue % 360.0f / 60.0f;
        int i = (int)Math.floor(h);
        float f = h - (float)i;
        float q = 1.0f - f;
        return (int)(r * 255.0f) << 16 | (int)(g * 255.0f) << 8 | (int)((switch (i % 6) {
            case 0 -> {
                r = 1.0f;
                g = f;
                yield 0.0f;
            }
            case 1 -> {
                r = q;
                g = 1.0f;
                yield 0.0f;
            }
            case 2 -> {
                r = 0.0f;
                g = 1.0f;
                yield f;
            }
            case 3 -> {
                r = 0.0f;
                g = q;
                yield 1.0f;
            }
            case 4 -> {
                r = f;
                g = 0.0f;
                yield 1.0f;
            }
            default -> {
                r = 1.0f;
                g = 0.0f;
                yield q;
            }
        }) * 255.0f);
    }

    private static final class Ghost {
        double x;
        double y;
        double z;
        Object skin;
        int color;
        boolean rainbow;
        float riseSpeed;
        float scale;
        float spinDeg;
        float baseAlpha;
        float sway;
        float baseYaw;
        float flyDist;
        float flySpeed;
        boolean opaque;
        double flyDirX;
        double flyDirZ;
        int durationTicks;
        int ageTicks;

        private Ghost() {
        }
    }
}

