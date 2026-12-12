package com.ikikodstudio.ekrandaenvanter.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * O karede gerçekten çizilen alanlar; Fabric {@code ObjectShare} üzerinden başka modlara bildirilir
 * (anahtar {@link #KEY}, biçim: PLAN.md §9.2 ve docs/objectshare.md). Görüntü yalnızca JDK türlerinden oluşur
 * ({@code Map}, {@code List}, {@code String}, {@code Integer}, {@code Long}) ve değişmezdir.
 */
public final class DrawnAreas {
    public static final String KEY = "ekrandaenvanter:drawn/v1";
    public static final int VERSION = 1;

    public static final String PART_PANEL = "panel";
    public static final String PART_SLOT = "slot";
    public static final String PART_BACKGROUND = "background";

    private DrawnAreas() {}

    /** Çizilen bir alan (GUI pikseli). {@code slot}: envanter yuva numarası, yuva değilse -1. */
    public record Area(String panel, String part, int slot, int x, int y, int width, int height) {
        Map<String, Object> toMap() {
            return slot < 0
                    ? Map.of("panel", panel, "part", part, "x", x, "y", y, "width", width, "height", height)
                    : Map.of("panel", panel, "part", part, "slot", slot, "x", x, "y", y, "width", width,
                            "height", height);
        }
    }

    /** Bir karenin alanlarını toplar; her alan ekran içine kırpılır, boş kalan alan atılır. */
    public static final class Frame {
        private final int screenWidth;
        private final int screenHeight;
        private final List<Area> areas = new ArrayList<>();

        public Frame(int screenWidth, int screenHeight) {
            this.screenWidth = screenWidth;
            this.screenHeight = screenHeight;
        }

        /** Panelin bütün alanı (ölçek uygulanmış, {@code HudRenderer.Rect} ile aynı). */
        public void panel(String panel, int x, int y, int width, int height) {
            add(panel, PART_PANEL, -1, x, y, x + width, y + height);
        }

        /**
         * Panel içindeki ölçeksiz bir kutu ({@code localX, localY, size×size}); panel {@code (px, py)}'de ve
         * {@code scale} ile çiziliyor. Kenarlar dışa yuvarlanır.
         */
        public void slot(String panel, int slot, int px, int py, double scale, int localX, int localY, int size) {
            add(panel, PART_SLOT, slot,
                    px + floor(localX * scale), py + floor(localY * scale),
                    px + ceil((localX + size) * scale), py + ceil((localY + size) * scale));
        }

        /** Panelin arka planı: ölçeksiz {@code width×height} alanın {@code pad} kadar dışına taşar. */
        public void background(String panel, int px, int py, double scale, int width, int height, int pad) {
            add(panel, PART_BACKGROUND, -1,
                    px + floor(-pad * scale), py + floor(-pad * scale),
                    px + ceil((width + pad) * scale), py + ceil((height + pad) * scale));
        }

        public List<Area> areas() {
            return List.copyOf(areas);
        }

        private void add(String panel, String part, int slot, int x0, int y0, int x1, int y1) {
            x0 = Math.max(x0, 0);
            y0 = Math.max(y0, 0);
            x1 = Math.min(x1, screenWidth);
            y1 = Math.min(y1, screenHeight);
            if (x1 <= x0 || y1 <= y0) return;
            areas.add(new Area(panel, part, slot, x0, y0, x1 - x0, y1 - y0));
        }

        /** Kayan nokta hatası (ör. 54·1.5) tam sayıyı bir alta/üste kaydırmasın. */
        private static int floor(double v) {
            return (int) Math.floor(v + 1e-6);
        }

        private static int ceil(double v) {
            return (int) Math.ceil(v - 1e-6);
        }
    }

    /** Değişmez görüntü (PLAN.md §9.2). */
    public static Map<String, Object> snapshot(long frame, int screenWidth, int screenHeight, List<Area> areas) {
        List<Map<String, Object>> list = new ArrayList<>(areas.size());
        for (Area a : areas) list.add(a.toMap());
        return Map.of(
                "version", VERSION,
                "frame", frame,
                "screenWidth", screenWidth,
                "screenHeight", screenHeight,
                "areas", List.copyOf(list));
    }

    /**
     * ObjectShare'e bir kez konan değer. {@link #get} son yayımlanan görüntüyü döndürür: hiçbir zaman {@code null}
     * değildir ve istisna fırlatmaz (henüz yayımlanmadıysa {@code frame = 0}, alan listesi boş).
     */
    public static final class Publisher implements Supplier<Map<String, Object>> {
        private volatile Map<String, Object> current = snapshot(0, 0, 0, List.of());
        private long frame;

        /** Çizim iş parçacığından her karede bir kez çağrılır. */
        public void publish(int screenWidth, int screenHeight, List<Area> areas) {
            current = snapshot(++frame, screenWidth, screenHeight, areas);
        }

        @Override
        public Map<String, Object> get() {
            return current;
        }
    }
}
