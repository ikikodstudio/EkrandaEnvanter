package com.ikikodstudio.ekrandaenvanter.gametest.legacy;

import com.ikikodstudio.ekrandaenvanter.gametest.ScreenshotAreas;
import com.ikikodstudio.ekrandaenvanter.gametest.compat.LegacyCompat;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicLong;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 1.21–1.21.3 için istemci testi (Fabric'in oyun testi API'si bu sürümlerde yok).
 * Yalnızca Loom'un runClientGameTest görevinde (fabric.client.gametest özelliği) çalışır:
 * düz bir dünya kurar, 1.21.4+ testleriyle aynı senaryoları oynatır, görüntüleri screenshots/ altına yazar,
 * sonunda oyunu kapatır. Hata olursa çıkış kodu 1 (Gradle görevi başarısız olur).
 */
public final class LegacyTestRunner implements ClientModInitializer {
    static final Logger LOG = LoggerFactory.getLogger("ekrandaenvanter/eski-test");
    private static final long WATCHDOG_MS = 20 * 60_000;
    private static final AtomicLong TICKS = new AtomicLong();
    private static final AtomicLong FRAMES = new AtomicLong();

    @Override
    public void onInitializeClient() {
        if (System.getProperty("fabric.client.gametest") == null) return;
        Path gameDir = FabricLoader.getInstance().getGameDir().toAbsolutePath().normalize();
        // Güvenlik: yalnızca Loom'un geçici test klasöründe çalış (her çalıştırmada silinir)
        if (!gameDir.endsWith(Path.of("build", "run", "clientGameTest"))) {
            throw new IllegalStateException("Eski sürüm testi yalnızca build/run/clientGameTest içinde çalışır: " + gameDir);
        }
        writeOptions(gameDir);
        ClientTickEvents.END_CLIENT_TICK.register(mc -> TICKS.incrementAndGet());
        HudRenderCallback.EVENT.register((graphics, delta) -> FRAMES.incrementAndGet());
        ClientLifecycleEvents.CLIENT_STARTED.register(mc -> {
            Thread test = new Thread(() -> run(gameDir), "ekrandaenvanter-eski-test");
            test.setDaemon(true);
            test.start();
            Thread watchdog = new Thread(() -> {
                try {
                    Thread.sleep(WATCHDOG_MS);
                } catch (InterruptedException e) {
                    return;
                }
                LOG.error("Eski sürüm testi {} dakikada bitmedi; oyun kapatılıyor", WATCHDOG_MS / 60_000);
                Runtime.getRuntime().halt(1);
            }, "ekrandaenvanter-eski-test-bekci");
            watchdog.setDaemon(true);
            watchdog.start();
        });
    }

    /**
     * Seçenekler oyun açılırken okunur; istemci giriş noktası ondan önce çalışır. İlk açılış ekranı (erişilebilirlik),
     * odak kaybında duraklama ve öğretici bildirimleri kapatılır; dil baştan Türkçe.
     */
    private static void writeOptions(Path gameDir) {
        Path options = gameDir.resolve("options.txt");
        if (Files.exists(options)) return;
        try {
            Files.createDirectories(gameDir);
            Files.writeString(options, String.join("\n",
                    "onboardAccessibility:false",
                    "pauseOnLostFocus:false",
                    "tutorialStep:none",
                    "joinedFirstServer:true",
                    "lang:tr_tr",
                    ""));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void run(Path gameDir) {
        try {
            LegacyContext ctx = new LegacyContext(TICKS, FRAMES, gameDir.resolve("screenshots"));
            ctx.waitFor(mc -> mc.getOverlay() == null && mc.screen != null, "ana menü");
            ctx.run(mc -> {
                mc.options.cloudStatus().set(CloudStatus.OFF);
                mc.options.bobView().set(false);
            });
            createWorld(ctx);

            // Sıra 1.21.4+ ile aynı (fabric.mod.json'daki giriş noktaları)
            LegacyLeakTest.run(ctx);
            LOG.info("[eski-test] sızıntı testi geçti");
            LegacyPanelTest.run(ctx);
            LOG.info("[eski-test] panel testi geçti");
            LegacySettingsTest.run(ctx);
            LOG.info("[eski-test] ayar ekranı testi geçti");
            // ./test.sh gorunus: v0.2.0 jar'ında ObjectShare yok
            if (!ScreenshotAreas.APPEARANCE_RUN) {
                LegacyDrawnShareTest.run(ctx);
                LOG.info("[eski-test] çizilen alanlar (ObjectShare) testi geçti");
            }

            // Fabric'in oyun testiyle aynı çıkış: önce bağlantı, sonra dünya. Tek görevde yapılır, çünkü disconnect()
            // istemcinin bekleyen görevlerini siler (o sırada kuyruğa giren bekleme görevi hiç dönmezdi).
            ctx.run(mc -> {
                mc.level.disconnect();
                mc.disconnect(new GenericMessageScreen(Component.translatable("menu.savingLevel")), false);
            });
            LegacyContext.check(ctx.compute(mc -> mc.level == null && mc.getSingleplayerServer() == null), "dünyadan çıkılmış olmalı");
            LOG.info("[eski-test] tüm testler geçti");
            ctx.run(mc -> mc.stop());
        } catch (Throwable t) {
            LOG.error("[eski-test] BAŞARISIZ", t);
            System.exit(1);
        }
    }

    private static void createWorld(LegacyContext ctx) {
        String name = "ekrandaenvanter-test";
        // Oyunun kendi "dünya oluştur" yolu; dünya build/run/clientGameTest/saves altında
        ctx.mc.execute(() -> ctx.mc.createWorldOpenFlows().createFreshLevel(name,
                new LevelSettings(name, GameType.CREATIVE, false, Difficulty.PEACEFUL, true,
                        LegacyCompat.gameRules(), WorldDataConfiguration.DEFAULT),
                new WorldOptions(0L, false, false),
                registries -> registries.lookupOrThrow(Registries.WORLD_PRESET)
                        .getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),
                new TitleScreen()));
        ctx.waitFor(mc -> mc.level != null && mc.player != null && mc.screen == null, "dünyaya giriş");
        ctx.command("gamerule doDaylightCycle false");
        ctx.command("gamerule doWeatherCycle false");
        ctx.command("time set noon");
        ctx.command("weather clear");
        ctx.command("gamemode survival @a");
        ctx.waitFor(mc -> mc.levelRenderer.hasRenderedAllSections(), "yığınların çizilmesi");
        ctx.waitTicks(20);
    }
}
