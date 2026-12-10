package com.ikikodstudio.ekrandaenvanter;

import com.ikikodstudio.ekrandaenvanter.config.ConfigStore;
import com.ikikodstudio.ekrandaenvanter.core.ModSettings;
import com.ikikodstudio.ekrandaenvanter.hud.ArrowPanel;
import com.ikikodstudio.ekrandaenvanter.hud.EffectsPanel;
import com.ikikodstudio.ekrandaenvanter.hud.EmptySlotsPanel;
import com.ikikodstudio.ekrandaenvanter.hud.EquipmentPanel;
import com.ikikodstudio.ekrandaenvanter.hud.HudRenderer;
import com.ikikodstudio.ekrandaenvanter.hud.InventoryPanel;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Yükleyiciden bağımsız ortak durum: ayarlar ve HUD. */
public final class EkrandaEnvanter {
    public static final String MOD_ID = "ekrandaenvanter";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final HudRenderer HUD = new HudRenderer();

    private static ConfigStore store;
    private static ModSettings settings = ModSettings.defaults();

    private EkrandaEnvanter() {}

    /** Yükleyici giriş noktası tarafından bir kez çağrılır. {@code configDir}: o örneğin config/ klasörü. */
    public static void init(Path configDir) {
        store = new ConfigStore(configDir.resolve(MOD_ID + ".json"));
        settings = store.load();
        store.save(settings); // ilk açılışta dosyayı oluşturur, eski/bozuk değerleri düzeltilmiş haliyle yazar
        HUD.add(new InventoryPanel());
        HUD.add(EquipmentPanel.left());
        HUD.add(EquipmentPanel.right());
        HUD.add(new EffectsPanel());
        HUD.add(new ArrowPanel());
        HUD.add(new EmptySlotsPanel());
        LOGGER.info("[{}] yüklendi, ayarlar: {}", MOD_ID, store.file());
    }

    public static ModSettings settings() {
        return settings;
    }

    public static void saveSettings() {
        if (store != null) store.save(settings);
    }

    /** Tüm ayarları varsayılana döndürür ve kaydeder. */
    public static void resetSettings() {
        settings = ModSettings.defaults();
        saveSettings();
    }

    /** Ayar dosyasının yolu (henüz başlatılmadıysa null). */
    public static Path configFile() {
        return store == null ? null : store.file();
    }
}
