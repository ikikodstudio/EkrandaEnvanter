package com.ikikodstudio.ekrandaenvanter.core;

/** Modun panelleri ve varsayılan konumları. {@link #key} ayar dosyasında ve dil anahtarlarında kullanılır. */
public enum PanelId {
    // Envanter: ekranın tam ortası, nişangâhın etrafında (ortadaki yuva nişangâhın altına denk gelir;
    // nişangâh HUD sırasında panelden sonra çizilir, bkz. fabric/EkrandaEnvanterFabric)
    INVENTORY("inventory", new PanelPosition(Anchor.CENTER, 0, 0)),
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
