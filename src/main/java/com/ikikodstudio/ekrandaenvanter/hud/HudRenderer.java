package com.ikikodstudio.ekrandaenvanter.hud;

import com.ikikodstudio.ekrandaenvanter.EkrandaEnvanter;
import com.ikikodstudio.ekrandaenvanter.compat.Canvas;
import com.ikikodstudio.ekrandaenvanter.compat.McCompat;
import com.ikikodstudio.ekrandaenvanter.core.ModSettings;
import com.ikikodstudio.ekrandaenvanter.core.PanelPosition;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;

/** Açık panelleri ayarlardaki konum ve ölçekle her karede çizer. */
public final class HudRenderer {
    /** Ekrandaki panel alanı (GUI pikseli, ölçek uygulanmış). */
    public record Rect(int x, int y, int width, int height) {}

    private final List<HudPanel> panels = new ArrayList<>();
    /** Son karede çizilen panellerin alanları (yerleşim düzenleyici ve oyun testindeki sızıntı denetimi için). */
    private final List<Rect> lastRects = new ArrayList<>();

    public void add(HudPanel panel) {
        panels.add(panel);
    }

    public List<HudPanel> panels() {
        return panels;
    }

    public List<Rect> lastRects() {
        return List.copyOf(lastRects);
    }

    public void render(Minecraft mc, Canvas canvas) {
        lastRects.clear();
        if (mc.player == null || McCompat.isHudHidden(mc)) return;
        ModSettings s = EkrandaEnvanter.settings();
        float scale = (float) s.hudScale;
        for (HudPanel panel : panels) {
            if (!s.isEnabled(panel.id())) continue;
            HudPanel.Size size = panel.prepare(mc, canvas);
            if (size == null) continue;
            int w = (int) Math.ceil(size.width() * scale);
            int h = (int) Math.ceil(size.height() * scale);
            PanelPosition.Point at = s.panel(panel.id()).position().resolve(canvas.width(), canvas.height(), w, h);
            lastRects.add(new Rect(at.x(), at.y(), w, h));
            canvas.push();
            canvas.translate(at.x(), at.y());
            canvas.scale(scale);
            panel.render(mc, canvas);
            canvas.pop();
        }
    }
}
