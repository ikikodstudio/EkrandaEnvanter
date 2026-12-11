package com.ikikodstudio.ekrandaenvanter.compat;

import com.ikikodstudio.ekrandaenvanter.EkrandaEnvanter;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
//? if >=26.2 {
import net.minecraft.client.gui.Hud;
//?} else {
/*import net.minecraft.client.gui.Gui;
*///?}
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
// 1.21.11: Util, net.minecraft → net.minecraft.util paketine taşındı
//? if >=1.21.11 {
import net.minecraft.util.Util;
//?} else {
/*import net.minecraft.Util;
*///?}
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

    /** Efektin 18×18 HUD simgesi. */
    public static Identifier effectSprite(Holder<MobEffect> effect) {
        // 26.2: HUD yöntemleri Gui'den ayrı Hud sınıfına taşındı
        //? if >=26.2 {
        return Hud.getMobEffectSprite(effect);
        //?} else {
        /*return Gui.getMobEffectSprite(effect);
        *///?}
    }

    /** Kalan süre ("1:23", sonsuzsa oyunun kendi "∞" çevirisi), sunucunun tik hızına göre. */
    public static Component effectDuration(MobEffectInstance effect, Minecraft mc) {
        float tickRate = mc.level == null ? 20f : mc.level.tickRateManager().tickrate();
        return MobEffectUtil.formatDuration(effect, 1.0f, tickRate);
    }

    /** F1 ile arayüz gizlendi mi? */
    public static boolean isHudHidden(Minecraft mc) {
        // 26.2: gui.hud.isHidden() (önceden options.hideGui)
        //? if >=26.2 {
        return mc.gui.hud.isHidden();
        //?} else {
        /*return mc.options.hideGui;
        *///?}
    }

    /** Ekran açar ya da (null ile) kapatır. */
    public static void setScreen(Minecraft mc, Screen screen) {
        // 26.2: gui.setScreen (önceden Minecraft.setScreen)
        //? if >=26.2 {
        mc.gui.setScreen(screen);
        //?} else {
        /*mc.setScreen(screen);
        *///?}
    }

    /** Şu an açık ekran (yoksa null). */
    public static Screen screen(Minecraft mc) {
        // 26.2: gui.screen() (önceden Minecraft.screen alanı)
        //? if >=26.2 {
        return mc.gui.screen();
        //?} else {
        /*return mc.screen;
        *///?}
    }

    // 1.21.9: tuş kategorisi KeyMapping.Category nesnesi oldu (önceden düz dil anahtarı).
    // Her iki biçimde de dil anahtarı "key.category.ekrandaenvanter.main".
    //? if >=1.21.9 {
    private static KeyMapping.Category category;
    //?} else {
    /*private static final String category = "key.category." + EkrandaEnvanter.MOD_ID + ".main";
    *///?}

    /** Mod tuşu oluşturur. Ad = dil anahtarı ("key.ekrandaenvanter.…"). */
    public static KeyMapping keyMapping(String name, int keyCode) {
        //? if >=1.21.9 {
        if (category == null) {
            category = KeyMapping.Category.register(id("main"));
        }
        //?}
        // 26.3: InputConstants.Type.KEYSYM → KEYBOARD (SDL'e geçiş)
        //? if >=26.3 {
        /*InputConstants.Type type = InputConstants.Type.KEYBOARD;
        *///?} else {
        InputConstants.Type type = InputConstants.Type.KEYSYM;
        //?}
        return new KeyMapping("key." + EkrandaEnvanter.MOD_ID + "." + name, type, keyCode, category);
    }
}
