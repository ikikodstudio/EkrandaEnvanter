package com.ikikodstudio.ekrandaenvanter.core;

/** Modun panelleri ve varsayılan konumları. {@link #key} ayar dosyasında ve dil anahtarlarında kullanılır. */
public enum PanelId {
    // Envanter: ekranın tam ortası, nişangâhın etrafında (ortadaki yuva nişangâhın altına denk gelir;
    // nişangâh HUD sırasında panelden sonra çizilir, bkz. fabric/EkrandaEnvanterFabric)
    INVENTORY("inventory", new PanelPosition(Anchor.CENTER, 0, 0)),
    // Zırh + eldeki eşyalar, kısayol çubuğunun iki yanında (2 sütun: sol = ana el/miğfer/göğüslük,
    // sağ = yan el/pantolon/bot). Panel 42 px genişliğinde; kısayol çubuğunun kenarından 32 px uzakta
    // (solda oyunun yan el yuvası, sağda saldırı göstergesi için yer): 91 + 32 + 21 = 144.
    // Alttan 20 px: en alt sıra ok sayacı / boş yuva sayacına ayrılmıştır.
    EQUIPMENT_LEFT("equipment_left", new PanelPosition(Anchor.BOTTOM_CENTER, -144, 20)),
    EQUIPMENT_RIGHT("equipment_right", new PanelPosition(Anchor.BOTTOM_CENTER, 144, 20)),
    // İksir etkileri: sol üst köşe
    EFFECTS("effects", new PanelPosition(Anchor.TOP_LEFT, 4, 4)),
    // Ok sayacı: kısayol çubuğunun sol altı (sol ekipman sütununun altı, çubuktaki ikonlarla aynı hizada)
    ARROWS("arrows", new PanelPosition(Anchor.BOTTOM_CENTER, -144, 3)),
    // Boş yuva sayacı: kısayol çubuğunun sağ altı (sağ ekipman sütununun altı)
    EMPTY_SLOTS("empty_slots", new PanelPosition(Anchor.BOTTOM_CENTER, 144, 3));

    public final String key;
    public final PanelPosition defaultPosition;

    PanelId(String key, PanelPosition defaultPosition) {
        this.key = key;
        this.defaultPosition = defaultPosition;
    }
}
