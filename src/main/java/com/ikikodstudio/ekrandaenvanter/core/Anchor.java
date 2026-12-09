package com.ikikodstudio.ekrandaenvanter.core;

/**
 * Panelin konumunun bağlı olduğu ekran noktası (3×3 ızgara).
 * Pencere boyutu veya GUI ölçeği değişince panel bu noktaya göre yerini korur.
 */
public enum Anchor {
    TOP_LEFT(0, 0), TOP_CENTER(1, 0), TOP_RIGHT(2, 0),
    MIDDLE_LEFT(0, 1), CENTER(1, 1), MIDDLE_RIGHT(2, 1),
    BOTTOM_LEFT(0, 2), BOTTOM_CENTER(1, 2), BOTTOM_RIGHT(2, 2);

    /** 0 = sol, 1 = orta, 2 = sağ */
    public final int column;
    /** 0 = üst, 1 = orta, 2 = alt */
    public final int row;

    Anchor(int column, int row) {
        this.column = column;
        this.row = row;
    }

    public static Anchor of(int column, int row) {
        for (Anchor a : values()) {
            if (a.column == column && a.row == row) return a;
        }
        throw new IllegalArgumentException("Geçersiz çapa: " + column + "," + row);
    }
}
