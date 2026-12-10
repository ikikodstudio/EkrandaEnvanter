package com.ikikodstudio.ekrandaenvanter.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PanelDragTest {
    private static final int SCREEN_W = 427;
    private static final int SCREEN_H = 240;

    @Test
    void panelTutulduguNoktadanFareyiIzler() {
        // Panel (100,50)'de, fare panelin içinde (110,60) noktasından tutuyor
        PanelDrag drag = PanelDrag.start(110, 60, 100, 50);
        PanelPosition p = drag.moveTo(150, 90, 40, 20, SCREEN_W, SCREEN_H);
        assertEquals(new PanelPosition.Point(140, 80), p.resolve(SCREEN_W, SCREEN_H, 40, 20));
    }

    @Test
    void ekranDisinaCikamaz() {
        PanelDrag drag = PanelDrag.start(10, 10, 0, 0);
        PanelPosition solUst = drag.moveTo(-500, -500, 160, 52, SCREEN_W, SCREEN_H);
        assertEquals(new PanelPosition.Point(0, 0), solUst.resolve(SCREEN_W, SCREEN_H, 160, 52));

        PanelPosition sagAlt = drag.moveTo(5000, 5000, 160, 52, SCREEN_W, SCREEN_H);
        assertEquals(new PanelPosition.Point(SCREEN_W - 160, SCREEN_H - 52), sagAlt.resolve(SCREEN_W, SCREEN_H, 160, 52));
        assertEquals(Anchor.BOTTOM_RIGHT, sagAlt.anchor());
    }

    @Test
    void pencereBuyuyuncePanelCapasinaBagliKalir() {
        // Sağ alta bırakılan panel, daha büyük ekranda da sağ alt köşeden aynı uzaklıkta durur
        PanelPosition p = PanelDrag.start(0, 0, 0, 0).moveTo(SCREEN_W - 50, SCREEN_H - 30, 42, 16, SCREEN_W, SCREEN_H);
        assertEquals(new PanelPosition.Point(SCREEN_W - 50, SCREEN_H - 30), p.resolve(SCREEN_W, SCREEN_H, 42, 16));
        assertEquals(new PanelPosition.Point(480 - 50, 270 - 30), p.resolve(480, 270, 42, 16));
    }
}
