package com.ikikodstudio.ekrandaenvanter.compat;

import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

/** Ekranlarda kullanılan düğmeler. Oluşturma biçimleri sürümden sürüme değişebildiği için burada toplanır. */
public final class Widgets {
    private Widgets() {}

    public static AbstractWidget button(Component label, Component tooltip, int x, int y, int w, int h, Runnable onPress) {
        Button.Builder b = Button.builder(label, button -> onPress.run()).bounds(x, y, w, h);
        if (tooltip != null) b.tooltip(Tooltip.create(tooltip));
        return b.build();
    }

    /** "Ad: Açık/Kapalı" düğmesi (oyunun kendi Açık/Kapalı çevirisiyle). */
    public static AbstractWidget toggle(Component label, boolean initial, int x, int y, int w, int h, Consumer<Boolean> onChange) {
        return CycleButton.onOffBuilder(initial).create(x, y, w, h, label, (button, value) -> onChange.accept(value));
    }

    /** Tam sayı kaydırıcısı; {@code label} değeri ekranda gösterilecek yazıya çevirir. */
    public static AbstractWidget slider(int x, int y, int w, int h, int min, int max, int step, int initial,
            IntFunction<Component> label, IntConsumer onChange) {
        return new IntSlider(x, y, w, h, min, max, step, initial, label, onChange);
    }
}
