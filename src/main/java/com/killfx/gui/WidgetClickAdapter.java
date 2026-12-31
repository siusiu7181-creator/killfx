package com.killfx.gui;
import net.minecraft.client.input.MouseButtonEvent;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;


abstract class WidgetClickAdapter
extends AbstractWidget {
    protected WidgetClickAdapter(int x, int y, int w, int h, Component msg) {
        super(x, y, w, h, msg);
    }

    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        return this.onClick(event.x(), event.y(), event.button());
    }

    protected abstract boolean onClick(double var1, double var3, int var5);
}

