package com.ikikodstudio.ekrandaenvanter.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PanelPositionTest {
    private static final int W = 480, H = 270; // 1920×1080, GUI ölçeği 4

    @Test
    void koselerGoreHesaplanir() {
        assertEquals(new PanelPosition.Point(4, 4), new PanelPosition(Anchor.TOP_LEFT, 4, 4).resolve(W, H, 100, 50));
        assertEquals(new PanelPosition.Point(376, 216), new PanelPosition(Anchor.BOTTOM_RIGHT, 4, 4).resolve(W, H, 100, 50));
        assertEquals(new PanelPosition.Point(190 + 10, 110 - 5), new PanelPosition(Anchor.CENTER, 10, -5).resolve(W, H, 100, 50));
    }

    @Test
    void ekranDisinaTasmaz() {
        assertEquals(new PanelPosition.Point(0, 0), new PanelPosition(Anchor.TOP_LEFT, -50, -50).resolve(W, H, 100, 50));
        assertEquals(new PanelPosition.Point(380, 220), new PanelPosition(Anchor.TOP_LEFT, 9999, 9999).resolve(W, H, 100, 50));
        // panel ekrandan büyükse sol-üstte kalır
        assertEquals(new PanelPosition.Point(0, 0), new PanelPosition(Anchor.BOTTOM_RIGHT, 0, 0).resolve(50, 20, 100, 50));
    }

    @Test
    void pencereBuyuyuncePanelKoseyeYapisikKalir() {
        PanelPosition p = new PanelPosition(Anchor.BOTTOM_RIGHT, 4, 4);
        assertEquals(new PanelPosition.Point(W - 104, H - 54), p.resolve(W, H, 100, 50));
        assertEquals(new PanelPosition.Point(960 - 104, 540 - 54), p.resolve(960, 540, 100, 50));
    }

    @ParameterizedTest
    @CsvSource({
        "4, 4, TOP_LEFT",
        "190, 4, TOP_CENTER",
        "376, 4, TOP_RIGHT",
        "4, 110, MIDDLE_LEFT",
        "190, 110, CENTER",
        "4, 216, BOTTOM_LEFT",
        "376, 216, BOTTOM_RIGHT",
    })
    void surukleBirakCapaSecerVeAyniNoktayaDoner(int x, int y, Anchor beklenen) {
        PanelPosition p = PanelPosition.fromTopLeft(x, y, 100, 50, W, H);
        assertEquals(beklenen, p.anchor());
        assertEquals(new PanelPosition.Point(x, y), p.resolve(W, H, 100, 50));
    }

    @Test
    void surukleBirakEkranDisiniSikistirir() {
        PanelPosition p = PanelPosition.fromTopLeft(-30, 500, 100, 50, W, H);
        assertEquals(new PanelPosition.Point(0, 220), p.resolve(W, H, 100, 50));
    }
}
