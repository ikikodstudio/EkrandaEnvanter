package com.ikikodstudio.ekrandaenvanter.hud;

import com.ikikodstudio.ekrandaenvanter.compat.Canvas;
import net.minecraft.network.chat.Component;

/**
 * "İkon + değer" satırı (genişlik {@link #WIDTH}). Aynalı satırda değer solda ve sağa yaslı, ikon sağda
 * (kısayol çubuğunun solundaki paneller için: ikon çubuğa bakar). Normal satırda ikon solda, değer sağında.
 */
public final class ValueRow {
    public static final int WIDTH = Style.ICON + Style.GAP + Style.VALUE_WIDTH;

    private ValueRow() {}

    public static int iconX(boolean mirrored) {
        return mirrored ? Style.VALUE_WIDTH + Style.GAP : 0;
    }

    public static void value(Canvas c, int y, boolean mirrored, Component text, int color) {
        int x = mirrored ? Style.VALUE_WIDTH - c.textWidth(text) : Style.ICON + Style.GAP;
        c.text(text, x, y + (Style.ICON - 8) / 2, color, true);
    }
}
