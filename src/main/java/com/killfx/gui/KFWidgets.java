package com.killfx.gui;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

import com.killfx.gui.Tips;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.Function;

final class KFWidgets {
    private KFWidgets() {
    }

    static AbstractSliderButton slider(int x, int y, int w, String label, double min, double max, double current, boolean integer, DoubleConsumer setter) {
        Slider s = new Slider(x, y, w, label, min, max, current, integer, setter);
        Tips.attach((AbstractWidget)s, label);
        return s;
    }

    static <T> Button cycle(int x, int y, int w, String label, List<T> options, T current, Function<T, String> name, Consumer<T> setter) {
        int start = Math.max(0, options.indexOf(current));
        int[] idx = new int[]{start};
        Button b = Button.builder((Component)Component.literal((String)(label + ": " + name.apply(options.get(idx[0])))), btn -> {
            idx[0] = (idx[0] + 1) % options.size();
            Object v = options.get(idx[0]);
            setter.accept(v);
            btn.setMessage((Component)Component.literal((String)(label + ": " + (String)name.apply(v))));
        }).bounds(x, y, w, 20).build();
        Tips.attach((AbstractWidget)b, label);
        return b;
    }

    static Button toggle(int x, int y, int w, String label, boolean current, Consumer<Boolean> setter) {
        boolean[] v = new boolean[]{current};
        Button b = Button.builder((Component)Component.literal((String)(label + ": " + (v[0] ? "ON" : "OFF"))), btn -> {
            v[0] = !v[0];
            setter.accept(v[0]);
            btn.setMessage((Component)Component.literal((String)(label + ": " + (v[0] ? "ON" : "OFF"))));
        }).bounds(x, y, w, 20).build();
        Tips.attach((AbstractWidget)b, label);
        return b;
    }

    private static double clamp01(double v) {
        return v < 0.0 ? 0.0 : (v > 1.0 ? 1.0 : v);
    }

    private static final class Slider
    extends AbstractSliderButton {
        private final double min;
        private final double max;
        private final boolean integer;
        private final String label;
        private final DoubleConsumer setter;

        Slider(int x, int y, int w, String label, double min, double max, double current, boolean integer, DoubleConsumer setter) {
            super(x, y, w, 20, (Component)Component.literal((String)label), KFWidgets.clamp01((current - min) / (max - min)));
            this.min = min;
            this.max = max;
            this.integer = integer;
            this.label = label;
            this.setter = setter;
            this.updateMessage();
        }

        private double real() {
            double v = this.min + this.value * (this.max - this.min);
            return this.integer ? (double)Math.round(v) : (double)Math.round(v * 100.0) / 100.0;
        }

        protected void updateMessage() {
            if (this.label == null) {
                return;
            }
            double r = this.real();
            this.setMessage((Component)Component.literal((String)(this.label + ": " + (this.integer ? String.valueOf((int)r) : String.valueOf(r)))));
        }

        protected void applyValue() {
            if (this.setter != null) {
                this.setter.accept(this.real());
            }
        }
    }
}

