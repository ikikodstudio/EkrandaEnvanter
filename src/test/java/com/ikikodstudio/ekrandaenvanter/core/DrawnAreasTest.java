package com.ikikodstudio.ekrandaenvanter.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DrawnAreasTest {
    private static final int W = 427, H = 240; // 854×480, GUI ölçeği 2 (oyun testi penceresi)

    @Test
    void anahtarModKimligiyleBaslarVeSurumuTasir() {
        assertTrue(DrawnAreas.KEY.startsWith("ekrandaenvanter:"));
        assertTrue(DrawnAreas.KEY.endsWith("/v" + DrawnAreas.VERSION));
        assertEquals(1, DrawnAreas.VERSION);
    }

    @ParameterizedTest(name = "ölçek {0}: sütun {1}, satır {2}")
    @CsvSource({
        // ölçek, sütun, satır, beklenen x0, y0, x1, y1 (panel 100,50'de)
        "1.0, 0, 0, 100, 50, 118, 68",
        "1.0, 8, 2, 244, 86, 262, 104",
        "0.5, 1, 1, 109, 59, 118, 68",
        "0.5, 8, 2, 172, 68, 181, 77",
        "1.5, 1, 0, 127, 50, 154, 77",
        "1.5, 8, 2, 316, 104, 343, 131",
        "2.0, 8, 2, 388, 122, 424, 158",
        "0.75, 1, 1, 113, 63, 127, 77",
    })
    void yuvaKutusuDisaYuvarlanir(double scale, int col, int row, int x0, int y0, int x1, int y1) {
        DrawnAreas.Frame f = new DrawnAreas.Frame(W, H);
        f.slot("inventory", 9 + row * 9 + col, 100, 50, scale, col * 18, row * 18, 18);
        DrawnAreas.Area a = f.areas().getFirst();
        assertEquals(List.of(x0, y0, x1 - x0, y1 - y0), List.of(a.x(), a.y(), a.width(), a.height()));
        assertEquals(DrawnAreas.PART_SLOT, a.part());
        assertEquals(9 + row * 9 + col, a.slot());
    }

    @Test
    void sonSutunPanelAlaniniAdetGolgesiKadarAsar() {
        // Panel ölçeksiz 160 px; son yuva 144..162 (adet yazısının gölgesi 162'ye kadar iner)
        DrawnAreas.Frame f = new DrawnAreas.Frame(W, H);
        f.slot("inventory", 17, 0, 0, 1.0, 8 * 18, 0, 18);
        assertEquals(162, f.areas().getFirst().x() + f.areas().getFirst().width());
    }

    @ParameterizedTest(name = "ölçek {0}")
    @CsvSource({
        "1.0, 98, 48, 164, 56",
        "1.5, 97, 47, 246, 84",
        "0.5, 99, 49, 82, 28",
    })
    void arkaPlanIkiPikselTasar(double scale, int x, int y, int w, int h) {
        DrawnAreas.Frame f = new DrawnAreas.Frame(W, H);
        f.background("inventory", 100, 50, scale, 160, 52, 2);
        DrawnAreas.Area a = f.areas().getFirst();
        assertEquals(List.of(x, y, w, h), List.of(a.x(), a.y(), a.width(), a.height()));
        assertEquals(DrawnAreas.PART_BACKGROUND, a.part());
        assertEquals(-1, a.slot());
    }

    @Test
    void ekranIcineKirpilirTasanAtilir() {
        DrawnAreas.Frame f = new DrawnAreas.Frame(W, H);
        f.background("effects", 0, 0, 1.0, 40, 20, 2);          // sol üstte: 0,0'dan başlar
        f.slot("inventory", 35, W - 160, H - 52, 1.0, 144, 36, 18); // sağ alt köşe: ekranda biter
        f.panel("arrows", W + 5, 10, 20, 20);                    // tamamen dışarıda: atılır
        f.panel("arrows", 10, 10, 0, 20);                        // genişlik 0: atılır
        List<DrawnAreas.Area> areas = f.areas();
        assertEquals(2, areas.size());
        assertEquals(List.of(0, 0, 42, 22), List.of(areas.get(0).x(), areas.get(0).y(), areas.get(0).width(), areas.get(0).height()));
        DrawnAreas.Area s = areas.get(1);
        assertEquals(W, s.x() + s.width());
        assertEquals(H, s.y() + s.height());
        assertEquals(16, s.width());
    }

    @Test
    void goruntuBicimi() {
        DrawnAreas.Frame f = new DrawnAreas.Frame(W, H);
        f.panel("equipment_left", 27, 166, 42, 54);
        f.slot("inventory", 22, 133, 94, 1.0, 72, 18, 18);
        Map<String, Object> m = DrawnAreas.snapshot(7, W, H, f.areas());
        assertEquals(Integer.valueOf(1), m.get("version"));
        assertEquals(Long.valueOf(7), m.get("frame"));
        assertEquals(Integer.valueOf(W), m.get("screenWidth"));
        assertEquals(Integer.valueOf(H), m.get("screenHeight"));
        List<?> areas = assertInstanceOf(List.class, m.get("areas"));
        assertEquals(Map.of("panel", "equipment_left", "part", "panel", "x", 27, "y", 166, "width", 42, "height", 54),
                areas.get(0));
        assertEquals(Map.of("panel", "inventory", "part", "slot", "slot", 22, "x", 205, "y", 112, "width", 18,
                "height", 18), areas.get(1));
    }

    @Test
    @SuppressWarnings("unchecked")
    void goruntuDegistirilemez() {
        DrawnAreas.Frame f = new DrawnAreas.Frame(W, H);
        f.panel("arrows", 1, 1, 5, 5);
        Map<String, Object> m = DrawnAreas.snapshot(1, W, H, f.areas());
        List<Map<String, Object>> areas = (List<Map<String, Object>>) m.get("areas");
        assertThrows(UnsupportedOperationException.class, () -> m.put("frame", 2L));
        assertThrows(UnsupportedOperationException.class, () -> areas.add(Map.of()));
        assertThrows(UnsupportedOperationException.class, () -> areas.getFirst().put("x", 0));
    }

    @Test
    void yayimciHicNullDondurmezVeKareSayaciArtar() {
        DrawnAreas.Publisher p = new DrawnAreas.Publisher();
        Supplier<Map<String, Object>> s = p; // okuyucu yalnızca Supplier görür
        Map<String, Object> first = s.get();
        assertNotNull(first);
        assertEquals(0L, ((Number) first.get("frame")).longValue());
        assertEquals(List.of(), first.get("areas"));
        assertEquals(1, ((Number) first.get("version")).intValue());

        DrawnAreas.Frame f = new DrawnAreas.Frame(W, H);
        f.panel("empty_slots", 300, 220, 30, 16);
        p.publish(W, H, f.areas());
        assertEquals(1L, ((Number) s.get().get("frame")).longValue());
        assertEquals(1, ((List<?>) s.get().get("areas")).size());

        p.publish(W, H, List.of()); // boş kare (ör. paneller kapalı)
        assertEquals(2L, ((Number) s.get().get("frame")).longValue());
        assertEquals(List.of(), s.get().get("areas"));
        assertEquals(W, ((Number) s.get().get("screenWidth")).intValue());
    }

    @Test
    void eskiGoruntuYeniYayimdanEtkilenmez() {
        DrawnAreas.Publisher p = new DrawnAreas.Publisher();
        DrawnAreas.Frame f = new DrawnAreas.Frame(W, H);
        f.panel("effects", 4, 4, 60, 20);
        p.publish(W, H, f.areas());
        Map<String, Object> held = p.get();
        p.publish(W, H, List.of());
        assertEquals(1, ((List<?>) held.get("areas")).size());
        assertEquals(1L, held.get("frame"));
    }
}
