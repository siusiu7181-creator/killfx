package com.killfx.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;

import com.killfx.client.ConfigKey;
import com.killfx.client.CritReplacer;
import com.killfx.client.DeathMessageDetector;
import com.killfx.client.DeathTracker;
import com.killfx.client.Keybinds;
import com.killfx.client.ServerCompat;
import com.killfx.config.ConfigManager;
import com.killfx.config.KillFXConfig;
import com.killfx.effect.EffectConfig;
import com.killfx.effect.EffectManager;
import com.killfx.effect.EffectType;
import com.killfx.gui.KillFXScreen;
import com.killfx.particle.ParticleManager;
import com.killfx.preset.Preset;
import com.killfx.preset.PresetManager;
import com.killfx.render.GhostGraphics;
import com.killfx.render.GhostRenderer;
import com.killfx.render.SpriteParticleRenderer;
import com.killfx.render.WorldRenderBridge;
import com.killfx.sound.HitSoundManager;
import com.killfx.texture.CritTextureManager;
import com.killfx.texture.TextureImportManager;
import com.killfx.trigger.TriggerManager;
import com.killfx.util.AttackTracker;
import com.killfx.util.KillFX;
import com.killfx.util.KillFXStatus;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;

public class KillFXClient
implements ClientModInitializer {
    private static ConfigManager configRef;
    private static PresetManager presetsRef;
    private static TextureImportManager texturesRef;
    private static CritTextureManager critTexturesRef;
    private static HitSoundManager hitSoundsRef;
    private boolean pendingOpen = false;
    private boolean pendingPreview = false;
    private boolean pendingGhostTest = false;
    private static volatile boolean previewRequested;

    public static ConfigManager config() {
        return configRef;
    }

    public static PresetManager presets() {
        return presetsRef;
    }

    public static TextureImportManager textures() {
        return texturesRef;
    }

    public static CritTextureManager critTextures() {
        return critTexturesRef;
    }

    public static HitSoundManager hitSounds() {
        return hitSoundsRef;
    }

    public static void requestPreview() {
        previewRequested = true;
    }

    public void onInitializeClient() {
        ConfigManager configManager = new ConfigManager();
        configManager.load();
        configRef = configManager;
        PresetManager presetManager = new PresetManager();
        presetManager.load();
        presetsRef = presetManager;
        TextureImportManager textureManager = new TextureImportManager();
        textureManager.load();
        texturesRef = textureManager;
        CritTextureManager critTextureManager = new CritTextureManager();
        critTextureManager.load();
        critTexturesRef = critTextureManager;
        HitSoundManager hitSoundManager = new HitSoundManager();
        hitSoundManager.load();
        hitSoundsRef = hitSoundManager;
        TriggerManager triggerManager = new TriggerManager();
        SpriteParticleRenderer spriteRenderer = new SpriteParticleRenderer();
        ParticleManager particleManager = new ParticleManager(configManager.get(), spriteRenderer, textureManager);
        GhostRenderer ghostRenderer = new GhostRenderer();
        EffectManager effectManager = new EffectManager(configManager.get(), presetManager, triggerManager, particleManager, ghostRenderer);
        DeathTracker deathTracker = new DeathTracker(effectManager);
        DeathMessageDetector deathMessages = new DeathMessageDetector(deathTracker);
        CritReplacer.init(configManager.get(), critTextureManager, spriteRenderer);
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (entity != null && player == Minecraft.getInstance().player) {
                AttackTracker.record(entity.getId());
                boolean crit = HitSoundManager.isCrit(Minecraft.getInstance().player, entity);
                hitSoundManager.play(configManager.get(), crit);
            }
            return InteractionResult.PASS;
        });
        ClientTickEvents.END_CLIENT_TICK.register(deathTracker::tick);
        ClientTickEvents.END_CLIENT_TICK.register(ghostRenderer::tick);
        ClientTickEvents.END_CLIENT_TICK.register(spriteRenderer::tick);
        ClientEntityEvents.ENTITY_UNLOAD.register((entity, world) -> deathTracker.onUnload(entity));
        ClientReceiveMessageEvents.GAME.register((msg, overlay) -> deathMessages.onGameMessage(msg, overlay));
        WorldRenderBridge.register((pose, camPos, buffers) -> {
            ghostRenderer.render(pose, camPos, buffers);
            spriteRenderer.render(pose, camPos, buffers);
        });
        KeyMapping configKey = Keybinds.registerConfigKey();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean open = false;
            if (configKey != null) {
                while (configKey.consumeClick()) {
                    open = true;
                }
            } else if (ConfigKey.pressed(configManager.get().openKey)) {
                open = true;
            }
            if (open && client.player != null && client.gui.screen() == null) {
                client.gui.setScreen((Screen)new KillFXScreen(null, configManager.get(), presetManager, configManager::save));
            }
        });
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)ClientCommands.literal((String)"killfx").executes(ctx -> {
            this.pendingOpen = true;
            return 1;
        })).then(ClientCommands.literal((String)"preview").executes(ctx -> {
            this.pendingPreview = true;
            return 1;
        }))).then(ClientCommands.literal((String)"ghosttest").executes(ctx -> {
            this.pendingGhostTest = true;
            return 1;
        }))).then(ClientCommands.literal((String)"status").executes(ctx -> {
            FabricClientCommandSource src = (FabricClientCommandSource)ctx.getSource();
            src.sendFeedback((Component)Component.literal((String)"\u00a7b\u00a7l[KillFX] diagnostics"));
            src.sendFeedback((Component)Component.literal((String)("\u00a77\u2022 render hook registered: " + KillFXClient.yn(KillFXStatus.hookRegistered))));
            src.sendFeedback((Component)Component.literal((String)("\u00a77\u2022 render callback firing: " + KillFXClient.yn(KillFXStatus.callbackFired))));
            src.sendFeedback((Component)Component.literal((String)("\u00a77\u2022 render context: \u00a7f" + KillFXStatus.context)));
            src.sendFeedback((Component)Component.literal((String)("\u00a77\u2022 ghost model baked: " + KillFXClient.yn(KillFXStatus.modelBaked))));
            src.sendFeedback((Component)Component.literal((String)("\u00a77\u2022 ghosts spawned: \u00a7f" + KillFXStatus.ghostsSpawned)));
            src.sendFeedback((Component)Component.literal((String)("\u00a77\u2022 kills via death-message: \u00a7f" + KillFXStatus.deathMsgFired)));
            src.sendFeedback((Component)Component.literal((String)("\u00a77\u2022 teleport-kill bypass: " + (String)(ServerCompat.isTpKillServer() ? "\u00a7aACTIVE \u00a77(" + (configManager.get().bypassTpKills ? "forced" : "server in list") + ")" : "\u00a77off"))));
            src.sendFeedback((Component)Component.literal((String)("\u00a77\u2022 custom crit: " + (String)(configManager.get().critEnabled ? "\u00a7aon \u00a77(replaced " + CritReplacer.replacedCount + ")" : "\u00a77off"))));
            src.sendFeedback((Component)Component.literal((String)("\u00a77\u2022 last ghost draw: \u00a7f" + KillFXStatus.ghostDraw)));
            src.sendFeedback((Component)Component.literal((String)("\u00a77\u2022 active preset: \u00a7f" + configManager.get().activePreset + " \u00a77(ghost effect: " + (KillFXClient.activePresetHasGhost(presetManager, configManager.get()) ? "\u00a7aenabled" : "\u00a7cnone") + "\u00a77)")));
            return 1;
        }))));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            float yaw;
            LocalPlayer p;
            if (this.pendingOpen && client.player != null && client.gui.screen() == null) {
                this.pendingOpen = false;
                client.gui.setScreen((Screen)new KillFXScreen(null, configManager.get(), presetManager, configManager::save));
            }
            if ((this.pendingPreview || previewRequested) && client.player != null && client.level != null) {
                this.pendingPreview = false;
                previewRequested = false;
                p = client.player;
                yaw = (float)Math.toRadians(p.getYRot());
                double gx = p.getX() - Math.sin(yaw) * 3.0;
                double gz = p.getZ() + Math.cos(yaw) * 3.0;
                String presetName = configManager.get().activePreset;
                boolean hasGhost = KillFXClient.activePresetHasGhost(presetManager, configManager.get());
                int beforeGhosts = KillFXStatus.ghostsSpawned;
                effectManager.preview(gx, p.getY(), gz);
                int spawnedGhosts = KillFXStatus.ghostsSpawned - beforeGhosts;
                p.displayClientMessage((Component)Component.literal((String)("\u00a7b[KillFX] \u00a77Preview of '" + presetName + "' in front of you.")), false);
                KillFX.LOGGER.debug("[KillFX] preview '{}': ghostEffectInPreset={} ghostsSpawnedNow={} defaultSkin={} lastGhostDraw='{}'", new Object[]{presetName, hasGhost, spawnedGhosts, GhostGraphics.defaultSkinId(), KillFXStatus.ghostDraw});
            }
            if (this.pendingGhostTest && client.player != null && client.level != null) {
                this.pendingGhostTest = false;
                p = client.player;
                yaw = (float)Math.toRadians(p.getYRot());
                double fx = -Math.sin(yaw);
                double fz = Math.cos(yaw);
                double rx = Math.cos(yaw);
                double rz = Math.sin(yaw);
                double cx = p.getX() + fx * 3.0;
                double cz = p.getZ() + fz * 3.0;
                KillFXStatus.ghostsSpawned = 0;
                Object defaultSkin = GhostGraphics.defaultSkinId();
                Object playerSkin = GhostGraphics.resolveSkinId((LivingEntity)p);
                ghostRenderer.spawn(cx - rx * 0.8, p.getY(), cz - rz * 0.8, defaultSkin, 0xFFFFFF, false, 0.0f, 160, 1.2f, 0.0f, 0.9f, 0.0f, p.getYRot(), 0.0f, 0.0f, true);
                ghostRenderer.spawn(cx + rx * 0.8, p.getY(), cz + rz * 0.8, playerSkin, 0xFFFFFF, false, 0.0f, 160, 1.2f, 0.0f, 0.9f, 0.0f, p.getYRot(), 0.0f, 0.0f, true);
                boolean same = defaultSkin == null ? playerSkin == null : defaultSkin.equals(playerSkin);
                p.displayClientMessage((Component)Component.literal((String)("\u00a7b[KillFX] \u00a77Two ghosts in front of you: \u00a7fleft = default Steve\u00a77, \u00a7fright = YOUR skin\u00a77. " + (same ? "\u00a7e(They're the SAME skin id \u2014 your real skin didn't resolve; send the log.)" : "\u00a7a(Different skins \u2014 your skin resolved fine. Kill/preview will use it.)"))), false);
                KillFX.LOGGER.debug("[KillFX] ghosttest: defaultSkin={} playerSkin={} same={} spawned={} draw='{}'", new Object[]{defaultSkin, playerSkin, same, KillFXStatus.ghostsSpawned, KillFXStatus.ghostDraw});
            }
        });
        KillFX.LOGGER.debug("[KillFX] Loaded - {} preset(s), active '{}'. Press K (or /killfx) for config.", (Object)presetManager.names().size(), (Object)configManager.get().activePreset);
    }

    private static String yn(boolean b) {
        return b ? "\u00a7aYES" : "\u00a7cNO";
    }

    private static boolean activePresetHasGhost(PresetManager presets, KillFXConfig cfg) {
        Preset p = presets.get(cfg.activePreset);
        if (p == null) {
            return false;
        }
        for (EffectConfig e : p.effects) {
            if (e.type != EffectType.GHOST || !e.enabled) continue;
            return true;
        }
        return false;
    }

    static {
        previewRequested = false;
    }
}

