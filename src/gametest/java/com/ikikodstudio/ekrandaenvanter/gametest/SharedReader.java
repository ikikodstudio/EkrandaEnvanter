package com.ikikodstudio.ekrandaenvanter.gametest;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Başka bir modun yapacağı gibi okur: yalnızca ObjectShare ve JDK türleri (Map, List, Number, String), Ekranda
 * Envanter sınıfı kullanılmaz. docs/objectshare.md'deki okuyucu kurallarına uyar (sayılar Number olarak, çağrı
 * try/catch içinde). Yeni EE + yeni EB karışımının EE tarafındaki benzeri.
 */
public final class SharedReader {
    public static final String KEY = "ekrandaenvanter:drawn/v1";

    public record Area(String panel, String part, int slot, int x, int y, int width, int height) {
        public int right() {
            return x + width;
        }

        public int bottom() {
            return y + height;
        }

        public boolean contains(int px, int py) {
            return px >= x && px < x + width && py >= y && py < y + height;
        }
    }

    public record Snapshot(int version, long frame, int screenWidth, int screenHeight, List<Area> areas) {
        public List<Area> of(String panel) {
            return areas.stream().filter(a -> a.panel().equals(panel)).toList();
        }

        public List<Area> slots() {
            return areas.stream().filter(a -> a.part().equals("slot")).toList();
        }
    }

    private final AtomicReference<Supplier<?>> supplier = new AtomicReference<>();

    /** Okuyucu bir kez kaydolur (yükleme sırasından bağımsız); değer konunca bir kez çağrılır. */
    public SharedReader() {
        FabricLoader.getInstance().getObjectShare().whenAvailable(KEY, (k, v) -> {
            if (v instanceof Supplier<?> s) supplier.set(s);
        });
    }

    public boolean available() {
        return supplier.get() != null;
    }

    /** Ham değer (biçim denetimi için). */
    public Object rawValue() {
        return FabricLoader.getInstance().getObjectShare().get(KEY);
    }

    /** Son görüntü; okunamazsa AssertionError (testte okuma hatası saklanmasın). */
    public Snapshot read() {
        Supplier<?> s = supplier.get();
        if (s == null) throw new AssertionError("ObjectShare'de " + KEY + " yok");
        Object value;
        try {
            value = s.get();
        } catch (RuntimeException e) {
            throw new AssertionError("Supplier.get() istisna fırlattı", e);
        }
        if (!(value instanceof Map<?, ?> m)) throw new AssertionError("değer Map değil: " + value);
        List<Area> areas = new ArrayList<>();
        if (!(m.get("areas") instanceof List<?> list)) throw new AssertionError("areas List değil: " + m.get("areas"));
        for (Object o : list) {
            if (!(o instanceof Map<?, ?> a)) throw new AssertionError("alan Map değil: " + o);
            areas.add(new Area((String) a.get("panel"), (String) a.get("part"),
                    a.get("slot") instanceof Number n ? n.intValue() : -1,
                    num(a, "x"), num(a, "y"), num(a, "width"), num(a, "height")));
        }
        return new Snapshot(num(m, "version"), ((Number) m.get("frame")).longValue(),
                num(m, "screenWidth"), num(m, "screenHeight"), List.copyOf(areas));
    }

    private static int num(Map<?, ?> m, String key) {
        if (!(m.get(key) instanceof Number n)) throw new AssertionError(key + " sayı değil: " + m.get(key));
        return n.intValue();
    }
}
