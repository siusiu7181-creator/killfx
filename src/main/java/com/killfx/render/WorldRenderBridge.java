package com.killfx.render;

import com.killfx.util.KillFXStatus;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

public final class WorldRenderBridge {
    public static final Quaternionf CAMERA_ROTATION = new Quaternionf();

    private WorldRenderBridge() {
    }

    public static boolean register(Renderer renderer) {
        LevelRenderEvents.COLLECT_SUBMITS.register(context -> {
            CameraRenderState camera = context.levelState().cameraRenderState;
            CAMERA_ROTATION.set(camera.orientation);
            KillFXStatus.callbackFired = true;
            renderer.render(context.poseStack(), camera.pos, context.submitNodeCollector());
        });
        KillFXStatus.hookRegistered = true;
        return true;
    }

    @FunctionalInterface
    public interface Renderer {
        void render(PoseStack pose, Vec3 camera, SubmitNodeCollector collector);
    }
}
