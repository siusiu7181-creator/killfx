package com.killfx.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;


abstract class KFScreen
extends Screen {
    protected KFScreen(Component title) {
        super(title);
    }

    public void renderBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.renderBackground(g, mouseX, mouseY, delta);
        g.fill(0, 0, this.width, this.height, -1274476272);
    }

    protected void section(GuiGraphicsExtractor g, String text, int x, int y) {
        g.text(this.font, (Component)Component.literal((String)("\u00a7l" + text)), x, y, 16769162, false);
    }

    protected void panel(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        g.fill(x - 6, y - 6, x + w + 6, y + h + 6, 0x70000000);
        g.fill(x - 6, y - 6, x + w + 6, y - 5, 0x35FFFFFF);
        g.fill(x - 6, y + h + 5, x + w + 6, y + h + 6, 0x25000000);
    }
}

