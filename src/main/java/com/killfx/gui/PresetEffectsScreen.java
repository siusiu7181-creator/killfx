package com.killfx.gui;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import com.killfx.client.KillFXClient;
import com.killfx.effect.EffectConfig;
import com.killfx.effect.EffectType;
import com.killfx.gui.EffectEditScreen;
import com.killfx.gui.KFListScreen;
import com.killfx.gui.KFWidgets;
import com.killfx.preset.Preset;
import com.killfx.preset.PresetManager;
import java.util.ArrayList;
import java.util.List;

public class PresetEffectsScreen
extends KFListScreen {
    private final Screen parent;
    private final Preset preset;
    private final PresetManager presets;
    private final Runnable onSave;
    private EffectType addType = EffectType.PARTICLE_BURST;

    public PresetEffectsScreen(Screen parent, Preset preset, PresetManager presets, Runnable onSave) {
        super((Component)Component.literal((String)("Effects \u2014 " + (preset != null ? preset.name : ""))));
        this.parent = parent;
        this.preset = preset;
        this.presets = presets;
        this.onSave = onSave;
    }

    @Override
    protected void buildRows() {
        if (this.preset == null) {
            return;
        }
        List<EffectConfig> fx = this.preset.effects;
        for (EffectConfig ec : fx) {
            this.add((x, y, w) -> {
                int toggleW = w - 176;
                Button tog = KFWidgets.toggle(x, y, toggleW, PresetEffectsScreen.pretty(ec.type.name()), ec.enabled, v -> {
                    ec.enabled = v;
                    this.save();
                });
                Button edit = Button.builder((Component)Component.literal((String)"Edit"), b -> this.editEffect(ec)).bounds(x + toggleW + 4, y, 84, 20).build();
                Button rem = Button.builder((Component)Component.literal((String)"Remove"), b -> {
                    fx.remove(ec);
                    this.save();
                    this.rebuildWidgets();
                }).bounds(x + toggleW + 92, y, w - toggleW - 92, 20).build();
                return List.of(tog, edit, rem);
            });
        }
        if (fx.isEmpty()) {
            this.button("\u00a77(no effects yet \u2014 add one below)", () -> {});
        }
        ArrayList<String> types = new ArrayList<String>();
        for (EffectType t : EffectType.values()) {
            types.add(PresetEffectsScreen.pretty(t.name()));
        }
        this.dropdown("Add type", types, this.addType.ordinal(), i -> {
            this.addType = EffectType.values()[i];
        });
        this.button("\u00a7a+ Add effect", () -> {
            EffectConfig ec = new EffectConfig();
            ec.type = this.addType;
            fx.add(ec);
            this.save();
            this.rebuildWidgets();
        });
    }

    @Override
    protected void buildFooter() {
        int cx = this.width / 2;
        int y = this.height - 28;
        this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.literal((String)"\u25b6 Preview"), b -> {
            this.save();
            KillFXClient.requestPreview();
            if (this.minecraft != null) {
                this.minecraft.gui.setScreen(null);
            }
        }).bounds(cx - 104, y, 100, 20).build());
        this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.literal((String)"Back"), b -> this.onClose()).bounds(cx + 4, y, 100, 20).build());
    }

    private void editEffect(EffectConfig ec) {
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen((Screen)new EffectEditScreen(this, ec, this.preset, this.presets));
        }
    }

    private void save() {
        if (this.preset != null) {
            this.presets.save(this.preset);
        }
        if (this.onSave != null) {
            this.onSave.run();
        }
    }

    private static String pretty(String enumName) {
        String s = enumName.toLowerCase().replace('_', ' ');
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    public void onClose() {
        this.save();
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
    }
}

