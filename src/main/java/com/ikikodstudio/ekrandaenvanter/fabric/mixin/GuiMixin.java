//? if <1.21.4 {
/*package com.ikikodstudio.ekrandaenvanter.fabric.mixin;

import com.ikikodstudio.ekrandaenvanter.fabric.EkrandaEnvanterFabric;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/^*
 * Yalnızca 1.21–1.21.3 (bu dosya diğer sürümlerde tümüyle yorum satırıdır; mixin listesi de boştur).
 * Fabric'in bu sürümlerdeki HudRenderCallback'i Gui.render'ın SONUNDA çalışır: paneller nişangâhın ve sohbetin
 * üstüne çizilirdi. 1.21.4+'taki "nişangâh katmanından önce" yerleşimin aynısı: nişangâhtan bir önceki katman.
 ^/
@Mixin(Gui.class)
public abstract class GuiMixin {
    @Inject(method = "renderCameraOverlays", at = @At("RETURN"))
    private void ekrandaenvanter$renderPanels(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
        EkrandaEnvanterFabric.renderPanels(graphics);
    }

    /^* "Oyunun kendi efekt simgelerini gizle" ayarı. ^/
    @Inject(method = "renderEffects", at = @At("HEAD"), cancellable = true)
    private void ekrandaenvanter$hideVanillaEffects(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
        if (!EkrandaEnvanterFabric.showVanillaEffects()) ci.cancel();
    }
}
*///?}
