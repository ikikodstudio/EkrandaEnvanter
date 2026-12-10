package com.ikikodstudio.ekrandaenvanter.compat;

import com.ikikodstudio.ekrandaenvanter.EkrandaEnvanter;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

/** Sürümden sürüme değişen küçük Minecraft çağrıları. */
public final class McCompat {
    private McCompat() {}

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(EkrandaEnvanter.MOD_ID, path);
    }

    /** Oyunun kendi GUI sprite'ı (ör. "container/slot/helmet"). */
    public static Identifier vanillaSprite(String path) {
        return Identifier.withDefaultNamespace(path);
    }

    /** Yanıp sönme zamanlaması için oyun saati (ms). */
    public static long millis() {
        return Util.getMillis();
    }

    /** F1 ile arayüz gizlendi mi? (26.2: gui.hud.isHidden(); eski sürümlerde options.hideGui) */
    public static boolean isHudHidden(Minecraft mc) {
        return mc.gui.hud.isHidden();
    }

    private static KeyMapping.Category category;

    /**
     * Mod tuşu oluşturur. Ad = dil anahtarı ("key.ekrandaenvanter.…").
     * 1.21.9+: KeyMapping.Category nesnesi (dil anahtarı "key.category.ekrandaenvanter.main");
     * eski sürümlerde kategori düz metin anahtarıdır.
     */
    public static KeyMapping keyMapping(String name, int keyCode) {
        if (category == null) {
            category = KeyMapping.Category.register(id("main"));
        }
        return new KeyMapping("key." + EkrandaEnvanter.MOD_ID + "." + name, InputConstants.Type.KEYSYM, keyCode, category);
    }
}
