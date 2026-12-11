package com.ikikodstudio.ekrandaenvanter.gametest.compat;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.GameRules;

/**
 * 1.21–1.21.3 test düzeneğinin (gametest/legacy) sürüme özel parçaları.
 * Yalnızca 1.21.4'ten eski düğümlerde derlenir (build.gradle.kts); 1.21 ile 1.21.2 arasındaki farklar burada.
 */
public final class LegacyCompat {
    private LegacyCompat() {}

    public static GameRules gameRules() {
        // 1.21.2: GameRules özellik bayraklarını ister
        //? if >=1.21.2 {
        return new GameRules(FeatureFlags.DEFAULT_FLAGS);
        //?} else {
        /*return new GameRules();
        *///?}
    }

    /** Pikseli 0xAARRGGBB olarak okur. */
    public static int argb(NativeImage image, int x, int y) {
        // 1.21.2: getPixel ARGB döndürür; önceki getPixelRGBA bellek sırasıyla ABGR
        //? if >=1.21.2 {
        return image.getPixel(x, y);
        //?} else {
        /*int abgr = image.getPixelRGBA(x, y);
        return (abgr & 0xFF00FF00) | ((abgr & 0xFF) << 16) | ((abgr >> 16) & 0xFF);
        *///?}
    }

    public static void clearToastsAndChat(Minecraft mc) {
        // 1.21.2: bildirimler ToastManager'a taşındı (önceden ToastComponent, getToasts())
        //? if >=1.21.2 {
        mc.getToastManager().clear();
        //?} else {
        /*mc.getToasts().clear();
        *///?}
        mc.gui.getChat().clearMessages(false);
    }
}
