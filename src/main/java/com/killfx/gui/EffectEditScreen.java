package com.killfx.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.particle.Particle;
import net.minecraft.network.chat.Component;

import com.killfx.client.KillFXClient;
import com.killfx.effect.EffectConfig;
import com.killfx.effect.EffectType;
import com.killfx.gui.KFListScreen;
import com.killfx.particle.ParticleManager;
import com.killfx.preset.Preset;
import com.killfx.preset.PresetManager;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class EffectEditScreen
extends KFListScreen {
    private static final List<String> PARTICLES = List.of("killfx:dust", "minecraft:crit", "minecraft:enchanted_hit", "minecraft:damage_indicator", "minecraft:sweep_attack", "minecraft:flame", "minecraft:soul_fire_flame", "minecraft:lava", "minecraft:smoke", "minecraft:large_smoke", "minecraft:cloud", "minecraft:electric_spark", "minecraft:end_rod", "minecraft:portal", "minecraft:firework", "minecraft:explosion", "minecraft:glow", "minecraft:heart", "minecraft:totem_of_undying", "minecraft:sonic_boom");
    private static final List<String> SOUNDS = List.of(ParticleManager.soundIds());
    private static final Map<String, Integer> COLORS = new LinkedHashMap<String, Integer>();
    private static final List<String> COLOR_NAMES;
    private final Screen parent;
    private final EffectConfig target;
    private final EffectConfig e;
    private final Preset preset;
    private final PresetManager presets;

    public EffectEditScreen(Screen parent, EffectConfig target, Preset preset, PresetManager presets) {
        super((Component)Component.literal((String)"Edit effect"));
        this.parent = parent;
        this.target = target;
        this.e = target.copy();
        this.preset = preset;
        this.presets = presets;
    }

    @Override
    protected void buildRows() {
        ArrayList<String> types = new ArrayList<String>();
        for (EffectType t : EffectType.values()) {
            types.add(EffectEditScreen.pretty(t.name()));
        }
        this.dropdown("Type", types, this.e.type.ordinal(), i -> {
            this.e.type = EffectType.values()[i];
            this.rebuildWidgets();
        });
        this.toggle("Effect enabled", this.e.enabled, v -> {
            this.e.enabled = v;
        });
        switch (this.e.type) {
            case PARTICLE_BURST: {
                this.particleRow();
                this.slider("Count", 1.0, 200.0, this.e.count, true, v -> {
                    this.e.count = (int)v;
                });
                this.slider("Size", 0.1, 4.0, this.e.size, false, v -> {
                    this.e.size = v;
                });
                this.slider("Spread", 0.0, 3.0, this.e.spread, false, v -> {
                    this.e.spread = v;
                });
                this.slider("Speed", 0.0, 1.0, this.e.speed, false, v -> {
                    this.e.speed = v;
                });
                this.slider("Gravity", 0.0, 2.0, this.e.gravity, false, v -> {
                    this.e.gravity = v;
                });
                this.slider("Lifetime (s)", 0.2, 6.0, this.e.lifetimeSeconds, false, v -> {
                    this.e.lifetimeSeconds = v;
                });
                this.slider("Opacity", 0.0, 1.0, this.e.opacity, false, v -> {
                    this.e.opacity = v;
                });
                this.colorRows();
                this.toggle("Rainbow", this.e.rainbow, v -> {
                    this.e.rainbow = v;
                });
                this.slider("Glow", 0.0, 1.0, this.e.glow, false, v -> {
                    this.e.glow = v;
                });
                break;
            }
            case CRIT: {
                this.particleRow();
                this.slider("Count", 1.0, 200.0, this.e.count, true, v -> {
                    this.e.count = (int)v;
                });
                this.slider("Size", 0.1, 4.0, this.e.size, false, v -> {
                    this.e.size = v;
                });
                this.slider("Spread", 0.0, 3.0, this.e.spread, false, v -> {
                    this.e.spread = v;
                });
                this.slider("Speed", 0.0, 1.0, this.e.speed, false, v -> {
                    this.e.speed = v;
                });
                this.slider("Opacity", 0.0, 1.0, this.e.opacity, false, v -> {
                    this.e.opacity = v;
                });
                this.colorRows();
                this.toggle("Rainbow", this.e.rainbow, v -> {
                    this.e.rainbow = v;
                });
                break;
            }
            case FIREWORK: {
                this.slider("Count", 1.0, 200.0, this.e.count, true, v -> {
                    this.e.count = (int)v;
                });
                this.slider("Volume", 0.0, 2.0, this.e.volume, false, v -> {
                    this.e.volume = v;
                });
                break;
            }
            case LIGHTNING: {
                this.slider("Bolts", 1.0, 5.0, this.e.lightningBolts, true, v -> {
                    this.e.lightningBolts = (int)v;
                });
                this.toggle("Screen flash", this.e.lightningFlash, v -> {
                    this.e.lightningFlash = v;
                });
                this.slider("Volume", 0.0, 2.0, this.e.volume, false, v -> {
                    this.e.volume = v;
                });
                break;
            }
            case SHOCKWAVE: {
                this.particleRow();
                this.slider("Count", 1.0, 120.0, this.e.count, true, v -> {
                    this.e.count = (int)v;
                });
                this.slider("Size", 0.1, 4.0, this.e.size, false, v -> {
                    this.e.size = v;
                });
                this.slider("Speed", 0.0, 1.0, this.e.speed, false, v -> {
                    this.e.speed = v;
                });
                break;
            }
            case SPIRAL: {
                this.slider("Spirals", 1.0, 10.0, this.e.spiralCount, true, v -> {
                    this.e.spiralCount = (int)v;
                    this.rebuildWidgets();
                });
                this.slider("Size (radius)", 0.3, 6.0, this.e.size, false, v -> {
                    this.e.size = v;
                });
                this.slider("Spacing", 0.0, 2.0, this.e.spiralSpacing, false, v -> {
                    this.e.spiralSpacing = v;
                });
                this.slider("Turns", 1.0, 8.0, this.e.spiralTurns, false, v -> {
                    this.e.spiralTurns = v;
                });
                this.slider("Points / spiral", 8.0, 160.0, this.e.count, true, v -> {
                    this.e.count = (int)v;
                });
                this.slider("Rise speed", 0.0, 1.0, this.e.speed, false, v -> {
                    this.e.speed = v;
                });
                this.toggle("Rainbow (auto colours)", this.e.rainbow, v -> {
                    this.e.rainbow = v;
                    this.rebuildWidgets();
                });
                if (this.e.rainbow) break;
                for (int i2 = 0; i2 < Math.max(1, this.e.spiralCount); ++i2) {
                    int idx = i2;
                    this.dropdown("Spiral " + (i2 + 1) + " colour", COLOR_NAMES, EffectEditScreen.colourIndex(this.spiralColor(idx)), j -> this.setSpiralColor(idx, COLORS.get(COLOR_NAMES.get(j))));
                }
                break;
            }
            case GLOW_FLASH: {
                this.slider("Count", 1.0, 120.0, this.e.count, true, v -> {
                    this.e.count = (int)v;
                });
                this.slider("Size", 0.1, 4.0, this.e.size, false, v -> {
                    this.e.size = v;
                });
                break;
            }
            case GHOST: {
                this.toggle("Victim skin", this.e.ghostUseVictimSkin, v -> {
                    this.e.ghostUseVictimSkin = v;
                });
                this.toggle("Face victim", this.e.ghostFaceVictim, v -> {
                    this.e.ghostFaceVictim = v;
                });
                this.toggle("Opaque (solid)", this.e.ghostOpaque, v -> {
                    this.e.ghostOpaque = v;
                });
                this.toggle("Wisp particles", this.e.ghostParticles, v -> {
                    this.e.ghostParticles = v;
                });
                this.slider("Size", 0.1, 4.0, this.e.size, false, v -> {
                    this.e.size = v;
                });
                this.slider("Ghost rise", 0.0, 2.0, this.e.ghostRiseSpeed, false, v -> {
                    this.e.ghostRiseSpeed = v;
                });
                this.slider("Ghost time", 0.5, 5.0, this.e.ghostDurationSeconds, false, v -> {
                    this.e.ghostDurationSeconds = v;
                });
                this.slider("Ghost spin", 0.0, 180.0, this.e.ghostSpin, true, v -> {
                    this.e.ghostSpin = v;
                });
                this.slider("Ghost alpha", 0.0, 1.0, this.e.ghostAlpha, false, v -> {
                    this.e.ghostAlpha = v;
                });
                this.slider("Fly dist", 0.0, 12.0, this.e.ghostFlyDistance, false, v -> {
                    this.e.ghostFlyDistance = v;
                });
                this.slider("Fly speed", 0.0, 6.0, this.e.ghostFlySpeed, false, v -> {
                    this.e.ghostFlySpeed = v;
                });
                this.colorRows();
                this.toggle("Rainbow", this.e.rainbow, v -> {
                    this.e.rainbow = v;
                });
                break;
            }
            case SOUND: {
                ArrayList<String> snds = new ArrayList<String>();
                for (String s : SOUNDS) {
                    snds.add(ParticleManager.soundName(s));
                }
                this.dropdown("Sound", snds, Math.max(0, SOUNDS.indexOf(this.e.sound)), i -> {
                    this.e.sound = SOUNDS.get(i);
                });
                this.slider("Volume", 0.0, 2.0, this.e.volume, false, v -> {
                    this.e.volume = v;
                });
                this.slider("Pitch", 0.5, 2.0, this.e.pitch, false, v -> {
                    this.e.pitch = v;
                });
                this.button("\u25b6 Play sound", () -> ParticleManager.previewSound(this.e.sound, this.e.volume, this.e.pitch));
            }
        }
    }

    private void particleRow() {
        ArrayList<String> parts = new ArrayList<String>();
        for (String p : PARTICLES) {
            parts.add(EffectEditScreen.partName(p));
        }
        this.dropdown("Particle", parts, Math.max(0, PARTICLES.indexOf(this.e.particle)), i -> {
            this.e.particle = PARTICLES.get(i);
        });
    }

    private void colorRows() {
        this.dropdown("Colour", COLOR_NAMES, EffectEditScreen.colourIndex(this.e.color), i -> {
            this.e.color = COLORS.get(COLOR_NAMES.get(i));
            this.rebuildWidgets();
        });
        this.slider("Red", 0.0, 255.0, this.e.color >> 16 & 0xFF, true, v -> {
            this.e.color = this.e.color & 0xFFFF | (int)v << 16;
        });
        this.slider("Green", 0.0, 255.0, this.e.color >> 8 & 0xFF, true, v -> {
            this.e.color = this.e.color & 0xFF00FF | (int)v << 8;
        });
        this.slider("Blue", 0.0, 255.0, this.e.color & 0xFF, true, v -> {
            this.e.color = this.e.color & 0xFFFF00 | (int)v;
        });
    }

    private int spiralColor(int i) {
        int[] cols = this.e.spiralColors;
        if (cols != null && cols.length > 0) {
            return cols[i % cols.length] & 0xFFFFFF;
        }
        return this.e.color & 0xFFFFFF;
    }

    private void setSpiralColor(int i, int rgb) {
        int n = Math.max(Math.max(1, this.e.spiralCount), i + 1);
        int[] cols = new int[n];
        for (int k = 0; k < n; ++k) {
            cols[k] = this.spiralColor(k);
        }
        cols[i] = rgb & 0xFFFFFF;
        this.e.spiralColors = cols;
    }

    @Override
    protected void buildFooter() {
        int cx = this.width / 2;
        int y = this.height - 28;
        int bw = 110;
        this.addRenderableWidget(Button.builder((Component)Component.literal((String)"\u25b6 Preview"), b -> {
            this.commit();
            KillFXClient.requestPreview();
            if (this.minecraft != null) {
                this.minecraft.gui.setScreen(null);
            }
        }).bounds(cx - bw - bw / 2 - 4, y, bw, 20).build());
        this.addRenderableWidget(Button.builder((Component)Component.literal((String)"\u00a7aSave changes"), b -> {
            this.commit();
            this.back();
        }).bounds(cx - bw / 2, y, bw, 20).build());
        this.addRenderableWidget(Button.builder((Component)Component.literal((String)"Back"), b -> this.back()).bounds(cx + bw / 2 + 4, y, bw, 20).build());
    }

    private void commit() {
        this.target.copyFrom(this.e);
        this.presets.save(this.preset);
    }

    private void back() {
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        int mouseX = (int)this.minecraft.mouseHandler.getScaledXPos(this.minecraft.getWindow());
        int mouseY = (int)this.minecraft.mouseHandler.getScaledYPos(this.minecraft.getWindow());
        float delta = 0.0f;
        super.extractRenderState(g);
        g.centeredText(this.font, (Component)Component.literal((String)("\u00a77" + EffectEditScreen.pretty(this.e.type.name()) + " effect")), this.width / 2, 30, 0xAAAAAA);
    }

    private static String partName(String id) {
        if (id.equals("killfx:dust")) {
            return "Colored Dust \u2726";
        }
        int c = id.indexOf(58);
        return c >= 0 ? id.substring(c + 1) : id;
    }

    private static String pretty(String enumName) {
        String s = enumName.toLowerCase().replace('_', ' ');
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private static int colourIndex(int rgb) {
        int v = rgb & 0xFFFFFF;
        for (int i = 0; i < COLOR_NAMES.size(); ++i) {
            if (COLORS.get(COLOR_NAMES.get(i)) != v) continue;
            return i;
        }
        return 0;
    }

    public void onClose() {
        this.back();
    }

    static {
        COLORS.put("White", 0xFFFFFF);
        COLORS.put("Red", 0xFF5555);
        COLORS.put("Orange", 0xFFAA00);
        COLORS.put("Yellow", 0xFFFF55);
        COLORS.put("Green", 0x55FF55);
        COLORS.put("Aqua", 0x55FFFF);
        COLORS.put("Blue", 0x5555FF);
        COLORS.put("Purple", 0xAA00FF);
        COLORS.put("Pink", 0xFF55FF);
        COLOR_NAMES = List.copyOf(COLORS.keySet());
    }
}

