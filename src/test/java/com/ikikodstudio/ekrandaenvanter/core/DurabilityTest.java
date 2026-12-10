package com.ikikodstudio.ekrandaenvanter.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DurabilityTest {
    @Test
    void yuzde() {
        assertEquals(100, Durability.percent(0, 1561));
        assertEquals(99, Durability.percent(1, 1561));   // 1 hasar bile %100 göstermez
        assertEquals(50, Durability.percent(50, 100));
        assertEquals(3, Durability.percent(160, 165));
        assertEquals(1, Durability.percent(1560, 1561)); // kırılmak üzere ama sağlam
        assertEquals(0, Durability.percent(100, 100));
        assertEquals(100, Durability.percent(0, 0));     // dayanıklılık yok
    }

    @Test
    void renkSeviyesi() {
        assertEquals(Durability.Level.HIGH, Durability.level(100));
        assertEquals(Durability.Level.HIGH, Durability.level(51));
        assertEquals(Durability.Level.MEDIUM, Durability.level(50));
        assertEquals(Durability.Level.MEDIUM, Durability.level(26));
        assertEquals(Durability.Level.LOW, Durability.level(25));
        assertEquals(Durability.Level.LOW, Durability.level(0));
    }

    @Test
    void yanipSonme() {
        assertTrue(Blink.isOn(0));
        assertTrue(Blink.isOn(249));
        assertFalse(Blink.isOn(250));
        assertFalse(Blink.isOn(499));
        assertTrue(Blink.isOn(500));
    }
}
