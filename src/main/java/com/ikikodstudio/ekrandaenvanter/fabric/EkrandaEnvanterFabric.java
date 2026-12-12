package com.ikikodstudio.ekrandaenvanter.fabric;

import com.ikikodstudio.ekrandaenvanter.EkrandaEnvanter;
import com.ikikodstudio.ekrandaenvanter.compat.GuiCanvas;
import com.ikikodstudio.ekrandaenvanter.compat.McCompat;
import com.ikikodstudio.ekrandaenvanter.core.DrawnAreas;
import com.ikikodstudio.ekrandaenvanter.input.ModKeys;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
// 26.1: KeyMappingHelper (önceden KeyBindingHelper)
//? if >=26.1 {
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
//?} else {
/*import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
*///?}
// HUD kaydı: 1.21.6+ HudElementRegistry, 1.21.4–1.21.5 katmanlar, 1.21–1.21.3 mixin (fabric/mixin/GuiMixin)
//? if >=1.21.6 {
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
//?} else if >=1.21.4 {
/*import net.fabricmc.fabric.api.client.rendering.v1.HudLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.IdentifiedLayer;
*///?}
//? if >=26.4 {
/*import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
*///?}

/** Fabric istemci giriş noktası. Yükleyiciye özel kod yalnızca bu pakette bulunur. */
public final class EkrandaEnvanterFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EkrandaEnvanter.init(FabricLoader.getInstance().getConfigDir());

        for (KeyMapping key : ModKeys.create()) {
            //? if >=26.1 {
            KeyMappingHelper.registerKeyMapping(key);
            //?} else {
            /*KeyBindingHelper.registerKeyBinding(key);
            *///?}
        }
        ClientTickEvents.END_CLIENT_TICK.register(ModKeys::tick);

        registerHud();
        shareDrawnAreas();
    }

    /**
     * Başka modlar (ör. Ekranda Büyüler) için o karede çizilen alanlar: ObjectShare'e bir kez konan
     * {@code Supplier<Map<String, Object>>} (biçim: PLAN.md §9.2, docs/objectshare.md).
     */
    private static void shareDrawnAreas() {
        Object previous = FabricLoader.getInstance().getObjectShare().put(DrawnAreas.KEY, EkrandaEnvanter.HUD.drawn());
        if (previous != null) {
            EkrandaEnvanter.LOGGER.warn("[{}] ObjectShare anahtarı {} zaten doluydu; değiştirildi.",
                    EkrandaEnvanter.MOD_ID, DrawnAreas.KEY);
        }
    }

    /** Panelleri çizer (1.21–1.21.3'te fabric/mixin/GuiMixin de çağırır). */
    public static void renderPanels(GuiGraphicsExtractor graphics) {
        Minecraft mc = Minecraft.getInstance();
        EkrandaEnvanter.HUD.render(mc, new GuiCanvas(graphics, mc.font));
    }

    /** "Oyunun kendi efekt simgelerini gizle" ayarı kapalıysa vanilya efekt göstergesi çizilir. */
    public static boolean showVanillaEffects() {
        return !EkrandaEnvanter.settings().hideVanillaEffects;
    }

    /**
     * Paneller nişangâhtan ÖNCE çizilir: oyun nişangâhı ters renkle panelin üstüne çizer, ortadaki yuva dolu olsa
     * bile nişangâh görünür kalır. Vanilya efekt göstergesi, ayara bağlı bir sarmalayıcıyla değiştirilir.
     */
    private static void registerHud() {
        //? if >=26.4 {
        /*// 26.4: HudElement.extractRenderState(GuiGraphicsExtractor) + ayrı update(DeltaTracker)
        HudElementRegistry.attachElementBefore(VanillaHudElements.CROSSHAIR, McCompat.id("panels"),
                EkrandaEnvanterFabric::renderPanels);
        // update() her zaman iletilir (vanilya öğesinin iç durumu güncel kalsın), yalnızca çizim atlanır
        HudElementRegistry.replaceElement(VanillaHudElements.MOB_EFFECTS, vanilla -> new HudElement() {
            @Override
            public void update(DeltaTracker delta) {
                vanilla.update(delta);
            }

            @Override
            public void extractRenderState(GuiGraphicsExtractor graphics) {
                if (showVanillaEffects()) vanilla.extractRenderState(graphics);
            }
        });
        *///?} else if >=26.1 {
        // 26.1–26.3: HudElement.extractRenderState(GuiGraphicsExtractor, DeltaTracker)
        HudElementRegistry.attachElementBefore(VanillaHudElements.CROSSHAIR, McCompat.id("panels"),
                (graphics, delta) -> renderPanels(graphics));
        HudElementRegistry.replaceElement(VanillaHudElements.MOB_EFFECTS, vanilla -> (graphics, delta) -> {
            if (showVanillaEffects()) vanilla.extractRenderState(graphics, delta);
        });
        //?} else if >=1.21.6 {
        /*// 1.21.6–1.21.11: HudElement.render(GuiGraphics, DeltaTracker); efekt öğesinin adı STATUS_EFFECTS
        HudElementRegistry.attachElementBefore(VanillaHudElements.CROSSHAIR, McCompat.id("panels"),
                (graphics, delta) -> renderPanels(graphics));
        HudElementRegistry.replaceElement(VanillaHudElements.STATUS_EFFECTS, vanilla -> (graphics, delta) -> {
            if (showVanillaEffects()) vanilla.render(graphics, delta);
        });
        *///?} else if >=1.21.4 {
        /*// 1.21.4–1.21.5: katmanlı HUD (HudLayerRegistrationCallback, IdentifiedLayer)
        HudLayerRegistrationCallback.EVENT.register(layers -> {
            layers.attachLayerBefore(IdentifiedLayer.CROSSHAIR, McCompat.id("panels"),
                    (graphics, delta) -> renderPanels(graphics));
            layers.replaceLayer(IdentifiedLayer.STATUS_EFFECTS, vanilla -> IdentifiedLayer.of(vanilla.id(),
                    (graphics, delta) -> {
                        if (showVanillaEffects()) vanilla.render(graphics, delta);
                    }));
        });
        *///?} else {
        /*// 1.21–1.21.3: Fabric'in HudRenderCallback'i her şeyden sonra çizer (nişangâhın üstüne);
        // bu yüzden kayıt fabric/mixin/GuiMixin içinde (nişangâhtan önceki katman + efekt göstergesi)
        *///?}
    }
}
