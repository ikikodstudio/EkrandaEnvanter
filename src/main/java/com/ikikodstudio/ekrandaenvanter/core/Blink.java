package com.ikikodstudio.ekrandaenvanter.core;

/** Uyarı yanıp sönmesi: 250 ms yanık, 250 ms sönük (saniyede 2 kez). */
public final class Blink {
    public static final long HALF_PERIOD_MS = 250;

    private Blink() {}

    public static boolean isOn(long millis) {
        return (millis / HALF_PERIOD_MS) % 2 == 0;
    }
}
