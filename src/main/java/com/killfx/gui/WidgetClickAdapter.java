package com.killfx.gui;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;


abstract class WidgetClickAdapter
extends AbstractWidget {
    protected WidgetClickAdapter(int x, int y, int w, int h, Component msg) {
        super(x, y, w, h, msg);
    }

    public boolean mouseClicked(double mx, double my, int button) {
        return this.onClick(mx, my, button);
    }

    protected abstract boolean onClick(double var1, double var3, int var5);
}

