package com.ikikodstudio.ekrandaenvanter.hud;

import com.ikikodstudio.ekrandaenvanter.core.Durability;

/** Tüm panellerin ortak ölçüleri ve renkleri (0xAARRGGBB). Paneller varsayılan olarak arka plansızdır. */
public final class Style {
    /** Eşya ikonu boyutu. */
    public static final int ICON = 16;
    /** Yan yana iki yuva arası adım: 16 px ikon + 2 px boşluk (kısayol çubuğunda 20 px). */
    public static final int SLOT = 18;
    /** Alt alta iki satır arası adım (ikon + yazı satırları). */
    public static final int ROW = 17;
    /** İkon ile yazı arası boşluk. */
    public static final int GAP = 2;
    /** Yüzde/adet yazısı için ayrılan genişlik ("100%" ≈ 23 px). */
    public static final int VALUE_WIDTH = 24;

    public static final int WHITE = 0xFFFFFFFF;
    public static final int GRAY = 0xFFAAAAAA;
    public static final int GREEN = 0xFF55FF55;
    public static final int YELLOW = 0xFFFFFF55;
    public static final int RED = 0xFFFF5555;
    /** Yanıp sönen uyarı karesi (ikonun arkası). */
    public static final int WARNING_BG = 0xB0E01010;
    /**
     * Boş yuva silueti: oyunun gri dış çizgi sprite'ı olduğu gibi (zaten soluk) + 1 px yarı saydam siyah gölge.
     * Sprite'lar açık gri yuva zemini için çizildiğinden arka plansız panelde gölge olmadan çimende kaybolur.
     */
    public static final int SILHOUETTE = 0xFFFFFFFF;
    public static final int SILHOUETTE_SHADOW = 0x90000000;

    private Style() {}

    /** {@code count} yuvalık sıranın uzunluğu (son yuvadan sonra boşluk yok). */
    public static int span(int count) {
        return count * SLOT - (SLOT - ICON);
    }

    /** {@code count} satırlık sütunun yüksekliği. */
    public static int rows(int count) {
        return count * ROW - (ROW - ICON);
    }

    public static int durabilityColor(int percent) {
        return switch (Durability.level(percent)) {
            case HIGH -> GREEN;
            case MEDIUM -> YELLOW;
            case LOW -> RED;
        };
    }
}
