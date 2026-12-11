package com.ikikodstudio.ekrandaenvanter.fabric;

import com.ikikodstudio.ekrandaenvanter.EkrandaEnvanter;
import com.ikikodstudio.ekrandaenvanter.compat.GuiCanvas;
import com.ikikodstudio.ekrandaenvanter.compat.McCompat;
import com.ikikodstudio.ekrandaenvanter.input.ModKeys;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
//? if >=26.1 {
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
//?} else {
/*import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
*///?}
//? if >=26.4 {
/*import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?}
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

        for (KeyMapping key : ModKeys.create()) {
            // 26.1: KeyMappingHelper (önceden KeyBindingHelper)
            //? if >=26.1 {
            KeyMappingHelper.registerKeyMapping(key);
            //?} else {
            /*KeyBindingHelper.registerKeyBinding(key);
            *///?}
        }
        ClientTickEvents.END_CLIENT_TICK.register(ModKeys::tick);

        // Nişangâhtan ÖNCE çizilir: oyun nişangâhı ters renkle panelin üstüne çizer, ortadaki yuva dolu olsa
        // bile nişangâh görünür kalır.
        //? if >=26.4 {
        /*// 26.4: HudElement.extractRenderState(GuiGraphicsExtractor) + ayrı update(DeltaTracker)
        HudElementRegistry.attachElementBefore(VanillaHudElements.CROSSHAIR, McCompat.id("panels"), graphics -> {
            Minecraft mc = Minecraft.getInstance();
            EkrandaEnvanter.HUD.render(mc, new GuiCanvas(graphics, mc.font));
        });

        // "Oyunun kendi efekt simgelerini gizle" ayarı: vanilya efekt öğesini ayara bağlı sarmalayıcıyla değiştir.
        // update() her zaman iletilir (vanilya öğesinin iç durumu güncel kalsın), yalnızca çizim atlanır.
        HudElementRegistry.replaceElement(VanillaHudElements.MOB_EFFECTS, vanilla -> new HudElement() {
            @Override
            public void update(DeltaTracker delta) {
                vanilla.update(delta);
            }

            @Override
            public void extractRenderState(GuiGraphicsExtractor graphics) {
                if (!EkrandaEnvanter.settings().hideVanillaEffects) vanilla.extractRenderState(graphics);
            }
        });
        *///?} else if >=26.1 {
        // 26.1–26.3: HudElement.extractRenderState(GuiGraphicsExtractor, DeltaTracker)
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
        //?} else {
        /*// 1.21.6–1.21.11: HudElement.render(GuiGraphics, DeltaTracker); efekt öğesinin adı STATUS_EFFECTS
        HudElementRegistry.attachElementBefore(VanillaHudElements.CROSSHAIR, McCompat.id("panels"), (graphics, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            EkrandaEnvanter.HUD.render(mc, new GuiCanvas(graphics, mc.font));
        });

        HudElementRegistry.replaceElement(VanillaHudElements.STATUS_EFFECTS, vanilla -> (graphics, delta) -> {
            if (!EkrandaEnvanter.settings().hideVanillaEffects) {
                vanilla.render(graphics, delta);
            }
        });
        *///?}
    }
}
