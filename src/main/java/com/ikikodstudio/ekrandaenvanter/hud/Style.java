package com.ikikodstudio.ekrandaenvanter.hud;

/** Tüm panellerin ortak ölçüleri. Paneller varsayılan olarak arka plansızdır (koyuluk ayarı 7. adımda). */
public final class Style {
    /** Eşya ikonu boyutu. */
    public static final int ICON = 16;
    /** Yan yana iki yuva arası adım: 16 px ikon + 2 px boşluk (kısayol çubuğunda 20 px). */
    public static final int SLOT = 18;

    private Style() {}

    /** {@code count} yuvalık sıranın uzunluğu (son yuvadan sonra boşluk yok). */
    public static int span(int count) {
        return count * SLOT - (SLOT - ICON);
    }
}
