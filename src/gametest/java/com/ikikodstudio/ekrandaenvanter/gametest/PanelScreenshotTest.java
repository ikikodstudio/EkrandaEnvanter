package com.ikikodstudio.ekrandaenvanter.gametest;

import com.ikikodstudio.ekrandaenvanter.EkrandaEnvanter;
import com.ikikodstudio.ekrandaenvanter.core.PanelId;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/**
 * Geçici bir test dünyası kurar, envantere örnek eşyalar koyar ve panellerin ekran görüntüsünü alır.
 * Çalıştırma: ./test.sh gametest  (görüntüler build/ekran-goruntuleri/ altına kopyalanır)
 */
public final class PanelScreenshotTest implements FabricClientGameTest {
    /** Ana envanter (inventory.0–26 = yuva 9–35). Boş bırakılan yuvalar da görünsün diye bazıları atlanır. */
    private static final String[] INVENTORY = {
        "minecraft:diamond 64", "minecraft:oak_log 32", "minecraft:iron_pickaxe[minecraft:damage=200]",
        "minecraft:cooked_beef 12", "minecraft:arrow 48", "minecraft:torch 64", null,
        "minecraft:potion[minecraft:potion_contents={potion:\"minecraft:swiftness\"}]", "minecraft:ender_pearl 16",

        "minecraft:cobblestone 64", "minecraft:golden_apple 3", "minecraft:bow", "minecraft:shield[minecraft:damage=120]",
        "minecraft:redstone 30", null, "minecraft:bread 20", "minecraft:water_bucket", "minecraft:enchanted_golden_apple",

        "minecraft:glass 64", null, "minecraft:lantern 8", "minecraft:spyglass", "minecraft:compass",
        "minecraft:emerald 20", "minecraft:oak_planks 64", null, "minecraft:netherite_ingot 2",
    };

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            var server = world.getServer();
            server.runCommand("time set noon");
            server.runCommand("weather clear");
            server.runCommand("gamemode survival @a");
            for (int i = 0; i < INVENTORY.length; i++) {
                if (INVENTORY[i] != null) {
                    server.runCommand("item replace entity @a inventory." + i + " with " + INVENTORY[i]);
                }
            }
            world.getConnection().waitForChunksRender();
            context.waitTicks(20);

            // Not: TestScreenshotOptions.withSize() arayüzü yeniden yerleştirmiyor (GUI sol üstte küçük kalıyor),
            // bu yüzden test penceresinin kendi boyutu (854×480) kullanılır. Otomatik GUI ölçeği burada 2'dir:
            // arayüz alanı 427×240 olur; 1920×1080 + otomatik ölçek 4'teki 480×270'e yakın (biraz daha dar).

            // 1) Panel açık (varsayılan), otomatik GUI ölçeği
            check(context.computeOnClient(mc -> EkrandaEnvanter.settings().isEnabled(PanelId.INVENTORY)),
                    "envanter paneli varsayılan olarak açık olmalı");
            screenshot(context, "1-envanter-varsayilan");

            // 2) J tuşu paneli gizler (gerçek tuş girişiyle)
            context.getInput().pressKey(InputConstants.KEY_J);
            context.waitTicks(2);
            check(!context.computeOnClient(mc -> EkrandaEnvanter.settings().isEnabled(PanelId.INVENTORY)),
                    "J tuşundan sonra envanter paneli kapalı olmalı");
            screenshot(context, "2-envanter-gizli");

            // 3) Tekrar J → geri gelir; GUI ölçeği 1 (geniş ekran hissi: arayüz alanı 854×480)
            context.getInput().pressKey(InputConstants.KEY_J);
            context.waitTicks(2);
            check(context.computeOnClient(mc -> EkrandaEnvanter.settings().isEnabled(PanelId.INVENTORY)),
                    "ikinci J tuşundan sonra envanter paneli açık olmalı");
            context.runOnClient(mc -> mc.options.guiScale().set(1));
            context.waitTicks(2);
            screenshot(context, "3-envanter-gui-olcegi-1");
            context.runOnClient(mc -> mc.options.guiScale().set(0));
        }
    }

    /** Başarım bildirimleri ve sohbet satırları görüntüyü kapatmasın diye temizler, sonra çeker. */
    private static void screenshot(ClientGameTestContext context, String name) {
        context.runOnClient(mc -> {
            mc.gui.toastManager().clear();
            mc.gui.hud.getChat().clearMessages(false);
        });
        context.waitTicks(2);
        context.takeScreenshot(name);
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
