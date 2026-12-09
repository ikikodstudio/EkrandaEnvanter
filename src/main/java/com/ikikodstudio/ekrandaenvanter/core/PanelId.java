package com.ikikodstudio.ekrandaenvanter.core;

/** Modun panelleri ve varsayılan konumları. {@link #key} ayar dosyasında ve dil anahtarlarında kullanılır. */
public enum PanelId {
    // Envanter: sağ kenar ortası. Sağ alt köşe olmaz: kısayol çubuğunun sağında 168 px'lik panele
    // yer yok (1920×1080 + otomatik GUI ölçeğinde bile), açlık barı ve sohbetin üstüne biner.
    INVENTORY("inventory", new PanelPosition(Anchor.MIDDLE_RIGHT, 4, 0)),
    // Dayanıklılık: sol kenar ortası (sohbet ve kısayol çubuğundan uzak)
    DURABILITY("durability", new PanelPosition(Anchor.MIDDLE_LEFT, 4, 0)),
    // İksir etkileri: sol üst köşe
    EFFECTS("effects", new PanelPosition(Anchor.TOP_LEFT, 4, 4)),
    // Ok sayacı: kısayol çubuğunun sağ yanı (çubuk 182 px genişliğinde, alttan 22 px)
    ARROWS("arrows", new PanelPosition(Anchor.BOTTOM_CENTER, 112, 3));

    public final String key;
    public final PanelPosition defaultPosition;

    PanelId(String key, PanelPosition defaultPosition) {
        this.key = key;
        this.defaultPosition = defaultPosition;
    }
}
