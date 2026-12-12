package com.ikikodstudio.ekrandaenvanter.hud;

import com.ikikodstudio.ekrandaenvanter.EkrandaEnvanter;
import com.ikikodstudio.ekrandaenvanter.compat.Canvas;
import com.ikikodstudio.ekrandaenvanter.compat.McCompat;
import com.ikikodstudio.ekrandaenvanter.core.DrawnAreas;
import com.ikikodstudio.ekrandaenvanter.core.ModSettings;
import com.ikikodstudio.ekrandaenvanter.core.PanelId;
import com.ikikodstudio.ekrandaenvanter.core.PanelPosition;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;

/** Açık panelleri ayarlardaki konum ve ölçekle her karede çizer. */
public final class HudRenderer {
    /** Arka plan, panel alanının bu kadar dışına taşar (ölçeklenmemiş GUI pikseli). */
    public static final int BACKGROUND_PAD = 2;

    /**
     * Ekrandaki panel alanı (GUI pikseli, ölçek uygulanmış).
     * {@code placeholder}: yalnızca önizlemede; panelin şu an gösterecek içeriği yok ya da panel kapalı.
     */
    public record Rect(PanelId id, int x, int y, int width, int height, boolean placeholder) {
        public boolean contains(double px, double py) {
            return px >= x && px < x + width && py >= y && py < y + height;
        }
    }

    private final List<HudPanel> panels = new ArrayList<>();
    /** Son karede çizilen panellerin alanları (yerleşim düzenleyici ve oyun testindeki sızıntı denetimi için). */
    private final List<Rect> lastRects = new ArrayList<>();
    /** O karede gerçekten çizilen alanlar; ObjectShare'e konan değer (PLAN.md §9.2). */
    private final DrawnAreas.Publisher drawn = new DrawnAreas.Publisher();
    /** Yerleşim düzenleyici açıkken: kapalı ve içeriği olmayan paneller de yer tutucu olarak yerleşir. */
    private boolean preview;

    public void add(HudPanel panel) {
        panels.add(panel);
    }

    public List<HudPanel> panels() {
        return panels;
    }

    public List<Rect> lastRects() {
        return List.copyOf(lastRects);
    }

    /** Başka modlara bildirilen değer (ObjectShare'e bir kez konur, her karede güncellenir). */
    public DrawnAreas.Publisher drawn() {
        return drawn;
    }

    public void setPreview(boolean preview) {
        this.preview = preview;
    }

    public void render(Minecraft mc, Canvas canvas) {
        lastRects.clear();
        DrawnAreas.Frame frame = new DrawnAreas.Frame(canvas.width(), canvas.height());
        if (mc.player == null || McCompat.isHudHidden(mc)) {
            drawn.publish(canvas.width(), canvas.height(), frame.areas());
            return;
        }
        ModSettings s = EkrandaEnvanter.settings();
        float scale = (float) s.hudScale;
        int background = s.backgroundColor();
        for (HudPanel panel : panels) {
            boolean enabled = s.isEnabled(panel.id());
            if (!enabled && !preview) continue;
            HudPanel.Size size = enabled ? panel.prepare(mc, canvas) : null;
            boolean placeholder = size == null;
            if (placeholder) {
                if (!preview) continue;
                size = panel.placeholderSize(); // içerik çizilmez; düzenleyici çerçeve + ad çizer
            }
            int w = (int) Math.ceil(size.width() * scale);
            int h = (int) Math.ceil(size.height() * scale);
            PanelPosition.Point at = s.panel(panel.id()).position().resolve(canvas.width(), canvas.height(), w, h);
            lastRects.add(new Rect(panel.id(), at.x(), at.y(), w, h, placeholder));
            if (placeholder) continue;
            // Çizimle aynı konum ve ölçek; çizim komutları değişmez
            if (background != 0) {
                frame.background(panel.id().key, at.x(), at.y(), scale, size.width(), size.height(), BACKGROUND_PAD);
            }
            panel.reportDrawn(frame, at.x(), at.y(), scale, w, h);
            canvas.push();
            canvas.translate(at.x(), at.y());
            canvas.scale(scale);
            if (background != 0) {
                canvas.fill(-BACKGROUND_PAD, -BACKGROUND_PAD,
                        size.width() + BACKGROUND_PAD, size.height() + BACKGROUND_PAD, background);
            }
            panel.render(mc, canvas);
            canvas.pop();
        }
        drawn.publish(canvas.width(), canvas.height(), frame.areas());
    }
}
