package com.ikikodstudio.ekrandaenvanter.gametest.legacy;

import com.ikikodstudio.ekrandaenvanter.EkrandaEnvanter;
import com.ikikodstudio.ekrandaenvanter.core.PanelId;
import com.ikikodstudio.ekrandaenvanter.gametest.LeakDiff;
import com.ikikodstudio.ekrandaenvanter.gametest.TestItems;
import com.ikikodstudio.ekrandaenvanter.gametest.compat.LegacyCompat;
import com.ikikodstudio.ekrandaenvanter.hud.HudRenderer;
import com.mojang.blaze3d.platform.NativeImage;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Screenshot;
import net.minecraft.world.effect.MobEffects;

/**
 * gametest/HudLeakTest'in 1.21–1.21.3 karşılığı: paneller açık/kapalı iki kare, fark panel alanı dışındaysa sızıntı.
 * Kareler sabit kalsın diye dünya durdurulur (/tick freeze), el sallanması ve bulutlar kapalıdır.
 */
final class LegacyLeakTest {
    private static final int FRAMES = 30;

    private record Config(String name, Set<PanelId> panels) {}

    private LegacyLeakTest() {}

    static void run(LegacyContext ctx) {
        ctx.command("clear @a");
        for (int i = 0; i < TestItems.LEAK_INVENTORY.length; i++) {
            ctx.item("inventory." + (i * 3), TestItems.LEAK_INVENTORY[i]);
        }
        ctx.item("hotbar.0", "minecraft:bow[minecraft:damage=300]");
        ctx.item("weapon.offhand", "minecraft:shield[minecraft:damage=100]");
        ctx.item("armor.head", "minecraft:iron_helmet[minecraft:damage=40]");
        ctx.item("armor.chest", "minecraft:diamond_chestplate");
        ctx.item("armor.legs", "minecraft:golden_leggings[minecraft:damage=60]");
        ctx.item("armor.feet", "minecraft:leather_boots[minecraft:damage=10]");
        // 1.21.5'te SPEED/STRENGTH adını aldı; bu düzenek yalnızca daha eski sürümlerde derlenir
        ctx.effect(MobEffects.MOVEMENT_SPEED, 600, 1);
        ctx.effect(MobEffects.DAMAGE_BOOST, 600, 0);
        // Elde yeni eşya → kısayol çubuğu üstünde adı ~2 sn görünüp söner; ölçüme karışmasın
        ctx.waitTicks(80);
        ctx.command("tick freeze");
        ctx.waitTicks(5);

        List<Config> configs = List.of(
                new Config("kontrol-hicbiri", EnumSet.noneOf(PanelId.class)),
                new Config("yalniz-envanter", EnumSet.of(PanelId.INVENTORY)),
                new Config("yalniz-ekipman", EnumSet.of(PanelId.EQUIPMENT_LEFT, PanelId.EQUIPMENT_RIGHT)),
                new Config("yalniz-efekt", EnumSet.of(PanelId.EFFECTS)),
                new Config("yalniz-sayaclar", EnumSet.of(PanelId.ARROWS, PanelId.EMPTY_SLOTS)),
                new Config("hepsi", EnumSet.allOf(PanelId.class)));
        List<String> failures = new ArrayList<>();
        for (Config config : configs) {
            int leaks = measure(ctx, config, failures);
            LegacyTestRunner.LOG.info("[sızıntı] {}: {}/{} karede panel dışına çizim", config.name(), leaks, FRAMES);
        }
        ctx.setPanels(EnumSet.allOf(PanelId.class));
        ctx.command("tick unfreeze");
        if (!failures.isEmpty()) {
            throw new AssertionError("Panel dışına çizim (sızıntı) bulundu:\n" + String.join("\n", failures));
        }
    }

    private record Shot(NativeImage image, List<HudRenderer.Rect> rects, int guiScale) {}

    private static int measure(LegacyContext ctx, Config config, List<String> failures) {
        int leaks = 0;
        boolean recorded = false;
        for (int frame = 0; frame < FRAMES; frame++) {
            ctx.waitTick();
            ctx.run(LegacyCompat::clearToastsAndChat);
            ctx.setPanels(config.panels());
            ctx.waitFrames(2);
            // Görüntü ve panel alanları aynı karede okunur
            Shot on = ctx.compute(mc -> new Shot(
                    Screenshot.takeScreenshot(mc.getMainRenderTarget()),
                    EkrandaEnvanter.HUD.lastRects(),
                    (int) Math.round((double) mc.getWindow().getGuiScale())));
            ctx.setPanels(EnumSet.noneOf(PanelId.class));
            ctx.waitFrames(2);
            NativeImage off = ctx.grab();

            if (on.rects().size() != config.panels().size()) {
                on.image().close();
                off.close();
                throw new AssertionError(config.name() + ": " + config.panels().size() + " panel açık ama "
                        + on.rects().size() + " panel çizildi");
            }
            LeakDiff.Diff diff = LeakDiff.compare(on.image(), off, on.rects(), on.guiScale(), LegacyCompat::argb);
            if (diff.isLeak()) {
                leaks++;
                if (!recorded) {
                    recorded = true;
                    String base = "sizinti-" + config.name() + "-" + frame;
                    java.nio.file.Path evidence = ctx.save(on.image(), base + "-acik");
                    ctx.save(off, base + "-kapali");
                    failures.add(config.name() + ", kare " + frame + ": " + diff.describe() + "; kanıt: " + evidence);
                    continue;
                }
            }
            on.image().close();
            off.close();
        }
        return leaks;
    }
}
