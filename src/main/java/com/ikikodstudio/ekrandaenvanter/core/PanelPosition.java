package com.ikikodstudio.ekrandaenvanter.core;

/**
 * Panel konumu: bir çapa noktası + o noktaya göre uzaklık (GUI pikseli).
 * <ul>
 *   <li>Sol/üst çapada uzaklık, ekran kenarından içeri doğrudur.</li>
 *   <li>Sağ/alt çapada uzaklık, sağ/alt kenardan içeri doğrudur.</li>
 *   <li>Orta çapada uzaklık, ortalanmış konumdan sağa/aşağı kaymadır (eksi olabilir).</li>
 * </ul>
 */
public record PanelPosition(Anchor anchor, int offsetX, int offsetY) {

    public record Point(int x, int y) {}

    /** Ekrandaki sol-üst köşeyi hesaplar ve paneli ekranın içine sıkıştırır. */
    public Point resolve(int screenW, int screenH, int panelW, int panelH) {
        int x = axis(anchor.column, offsetX, screenW, panelW);
        int y = axis(anchor.row, offsetY, screenH, panelH);
        return new Point(clamp(x, 0, Math.max(0, screenW - panelW)), clamp(y, 0, Math.max(0, screenH - panelH)));
    }

    /**
     * Sürükle-bırak sonrası: panelin sol-üst köşesinden, merkezinin düştüğü ekran üçte birine göre
     * çapa seçer ve uzaklığı hesaplar. {@code resolve} ile aynı noktaya geri döner.
     */
    public static PanelPosition fromTopLeft(int x, int y, int panelW, int panelH, int screenW, int screenH) {
        x = clamp(x, 0, Math.max(0, screenW - panelW));
        y = clamp(y, 0, Math.max(0, screenH - panelH));
        int column = third(x + panelW / 2.0, screenW);
        int row = third(y + panelH / 2.0, screenH);
        return new PanelPosition(Anchor.of(column, row),
                offset(column, x, screenW, panelW),
                offset(row, y, screenH, panelH));
    }

    private static int axis(int slot, int offset, int screen, int panel) {
        return switch (slot) {
            case 0 -> offset;
            case 1 -> (screen - panel) / 2 + offset;
            default -> screen - panel - offset;
        };
    }

    private static int offset(int slot, int pos, int screen, int panel) {
        return switch (slot) {
            case 0 -> pos;
            case 1 -> pos - (screen - panel) / 2;
            default -> screen - panel - pos;
        };
    }

    private static int third(double center, int screen) {
        if (center < screen / 3.0) return 0;
        if (center > screen * 2 / 3.0) return 2;
        return 1;
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }
}
