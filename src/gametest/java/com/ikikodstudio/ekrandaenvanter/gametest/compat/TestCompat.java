package com.ikikodstudio.ekrandaenvanter.gametest.compat;

import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;

/** Oyun testlerinde sürümden sürüme değişen küçük çağrılar (ana koddaki compat/ paketinin test karşılığı). */
public final class TestCompat {
    private TestCompat() {}

    // 1.21.5: Mojang adları MOVEMENT_SPEED → SPEED, DAMAGE_BOOST → STRENGTH
    //? if >=1.21.5 {
    public static final Holder<MobEffect> SPEED = MobEffects.SPEED;
    public static final Holder<MobEffect> STRENGTH = MobEffects.STRENGTH;
    //?} else {
    /*public static final Holder<MobEffect> SPEED = MobEffects.MOVEMENT_SPEED;
    public static final Holder<MobEffect> STRENGTH = MobEffects.DAMAGE_BOOST;
    *///?}

    /** Başarım bildirimlerini ve sohbet satırlarını temizler (görüntüleri ve sızıntı ölçümünü bozmasınlar). */
    public static void clearToastsAndChat(Minecraft mc) {
        // 26.2: bildirimler ve sohbet Gui/Hud altına taşındı (önceden Minecraft.getToastManager(), gui.getChat())
        //? if >=26.2 {
        mc.gui.toastManager().clear();
        mc.gui.hud.getChat().clearMessages(false);
        //?} else {
        /*mc.getToastManager().clear();
        mc.gui.getChat().clearMessages(false);
        *///?}
    }

    /** Oyuncunun çevresindeki parçalar çizilene kadar bekler. */
    public static void waitForChunksRender(TestSingleplayerContext world) {
        // Fabric oyun testi API'si: 26.2 getConnection(), 26.1 getClientLevel(), 1.21.x getClientWorld()
        //? if >=26.2 {
        world.getConnection().waitForChunksRender();
        //?} else if >=26.1 {
        /*world.getClientLevel().waitForChunksRender();
        *///?} else {
        /*world.getClientWorld().waitForChunksRender();
        *///?}
    }

    /** Kısmi tik 0'a sabitlenir: el sallanması, bulutlar vb. iki kare arasında gerçek zamana göre değişmesin. */
    public static TestScreenshotOptions withFixedPartialTick(TestScreenshotOptions options) {
        // 26.1: withTickDelta → withDeltaTicks
        //? if >=26.1 {
        return options.withDeltaTicks(0f);
        //?} else {
        /*return options.withTickDelta(0f);
        *///?}
    }
}
