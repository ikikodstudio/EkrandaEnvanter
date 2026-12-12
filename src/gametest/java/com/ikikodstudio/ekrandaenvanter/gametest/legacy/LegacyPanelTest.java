package com.ikikodstudio.ekrandaenvanter.gametest.legacy;

import static com.ikikodstudio.ekrandaenvanter.gametest.legacy.LegacyContext.check;

import com.ikikodstudio.ekrandaenvanter.EkrandaEnvanter;
import com.ikikodstudio.ekrandaenvanter.compat.McCompat;
import com.ikikodstudio.ekrandaenvanter.core.Blink;
import com.ikikodstudio.ekrandaenvanter.core.PanelId;
import com.ikikodstudio.ekrandaenvanter.gametest.TestItems;
import com.ikikodstudio.ekrandaenvanter.hud.ArrowPanel;
import com.ikikodstudio.ekrandaenvanter.hud.EmptySlotsPanel;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.world.effect.MobEffects;

/** gametest/PanelScreenshotTest'in 1.21–1.21.3 karşılığı (aynı senaryolar, aynı görüntü adları). */
final class LegacyPanelTest {
    private LegacyPanelTest() {}

    static void run(LegacyContext ctx) {
        ctx.command("clear @a");
        ctx.command("effect clear @a");
        ctx.waitTicks(20);
        inventoryScenarios(ctx);
        equipmentScenarios(ctx);
        effectScenarios(ctx);
        counterScenarios(ctx);
        allPanelsScenario(ctx);
    }

    // ---- envanter paneli ----

    private static void inventoryScenarios(LegacyContext ctx) {
        fillInventory(ctx);
        ctx.waitTicks(2);
        check(ctx.compute(mc -> EkrandaEnvanter.settings().isEnabled(PanelId.INVENTORY)),
                "envanter paneli varsayılan olarak açık olmalı");
        ctx.screenshot("envanter-dolu");

        // J tuşu paneli gizler ve geri getirir (oyunun klavye işleyicisi üzerinden)
        ctx.pressKey(InputConstants.KEY_J);
        ctx.waitTicks(2);
        check(!ctx.compute(mc -> EkrandaEnvanter.settings().isEnabled(PanelId.INVENTORY)),
                "J tuşundan sonra envanter paneli kapalı olmalı");
        ctx.screenshot("envanter-gizli");
        ctx.pressKey(InputConstants.KEY_J);
        ctx.waitTicks(2);
        check(ctx.compute(mc -> EkrandaEnvanter.settings().isEnabled(PanelId.INVENTORY)),
                "ikinci J tuşundan sonra envanter paneli açık olmalı");

        ctx.run(mc -> mc.options.guiScale().set(1));
        ctx.run(mc -> mc.resizeDisplay());
        ctx.waitTicks(2);
        ctx.screenshot("envanter-gui-olcegi-1");
        ctx.run(mc -> mc.options.guiScale().set(0));
        ctx.run(mc -> mc.resizeDisplay());
    }

    // ---- zırh ve eldeki eşyalar ----

    private static void equipmentScenarios(LegacyContext ctx) {
        ctx.command("clear @a");
        ctx.item("armor.head", "minecraft:iron_helmet[minecraft:damage=160]");
        ctx.item("armor.chest", "minecraft:diamond_chestplate");
        ctx.item("armor.legs", "minecraft:golden_leggings[minecraft:damage=60]");
        ctx.item("armor.feet", "minecraft:leather_boots[minecraft:damage=10]");
        ctx.item("weapon.mainhand", "minecraft:diamond_sword[minecraft:damage=1100]");
        ctx.item("weapon.offhand", "minecraft:shield[minecraft:damage=100]");
        ctx.waitTicks(2);
        blinkScreenshot(ctx, "zirh-kirmizi-kare1", true);
        blinkScreenshot(ctx, "zirh-kirmizi-kare2", false);

        ctx.item("weapon.mainhand", "minecraft:stone 64");
        ctx.item("weapon.offhand", "minecraft:torch 32");
        ctx.waitTicks(2);
        ctx.screenshot("elde-blok");

        ctx.command("clear @a");
        ctx.waitTicks(2);
        ctx.screenshot("bos-siluetler");
    }

    // ---- iksir etkileri ----

    private static void effectScenarios(LegacyContext ctx) {
        ctx.effect(MobEffects.MOVEMENT_SPEED, 125, 1);   // Hız II, 2:05
        ctx.effect(MobEffects.DAMAGE_BOOST, 45, 0);      // Güç, 0:45
        ctx.effect(MobEffects.NIGHT_VISION, -1, 0);      // sonsuz → ∞
        ctx.effect(MobEffects.REGENERATION, 8, 2);       // son 10 sn → kırmızı
        ctx.waitTicks(5);
        check(ctx.compute(mc -> mc.player.getActiveEffects().size()) == 4, "4 efekt aktif olmalı");
        ctx.screenshot("iksir-etkileri");

        ctx.run(mc -> EkrandaEnvanter.settings().hideVanillaEffects = true);
        ctx.waitTicks(2);
        ctx.screenshot("iksir-vanilya-gizli");
        ctx.run(mc -> EkrandaEnvanter.settings().hideVanillaEffects = false);
    }

    // ---- ok sayacı ve boş yuva sayacı ----

    private static void counterScenarios(LegacyContext ctx) {
        ctx.command("effect clear @a");
        ctx.command("clear @a");
        fillInventory(ctx);                                               // 48 ok, 4 boş yuva
        ctx.item("inventory.6", "minecraft:spectral_arrow 10");           // +10 → 58, 3 boş
        ctx.item("hotbar.0", "minecraft:bow");
        ctx.waitTicks(2);
        int ammo = ctx.compute(mc -> ArrowPanel.countAmmo(mc.player, ArrowPanel.weapon(mc.player)));
        check(ammo == 58, "ok sayısı 58 olmalı, bulunan: " + ammo);
        int empty = ctx.compute(mc -> EmptySlotsPanel.countEmpty(mc.player));
        check(empty == 3 + 8, "boş yuva 11 olmalı (3 ana envanter + 8 kısayol), bulunan: " + empty);
        ctx.screenshot("ok-ve-bos-yuva");

        ctx.item("hotbar.0", "minecraft:crossbow");
        ctx.item("weapon.offhand", "minecraft:firework_rocket 5");
        ctx.waitTicks(2);
        ammo = ctx.compute(mc -> ArrowPanel.countAmmo(mc.player, ArrowPanel.weapon(mc.player)));
        check(ammo == 63, "arbalet: 58 ok + 5 fişek = 63 olmalı, bulunan: " + ammo);

        ctx.item("hotbar.0", "minecraft:stone 64");
        ctx.waitTicks(2);
        check(ctx.compute(mc -> ArrowPanel.weapon(mc.player).isEmpty()), "elde yay yokken silah boş olmalı");
    }

    // ---- hepsi birlikte ----

    private static void allPanelsScenario(LegacyContext ctx) {
        ctx.command("clear @a");
        fillInventory(ctx);
        ctx.item("hotbar.0", "minecraft:bow[minecraft:damage=300]");
        ctx.item("hotbar.1", "minecraft:stone 64");
        ctx.item("weapon.offhand", "minecraft:shield[minecraft:damage=100]");
        ctx.item("armor.head", "minecraft:iron_helmet[minecraft:damage=40]");
        ctx.item("armor.chest", "minecraft:diamond_chestplate");
        ctx.item("armor.legs", "minecraft:golden_leggings[minecraft:damage=60]");
        ctx.item("armor.feet", "minecraft:leather_boots[minecraft:damage=10]");
        ctx.effect(MobEffects.MOVEMENT_SPEED, 125, 1);
        ctx.effect(MobEffects.DAMAGE_BOOST, 45, 0);
        ctx.waitTicks(5);
        ctx.screenshot("hepsi-birlikte");
    }

    // ---- yardımcılar ----

    private static void fillInventory(LegacyContext ctx) {
        for (int i = 0; i < TestItems.INVENTORY.length; i++) {
            if (TestItems.INVENTORY[i] != null) ctx.item("inventory." + i, TestItems.INVENTORY[i]);
        }
    }

    /** Yanıp sönmenin istenen evresi başlayınca çeker ({@code on}: kırmızı kare yanık). */
    private static void blinkScreenshot(LegacyContext ctx, String name, boolean on) {
        if (com.ikikodstudio.ekrandaenvanter.gametest.ScreenshotAreas.APPEARANCE_RUN) {
            ctx.waitTicks(com.ikikodstudio.ekrandaenvanter.gametest.ScreenshotAreas.SETTLE_TICKS);
        }
        ctx.waitFor(mc -> Blink.isOn(McCompat.millis()) != on, "yanıp sönme evresi");
        ctx.waitFor(mc -> Blink.isOn(McCompat.millis()) == on, "yanıp sönme evresi");
        ctx.screenshot(name, true); // evre 250 ms; screenshot() iki kare bekleyip son kareyi alır (~30–60 ms)
    }
}
