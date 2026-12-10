package com.ikikodstudio.ekrandaenvanter.core;

/**
 * Yerleşim düzenleyicide bir panelin fareyle sürüklenmesi. Panel, tutulduğu noktadan fareyi izler;
 * yeni konum ekran içine sıkıştırılır ve en yakın çapaya göre saklanır ({@link PanelPosition#fromTopLeft}).
 */
public final class PanelDrag {
    private final double grabX;
    private final double grabY;

    private PanelDrag(double grabX, double grabY) {
        this.grabX = grabX;
        this.grabY = grabY;
    }

    /** Fare (mouseX, mouseY) noktasında, sol-üst köşesi (panelX, panelY) olan paneli tutar. */
    public static PanelDrag start(double mouseX, double mouseY, int panelX, int panelY) {
        return new PanelDrag(mouseX - panelX, mouseY - panelY);
    }

    /** Fare (mouseX, mouseY) noktasındayken panelin yeni konumu. */
    public PanelPosition moveTo(double mouseX, double mouseY, int panelW, int panelH, int screenW, int screenH) {
        int x = (int) Math.round(mouseX - grabX);
        int y = (int) Math.round(mouseY - grabY);
        return PanelPosition.fromTopLeft(x, y, panelW, panelH, screenW, screenH);
    }
}
