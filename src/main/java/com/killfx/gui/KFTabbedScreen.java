package com.killfx.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.network.chat.Component;

import com.killfx.gui.KFDropdown;
import com.killfx.gui.ScreenClickAdapter;
import net.fabricmc.loader.api.FabricLoader;

abstract class KFTabbedScreen
extends ScreenClickAdapter
implements KFDropdown.Host {
    private static final String VERSION = FabricLoader.getInstance().getModContainer("killfx").map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("?");
    protected int activeTab = 0;
    private KFDropdown openDropdown;

    protected KFTabbedScreen(Component title) {
        super(title);
    }

    protected abstract String[] tabs();

    protected abstract void buildTab(int var1, int var2, int var3, int var4, int var5);

    protected int tabBarY() {
        return Math.max(28, this.height / 14);
    }

    protected int contentTop() {
        return this.tabBarY() + 30;
    }

    protected void init() {
        this.openDropdown = null;
        String[] t = this.tabs();
        if (this.activeTab < 0 || this.activeTab >= t.length) {
            this.activeTab = 0;
        }
        int total = Math.min(this.width - 16, t.length * 120);
        int tw = total / t.length;
        int startX = (this.width - total) / 2;
        for (int i = 0; i < t.length; ++i) {
            int fi = i;
            boolean act = i == this.activeTab;
            Button b = Button.builder((Component)Component.literal((String)((act ? "\u00a7f\u00a7l" : "\u00a77") + t[i])), btn -> {
                this.activeTab = fi;
                this.rebuildWidgets();
            }).bounds(startX + i * tw, this.tabBarY(), tw - 3, 20).build();
            this.addRenderableWidget(b);
        }
        int cx = this.width / 2;
        int colW = 168;
        int gap = 12;
        int lx = cx - colW - gap / 2;
        int rx = cx + gap / 2;
        this.buildTab(this.activeTab, lx, rx, this.contentTop(), colW);
    }

    protected int contentColWidth() {
        return 168;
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
        return super.mouseScrolled(mx, my, sx, sy);
    }

    public void extractRenderState(GuiGraphicsExtractor g) {
        int mx = (int)this.minecraft.mouseHandler.getScaledXPos(this.minecraft.getWindow());
        int my = (int)this.minecraft.mouseHandler.getScaledYPos(this.minecraft.getWindow());
        float delta = 0.0f;
        super.extractRenderState(g);
        g.centeredText(this.font, this.title, this.width / 2, this.tabBarY() - 14, 0xFFFFFF);
        String ver = "v" + VERSION;
        g.text(this.font, ver, this.width - this.font.width(ver) - 4, 4, -9449617);
        if (this.openDropdown != null) {
            this.raiseOverlay(g);
            this.openDropdown.renderOverlay(g, mx, my);
            this.lowerOverlay(g);
        }
    }
}

