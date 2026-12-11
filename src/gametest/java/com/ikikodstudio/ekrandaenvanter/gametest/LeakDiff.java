package com.ikikodstudio.ekrandaenvanter.gametest;

import com.ikikodstudio.ekrandaenvanter.hud.HudRenderer;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Sızıntı testinin karşılaştırması (Fabric oyun testi ve 1.21–1.21.3 düzeneği ortak kullanır).
 * İki görüntü (paneller açık / kapalı) arasındaki farkın panel alanları dışında kalan kısmını sayar.
 */
public final class LeakDiff {
    /** Panel alanının çevresinde izin verilen pay (GUI pikseli): yazı gölgesi, yanıp sönme karesi. */
    public static final int MARGIN = 2;
    /** Bu kadar pikselden fazla fark dışarıdaysa sızıntı sayılır. */
    public static final int MAX_OUTSIDE_PIXELS = 20;
    /**
     * Kanal başına izin verilen fark. Aynı oyun durumunda çekilen iki karede bile gökyüzü/sis titremesi
     * (dithering) yüzünden piksellerin çoğu 1–3 birim farklıdır (kontrol ölçümü); sızıntı ise çok daha büyük fark verir.
     */
    public static final int TOLERANCE = 16;

    /** Görüntüden 0xAARRGGBB piksel okur (NativeImage'ın piksel yöntemi sürüme göre değişir). */
    public interface Pixels {
        int argb(NativeImage image, int x, int y);
    }

    private LeakDiff() {}

    public static final class Diff {
        public int outside;
        public int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, maxX = -1, maxY = -1;
        /** A görüntüsünde, farklı piksellerin renkleri (RGB → adet). */
        final Map<Integer, Integer> colors = new HashMap<>();

        public boolean isLeak() {
            return outside > MAX_OUTSIDE_PIXELS;
        }

        public int dominantColor() {
            return colors.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(0);
        }

        public int dominantShare() {
            return outside == 0 ? 0 : colors.getOrDefault(dominantColor(), 0) * 100 / outside;
        }

        /** Hata mesajı: alan (ekran pikseli) ve baskın renk. */
        public String describe() {
            return String.format("panel dışında %d farklı piksel, alan x=%d..%d y=%d..%d (ekran pikseli), baskın renk #%06X (%%%d)",
                    outside, minX, maxX, minY, maxY, dominantColor(), dominantShare());
        }
    }

    public static Diff compare(Path a, Path b, List<HudRenderer.Rect> rects, int guiScale, Pixels pixels) {
        try (InputStream ia = Files.newInputStream(a); InputStream ib = Files.newInputStream(b);
                NativeImage ima = NativeImage.read(ia); NativeImage imb = NativeImage.read(ib)) {
            return compare(ima, imb, rects, guiScale, pixels);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static Diff compare(NativeImage ima, NativeImage imb, List<HudRenderer.Rect> rects, int guiScale, Pixels pixels) {
        Diff d = new Diff();
        for (int y = 0; y < ima.getHeight(); y++) {
            for (int x = 0; x < ima.getWidth(); x++) {
                int pa = pixels.argb(ima, x, y);
                if (channelDiff(pa, pixels.argb(imb, x, y)) <= TOLERANCE) continue;
                if (insideAny(x / guiScale, y / guiScale, rects)) continue;
                d.outside++;
                d.colors.merge(pa & 0xFFFFFF, 1, Integer::sum);
                d.minX = Math.min(d.minX, x);
                d.maxX = Math.max(d.maxX, x);
                d.minY = Math.min(d.minY, y);
                d.maxY = Math.max(d.maxY, y);
            }
        }
        return d;
    }

    /** En büyük renk kanalı farkı (0–255). */
    private static int channelDiff(int p, int q) {
        int max = 0;
        for (int shift = 0; shift <= 16; shift += 8) {
            max = Math.max(max, Math.abs(((p >> shift) & 0xFF) - ((q >> shift) & 0xFF)));
        }
        return max;
    }

    private static boolean insideAny(int gx, int gy, List<HudRenderer.Rect> rects) {
        for (HudRenderer.Rect r : rects) {
            if (gx >= r.x() - MARGIN && gx < r.x() + r.width() + MARGIN
                    && gy >= r.y() - MARGIN && gy < r.y() + r.height() + MARGIN) {
                return true;
            }
        }
        return false;
    }
}
