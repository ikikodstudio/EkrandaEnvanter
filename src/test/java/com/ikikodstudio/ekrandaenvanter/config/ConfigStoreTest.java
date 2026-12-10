package com.ikikodstudio.ekrandaenvanter.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.ikikodstudio.ekrandaenvanter.core.Anchor;
import com.ikikodstudio.ekrandaenvanter.core.ModSettings;
import com.ikikodstudio.ekrandaenvanter.core.PanelId;
import com.ikikodstudio.ekrandaenvanter.core.PanelPosition;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigStoreTest {
    @TempDir
    Path dir;

    @Test
    void dosyaYoksaVarsayilanlar() {
        ModSettings s = new ConfigStore(dir.resolve("yok.json")).load();
        assertEquals(10, s.durabilityWarningPercent);
    }

    @Test
    void kaydetVeGeriOku() {
        ConfigStore store = new ConfigStore(dir.resolve("config/ekrandaenvanter.json"));
        ModSettings s = ModSettings.defaults();
        s.durabilityWarningPercent = 25;
        s.hudScale = 1.5;
        s.hideVanillaEffects = true;
        s.setEnabled(PanelId.ARROWS, false);
        s.panel(PanelId.EFFECTS).set(new PanelPosition(Anchor.TOP_RIGHT, 7, 9));
        store.save(s);

        ModSettings r = store.load();
        assertEquals(25, r.durabilityWarningPercent);
        assertEquals(1.5, r.hudScale);
        assertTrue(r.hideVanillaEffects);
        assertFalse(r.isEnabled(PanelId.ARROWS));
        assertEquals(new PanelPosition(Anchor.TOP_RIGHT, 7, 9), r.panel(PanelId.EFFECTS).position());
        assertFalse(Files.exists(dir.resolve("config/ekrandaenvanter.json.tmp")));
    }

    @Test
    void bozukDosyaYedeklenirVeVarsayilanaDonulur() throws Exception {
        Path f = dir.resolve("ekrandaenvanter.json");
        Files.writeString(f, "{ bu json değil");
        ModSettings s = new ConfigStore(f).load();
        assertEquals(10, s.durabilityWarningPercent);
        assertTrue(Files.exists(dir.resolve("ekrandaenvanter.json.bozuk")));
    }

    @Test
    void eksikAlanlarVarsayilanlaDolar() throws Exception {
        Path f = dir.resolve("ekrandaenvanter.json");
        Files.writeString(f, "{\"durabilityWarningPercent\": 30, \"panels\": {\"inventory\": {\"enabled\": false}}}");
        ModSettings s = new ConfigStore(f).load();
        assertEquals(30, s.durabilityWarningPercent);
        assertEquals(1.0, s.hudScale);
        assertFalse(s.isEnabled(PanelId.INVENTORY));
        assertEquals(PanelId.INVENTORY.defaultPosition, s.panel(PanelId.INVENTORY).position());
        assertTrue(s.isEnabled(PanelId.EQUIPMENT_LEFT));
    }
}
