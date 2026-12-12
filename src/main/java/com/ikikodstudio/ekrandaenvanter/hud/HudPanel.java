package com.ikikodstudio.ekrandaenvanter.hud;

import com.ikikodstudio.ekrandaenvanter.compat.Canvas;
import com.ikikodstudio.ekrandaenvanter.core.DrawnAreas;
import com.ikikodstudio.ekrandaenvanter.core.PanelId;
import net.minecraft.client.Minecraft;

/** Ekranda konumlandırılabilen bir panel. */
public interface HudPanel {
    record Size(int width, int height) {}

    PanelId id();

    /**
     * Bu karenin içeriğini hazırlar. Gösterilecek bir şey yoksa {@code null},
     * varsa ölçeklenmemiş boyutu döndürür.
     */
    Size prepare(Minecraft mc, Canvas canvas);

    /** Yerleşim düzenleyicide, panelin gösterecek içeriği yokken (ör. efekt yok) kapladığı yer. */
    default Size placeholderSize() {
        return new Size(ValueRow.WIDTH, Style.ICON);
    }

    /**
     * {@link #prepare} sonrasında: bu karede gerçekten çizilecek alanları bildirir. Panel {@code (x, y)}'de,
     * {@code scale} ile ve ekranda {@code width×height} olarak çizilir. Varsayılan: bütün panel.
     */
    default void reportDrawn(DrawnAreas.Frame frame, int x, int y, double scale, int width, int height) {
        frame.panel(id().key, x, y, width, height);
    }

    /** {@link #prepare} sonrasında, (0,0) panelin sol-üst köşesi olacak şekilde çizer. */
    void render(Minecraft mc, Canvas canvas);
}
