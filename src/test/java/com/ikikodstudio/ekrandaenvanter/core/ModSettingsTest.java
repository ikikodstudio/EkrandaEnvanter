package com.ikikodstudio.ekrandaenvanter.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ModSettingsTest {
    @Test
    void varsayilanlar() {
        ModSettings s = ModSettings.defaults();
        assertEquals(10, s.durabilityWarningPercent);
        assertEquals(1.0, s.hudScale);
        assertFalse(s.hideVanillaEffects);
        for (PanelId id : PanelId.values()) {
            assertTrue(s.isEnabled(id), id.key);
            assertEquals(id.defaultPosition, s.panel(id).position());
        }
    }

    @Test
    void araliklarSikistirilir() {
        ModSettings s = new ModSettings();
        s.durabilityWarningPercent = 500;
        s.hudScale = 9;
        s.sanitize();
        assertEquals(ModSettings.WARNING_MAX, s.durabilityWarningPercent);
        assertEquals(ModSettings.SCALE_MAX, s.hudScale);

        s.durabilityWarningPercent = -3;
        s.hudScale = Double.NaN;
        s.sanitize();
        assertEquals(ModSettings.WARNING_MIN, s.durabilityWarningPercent);
        assertEquals(ModSettings.SCALE_DEFAULT, s.hudScale);
    }

    @Test
    void olcekAdimaYuvarlanir() {
        ModSettings s = new ModSettings();
        s.hudScale = 1.137;
        s.sanitize();
        assertEquals(1.15, s.hudScale);
    }

    @Test
    void eksikVeBozukPanellerTamamlanir() {
        ModSettings s = new ModSettings();
        s.panels = null;
        s.sanitize();
        assertEquals(PanelId.values().length, s.panels.size());

        s.panels.get("inventory").anchor = null;
        s.panels.put("bilinmeyen", new ModSettings.Panel());
        s.sanitize();
        assertEquals(PanelId.INVENTORY.defaultPosition, s.panel(PanelId.INVENTORY).position());
        assertFalse(s.panels.containsKey("bilinmeyen"));
    }

    @Test
    void envanterTusuAcKapat() {
        ModSettings s = ModSettings.defaults();
        assertFalse(s.toggle(PanelId.INVENTORY));
        assertFalse(s.isEnabled(PanelId.INVENTORY));
        assertTrue(s.toggle(PanelId.INVENTORY));
    }

    @Test
    void dayaniklilikEsigi() {
        ModSettings s = ModSettings.defaults(); // %10; parametreler: (hasar, en fazla)
        assertTrue(s.isDurabilityLow(90, 100));   // %10 kaldı
        assertFalse(s.isDurabilityLow(89, 100));  // %11 kaldı
        assertTrue(s.isDurabilityLow(100, 100));  // bitti
        assertTrue(s.isDurabilityLow(160, 165));  // demir miğfer, 5 kaldı
        assertFalse(s.isDurabilityLow(0, 0));     // dayanıklılığı olmayan eşya
    }
}
