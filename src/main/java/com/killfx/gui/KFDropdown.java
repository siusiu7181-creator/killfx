package com.killfx.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

import com.killfx.gui.WidgetClickAdapter;
import java.util.List;
import java.util.function.IntConsumer;

public final class KFDropdown
extends WidgetClickAdapter {
    private static final int ROW = 13;
    private static final int MAX_VISIBLE = 9;
    private final String label;
    private final List<String> options;
    private final IntConsumer onSelect;
    private final Host host;
    private int selected;
    private boolean open;
    private int scroll;

    public KFDropdown(int x, int y, int w, String label, List<String> options, int selected, Host host, IntConsumer onSelect) {
        super(x, y, w, 20, (Component)Component.literal((String)label));
        this.label = label;
        this.options = options;
        this.selected = options.isEmpty() ? 0 : Math.max(0, Math.min(selected, options.size() - 1));
        this.host = host;
        this.onSelect = onSelect;
    }

    private static Font font() {
        return Minecraft.getInstance().font;
    }

    protected void extractWidgetRenderState(GuiGraphicsExtractor g) {
        Minecraft client = Minecraft.getInstance();
        int mx = (int)client.mouseHandler.getScaledXPos(client.getWindow());
        int my = (int)client.mouseHandler.getScaledYPos(client.getWindow());
        boolean hov = this.isHovered();
        g.fill(this.getX(), this.getY(), this.getX() + this.width, this.getY() + this.height, -16777216);
        g.fill(this.getX() + 1, this.getY() + 1, this.getX() + this.width - 1, this.getY() + this.height - 1, this.active ? (hov || this.open ? -11119004 : -12434868) : -13882317);
        Font f = KFDropdown.font();
        String val = this.options.isEmpty() ? "\u2014" : this.options.get(this.selected);
        g.text(f, (Component)Component.literal((String)("\u00a77" + this.label + ": \u00a7f" + val)), this.getX() + 6, this.getY() + (this.height - 8) / 2, -1, false);
        g.text(f, this.open ? "\u00a7e\u25b2" : "\u00a77\u25bc", this.getX() + this.width - 12, this.getY() + (this.height - 8) / 2, -1, false);
    }

    public void renderOverlay(GuiGraphicsExtractor g, int mx, int my) {
        int i;
        if (!this.open || this.options.isEmpty()) {
            return;
        }
        Font f = KFDropdown.font();
        int n = Math.min(this.options.size(), 9);
        int lx = this.getX();
        int ly = this.getY() + this.height;
        int lw = this.width;
        int lh = n * 13 + 2;
        g.fill(lx, ly, lx + lw, ly + lh, -16777216);
        g.fill(lx + 1, ly + 1, lx + lw - 1, ly + lh - 1, -233104604);
        for (int row = 0; row < n && (i = this.scroll + row) < this.options.size(); ++row) {
            boolean hov;
            int ry = ly + 1 + row * 13;
            boolean bl = hov = mx >= lx && mx < lx + lw && my >= ry && my < ry + 13;
            if (i == this.selected) {
                g.fill(lx + 1, ry, lx + lw - 1, ry + 13, -2142269449);
            } else if (hov) {
                g.fill(lx + 1, ry, lx + lw - 1, ry + 13, 0x33FFFFFF);
            }
            g.text(f, KFDropdown.trim(this.options.get(i), lw - 12), lx + 5, ry + 3, -1, false);
        }
        if (this.options.size() > 9) {
            int barX = lx + lw - 3;
            int trackH = lh - 2;
            int barH = Math.max(8, trackH * n / this.options.size());
            int barY = ly + 1 + (trackH - barH) * this.scroll / Math.max(1, this.options.size() - n);
            g.fill(barX, ly + 1, barX + 2, ly + lh - 1, 0x40FFFFFF);
            g.fill(barX, barY, barX + 2, barY + barH, -1056964609);
        }
    }

    private static String trim(String s, int maxPx) {
        Font f = KFDropdown.font();
        if (f.width(s) <= maxPx) {
            return s;
        }
        while (s.length() > 1 && f.width(s + "\u2026") > maxPx) {
            s = s.substring(0, s.length() - 1);
        }
        return s + "\u2026";
    }

    @Override
    protected boolean onClick(double mx, double my, int button) {
        if (this.active && this.visible && this.isMouseOver(mx, my)) {
            this.host.onDropdownButton(this);
            Minecraft.getInstance().getSoundManager().play((SoundInstance)SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK));
            return true;
        }
        return false;
    }

    public void selectAt(double mx, double my) {
        int idx;
        if (!this.open) {
            return;
        }
        int n = Math.min(this.options.size(), 9);
        int lx = this.getX();
        int ly = this.getY() + this.height;
        int lw = this.width;
        int lh = n * 13 + 2;
        if (mx >= (double)lx && mx < (double)(lx + lw) && my >= (double)ly && my < (double)(ly + lh) && (idx = this.scroll + (int)((my - (double)ly - 1.0) / 13.0)) >= 0 && idx < this.options.size()) {
            this.selected = idx;
            this.onSelect.accept(idx);
        }
    }

    public boolean handleScroll(double amount) {
        if (!this.open || this.options.size() <= 9) {
            return false;
        }
        this.scroll = Math.max(0, Math.min(this.scroll - (int)Math.signum(amount), this.options.size() - 9));
        return true;
    }

    public boolean isOpen() {
        return this.open;
    }

    public void setOpen(boolean o) {
        this.open = o;
    }

    protected void updateWidgetNarration(NarrationElementOutput out) {
        this.defaultButtonNarrationText(out);
    }

    public static interface Host {
        public void onDropdownButton(KFDropdown var1);
    }
}

