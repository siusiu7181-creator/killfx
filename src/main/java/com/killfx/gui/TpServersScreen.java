package com.killfx.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import com.killfx.config.KillFXConfig;
import com.killfx.gui.KFListScreen;
import java.util.ArrayList;
import java.util.List;

public class TpServersScreen
extends KFListScreen {
    private final Screen parent;
    private final KillFXConfig config;
    private final Runnable onSave;
    private String pending = "";

    public TpServersScreen(Screen parent, KillFXConfig config, Runnable onSave) {
        super((Component)Component.literal((String)"Teleport-kill servers"));
        this.parent = parent;
        this.config = config;
        this.onSave = onSave;
    }

    @Override
    protected int listTop() {
        return 58;
    }

    @Override
    protected void buildRows() {
        if (this.config.tpKillServers == null) {
            this.config.tpKillServers = new ArrayList<String>();
        }
        for (String domain : new ArrayList<String>(this.config.tpKillServers)) {
            this.add((x, y, w) -> {
                Button label = Button.builder((Component)Component.literal((String)("\u00a7f" + domain)), b -> {}).bounds(x, y, w - 88, 20).build();
                label.active = false;
                Button rem = Button.builder((Component)Component.literal((String)"Remove"), b -> {
                    this.config.tpKillServers.remove(domain);
                    this.save();
                    this.rebuildWidgets();
                }).bounds(x + w - 84, y, 84, 20).build();
                return List.of(label, rem);
            });
        }
        if (this.config.tpKillServers.isEmpty()) {
            this.button("\u00a77(none \u2014 auto-detect only)", () -> {});
        }
        this.add((x, y, w) -> {
            EditBox box = new EditBox(this.font, x, y, w - 88, 20, (Component)Component.literal((String)"domain"));
            box.setHint((Component)Component.literal((String)"e.g. stray.gg"));
            box.setValue(this.pending);
            box.setResponder(s -> {
                this.pending = s;
            });
            Button addBtn = Button.builder((Component)Component.literal((String)"\u00a7a+ Add"), b -> this.addPending()).bounds(x + w - 84, y, 84, 20).build();
            return List.of(box, addBtn);
        });
    }

    private void addPending() {
        String v;
        String string = v = this.pending == null ? "" : this.pending.trim().toLowerCase();
        if (!v.isEmpty() && !this.config.tpKillServers.contains(v)) {
            this.config.tpKillServers.add(v);
            this.save();
        }
        this.pending = "";
        this.rebuildWidgets();
    }

    @Override
    protected void buildFooter() {
        int cx = this.width / 2;
        this.addRenderableWidget(Button.builder((Component)Component.literal((String)"Back"), b -> this.onClose()).bounds(cx - 50, this.height - 28, 100, 20).build());
    }

    private void save() {
        if (this.onSave != null) {
            this.onSave.run();
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        int mouseX = (int)this.minecraft.mouseHandler.getScaledXPos(this.minecraft.getWindow());
        int mouseY = (int)this.minecraft.mouseHandler.getScaledYPos(this.minecraft.getWindow());
        float delta = 0.0f;
        super.extractRenderState(g);
        g.centeredText(this.font, (Component)Component.literal((String)"\u00a77Bypass auto-applies on these domains (and auto-detects elsewhere)."), this.width / 2, 36, 0xAAAAAA);
    }

    public void onClose() {
        this.save();
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
    }
}

