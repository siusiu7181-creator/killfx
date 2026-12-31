package com.killfx.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

import com.killfx.client.CritReplacer;
import com.killfx.client.KillFXClient;
import com.killfx.compat.PlatformCompat;
import com.killfx.config.CritEvent;
import com.killfx.config.KillFXConfig;
import com.killfx.config.KillFXShare;
import com.killfx.effect.EffectConfig;
import com.killfx.gui.KFDropdown;
import com.killfx.gui.KFTabbedScreen;
import com.killfx.gui.KFWidgets;
import com.killfx.gui.PresetEffectsScreen;
import com.killfx.gui.TpServersScreen;
import com.killfx.preset.Preset;
import com.killfx.preset.PresetManager;
import com.killfx.sound.HitSoundManager;
import com.killfx.texture.CritTextureManager;
import com.killfx.trigger.EntityFilter;
import com.killfx.trigger.KillSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class KillFXScreen
extends KFTabbedScreen {
    private static final Map<String, Integer> COLORS = new LinkedHashMap<String, Integer>();
    private static final List<String> COLOR_NAMES;
    private final Screen parent;
    private final KillFXConfig config;
    private final PresetManager presets;
    private final Runnable onSave;
    private String selected;
    private boolean confirmReset = false;
    private boolean renaming = false;
    private String renameText = "";
    private int critSub = 0;

    public KillFXScreen(Screen parent, KillFXConfig config, PresetManager presets, Runnable onSave) {
        super((Component)Component.literal((String)"KillFX"));
        this.parent = parent;
        this.config = config;
        this.presets = presets;
        this.onSave = onSave;
        this.selected = config.activePreset;
    }

    private CritTextureManager textures() {
        return KillFXClient.critTextures();
    }

    private HitSoundManager hits() {
        return KillFXClient.hitSounds();
    }

    @Override
    protected String[] tabs() {
        return new String[]{"General", "Presets", "Critical Hits", "Hit Sounds"};
    }

    @Override
    protected void init() {
        if (!this.presets.names().contains(this.selected)) {
            this.selected = this.config.activePreset;
        }
        if (this.activeTab == 2 && this.textures() != null) {
            this.textures().load();
        }
        if (this.activeTab == 3 && this.hits() != null) {
            this.hits().load();
        }
        super.init();
        int cx = this.width / 2;
        if (this.activeTab == 3) {
            this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.literal((String)"Done"), b -> this.onClose()).bounds(cx - 50, this.height - 28, 100, 20).build());
        } else if (this.activeTab == 2) {
            int bw = 348;
            int x = cx - bw / 2;
            int third = (bw - 8) / 3;
            int y = this.height - 28;
            this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.literal((String)"\u2605 Match vanilla"), b -> this.matchVanilla()).bounds(x, y, third, 20).build());
            this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.literal((String)"\u25b6 Preview crit"), b -> {
                this.onSave.run();
                CritReplacer.invalidate();
                CritReplacer.preview();
                if (this.minecraft != null) {
                    this.minecraft.gui.setScreen(null);
                }
            }).bounds(x + third + 4, y, third, 20).build());
            this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.literal((String)"Done"), b -> this.onClose()).bounds(x + 2 * (third + 4), y, third, 20).build());
        } else {
            this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.literal((String)"\u25b6 Preview"), b -> {
                this.onSave.run();
                KillFXClient.requestPreview();
                this.onClose();
            }).bounds(cx - 104, this.height - 28, 100, 20).build());
            this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.literal((String)"Done"), b -> this.onClose()).bounds(cx + 4, this.height - 28, 100, 20).build());
        }
    }

    @Override
    protected void buildTab(int tab, int lx, int rx, int top, int col) {
        if (tab == 0) {
            this.buildGeneral(lx, rx, top, col);
            return;
        }
        if (tab == 1) {
            this.buildPresets(lx, rx, top, col);
            return;
        }
        if (tab == 3) {
            this.buildHitSounds(lx, rx, top, col);
            return;
        }
        this.buildCrit(lx, rx, top, col);
    }

    private void buildHitSounds(int lx, int rx, int top, int col) {
        HitSoundManager hs = this.hits();
        int ly = top;
        int ry = top;
        this.addRenderableWidget((GuiEventListener)KFWidgets.toggle(lx, ly, col, "Hit sounds enabled", this.config.hitSoundEnabled, v -> {
            this.config.hitSoundEnabled = v;
            this.save();
            this.rebuildWidgets();
        }));
        ly += 22;
        boolean hsOn = this.config.hitSoundEnabled;
        if (hs != null) {
            List<String> opts = hs.options();
            if (!opts.isEmpty() && !opts.contains(this.config.hitSound)) {
                this.config.hitSound = opts.get(0);
                this.save();
            }
            ArrayList<String> shown = new ArrayList<String>();
            for (String id : opts) {
                shown.add(hs.label(id));
            }
            int sel = Math.max(0, opts.indexOf(this.config.hitSound));
            KFDropdown dd = new KFDropdown(lx, ly, col, "Sound", shown, sel, this, i -> {
                this.config.hitSound = (String)opts.get(i);
                this.save();
            });
            dd.active = hsOn;
            this.addRenderableWidget((GuiEventListener)dd);
            ly += 22;
        }
        Button critOnly = KFWidgets.toggle(lx, ly, col, "Only on crits", this.config.hitSoundCritOnly, v -> {
            this.config.hitSoundCritOnly = v;
            this.save();
        });
        critOnly.active = hsOn;
        this.addRenderableWidget((GuiEventListener)critOnly);
        Button ovHit = KFWidgets.toggle(lx, ly += 22, col, "Override vanilla hit sound", this.config.hitSoundOverrideHit, v -> {
            this.config.hitSoundOverrideHit = v;
            this.save();
        });
        ovHit.active = hsOn;
        this.addRenderableWidget((GuiEventListener)ovHit);
        Button ovCrit = KFWidgets.toggle(lx, ly += 22, col, "Override vanilla crit sound", this.config.hitSoundOverrideCrit, v -> {
            this.config.hitSoundOverrideCrit = v;
            this.save();
        });
        ovCrit.active = hsOn;
        this.addRenderableWidget((GuiEventListener)ovCrit);
        ly += 22;
        AbstractSliderButton vol = KFWidgets.slider(rx, ry, col, "Volume", 0.0, 1.0, this.config.hitSoundVolume, false, v -> {
            this.config.hitSoundVolume = v;
            this.save();
        });
        vol.active = hsOn;
        this.addRenderableWidget((GuiEventListener)vol);
        AbstractSliderButton pitch = KFWidgets.slider(rx, ry += 22, col, "Pitch", 0.5, 2.0, this.config.hitSoundPitch, false, v -> {
            this.config.hitSoundPitch = v;
            this.save();
        });
        pitch.active = hsOn;
        this.addRenderableWidget((GuiEventListener)pitch);
        Button preview = Button.builder((Component)Component.literal((String)"\u25b6 Preview"), b -> {
            if (this.hits() != null) {
                this.hits().preview(this.config);
            }
        }).bounds(rx, ry += 22, col, 20).build();
        preview.active = hsOn;
        this.addRenderableWidget((GuiEventListener)preview);
        int half = (col - 4) / 2;
        this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.literal((String)"\ud83d\udcc2 Add your own"), b -> {
            if (this.hits() != null) {
                this.hits().openFolder();
            }
        }).bounds(rx, ry += 22, half, 20).build());
        this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.literal((String)"\u21bb Reload"), b -> {
            if (this.hits() != null) {
                this.hits().load();
            }
            this.rebuildWidgets();
        }).bounds(rx + half + 4, ry, half, 20).build());
        ry += 22;
    }

    private void buildGeneral(int lx, int rx, int top, int col) {
        int ly = top;
        int ry = top;
        this.addRenderableWidget((GuiEventListener)KFWidgets.toggle(lx, ly, col, "Effects enabled", this.config.enabled, v -> {
            this.config.enabled = v;
            this.onSave.run();
        }));
        this.addRenderableWidget((GuiEventListener)KFWidgets.toggle(lx, ly += 22, col, "Sounds", this.config.playSounds, v -> {
            this.config.playSounds = v;
            this.onSave.run();
        }));
        ly += 22;
        this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.literal((String)"Teleport-kill servers"), b -> this.openTpServers()).bounds(rx, ry, col, 20).build());
        this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.literal((String)(this.confirmReset ? "\u00a7cConfirm restore?" : "Restore defaults")), b -> {
            if (!this.confirmReset) {
                this.confirmReset = true;
                this.rebuildWidgets();
            } else {
                this.config.resetToDefaults();
                this.presets.resetDefaults();
                this.selected = this.config.activePreset;
                this.onSave.run();
                this.confirmReset = false;
                this.rebuildWidgets();
            }
        }).bounds(rx, ry += 22, col, 20).build());
        ry += 22;
    }

    private void exportSetup() {
        Path f;
        String json = KillFXShare.export(this.config, this.presets);
        if (this.minecraft != null) {
            this.minecraft.keyboardHandler.setClipboard(json);
        }
        this.msg("\u00a7b[KillFX] \u00a7aSetup (config + presets) copied to clipboard" + ((f = KillFXClient.config().writeExportFile("killfx-setup", json)) != null ? " \u00a77(+ saved to exports/)" : ""));
    }

    private void importSetup() {
        if (this.minecraft == null) {
            return;
        }
        String json = this.minecraft.keyboardHandler.getClipboard();
        if (KillFXShare.importFrom(json, KillFXClient.config(), this.presets)) {
            this.selected = KillFXClient.config().get().activePreset;
            this.msg("\u00a7b[KillFX] \u00a7aSetup imported from clipboard");
            this.minecraft.gui.setScreen((Screen)new KillFXScreen(this.parent, KillFXClient.config().get(), this.presets, this.onSave));
        } else {
            this.msg("\u00a7b[KillFX] \u00a7cClipboard didn't contain a valid KillFX setup");
        }
    }

    private void msg(String s) {
        if (this.minecraft != null && this.minecraft.player != null) {
            this.minecraft.player.displayClientMessage((Component)Component.literal((String)s), false);
        }
    }

    private void buildPresets(int lx, int rx, int top, int col) {
        int ly = top;
        int ry = top;
        int full = rx + col - lx;
        if (this.renaming) {
            EditBox box = new EditBox(this.font, lx, ly, full, 20, (Component)Component.literal((String)"name"));
            box.setValue(this.renameText.isEmpty() ? this.selected : this.renameText);
            box.setResponder(s -> {
                this.renameText = s;
            });
            this.addRenderableWidget((GuiEventListener)box);
            this.setInitialFocus((GuiEventListener)box);
            int half = (full - 4) / 2;
            this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.literal((String)"\u00a7aRename"), b -> this.applyRename()).bounds(lx, ly += 26, half, 20).build());
            this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.literal((String)"Cancel"), b -> {
                this.renaming = false;
                this.renameText = "";
                this.rebuildWidgets();
            }).bounds(lx + half + 4, ly, half, 20).build());
            return;
        }
        this.addPresetDropdown(lx, ly, col);
        boolean isActive = this.selected.equals(this.config.activePreset);
        this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.literal((String)(isActive ? "\u00a77\u2713 Applied" : "\u00a7a\u2714 Apply preset")), b -> {
            this.config.activePreset = this.selected;
            this.onSave.run();
            this.rebuildWidgets();
        }).bounds(lx, ly += 22, col, 20).build());
        this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.literal((String)"\u270e Customize preset"), b -> this.openCustomize()).bounds(lx, ly += 22, col, 20).build());
        ly += 22;
        Preset p = this.presets.get(this.selected);
        if (p != null) {
            ArrayList<String> sources = new ArrayList<String>();
            for (KillSource k : KillSource.values()) {
                sources.add(KillFXScreen.pretty(k.name()));
            }
            this.addRenderableWidget((GuiEventListener)new KFDropdown(lx, ly, col, "Fires on", sources, p.trigger.killSource.ordinal(), this, i -> {
                p.trigger.killSource = KillSource.values()[i];
                this.savePreset(p);
            }));
            ly += 22;
            ArrayList<String> filters = new ArrayList<String>();
            for (EntityFilter f : EntityFilter.values()) {
                filters.add(KillFXScreen.pretty(f.name()));
            }
            this.addRenderableWidget((GuiEventListener)new KFDropdown(lx, ly, col, "Victim", filters, p.trigger.entityFilter.ordinal(), this, i -> {
                p.trigger.entityFilter = EntityFilter.values()[i];
                this.savePreset(p);
            }));
            ly += 22;
        }
        this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.literal((String)"New"), b -> this.newPreset()).bounds(rx, ry, col, 20).build());
        this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.literal((String)"Duplicate"), b -> this.dupPreset()).bounds(rx, ry += 22, col, 20).build());
        this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.literal((String)"Rename"), b -> {
            this.renaming = true;
            this.renameText = this.selected;
            this.rebuildWidgets();
        }).bounds(rx, ry += 22, col, 20).build());
        boolean canDelete = this.presets.names().size() > 1;
        Button del = Button.builder((Component)Component.literal((String)"\u00a7cDelete"), b -> this.delPreset()).bounds(rx, ry += 22, col, 20).build();
        del.active = canDelete;
        this.addRenderableWidget((GuiEventListener)del);
        int sy = Math.max(ly, ry += 22) + 6;
        int half = (full - 4) / 2;
        this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.literal((String)"\u2b06 Export setup"), b -> this.exportSetup()).bounds(lx, sy, half, 20).build());
        this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.literal((String)"\u2b07 Import setup"), b -> this.importSetup()).bounds(lx + half + 4, sy, half, 20).build());
    }

    private void buildCrit(int lx, int rx, int top, int col) {
        String[] sub = new String[]{"Setup", "Appearance", "Motion", "Texture"};
        int full = rx + col - lx;
        int sw = (full - 9) / 4;
        for (int i = 0; i < 4; ++i) {
            int fi = i;
            boolean act = this.critSub == i;
            this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.literal((String)((act ? "\u00a7f\u00a7l" : "\u00a77") + sub[i])), b -> {
                this.critSub = fi;
                this.rebuildWidgets();
            }).bounds(lx + i * (sw + 3), top, sw, 18).build());
        }
        int cy = top + 26;
        switch (this.critSub) {
            case 1: {
                this.critAppearance(lx, rx, cy, col);
                break;
            }
            case 2: {
                this.critMotion(lx, rx, cy, col);
                break;
            }
            case 3: {
                this.critTexture(cy, col);
                break;
            }
            default: {
                this.critSetup(lx, rx, cy, col);
            }
        }
    }

    private void critSetup(int lx, int rx, int top, int col) {
        int ly = top;
        int ry = top;
        this.addRenderableWidget((GuiEventListener)KFWidgets.toggle(lx, ly, col, "Custom crit", this.config.critEnabled, v -> {
            this.config.critEnabled = v;
            this.save();
        }));
        this.addRenderableWidget((GuiEventListener)KFWidgets.toggle(lx, ly += 22, col, "Use vanilla (override)", this.config.critUseVanilla, v -> {
            this.config.critUseVanilla = v;
            this.save();
        }));
        this.addRenderableWidget((GuiEventListener)KFWidgets.toggle(lx, ly += 22, col, "Replace crit hits", this.config.critReplaceCrit, v -> {
            this.config.critReplaceCrit = v;
            this.save();
        }));
        this.addRenderableWidget((GuiEventListener)KFWidgets.toggle(lx, ly += 22, col, "Replace sweep attacks", this.config.critReplaceSweep, v -> {
            this.config.critReplaceSweep = v;
            this.save();
        }));
        this.addRenderableWidget((GuiEventListener)KFWidgets.toggle(lx, ly += 22, col, "Replace enchant hits", this.config.critReplaceEnchanted, v -> {
            this.config.critReplaceEnchanted = v;
            this.save();
        }));
        ly += 22;
        ArrayList<String> events = new ArrayList<String>();
        for (CritEvent e : CritEvent.values()) {
            events.add(KillFXScreen.prettyEvent(e));
        }
        this.addRenderableWidget((GuiEventListener)new KFDropdown(rx, ry, col, "When", events, CritEvent.from(this.config.critEvent).ordinal(), this, i -> {
            this.config.critEvent = CritEvent.values()[i].name();
            this.save();
        }));
        this.addTexturePicker(rx, ry += 22, col);
        this.addRenderableWidget((GuiEventListener)KFWidgets.slider(rx, ry += 22, col, "Size", 0.1, 10.0, this.config.critSize, false, v -> {
            this.config.critSize = v;
            this.save();
        }));
        this.addRenderableWidget((GuiEventListener)KFWidgets.slider(rx, ry += 22, col, "Opacity", 0.0, 1.0, this.config.critOpacity, false, v -> {
            this.config.critOpacity = v;
            this.save();
        }));
        ry += 22;
    }

    private void critAppearance(int lx, int rx, int top, int col) {
        int ly = top;
        int ry = top;
        this.addRenderableWidget((GuiEventListener)KFWidgets.slider(lx, ly, col, "Lifetime (s)", 0.1, 5.0, this.config.critLifetime, false, v -> {
            this.config.critLifetime = v;
            this.save();
        }));
        this.addRenderableWidget((GuiEventListener)KFWidgets.slider(lx, ly += 22, col, "Count", 1.0, 10.0, this.config.critCount, true, v -> {
            this.config.critCount = (int)v;
            this.save();
        }));
        this.addRenderableWidget((GuiEventListener)KFWidgets.slider(lx, ly += 22, col, "Rotation speed", 0.0, 720.0, this.config.critRotationSpeed, true, v -> {
            this.config.critRotationSpeed = v;
            this.save();
        }));
        this.addRenderableWidget((GuiEventListener)KFWidgets.toggle(lx, ly += 22, col, "Random rotation", this.config.critRandomRotation, v -> {
            this.config.critRandomRotation = v;
            this.save();
        }));
        this.addRenderableWidget((GuiEventListener)KFWidgets.toggle(lx, ly += 22, col, "Glow", this.config.critGlow, v -> {
            this.config.critGlow = v;
            this.save();
        }));
        ly += 22;
        this.addRenderableWidget((GuiEventListener)new KFDropdown(rx, ry, col, "Colour", COLOR_NAMES, KillFXScreen.colourIndex(this.config.critColor), this, i -> {
            this.config.critColor = COLORS.get(COLOR_NAMES.get(i));
            this.save();
            this.rebuildWidgets();
        }));
        this.addRenderableWidget((GuiEventListener)KFWidgets.slider(rx, ry += 22, col, "Red", 0.0, 255.0, this.config.critColor >> 16 & 0xFF, true, v -> {
            this.config.critColor = this.config.critColor & 0xFFFF | (int)v << 16;
            this.save();
        }));
        this.addRenderableWidget((GuiEventListener)KFWidgets.slider(rx, ry += 22, col, "Green", 0.0, 255.0, this.config.critColor >> 8 & 0xFF, true, v -> {
            this.config.critColor = this.config.critColor & 0xFF00FF | (int)v << 8;
            this.save();
        }));
        this.addRenderableWidget((GuiEventListener)KFWidgets.slider(rx, ry += 22, col, "Blue", 0.0, 255.0, this.config.critColor & 0xFF, true, v -> {
            this.config.critColor = this.config.critColor & 0xFFFF00 | (int)v;
            this.save();
        }));
        this.addRenderableWidget((GuiEventListener)KFWidgets.toggle(rx, ry += 22, col, "Rainbow", this.config.critRainbow, v -> {
            this.config.critRainbow = v;
            this.save();
        }));
        this.addRenderableWidget((GuiEventListener)KFWidgets.toggle(rx, ry += 22, col, "Additive blend", this.config.critAdditive, v -> {
            this.config.critAdditive = v;
            this.save();
        }));
        this.addRenderableWidget((GuiEventListener)KFWidgets.toggle(rx, ry += 22, col, "Trails", this.config.critTrails, v -> {
            this.config.critTrails = v;
            this.save();
        }));
        ry += 22;
    }

    private void critMotion(int lx, int rx, int top, int col) {
        int ly = top;
        int ry = top;
        this.addRenderableWidget((GuiEventListener)KFWidgets.slider(lx, ly, col, "Velocity multiplier", 0.0, 3.0, this.config.critVelocityMult, false, v -> {
            this.config.critVelocityMult = v;
            this.save();
        }));
        this.addRenderableWidget((GuiEventListener)KFWidgets.slider(lx, ly += 22, col, "Gravity multiplier", 0.0, 2.0, this.config.critGravityMult, false, v -> {
            this.config.critGravityMult = v;
            this.save();
        }));
        this.addRenderableWidget((GuiEventListener)KFWidgets.slider(lx, ly += 22, col, "Spread", 0.0, 1.0, this.config.critSpread, false, v -> {
            this.config.critSpread = v;
            this.save();
        }));
        ly += 22;
        this.addRenderableWidget((GuiEventListener)KFWidgets.slider(rx, ry, col, "Upward velocity", 0.0, 0.5, this.config.critUpwardVelocity, false, v -> {
            this.config.critUpwardVelocity = v;
            this.save();
        }));
        this.addRenderableWidget((GuiEventListener)KFWidgets.slider(rx, ry += 22, col, "Fade-out speed", 0.2, 4.0, this.config.critFadeSpeed, false, v -> {
            this.config.critFadeSpeed = v;
            this.save();
        }));
        ry += 22;
    }

    private void critTexture(int top, int col) {
        int mid = this.width / 2 - col / 2;
        int ly = top;
        this.addTexturePicker(mid, ly + 36, col);
        this.addRenderableWidget((GuiEventListener)KFWidgets.toggle(mid, ly += 58, col, "Random PNG each hit", this.config.critRandomTexture, v -> {
            this.config.critRandomTexture = v;
            CritReplacer.invalidate();
            this.save();
        }));
        int half = (col - 4) / 2;
        this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.literal((String)"\u21bb Reload texture"), b -> {
            if (this.textures() != null) {
                this.textures().reload(this.config.critTexture);
            }
            CritReplacer.invalidate();
            this.rebuildWidgets();
        }).bounds(mid, ly += 26, half, 20).build());
        this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.literal((String)"\ud83d\udcc2 Open folder"), b -> this.openFolder()).bounds(mid + half + 4, ly, half, 20).build());
    }

    private void addTexturePicker(int x, int y, int col) {
        String current;
        List<String> tex;
        List<String> list = tex = this.textures() == null ? List.of() : this.textures().list();
        if (tex.isEmpty()) {
            Button none = Button.builder((Component)Component.literal((String)"\u00a77Drop a PNG in the folder"), b -> {}).bounds(x, y, col, 20).build();
            none.active = false;
            this.addRenderableWidget((GuiEventListener)none);
            return;
        }
        String string = current = tex.contains(this.config.critTexture) ? this.config.critTexture : tex.get(0);
        if (!current.equals(this.config.critTexture)) {
            this.config.critTexture = current;
            CritReplacer.invalidate();
            this.save();
        }
        ArrayList<String> shown = new ArrayList<String>();
        for (String t : tex) {
            shown.add(KillFXScreen.shorten(t));
        }
        this.addRenderableWidget((GuiEventListener)new KFDropdown(x, y, col, "Texture", shown, tex.indexOf(current), this, i -> {
            this.config.critTexture = (String)tex.get(i);
            CritReplacer.invalidate();
            this.save();
            this.rebuildWidgets();
        }));
    }

    private void matchVanilla() {
        String name = this.textures() != null ? this.textures().installBundledVanilla() : null;
        this.config.applyVanillaCritStyle();
        if (name != null) {
            this.config.critTexture = name;
        }
        CritReplacer.invalidate();
        this.save();
        this.rebuildWidgets();
    }

    private void openFolder() {
        block3: {
            if (this.textures() == null) {
                return;
            }
            Path dir = this.textures().directory();
            try {
                Files.createDirectories(dir, new FileAttribute[0]);
                PlatformCompat.openFolder(dir);
            }
            catch (Throwable t) {
                if (this.minecraft == null || this.minecraft.player == null) break block3;
                this.minecraft.player.displayClientMessage((Component)Component.literal((String)("\u00a7b[KillFX] \u00a77Crit folder: \u00a7f" + String.valueOf(dir))), false);
            }
        }
    }

    private void addPresetDropdown(int x, int y, int w) {
        ArrayList<String> names = new ArrayList<String>(this.presets.names());
        if (names.isEmpty()) {
            return;
        }
        int sel = Math.max(0, names.indexOf(this.selected));
        this.addRenderableWidget((GuiEventListener)new KFDropdown(x, y, w, "Preset", names, sel, this, i -> {
            this.selected = (String)names.get(i);
            this.rebuildWidgets();
        }));
    }

    private void openCustomize() {
        Preset p = this.presets.get(this.selected);
        if (p != null && this.minecraft != null) {
            this.minecraft.gui.setScreen((Screen)new PresetEffectsScreen(this, p, this.presets, this.onSave));
        }
    }

    private void openTpServers() {
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen((Screen)new TpServersScreen(this, this.config, this.onSave));
        }
    }

    private void applyRename() {
        String nn = this.presets.rename(this.selected, this.renameText);
        if (nn != null) {
            if (this.config.activePreset.equals(this.selected)) {
                this.config.activePreset = nn;
            }
            this.selected = nn;
            this.onSave.run();
        }
        this.renaming = false;
        this.renameText = "";
        this.rebuildWidgets();
    }

    private void newPreset() {
        Preset p = new Preset();
        p.name = this.unique("Custom");
        p.effects.add(new EffectConfig());
        this.presets.save(p);
        this.selected = p.name;
        this.onSave.run();
        this.rebuildWidgets();
    }

    private void dupPreset() {
        Preset c = this.presets.duplicate(this.selected, this.unique(this.selected + " copy"));
        if (c != null) {
            this.selected = c.name;
            this.onSave.run();
            this.rebuildWidgets();
        }
    }

    private void delPreset() {
        if (this.presets.names().size() <= 1) {
            return;
        }
        String del = this.selected;
        this.selected = this.nextPreset(del);
        this.presets.delete(del);
        if (this.config.activePreset.equals(del)) {
            this.config.activePreset = this.selected;
        }
        this.onSave.run();
        this.rebuildWidgets();
    }

    private String unique(String base) {
        Object name = base;
        int n = 1;
        while (this.presets.names().contains(name)) {
            name = base + " " + ++n;
        }
        return name;
    }

    private String nextPreset(String current) {
        List<String> names = List.copyOf(this.presets.names());
        if (names.isEmpty()) {
            return current;
        }
        int i = names.indexOf(current);
        return names.get((i + 1) % names.size());
    }

    private void savePreset(Preset p) {
        this.presets.save(p);
        this.onSave.run();
    }

    private void save() {
        this.onSave.run();
    }

    private static String pretty(String enumName) {
        String s = enumName.toLowerCase().replace('_', ' ');
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private static String prettyEvent(CritEvent e) {
        return switch (e) {
            default -> throw new MatchException(null, null);
            case CritEvent.ANY_HIT -> "Any hit";
            case CritEvent.PLAYER_HIT -> "Player hit";
            case CritEvent.MOB_HIT -> "Mob hit";
            case CritEvent.PLAYER_KILL -> "Player kill";
            case CritEvent.MOB_KILL -> "Mob kill";
        };
    }

    static String shorten(String name) {
        String n = name.toLowerCase().endsWith(".png") ? name.substring(0, name.length() - 4) : name;
        return n.length() > 20 ? n.substring(0, 19) + "\u2026" : n;
    }

    private static int colourIndex(int rgb) {
        int v = rgb & 0xFFFFFF;
        for (int i = 0; i < COLOR_NAMES.size(); ++i) {
            if (COLORS.get(COLOR_NAMES.get(i)) != v) continue;
            return i;
        }
        return 0;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        if (this.activeTab == 1 && !this.renaming) {
            String line = "\u00a77Active: \u00a7a" + this.config.activePreset + (String)(this.selected.equals(this.config.activePreset) ? "" : "  \u00a77\u2022  Editing: \u00a7f" + this.selected);
            g.centeredText(this.font, (Component)Component.literal((String)line), this.width / 2, this.contentTop() - 12, 0xFFFFFF);
        } else if (this.activeTab == 2 && this.critSub == 3) {
            int[] d;
            int cx = this.width / 2;
            String name = this.config.critTexture == null || this.config.critTexture.isEmpty() ? "\u00a78(none)" : this.config.critTexture;
            Object res = "\u00a78unknown";
            if (this.textures() != null && (d = this.textures().dimensions(this.config.critTexture)) != null) {
                res = d[0] + " \u00d7 " + d[1] + " px";
            }
            int iy = this.contentTop() + 26;
            g.centeredText(this.font, (Component)Component.literal((String)("\u00a77Loaded: \u00a7f" + name)), cx, iy, 0xFFFFFF);
            g.centeredText(this.font, (Component)Component.literal((String)("\u00a77Resolution: \u00a7f" + (String)res)), cx, iy + 11, 0xAAAAAA);
        }
    }

    public void onClose() {
        this.onSave.run();
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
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

