package com.killfx.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

import com.killfx.compat.ClientCompat;
import com.killfx.render.GhostGraphics;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public final class SpriteParticleRenderer {
    private static final int MAX = 600;
    private final List<Sprite> sprites = new ArrayList<Sprite>();

    public void spawn(Object textureId, double x, double y, double z, double vx, double vy, double vz, float size, int argb, int lifeTicks, float gravity, boolean rainbow) {
        Sprite s = this.base(textureId, x, y, z, vx, vy, vz, size, argb, lifeTicks, gravity, rainbow);
        if (s != null) {
            this.sprites.add(s);
        }
    }

    public void spawnCrit(Object textureId, double x, double y, double z, double vx, double vy, double vz, float size, int argb, int lifeTicks, float gravity, boolean rainbow, float aspect, float roll, float spinDegPerSec, boolean glow, float fadeExp, boolean trail) {
        Sprite s = this.base(textureId, x, y, z, vx, vy, vz, size, argb, lifeTicks, gravity, rainbow);
        if (s == null) {
            return;
        }
        s.aspect = aspect <= 0.0f ? 1.0f : aspect;
        s.roll = roll;
        s.spin = spinDegPerSec;
        s.glow = glow;
        s.fadeExp = fadeExp <= 0.0f ? 1.0f : fadeExp;
        s.trail = trail;
        this.sprites.add(s);
    }

    private Sprite base(Object textureId, double x, double y, double z, double vx, double vy, double vz, float size, int argb, int lifeTicks, float gravity, boolean rainbow) {
        if (textureId == null) {
            return null;
        }
        if (this.sprites.size() >= 600) {
            this.sprites.remove(0);
        }
        Sprite s = new Sprite();
        s.tex = textureId;
        s.x = x;
        s.y = y;
        s.z = z;
        s.vx = vx;
        s.vy = vy;
        s.vz = vz;
        s.size = Math.max(0.02f, size);
        s.rgb = argb & 0xFFFFFF;
        float ba = (float)(argb >>> 24 & 0xFF) / 255.0f;
        s.baseAlpha = ba <= 0.0f ? 1.0f : ba;
        s.life = Math.max(2, lifeTicks);
        s.gravity = gravity;
        s.rainbow = rainbow;
        return s;
    }

    public void tick(Minecraft client) {
        if (client.level == null) {
            this.sprites.clear();
            return;
        }
        Iterator<Sprite> it = this.sprites.iterator();
        while (it.hasNext()) {
            Sprite s = it.next();
            s.x += s.vx;
            s.y += s.vy;
            s.z += s.vz;
            s.vy -= (double)s.gravity;
            s.vx *= 0.98;
            s.vy *= 0.98;
            s.vz *= 0.98;
            if (++s.age < s.life) continue;
            it.remove();
        }
    }

    public void render(PoseStack ps, Vec3 cam, MultiBufferSource buffers) {
        if (this.sprites.isEmpty() || ps == null || cam == null || buffers == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.gameRenderer == null) {
            return;
        }
        float partial = SpriteParticleRenderer.partial(mc);
        Quaternionf camRot = mc.gameRenderer.getMainCamera().rotation();
        for (Sprite s : this.sprites) {
            VertexConsumer vc;
            float fade;
            int a;
            float age = (float)s.age + partial;
            float t = age / (float)s.life;
            if (t < 0.0f || t >= 1.0f || (a = (int)(s.baseAlpha * (fade = (float)Math.pow(1.0f - t, s.fadeExp)) * 255.0f)) < 4 || (vc = GhostGraphics.translucentBuffer(buffers, s.tex)) == null) continue;
            double px = s.x + s.vx * (double)partial - cam.x;
            double py = s.y + s.vy * (double)partial - cam.y;
            double pz = s.z + s.vz * (double)partial - cam.z;
            int rgb = s.rainbow ? SpriteParticleRenderer.hsv(age * 6.0f % 360.0f) : s.rgb;
            int argb = a << 24 | rgb & 0xFFFFFF;
            int light = s.glow ? 0xF000F0 : SpriteParticleRenderer.worldLight(mc, s.x, s.y, s.z);
            float half = s.size * 0.5f;
            float halfW = s.aspect >= 1.0f ? half : half * s.aspect;
            float halfH = s.aspect >= 1.0f ? half / s.aspect : half;
            float angle = s.roll + s.spin * (age / 20.0f);
            SpriteParticleRenderer.drawQuad(ps, vc, camRot, px, py, pz, angle, halfW, halfH, argb, light);
            if (!s.trail) continue;
            int ta = a * 5 / 10;
            int targb = ta << 24 | rgb & 0xFFFFFF;
            SpriteParticleRenderer.drawQuad(ps, vc, camRot, px - s.vx * 1.5, py - s.vy * 1.5, pz - s.vz * 1.5, angle, halfW * 0.8f, halfH * 0.8f, targb, light);
            int ta2 = a * 25 / 100;
            int targb2 = ta2 << 24 | rgb & 0xFFFFFF;
            SpriteParticleRenderer.drawQuad(ps, vc, camRot, px - s.vx * 3.0, py - s.vy * 3.0, pz - s.vz * 3.0, angle, halfW * 0.6f, halfH * 0.6f, targb2, light);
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

    private static void drawQuad(PoseStack ps, VertexConsumer vc, Quaternionf camRot, double px, double py, double pz, float angleDeg, float halfW, float halfH, int argb, int light) {
        ps.pushPose();
        ps.translate(px, py, pz);
        ps.mulPose(camRot);
        if (angleDeg != 0.0f) {
            ps.mulPose(Axis.ZP.rotationDegrees(angleDeg));
        }
        SpriteParticleRenderer.billboard(vc, ps.last().pose(), halfW, halfH, argb, light);
        ps.popPose();
    }

    private static void billboard(VertexConsumer vc, Matrix4f m, float hw, float hh, int argb, int light) {
        SpriteParticleRenderer.v(vc, m, -hw, -hh, 0.0f, 1.0f, argb, 1.0f, light);
        SpriteParticleRenderer.v(vc, m, hw, -hh, 1.0f, 1.0f, argb, 1.0f, light);
        SpriteParticleRenderer.v(vc, m, hw, hh, 1.0f, 0.0f, argb, 1.0f, light);
        SpriteParticleRenderer.v(vc, m, -hw, hh, 0.0f, 0.0f, argb, 1.0f, light);
        SpriteParticleRenderer.v(vc, m, -hw, hh, 0.0f, 0.0f, argb, -1.0f, light);
        SpriteParticleRenderer.v(vc, m, hw, hh, 1.0f, 0.0f, argb, -1.0f, light);
        SpriteParticleRenderer.v(vc, m, hw, -hh, 1.0f, 1.0f, argb, -1.0f, light);
        SpriteParticleRenderer.v(vc, m, -hw, -hh, 0.0f, 1.0f, argb, -1.0f, light);
    }

    private static void v(VertexConsumer vc, Matrix4f m, float x, float y, float u, float vUv, int argb, float nz, int light) {
        vc.addVertex(m, x, y, 0.0f).setColor(argb).setUv(u, vUv).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0.0f, 0.0f, nz);
    }

    private static int worldLight(Minecraft mc, double x, double y, double z) {
        try {
            if (mc.level == null) {
                return 0xF000F0;
            }
            int b = mc.level.getMaxLocalRawBrightness(BlockPos.containing((double)x, (double)y, (double)z));
            return LightTexture.pack((int)b, (int)b);
        }
        catch (Throwable t) {
            return 0xF000F0;
        }
    }

    private static float partial(Minecraft mc) {
        try {
            return ClientCompat.partialTick();
        }
        catch (Throwable t) {
            return 0.0f;
        }
    }

    private static int hsv(float hue) {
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

    private static final class Sprite {
        Object tex;
        double x;
        double y;
        double z;
        double vx;
        double vy;
        double vz;
        float size;
        float baseAlpha;
        float gravity;
        int rgb;
        int life;
        int age;
        boolean rainbow;
        float aspect = 1.0f;
        float roll = 0.0f;
        float spin = 0.0f;
        boolean glow = true;
        float fadeExp = 1.0f;
        boolean trail = false;

        private Sprite() {
        }
    }
}

