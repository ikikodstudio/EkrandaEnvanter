package com.ikikodstudio.ekrandaenvanter.core;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Modun tüm ayarları. Alanlar JSON'a doğrudan yazılır; dosyadan okunduktan sonra
 * mutlaka {@link #sanitize()} çağrılır (eksik/bozuk değerler varsayılana döner).
 */
public final class ModSettings {
    public static final int WARNING_MIN = 1;
    public static final int WARNING_MAX = 50;
    public static final int WARNING_DEFAULT = 10;
    public static final double SCALE_MIN = 0.5;
    public static final double SCALE_MAX = 2.0;
    public static final double SCALE_STEP = 0.05;
    public static final double SCALE_DEFAULT = 1.0;

    /** Panel başına ayarlar. */
    public static final class Panel {
        public boolean enabled = true;
        public Anchor anchor;
        public int x;
        public int y;

        public Panel() {}

        Panel(PanelPosition p) {
            set(p);
        }

        public PanelPosition position() {
            return new PanelPosition(anchor, x, y);
        }

        public void set(PanelPosition p) {
            anchor = p.anchor();
            x = p.offsetX();
            y = p.offsetY();
        }
    }

    /** Ayar dosyası biçim sürümü (ileride taşıma gerekirse). */
    public int version = 1;
    /** Dayanıklılık bu yüzdenin altına inince uyarı (yanıp sönme). */
    public int durabilityWarningPercent = WARNING_DEFAULT;
    public double hudScale = SCALE_DEFAULT;
    /** Oyunun kendi efekt simgelerini (sağ üst) gizle. */
    public boolean hideVanillaEffects = false;
    /** Anahtar: {@link PanelId#key} */
    public Map<String, Panel> panels = new LinkedHashMap<>();

    public static ModSettings defaults() {
        ModSettings s = new ModSettings();
        s.sanitize();
        return s;
    }

    /** Değerleri izin verilen aralığa çeker, eksik panelleri varsayılanla doldurur. */
    public ModSettings sanitize() {
        version = 1;
        durabilityWarningPercent = Math.max(WARNING_MIN, Math.min(WARNING_MAX, durabilityWarningPercent));
        if (Double.isNaN(hudScale)) hudScale = SCALE_DEFAULT;
        hudScale = Math.max(SCALE_MIN, Math.min(SCALE_MAX, Math.round(hudScale / SCALE_STEP) * SCALE_STEP));
        // 0.05 adımlarında kayan nokta artığını temizle (ör. 1.1500000000000001)
        hudScale = Math.round(hudScale * 100) / 100.0;

        Map<String, Panel> clean = new LinkedHashMap<>();
        for (PanelId id : PanelId.values()) {
            Panel p = panels == null ? null : panels.get(id.key);
            if (p == null) {
                p = new Panel(id.defaultPosition);
            } else if (p.anchor == null) {
                p.set(id.defaultPosition);
            }
            clean.put(id.key, p);
        }
        panels = clean; // bilinmeyen panel anahtarları atılır
        return this;
    }

    public Panel panel(PanelId id) {
        return panels.get(id.key);
    }

    public boolean isEnabled(PanelId id) {
        return panel(id).enabled;
    }

    public void setEnabled(PanelId id, boolean enabled) {
        panel(id).enabled = enabled;
    }

    /** Envanter paneli tuşu için. Yeni durumu döndürür. */
    public boolean toggle(PanelId id) {
        Panel p = panel(id);
        p.enabled = !p.enabled;
        return p.enabled;
    }

    /** Kalan dayanıklılık uyarı eşiğinde ya da altında mı? (dayanıklılığı olmayan eşya için hayır) */
    public boolean isDurabilityLow(int damage, int max) {
        if (max <= 0) return false;
        return (long) (max - damage) * 100 <= (long) durabilityWarningPercent * max;
    }
}
