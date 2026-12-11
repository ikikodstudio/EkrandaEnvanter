package com.ikikodstudio.ekrandaenvanter.gametest;

import com.ikikodstudio.ekrandaenvanter.EkrandaEnvanter;
import com.ikikodstudio.ekrandaenvanter.gametest.compat.TestCompat;
import com.ikikodstudio.ekrandaenvanter.core.PanelId;
import com.ikikodstudio.ekrandaenvanter.hud.HudRenderer;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
    /** Panel alanının çevresinde izin verilen pay (GUI pikseli): yazı gölgesi, yanıp sönme karesi. */
    private static final int MARGIN = 2;
    /** Bu kadar pikselden fazla fark dışarıdaysa sızıntı sayılır. */
    private static final int MAX_OUTSIDE_PIXELS = 20;
    /**
     * Kanal başına izin verilen fark. Aynı oyun durumunda çekilen iki karede bile gökyüzü/sis titremesi
     * (dithering) yüzünden piksellerin çoğu 1–3 birim farklıdır (kontrol ölçümü); sızıntı ise çok daha büyük fark verir.
     */
    private static final int TOLERANCE = 16;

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
        String[] inventory = {"minecraft:diamond 64", "minecraft:oak_log 32", "minecraft:arrow 48", "minecraft:torch 64",
                "minecraft:redstone 30", "minecraft:bread 20", "minecraft:emerald 20", "minecraft:glass 64"};
        for (int i = 0; i < inventory.length; i++) {
            server.runCommand("item replace entity @a inventory." + (i * 3) + " with " + inventory[i]);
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

            Diff diff = compare(on, off, rects, guiScale);
            if (diff.outside > MAX_OUTSIDE_PIXELS) {
                leaks++;
                if (!recorded) {
                    recorded = true;
                    failures.add(String.format(
                            "%s, kare %d: panel dışında %d farklı piksel, alan x=%d..%d y=%d..%d (ekran pikseli), "
                                    + "baskın renk #%06X (%%%d); kanıt: %s",
                            config.name(), frame, diff.outside, diff.minX, diff.maxX, diff.minY, diff.maxY,
                            diff.dominantColor(), diff.dominantShare(), on));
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

    private static final class Diff {
        int outside;
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, maxX = -1, maxY = -1;
        /** A görüntüsünde, farklı piksellerin renkleri (RGB → adet). */
        final Map<Integer, Integer> colors = new HashMap<>();

        int dominantColor() {
            return colors.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(0);
        }

        int dominantShare() {
            return outside == 0 ? 0 : colors.getOrDefault(dominantColor(), 0) * 100 / outside;
        }
    }

    private static Diff compare(Path a, Path b, List<HudRenderer.Rect> rects, int guiScale) {
        try (InputStream ia = Files.newInputStream(a); InputStream ib = Files.newInputStream(b);
                NativeImage ima = NativeImage.read(ia); NativeImage imb = NativeImage.read(ib)) {
            Diff d = new Diff();
            for (int y = 0; y < ima.getHeight(); y++) {
                for (int x = 0; x < ima.getWidth(); x++) {
                    int pa = ima.getPixel(x, y); // ARGB
                    if (channelDiff(pa, imb.getPixel(x, y)) <= TOLERANCE) continue;
                    if (insideAny(x / guiScale, y / guiScale, rects)) continue;
                    d.outside++;
                    d.colors.merge(pa & 0xFFFFFF, 1, Integer::sum);
                    d.minX = Math.min(d.minX, x);
                    d.maxX = Math.max(d.maxX, x);
                    d.minY = Math.min(d.minY, y);
                    d.maxY = Math.max(d.maxY, y);
                }
            }
            return d;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /** En büyük renk kanalı farkı (0–255). */
    private static int channelDiff(int p, int q) {
        int max = 0;
        for (int shift = 0; shift <= 16; shift += 8) {
            max = Math.max(max, Math.abs(((p >> shift) & 0xFF) - ((q >> shift) & 0xFF)));
        }
        return max;
    }

    private static boolean insideAny(int gx, int gy, List<HudRenderer.Rect> rects) {
        for (HudRenderer.Rect r : rects) {
            if (gx >= r.x() - MARGIN && gx < r.x() + r.width() + MARGIN
                    && gy >= r.y() - MARGIN && gy < r.y() + r.height() + MARGIN) {
                return true;
            }
        }
        return false;
    }

    private static void deleteQuietly(Path p) {
        try {
            Files.deleteIfExists(p);
        } catch (IOException ignored) {
            // test çıktısı; silinemezse önemli değil
        }
    }
}
