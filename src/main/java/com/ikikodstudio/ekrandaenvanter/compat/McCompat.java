package com.ikikodstudio.ekrandaenvanter.compat;

import com.ikikodstudio.ekrandaenvanter.EkrandaEnvanter;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;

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

    /** Efektin 18×18 HUD simgesi (26.2: Hud.getMobEffectSprite; 1.21.x'te Gui sınıfındaydı). */
    public static Identifier effectSprite(Holder<MobEffect> effect) {
        return Hud.getMobEffectSprite(effect);
    }

    /** Kalan süre ("1:23", sonsuzsa oyunun kendi "∞" çevirisi), sunucunun tik hızına göre. */
    public static Component effectDuration(MobEffectInstance effect, Minecraft mc) {
        float tickRate = mc.level == null ? 20f : mc.level.tickRateManager().tickrate();
        return MobEffectUtil.formatDuration(effect, 1.0f, tickRate);
    }

    /** F1 ile arayüz gizlendi mi? (26.2: gui.hud.isHidden(); eski sürümlerde options.hideGui) */
    public static boolean isHudHidden(Minecraft mc) {
        return mc.gui.hud.isHidden();
    }

    /** Ekran açar ya da (null ile) kapatır. 26.2: gui.setScreen (önceden Minecraft.setScreen). */
    public static void setScreen(Minecraft mc, Screen screen) {
        mc.gui.setScreen(screen);
    }

    /** Şu an açık ekran (yoksa null). */
    public static Screen screen(Minecraft mc) {
        return mc.gui.screen();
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
        // 26.3: InputConstants.Type.KEYSYM → KEYBOARD (SDL'e geçiş)
        //? if >=26.3 {
        /*InputConstants.Type type = InputConstants.Type.KEYBOARD;
        *///?} else {
        InputConstants.Type type = InputConstants.Type.KEYSYM;
        //?}
        return new KeyMapping("key." + EkrandaEnvanter.MOD_ID + "." + name, type, keyCode, category);
    }
}
