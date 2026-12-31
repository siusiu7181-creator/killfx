package com.killfx.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

import com.killfx.gui.KFScreen;

abstract class ScreenClickAdapter
extends KFScreen {
    protected ScreenClickAdapter(Component title) {
        super(title);
    }

    public boolean mouseClicked(double mx, double my, int button) {
        if (this.handleDropdownClick(mx, my)) {
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    protected abstract boolean handleDropdownClick(double var1, double var3);

    protected void raiseOverlay(GuiGraphicsExtractor g) {
        g.pose().pushPose();
        g.pose().translate(0.0f, 0.0f, 400.0f);
    }

    protected void lowerOverlay(GuiGraphicsExtractor g) {
        g.pose().popPose();
    }
}

