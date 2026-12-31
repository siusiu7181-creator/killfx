package com.killfx.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.network.chat.Component;

import com.killfx.gui.KFDropdown;
import com.killfx.gui.KFWidgets;
import com.killfx.gui.ScreenClickAdapter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.IntConsumer;

abstract class KFListScreen
extends ScreenClickAdapter
implements KFDropdown.Host {
    private final List<RowFactory> rows = new ArrayList<RowFactory>();
    private KFDropdown openDropdown;
    protected int scroll = 0;
    protected int rowX;
    protected int rowW;

    protected KFListScreen(Component title) {
        super(title);
    }

    protected abstract void buildRows();

    protected abstract void buildFooter();

    protected int rowH() {
        return 24;
    }

    protected int listTop() {
        return 46;
    }

    protected int listBottom() {
        return this.height - 40;
    }

    protected int visibleRows() {
        return Math.max(1, (this.listBottom() - this.listTop()) / this.rowH());
    }

    protected void add(RowFactory f) {
        this.rows.add(f);
    }

    protected void slider(String label, double min, double max, double cur, boolean integer, DoubleConsumer set) {
        this.add((x, y, w) -> List.of(KFWidgets.slider(x, y, w, label, min, max, cur, integer, set)));
    }

    protected void toggle(String label, boolean cur, Consumer<Boolean> set) {
        this.add((x, y, w) -> List.of(KFWidgets.toggle(x, y, w, label, cur, set)));
    }

    protected void dropdown(String label, List<String> options, int selected, IntConsumer onSelect) {
        this.add((x, y, w) -> List.of(new KFDropdown(x, y, w, label, options, selected, this, onSelect)));
    }

    protected void button(String label, Runnable onPress) {
        this.add((x, y, w) -> List.of(Button.builder((Component)Component.literal((String)label), b -> onPress.run()).bounds(x, y, w, 20).build()));
    }

    protected void init() {
        this.rows.clear();
        this.openDropdown = null;
        this.rowW = Math.min(this.width - 48, 320);
        this.rowX = (this.width - this.rowW) / 2;
        this.buildRows();
        int vis = this.visibleRows();
        int maxScroll = Math.max(0, this.rows.size() - vis);
        if (this.scroll > maxScroll) {
            this.scroll = maxScroll;
        }
        if (this.scroll < 0) {
            this.scroll = 0;
        }
        for (int i = this.scroll; i < this.rows.size() && i < this.scroll + vis; ++i) {
            int y = this.listTop() + (i - this.scroll) * this.rowH();
            for (AbstractWidget w : this.rows.get(i).create(this.rowX, y, this.rowW)) {
                if (w == null) continue;
                this.addRenderableWidget(w);
            }
        }
        this.buildFooter();
    }

    @Override
    public void onDropdownButton(KFDropdown d) {
        if (this.openDropdown == d) {
            d.setOpen(false);
            this.openDropdown = null;
            return;
        }
        if (this.openDropdown != null) {
            this.openDropdown.setOpen(false);
        }
        d.setOpen(true);
        this.openDropdown = d;
    }

    @Override
    protected boolean handleDropdownClick(double mx, double my) {
        if (this.openDropdown != null) {
            KFDropdown d = this.openDropdown;
            this.openDropdown = null;
            d.selectAt(mx, my);
            d.setOpen(false);
            return true;
        }
        return false;
    }

    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (this.openDropdown != null && this.openDropdown.handleScroll(sy)) {
            return true;
        }
        int vis = this.visibleRows();
        if (this.rowCount() > vis) {
            int before = this.scroll;
            this.scroll = KFListScreen.clamp(this.scroll - (int)Math.signum(sy), 0, this.rowCount() - vis);
            if (this.scroll != before) {
                if (this.openDropdown != null) {
                    this.openDropdown.setOpen(false);
                    this.openDropdown = null;
                }
                this.rebuildWidgets();
                return true;
            }
        }
        return super.mouseScrolled(mx, my, sx, sy);
    }

    private int rowCount() {
        return this.rows.size();
    }

    private static int clamp(int v, int lo, int hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }

    public void extractRenderState(GuiGraphicsExtractor g) {
        int mx = (int)this.minecraft.mouseHandler.getScaledXPos(this.minecraft.getWindow());
        int my = (int)this.minecraft.mouseHandler.getScaledYPos(this.minecraft.getWindow());
        float delta = 0.0f;
        super.extractRenderState(g);
        g.centeredText(this.font, this.title, this.width / 2, 18, 0xFFFFFF);
        int vis = this.visibleRows();
        if (this.rows.size() > vis) {
            int trackX = this.rowX + this.rowW + 6;
            int trackTop = this.listTop();
            int trackH = vis * this.rowH() - 4;
            g.fill(trackX, trackTop, trackX + 3, trackTop + trackH, 0x40FFFFFF);
            int barH = Math.max(12, trackH * vis / this.rows.size());
            int barY = trackTop + (trackH - barH) * this.scroll / Math.max(1, this.rows.size() - vis);
            g.fill(trackX, barY, trackX + 3, barY + barH, -1056964609);
        }
        if (this.openDropdown != null) {
            this.raiseOverlay(g);
            this.openDropdown.renderOverlay(g, mx, my);
            this.lowerOverlay(g);
        }
    }

    static interface RowFactory {
        public List<AbstractWidget> create(int var1, int var2, int var3);
    }
}

