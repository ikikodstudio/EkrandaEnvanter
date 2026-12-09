package com.ikikodstudio.ekrandaenvanter.hud;

import com.ikikodstudio.ekrandaenvanter.compat.Canvas;

/** Tüm panellerin ortak görünümü: ölçüler ve renkler (0xAARRGGBB). */
public final class Style {
    /** Panel kenar boşluğu. */
    public static final int PAD = 3;
    /** Bir eşya yuvası: 16 px ikon + her yanda 1 px. */
    public static final int SLOT = 18;

    public static final int PANEL_BG = 0x90101010;
    public static final int PANEL_BORDER = 0x40FFFFFF;
    public static final int SLOT_BG = 0x28FFFFFF;

    private Style() {}

    public static void panelBackground(Canvas c, int w, int h) {
        c.fill(0, 0, w, h, PANEL_BG);
        c.outline(0, 0, w, h, PANEL_BORDER);
    }

    public static void slotBackground(Canvas c, int x, int y) {
        c.fill(x + 1, y + 1, x + SLOT - 1, y + SLOT - 1, SLOT_BG);
    }
}
