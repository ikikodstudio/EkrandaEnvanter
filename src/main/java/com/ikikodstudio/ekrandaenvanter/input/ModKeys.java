package com.ikikodstudio.ekrandaenvanter.input;

import com.ikikodstudio.ekrandaenvanter.EkrandaEnvanter;
import com.ikikodstudio.ekrandaenvanter.compat.McCompat;
import com.ikikodstudio.ekrandaenvanter.core.PanelId;
import com.ikikodstudio.ekrandaenvanter.screen.SettingsScreen;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

/**
 * Modun tuşları ve ne yaptıkları. Kayıt yükleyiciye özeldir (fabric/ paketi).
 * Varsayılanlar J ve K: 26.2'de ikisi de boş (I = F3+I hata ayıklama, O = Arkadaşlar).
 * Sabit GLFW numarası değil InputConstants kullanılır (26.3+ SDL).
 */
public final class ModKeys {
    private static KeyMapping toggleInventory;
    private static KeyMapping openSettings;

    private ModKeys() {}

    public static List<KeyMapping> create() {
        toggleInventory = McCompat.keyMapping("toggle_inventory", InputConstants.KEY_J);
        openSettings = McCompat.keyMapping("open_settings", InputConstants.KEY_K);
        return List.of(toggleInventory, openSettings);
    }

    /** Her istemci tikinin sonunda çağrılır. */
    public static void tick(Minecraft mc) {
        while (toggleInventory.consumeClick()) {
            EkrandaEnvanter.settings().toggle(PanelId.INVENTORY);
            EkrandaEnvanter.saveSettings();
        }
        while (openSettings.consumeClick()) {
            if (McCompat.screen(mc) == null) McCompat.setScreen(mc, new SettingsScreen(null));
        }
    }
}
