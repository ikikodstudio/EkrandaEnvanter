package com.ikikodstudio.ekrandaenvanter.gametest;

import com.ikikodstudio.ekrandaenvanter.EkrandaEnvanter;
import com.ikikodstudio.ekrandaenvanter.gametest.compat.TestCompat;
import com.ikikodstudio.ekrandaenvanter.core.PanelId;
import com.ikikodstudio.ekrandaenvanter.hud.HudRenderer;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Ekranda panel dışı yabancı şekil denetimi (altın pantolon + diğer zırhlar + elde yay, birçok kare).
 *
 * Her karede art arda iki görüntü çekilir: A = paneller açık, B = paneller kapalı. Sahne durağandır, yani iki görüntü
 * arasındaki fark yalnızca panel dikdörtgenlerinin (+ gölge/yanıp sönme payı) içinde olabilir. Dışarıdaki her fark
 * (ör. büyük tek renkli bir şekil) testi düşürür; hata mesajı farkın alanını ve baskın rengini verir.
 *
 * "kontrol-hicbiri": iki görüntüde de paneller kapalı. Burada fark çıkarsa kaynak bizim çizimimiz değil, sahnedir.
 * Sahne neden durağan olmalı: oyuncunun kendi efekt parçacıkları (vanilya) birinci şahısta kameranın önünden geçer
 * ve dev, tek renkli halkalar olarak görünür. Bu yüzden efektler parçacıksız verilir (TestEffects).
 */
public final class HudLeakTest implements FabricClientGameTest {
    private static final Logger LOG = LoggerFactory.getLogger("ekrandaenvanter/sizinti-testi");
    private static final int FRAMES = 30;

    private record Config(String name, Set<PanelId> panels) {}

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            TestServerContext server = world.getServer();
            server.runCommand("time set noon");
            server.runCommand("weather clear");
            server.runCommand("gamemode survival @a");
            TestCompat.waitForChunksRender(world);
            setUp(server);
            // Elde yeni eşya → kısayol çubuğu üstünde adı ~2 sn görünüp söner; ölçüme karışmasın
            context.waitTicks(80);

            // Panel grupları ayrı ayrı da denenir: sorun çıkarsa hangisi olduğu günlükten okunur
            List<Config> configs = List.of(
                    new Config("kontrol-hicbiri", EnumSet.noneOf(PanelId.class)),
                    new Config("yalniz-envanter", EnumSet.of(PanelId.INVENTORY)),
                    new Config("yalniz-ekipman", EnumSet.of(PanelId.EQUIPMENT_LEFT, PanelId.EQUIPMENT_RIGHT)),
                    new Config("yalniz-efekt", EnumSet.of(PanelId.EFFECTS)),
                    new Config("yalniz-sayaclar", EnumSet.of(PanelId.ARROWS, PanelId.EMPTY_SLOTS)),
                    new Config("hepsi", EnumSet.allOf(PanelId.class)));
            List<String> failures = new ArrayList<>();
            for (Config config : configs) {
                int leaks = measure(context, config, failures);
                LOG.info("[sızıntı] {}: {}/{} karede panel dışına çizim", config.name(), leaks, FRAMES);
            }
            setPanels(context, EnumSet.allOf(PanelId.class));
            if (!failures.isEmpty()) {
                throw new AssertionError("Panel dışına çizim (sızıntı) bulundu:\n" + String.join("\n", failures));
            }
        }
    }

    private static void setUp(TestServerContext server) {
        server.runCommand("clear @a");
        for (int i = 0; i < TestItems.LEAK_INVENTORY.length; i++) {
            server.runCommand("item replace entity @a inventory." + (i * 3) + " with " + TestItems.LEAK_INVENTORY[i]);
        }
        server.runCommand("item replace entity @a hotbar.0 with minecraft:bow[minecraft:damage=300]");
        server.runCommand("item replace entity @a weapon.offhand with minecraft:shield[minecraft:damage=100]");
        server.runCommand("item replace entity @a armor.head with minecraft:iron_helmet[minecraft:damage=40]");
        server.runCommand("item replace entity @a armor.chest with minecraft:diamond_chestplate");
        server.runCommand("item replace entity @a armor.legs with minecraft:golden_leggings[minecraft:damage=60]");
        server.runCommand("item replace entity @a armor.feet with minecraft:leather_boots[minecraft:damage=10]");
        TestEffects.give(server, TestCompat.SPEED, 600, 1);    // parçacıksız (yukarıdaki açıklama)
        TestEffects.give(server, TestCompat.STRENGTH, 600, 0);
    }

    /** Bu yapılandırmada FRAMES kare dener; sızıntılı kare sayısını döndürür, ilk kanıtı failures'a ekler. */
    private static int measure(ClientGameTestContext context, Config config, List<String> failures) {
        int leaks = 0;
        boolean recorded = false;
        for (int frame = 0; frame < FRAMES; frame++) {
            context.waitTick();
            // Gerçek zamanla kayan başarım bildirimleri ve sohbet iki kare arasında değişir; ölçümü bozmasın
            context.runOnClient(TestCompat::clearToastsAndChat);
            setPanels(context, config.panels());
            Path on = shot(context, config.name() + "-" + frame + "-acik");
            List<HudRenderer.Rect> rects = context.computeOnClient(mc -> EkrandaEnvanter.HUD.lastRects());
            // getGuiScale(): 1.21.6+ int, öncesinde double; ikisinde de derlenen biçim
            int guiScale = context.computeOnClient(mc -> (int) Math.round((double) mc.getWindow().getGuiScale()));
            // Açılan her panel gerçekten çizilmiş olmalı (ör. efekt simgesi gizliyse efekt paneli boş kalır, test anlamsızlaşır)
            if (rects.size() != config.panels().size()) {
                throw new AssertionError(config.name() + ": " + config.panels().size() + " panel açık ama "
                        + rects.size() + " panel çizildi");
            }
            setPanels(context, EnumSet.noneOf(PanelId.class));
            Path off = shot(context, config.name() + "-" + frame + "-kapali");

            LeakDiff.Diff diff = LeakDiff.compare(on, off, rects, guiScale, NativeImage::getPixel);
            if (diff.isLeak()) {
                leaks++;
                if (!recorded) {
                    recorded = true;
                    failures.add(config.name() + ", kare " + frame + ": " + diff.describe() + "; kanıt: " + on);
                    continue; // kanıt görüntülerini sakla
                }
            }
            deleteQuietly(on);
            deleteQuietly(off);
        }
        return leaks;
    }

    private static void setPanels(ClientGameTestContext context, Set<PanelId> enabled) {
        context.runOnClient(mc -> {
            for (PanelId id : PanelId.values()) EkrandaEnvanter.settings().setEnabled(id, enabled.contains(id));
        });
    }

    private static Path shot(ClientGameTestContext context, String name) {
        // Kısmi tik sabit: aksi halde el sallanması, bulutlar vb. gerçek zamana göre iki kare arasında değişir
        return context.takeScreenshot(TestCompat.withFixedPartialTick(TestScreenshotOptions.of("sizinti-" + name).disableCounterPrefix()));
    }

    private static void deleteQuietly(Path p) {
        try {
            Files.deleteIfExists(p);
        } catch (IOException ignored) {
            // test çıktısı; silinemezse önemli değil
        }
    }
}
