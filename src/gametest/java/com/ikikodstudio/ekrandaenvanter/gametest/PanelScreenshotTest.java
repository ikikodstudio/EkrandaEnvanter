package com.ikikodstudio.ekrandaenvanter.gametest;

import com.ikikodstudio.ekrandaenvanter.EkrandaEnvanter;
import com.ikikodstudio.ekrandaenvanter.compat.McCompat;
import com.ikikodstudio.ekrandaenvanter.core.Blink;
import com.ikikodstudio.ekrandaenvanter.gametest.compat.TestCompat;
import com.ikikodstudio.ekrandaenvanter.core.PanelId;
import com.ikikodstudio.ekrandaenvanter.hud.ArrowPanel;
import com.ikikodstudio.ekrandaenvanter.hud.EmptySlotsPanel;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.world.effect.MobEffects;

/**
 * Geçici bir test dünyası kurar, senaryoları sırayla hazırlar ve panellerin ekran görüntüsünü alır.
 * Çalıştırma: ./test.sh gametest  (görüntüler build/ekran-goruntuleri/ altına kopyalanır)
 *
 * Not: TestScreenshotOptions.withSize() arayüzü yeniden yerleştirmiyor, bu yüzden test penceresinin
 * kendi boyutu (854×480, otomatik GUI ölçeği 2 → arayüz alanı 427×240 ≈ 1920×1080 + ölçek 4) kullanılır.
 */
public final class PanelScreenshotTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        switchLanguage(context, "tr_tr");
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            TestServerContext server = world.getServer();
            server.runCommand("time set noon");
            server.runCommand("weather clear");
            server.runCommand("gamemode survival @a");
            TestCompat.waitForChunksRender(world);
            context.waitTicks(20);

            inventoryScenarios(context, server);
            equipmentScenarios(context, server);
            effectScenarios(context, server);
            counterScenarios(context, server);
            allPanelsScenario(context, server);
        }
    }

    // ---- 3. adım: envanter paneli ----

    private static void inventoryScenarios(ClientGameTestContext context, TestServerContext server) {
        fillInventory(server);
        context.waitTicks(2);
        check(context.computeOnClient(mc -> EkrandaEnvanter.settings().isEnabled(PanelId.INVENTORY)),
                "envanter paneli varsayılan olarak açık olmalı");
        screenshot(context, "envanter-dolu");

        // J tuşu paneli gizler ve geri getirir (gerçek tuş girişiyle)
        context.getInput().pressKey(InputConstants.KEY_J);
        context.waitTicks(2);
        check(!context.computeOnClient(mc -> EkrandaEnvanter.settings().isEnabled(PanelId.INVENTORY)),
                "J tuşundan sonra envanter paneli kapalı olmalı");
        screenshot(context, "envanter-gizli");
        context.getInput().pressKey(InputConstants.KEY_J);
        context.waitTicks(2);
        check(context.computeOnClient(mc -> EkrandaEnvanter.settings().isEnabled(PanelId.INVENTORY)),
                "ikinci J tuşundan sonra envanter paneli açık olmalı");

        context.runOnClient(mc -> mc.options.guiScale().set(1));
        context.waitTicks(2);
        screenshot(context, "envanter-gui-olcegi-1");
        context.runOnClient(mc -> mc.options.guiScale().set(0));
    }

    // ---- 4. adım: zırh ve eldeki eşyalar ----

    private static void equipmentScenarios(ClientGameTestContext context, TestServerContext server) {
        // Kırılmak üzere demir miğfer (%3, eşik %10 → kırmızı + yanıp söner), tam elmas göğüslük (yeşil),
        // yarı altın pantolon (sarı), deri bot (yeşil); ana elde hasarlı elmas kılıç, yan elde kalkan.
        server.runCommand("clear @a");
        equip(server, "armor.head", "minecraft:iron_helmet[minecraft:damage=160]");
        equip(server, "armor.chest", "minecraft:diamond_chestplate");
        equip(server, "armor.legs", "minecraft:golden_leggings[minecraft:damage=60]");
        equip(server, "armor.feet", "minecraft:leather_boots[minecraft:damage=10]");
        equip(server, "weapon.mainhand", "minecraft:diamond_sword[minecraft:damage=1100]");
        equip(server, "weapon.offhand", "minecraft:shield[minecraft:damage=100]");
        context.waitTicks(2);
        // Yanıp sönme 250 ms yanık / 250 ms sönük. Kare 1 yanık evrenin, kare 2 sönük evrenin başında çekilir
        // (önceden 5 tik arayla çekiliyordu; gerçek süre 250 ms tutmayınca iki kare de sönük çıkabiliyordu).
        blinkScreenshot(context, "zirh-kirmizi-kare1", true);
        blinkScreenshot(context, "zirh-kirmizi-kare2", false);

        // Elde blok (adet gösterilir), yan elde meşale
        equip(server, "weapon.mainhand", "minecraft:stone 64");
        equip(server, "weapon.offhand", "minecraft:torch 32");
        context.waitTicks(2);
        screenshot(context, "elde-blok");

        // Eller boş, zırh yok → soluk siluetler
        server.runCommand("clear @a");
        context.waitTicks(2);
        screenshot(context, "bos-siluetler");
    }

    // ---- 5. adım: iksir etkileri ----

    private static void effectScenarios(ClientGameTestContext context, TestServerContext server) {
        // Parçacıksız: oyuncunun kendi efekt parçacıkları kameranın önünde dev halkalar çizer (bkz. TestEffects)
        TestEffects.give(server, TestCompat.SPEED, 125, 1);         // Hız II, 2:05
        TestEffects.give(server, TestCompat.STRENGTH, 45, 0);       // Güç, 0:45
        TestEffects.give(server, MobEffects.NIGHT_VISION, -1, 0);   // sonsuz → ∞
        TestEffects.give(server, MobEffects.REGENERATION, 8, 2);    // son 10 sn → kırmızı
        context.waitTicks(5);
        check(context.computeOnClient(mc -> mc.player.getActiveEffects().size()) == 4, "4 efekt aktif olmalı");
        screenshot(context, "iksir-etkileri");

        // "Oyunun kendi efekt simgelerini gizle" açık → sağ üstteki vanilya simgeleri kaybolur
        context.runOnClient(mc -> EkrandaEnvanter.settings().hideVanillaEffects = true);
        context.waitTicks(2);
        screenshot(context, "iksir-vanilya-gizli");
        context.runOnClient(mc -> EkrandaEnvanter.settings().hideVanillaEffects = false);
    }

    // ---- 6. adım: ok sayacı ve boş yuva sayacı ----

    private static void counterScenarios(ClientGameTestContext context, TestServerContext server) {
        server.runCommand("effect clear @a");
        server.runCommand("clear @a");
        fillInventory(server);                                                        // 48 ok, 4 boş yuva
        equip(server, "inventory.6", "minecraft:spectral_arrow 10");                  // +10 → 58, 3 boş
        equip(server, "hotbar.0", "minecraft:bow");                                   // elde yay
        context.waitTicks(2);
        int ammo = context.computeOnClient(mc -> ArrowPanel.countAmmo(mc.player, ArrowPanel.weapon(mc.player)));
        check(ammo == 58, "ok sayısı 58 olmalı, bulunan: " + ammo);
        int empty = context.computeOnClient(mc -> EmptySlotsPanel.countEmpty(mc.player));
        check(empty == 3 + 8, "boş yuva 11 olmalı (3 ana envanter + 8 kısayol), bulunan: " + empty);
        screenshot(context, "ok-ve-bos-yuva");

        // Arbalet + yan elde havai fişek: fişek de sayılır (yalnızca elden atılabilir)
        equip(server, "hotbar.0", "minecraft:crossbow");
        equip(server, "weapon.offhand", "minecraft:firework_rocket 5");
        context.waitTicks(2);
        ammo = context.computeOnClient(mc -> ArrowPanel.countAmmo(mc.player, ArrowPanel.weapon(mc.player)));
        check(ammo == 63, "arbalet: 58 ok + 5 fişek = 63 olmalı, bulunan: " + ammo);

        // Yay yokken ok sayacı görünmez
        equip(server, "hotbar.0", "minecraft:stone 64");
        context.waitTicks(2);
        check(context.computeOnClient(mc -> ArrowPanel.weapon(mc.player).isEmpty()), "elde yay yokken silah boş olmalı");
    }

    // ---- hepsi birlikte ----

    private static void allPanelsScenario(ClientGameTestContext context, TestServerContext server) {
        server.runCommand("clear @a");
        fillInventory(server);
        equip(server, "hotbar.0", "minecraft:bow[minecraft:damage=300]");
        equip(server, "hotbar.1", "minecraft:stone 64");
        equip(server, "weapon.offhand", "minecraft:shield[minecraft:damage=100]");
        equip(server, "armor.head", "minecraft:iron_helmet[minecraft:damage=40]");
        equip(server, "armor.chest", "minecraft:diamond_chestplate");
        equip(server, "armor.legs", "minecraft:golden_leggings[minecraft:damage=60]");
        equip(server, "armor.feet", "minecraft:leather_boots[minecraft:damage=10]");
        TestEffects.give(server, TestCompat.SPEED, 125, 1);
        TestEffects.give(server, TestCompat.STRENGTH, 45, 0);
        context.waitTicks(5);
        screenshot(context, "hepsi-birlikte");
    }

    // ---- yardımcılar ----

    private static void fillInventory(TestServerContext server) {
        for (int i = 0; i < TestItems.INVENTORY.length; i++) {
            if (TestItems.INVENTORY[i] != null) {
                server.runCommand("item replace entity @a inventory." + i + " with " + TestItems.INVENTORY[i]);
            }
        }
    }

    private static void equip(TestServerContext server, String slot, String item) {
        server.runCommand("item replace entity @a " + slot + " with " + item);
    }

    /** Görüntüler Türkçe olsun (ör. yüzde biçimi "%85", efekt adları). */
    private static void switchLanguage(ClientGameTestContext context, String code) {
        CompletableFuture<Void> reload = context.computeOnClient(mc -> {
            mc.options.languageCode = code;
            mc.getLanguageManager().setSelected(code);
            return mc.reloadResourcePacks();
        });
        context.waitFor(mc -> reload.isDone());
    }

    private static int counter = 0;

    /** Başarım bildirimleri ve sohbet satırları görüntüyü kapatmasın diye temizler, sonra çeker. */
    private static void screenshot(ClientGameTestContext context, String name) {
        context.runOnClient(TestCompat::clearToastsAndChat);
        context.waitTick();
        shot(context, String.format("%02d-%s", ++counter, name), false);
    }

    /**
     * Görüntü + yanına alanlar dosyası (ScreenshotAreas). ./test.sh gorunus kipinde kısmi tik sabitlenir ve aynı karede
     * paneller kapalı ikinci bir görüntü çekilir (SettingsScreenTest de kullanır).
     */
    static void shot(ClientGameTestContext context, String name, boolean blinkControlled) {
        if (ScreenshotAreas.APPEARANCE_RUN && !blinkControlled) context.waitTicks(ScreenshotAreas.SETTLE_TICKS);
        TestScreenshotOptions options = TestScreenshotOptions.of(name).disableCounterPrefix();
        java.nio.file.Path png = context.takeScreenshot(
                ScreenshotAreas.APPEARANCE_RUN ? TestCompat.withFixedPartialTick(options) : options);
        ScreenshotAreas.write(png, context.computeOnClient(mc -> ScreenshotAreas.describe(mc, blinkControlled)));
        if (ScreenshotAreas.APPEARANCE_RUN) {
            boolean[] saved = context.computeOnClient(mc -> ScreenshotAreas.hidePanels());
            context.takeScreenshot(TestCompat.withFixedPartialTick(
                    TestScreenshotOptions.of(name + ".kapali").disableCounterPrefix()));
            context.runOnClient(mc -> ScreenshotAreas.restorePanels(saved));
        }
    }

    /** Yanıp sönmenin istenen evresi başlayınca çeker ({@code on}: kırmızı kare yanık). */
    private static void blinkScreenshot(ClientGameTestContext context, String name, boolean on) {
        context.runOnClient(TestCompat::clearToastsAndChat);
        if (ScreenshotAreas.APPEARANCE_RUN) context.waitTicks(ScreenshotAreas.SETTLE_TICKS);
        context.waitFor(mc -> Blink.isOn(McCompat.millis()) != on);
        context.waitFor(mc -> Blink.isOn(McCompat.millis()) == on);
        shot(context, String.format("%02d-%s", ++counter, name), true);
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
