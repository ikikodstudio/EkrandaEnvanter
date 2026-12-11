package com.ikikodstudio.ekrandaenvanter.gametest.compat;

import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.Minecraft;

/** Oyun testlerinde sürümden sürüme değişen küçük çağrılar (ana koddaki compat/ paketinin test karşılığı). */
public final class TestCompat {
    private TestCompat() {}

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
}
