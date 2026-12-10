package com.ikikodstudio.ekrandaenvanter.fabric;

import com.ikikodstudio.ekrandaenvanter.EkrandaEnvanter;
import com.ikikodstudio.ekrandaenvanter.compat.GuiCanvas;
import com.ikikodstudio.ekrandaenvanter.compat.McCompat;
import com.ikikodstudio.ekrandaenvanter.input.ModKeys;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

/** Fabric istemci giriş noktası. Yükleyiciye özel kod yalnızca bu pakette bulunur. */
public final class EkrandaEnvanterFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EkrandaEnvanter.init(FabricLoader.getInstance().getConfigDir());

        // 26.1+: KeyMappingHelper (önceden KeyBindingHelper)
        for (KeyMapping key : ModKeys.create()) {
            KeyMappingHelper.registerKeyMapping(key);
        }
        ClientTickEvents.END_CLIENT_TICK.register(ModKeys::tick);

        // Nişangâhtan ÖNCE çizilir: oyun nişangâhı ters renkle panelin üstüne çizer, ortadaki yuva dolu olsa
        // bile nişangâh görünür kalır. 26.1–26.3: HudElement.extractRenderState(GuiGraphicsExtractor, DeltaTracker)
        HudElementRegistry.attachElementBefore(VanillaHudElements.CROSSHAIR, McCompat.id("panels"), (graphics, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            EkrandaEnvanter.HUD.render(mc, new GuiCanvas(graphics, mc.font));
        });

        // "Oyunun kendi efekt simgelerini gizle" ayarı: vanilya efekt öğesini ayara bağlı sarmalayıcıyla değiştir
        HudElementRegistry.replaceElement(VanillaHudElements.MOB_EFFECTS, vanilla -> (graphics, delta) -> {
            if (!EkrandaEnvanter.settings().hideVanillaEffects) {
                vanilla.extractRenderState(graphics, delta);
            }
        });
    }
}
