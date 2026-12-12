package com.ikikodstudio.ekrandaenvanter.gametest;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Ekranda Büyüler v0.2.0'ın Ekranda Envanter okuyucusunun BİREBİR kopyası (EB: core/ForeignPanels +
 * core/InventoryArea + compat/InventoryModPanels). DEĞİŞTİRME: amacı, eski EB'nin yansıtmayla okuduğu
 * sınıf/alan/metot adlarının ve anlamının (PLAN.md §9.3) bozulmadığını her sürümde denetlemek.
 */
public final class EbV020Reader {
    public record Panel(String id, int x, int y, int width, int height) {}

    public record Box(int left, int top, int right, int bottom) {}

    static final String EE_CLASS = "com.ikikodstudio.ekrandaenvanter.EkrandaEnvanter";
    public static final int COLUMNS = 9, ROWS = 3, SLOT = 18, SIZE_W = 160, SIZE_H = 52;

    private Throwable failure;
    private Object holder;
    private Method list;
    private Class<?> rectClass;
    private Method[] accessors;

    public Throwable failure() {
        return failure;
    }

    /** ForeignPanels.read(): son karede çizilen paneller (yer tutucular hariç); okunamazsa boş. */
    public List<Panel> read() {
        if (failure != null) return List.of();
        try {
            if (list == null) {
                Class<?> owner = Class.forName(EE_CLASS, true, EbV020Reader.class.getClassLoader());
                holder = owner.getField("HUD").get(null);
                list = holder.getClass().getMethod("lastRects");
            }
            List<Panel> out = new ArrayList<>();
            for (Object r : (List<?>) list.invoke(holder)) {
                Method[] m = accessors(r.getClass());
                if ((boolean) m[5].invoke(r)) continue;
                out.add(new Panel(String.valueOf(m[0].invoke(r)), (int) m[1].invoke(r), (int) m[2].invoke(r),
                        (int) m[3].invoke(r), (int) m[4].invoke(r)));
            }
            return out;
        } catch (Exception | LinkageError e) {
            failure = e;
            return List.of();
        }
    }

    private Method[] accessors(Class<?> c) throws NoSuchMethodException {
        if (c != rectClass) {
            String[] names = {"id", "x", "y", "width", "height", "placeholder"};
            Method[] m = new Method[names.length];
            for (int i = 0; i < names.length; i++) m[i] = c.getMethod(names[i]);
            accessors = m;
            rectClass = c;
        }
        return accessors;
    }

    /** InventoryArea.drawnArea(): dolu yuvaları kapsayan TEK dikdörtgen; hiç dolu yuva yoksa null. */
    public static Box drawnArea(Panel panel, boolean[] occupied) {
        int minCol = COLUMNS, maxCol = -1, minRow = ROWS, maxRow = -1;
        for (int i = 0; i < Math.min(occupied.length, COLUMNS * ROWS); i++) {
            if (!occupied[i]) continue;
            int row = i / COLUMNS, col = i % COLUMNS;
            minCol = Math.min(minCol, col);
            maxCol = Math.max(maxCol, col);
            minRow = Math.min(minRow, row);
            maxRow = Math.max(maxRow, row);
        }
        if (maxRow < 0) return null;
        double sx = panel.width() / (double) SIZE_W, sy = panel.height() / (double) SIZE_H;
        return new Box(
                panel.x() + (int) Math.floor(minCol * SLOT * sx),
                panel.y() + (int) Math.floor(minRow * SLOT * sy),
                panel.x() + (int) Math.ceil((maxCol * SLOT + SLOT) * sx),
                panel.y() + (int) Math.ceil((maxRow * SLOT + SLOT) * sy));
    }
}
