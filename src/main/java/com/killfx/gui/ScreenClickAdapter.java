package com.killfx.gui;
import net.minecraft.client.input.MouseButtonEvent;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

import com.killfx.gui.KFScreen;

abstract class ScreenClickAdapter
extends KFScreen {
    protected ScreenClickAdapter(Component title) {
        super(title);
    }

    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        if (this.handleDropdownClick(event.x(), event.y())) {
            return true;
        }
        return super.mouseClicked(event, doubled);
    }

    protected abstract boolean handleDropdownClick(double var1, double var3);

    protected void raiseOverlay(GuiGraphicsExtractor g) {
        g.pose().pushMatrix();
        g.nextStratum();
    }

    protected void lowerOverlay(GuiGraphicsExtractor g) {
        g.pose().popMatrix();
    }
}

