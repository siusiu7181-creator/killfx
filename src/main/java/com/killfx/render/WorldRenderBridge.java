package com.killfx.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;

import com.killfx.render.GhostGraphics;
import com.killfx.util.KillFX;
import com.killfx.util.KillFXStatus;
import com.mojang.blaze3d.systems.RenderSystem;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

public final class WorldRenderBridge {
    private static Class<?> contextClass;
    private static boolean loggedFired;
    private static boolean loggedBadContext;

    private WorldRenderBridge() {
    }

    public static boolean register(Renderer renderer) {
        Class<?> eventsClass = WorldRenderBridge.firstClass("net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents", "net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents");
        contextClass = WorldRenderBridge.firstClass("net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext", "net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext");
        if (eventsClass == null || contextClass == null) {
            KillFX.LOGGER.warn("[KillFX] Fabric world-render API not found; 3D ghosts disabled this session.");
            return false;
        }
        try {
            Object event = eventsClass.getField("AFTER_ENTITIES").get(null);
            Class<?> listenerType = WorldRenderBridge.firstClass(eventsClass.getName() + "$AfterEntities");
            if (listenerType == null) {
                return false;
            }
            Object proxy = Proxy.newProxyInstance(listenerType.getClassLoader(), new Class[]{listenerType}, (p, method, args) -> {
                Class<?> rt;
                if (method.getDeclaringClass() == Object.class) {
                    return switch (method.getName()) {
                        case "hashCode" -> System.identityHashCode(p);
                        case "equals" -> p == (args == null ? null : args[0]);
                        default -> "KillFXGhostRenderListener";
                    };
                }
                if (args != null && args.length >= 1 && args[0] != null) {
                    try {
                        WorldRenderBridge.dispatch(args[0], renderer);
                    }
                    catch (Throwable s0$) {
                        // empty catch block
                    }
                }
                return (rt = method.getReturnType()) == Boolean.TYPE || rt == Boolean.class ? Boolean.TRUE : null;
            });
            Class<?> eventApi = WorldRenderBridge.firstClass("net.fabricmc.fabric.api.event.Event");
            Method register = WorldRenderBridge.oneArg(eventApi, "register");
            if (register == null) {
                register = WorldRenderBridge.oneArg(event.getClass(), "register");
            }
            if (register == null) {
                return false;
            }
            register.setAccessible(true);
            register.invoke(event, proxy);
            KillFXStatus.hookRegistered = true;
            KillFX.LOGGER.debug("[KillFX] 3D ghost renderer hooked into world render ({}).", (Object)eventsClass.getSimpleName());
            return true;
        }
        catch (Throwable t) {
            KillFX.LOGGER.warn("[KillFX] Could not hook world render; 3D ghosts disabled this session.", t);
            return false;
        }
    }

    private static void dispatch(Object context, Renderer renderer) {
        PoseStack pose;
        MultiBufferSource buffers;
        MultiBufferSource b;
        if (!loggedFired) {
            loggedFired = true;
            KillFX.LOGGER.debug("[KillFX] world-render callback is firing (good - the event hook works on this setup).");
        }
        Object matrices = WorldRenderBridge.invoke(context, contextClass, "matrices", "matrixStack");
        Object consumers = WorldRenderBridge.invoke(context, contextClass, "consumers");
        Minecraft mc = Minecraft.getInstance();
        KillFXStatus.callbackFired = true;
        KillFXStatus.context = "matrices=" + (matrices == null ? "null" : matrices.getClass().getSimpleName()) + " consumers=" + (consumers == null ? "null" : consumers.getClass().getSimpleName());
        Object object = consumers instanceof MultiBufferSource ? (b = (MultiBufferSource)consumers) : (buffers = mc.renderBuffers() != null ? mc.renderBuffers().bufferSource() : null);
        if (matrices instanceof PoseStack) {
            PoseStack p;
            pose = p = (PoseStack)matrices;
        } else {
            try {
                pose = new PoseStack();
                pose.mulPose(RenderSystem.getModelViewMatrix());
            }
            catch (Throwable t) {
                pose = null;
            }
        }
        if (pose == null || buffers == null) {
            if (!loggedBadContext) {
                loggedBadContext = true;
                KillFX.LOGGER.warn("[KillFX] world-render context unusable (matrices={}, consumers={}); 3D ghosts / custom particles may not draw on this renderer.", (Object)(matrices == null ? "null" : matrices.getClass().getSimpleName()), (Object)(consumers == null ? "null" : consumers.getClass().getSimpleName()));
            }
            return;
        }
        if (mc.gameRenderer == null) {
            return;
        }
        Camera camera = mc.gameRenderer.getMainCamera();
        if (camera == null) {
            return;
        }
        Vec3 cam = GhostGraphics.cameraPos(camera);
        if (cam == null) {
            return;
        }
        renderer.render(pose, cam, buffers);
    }

    private static Object invoke(Object target, Class<?> via, String ... methodNames) {
        Class<?> lookup = via != null ? via : target.getClass();
        for (String name : methodNames) {
            try {
                return lookup.getMethod(name, new Class[0]).invoke(target, new Object[0]);
            }
            catch (NoSuchMethodException noSuchMethodException) {
            }
            catch (Throwable t) {
                return null;
            }
        }
        return null;
    }

    private static Method oneArg(Class<?> type, String name) {
        if (type == null) {
            return null;
        }
        for (Method m : type.getMethods()) {
            if (!m.getName().equals(name) || m.getParameterCount() != 1) continue;
            return m;
        }
        return null;
    }

    private static Class<?> firstClass(String ... names) {
        for (String n : names) {
            try {
                return Class.forName(n);
            }
            catch (ClassNotFoundException classNotFoundException) {
            }
        }
        return null;
    }

    @FunctionalInterface
    public static interface Renderer {
        public void render(PoseStack var1, Vec3 var2, MultiBufferSource var3);
    }
}

