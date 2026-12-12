package com.ikikodstudio.ekrandaenvanter.gametest.mixin;

import com.ikikodstudio.ekrandaenvanter.gametest.compat.WindowCompat;
import com.mojang.blaze3d.platform.Window;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * YALNIZCA OYUN TESTİ (gametest kaynak kümesi; modun jar'ına girmez). Minecraft pencereyi gizli oluşturup sonra
 * gösterir; GLFW varsayılanı FOCUS_ON_SHOW=açık olduğundan uygulama öne gelirdi. Öznitelik pencere oluşunca kapatılır
 * (sürüm farkı WindowCompat içinde; SDL'de gerekmez).
 */
@Mixin(Window.class)
public abstract class WindowFocusMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void ekrandaenvanter$noFocusOnShow(CallbackInfo ci) {
        WindowCompat.windowCreated((Window) (Object) this);
    }
}
