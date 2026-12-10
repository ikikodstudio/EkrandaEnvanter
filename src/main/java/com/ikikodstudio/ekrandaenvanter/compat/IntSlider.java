package com.ikikodstudio.ekrandaenvanter.compat;

import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

/** min–max arasında, {@code step} adımlı tam sayı kaydırıcısı. */
final class IntSlider extends AbstractSliderButton {
    private final int min;
    private final int max;
    private final int step;
    private final IntFunction<Component> label;
    private final IntConsumer onChange;

    IntSlider(int x, int y, int w, int h, int min, int max, int step, int initial,
            IntFunction<Component> label, IntConsumer onChange) {
        super(x, y, w, h, Component.empty(), toFraction(initial, min, max));
        this.min = min;
        this.max = max;
        this.step = step;
        this.label = label;
        this.onChange = onChange;
        updateMessage();
    }

    private static double toFraction(int v, int min, int max) {
        return (Math.max(min, Math.min(max, v)) - min) / (double) (max - min);
    }

    int intValue() {
        int raw = (int) Math.round(min + value * (max - min));
        int snapped = min + Math.round((raw - min) / (float) step) * step;
        return Math.max(min, Math.min(max, snapped));
    }

    @Override
    protected void updateMessage() {
        setMessage(label.apply(intValue()));
    }

    @Override
    protected void applyValue() {
        onChange.accept(intValue());
    }
}
