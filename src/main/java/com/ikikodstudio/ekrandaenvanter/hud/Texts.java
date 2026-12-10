package com.ikikodstudio.ekrandaenvanter.hud;

import net.minecraft.network.chat.Component;

/** Panellerdeki kısa yazılar. Biçimler dil dosyasından gelir (ör. Türkçede yüzde işareti başta: %85). */
public final class Texts {
    private Texts() {}

    public static Component percent(int percent) {
        return Component.translatable("ekrandaenvanter.hud.percent", percent);
    }

    /** Yalnızca rakam; çevrilecek metin içermez. */
    public static Component number(int n) {
        return Component.literal(Integer.toString(n));
    }

    public static Component infinite() {
        return Component.translatable("ekrandaenvanter.hud.infinite");
    }
}
