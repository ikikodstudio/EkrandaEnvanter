package com.ikikodstudio.ekrandaenvanter.core;

/** Dayanıklılık yüzdesi ve renk seviyesi. */
public final class Durability {
    /** Renk seviyesi: yüksek = yeşil, orta = sarı, düşük = kırmızı. */
    public enum Level { HIGH, MEDIUM, LOW }

    /** Bu yüzdenin üstü yeşil. */
    public static final int HIGH_ABOVE = 50;
    /** Bu yüzdenin üstü (ve HIGH_ABOVE'a kadar) sarı; altı kırmızı. */
    public static final int MEDIUM_ABOVE = 25;

    private Durability() {}

    /**
     * Kalan dayanıklılık yüzdesi (aşağı yuvarlanır). Hiç hasar almamışsa 100,
     * kırılmak üzereyse ama hâlâ sağlamsa en az 1 (0 yalnızca tamamen bitmişse).
     */
    public static int percent(int damage, int max) {
        if (max <= 0) return 100;
        int remaining = max - damage;
        if (remaining <= 0) return 0;
        return Math.max(1, (int) ((long) remaining * 100 / max));
    }

    public static Level level(int percent) {
        if (percent > HIGH_ABOVE) return Level.HIGH;
        if (percent > MEDIUM_ABOVE) return Level.MEDIUM;
        return Level.LOW;
    }
}
