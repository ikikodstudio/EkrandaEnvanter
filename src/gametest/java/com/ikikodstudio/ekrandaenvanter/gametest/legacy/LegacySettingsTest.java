package com.ikikodstudio.ekrandaenvanter.gametest.legacy;

import static com.ikikodstudio.ekrandaenvanter.gametest.legacy.LegacyContext.check;

import com.ikikodstudio.ekrandaenvanter.EkrandaEnvanter;
import com.ikikodstudio.ekrandaenvanter.compat.McCompat;
import com.ikikodstudio.ekrandaenvanter.config.ConfigStore;
import com.ikikodstudio.ekrandaenvanter.core.ModSettings;
import com.ikikodstudio.ekrandaenvanter.core.PanelId;
import com.ikikodstudio.ekrandaenvanter.core.PanelPosition;
import com.ikikodstudio.ekrandaenvanter.gametest.TestItems;
import com.ikikodstudio.ekrandaenvanter.hud.HudRenderer;
import com.ikikodstudio.ekrandaenvanter.screen.LayoutScreen;
import com.ikikodstudio.ekrandaenvanter.screen.SettingsScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.world.effect.MobEffects;

/**
 * gametest/SettingsScreenTest'in 1.21–1.21.3 karşılığı. K tuşu gerçek klavye yolundan gelir; tıklama ve sürükleme
 * gerçek fare yerine ekranın kendi fare yöntemleriyle (mouseClicked/Dragged/Released) yapılır.
 */
final class LegacySettingsTest {
    private LegacySettingsTest() {}

    static void run(LegacyContext ctx) {
        ctx.command("effect clear @a");
        ctx.command("clear @a");
        for (int i = 0; i < TestItems.SETTINGS_INVENTORY.length; i++) {
            ctx.item("inventory." + (i * 2 + 1), TestItems.SETTINGS_INVENTORY[i]);
        }
        ctx.item("hotbar.0", "minecraft:bow[minecraft:damage=120]");
        ctx.item("weapon.offhand", "minecraft:shield");
        ctx.item("armor.head", "minecraft:iron_helmet[minecraft:damage=40]");
        ctx.item("armor.chest", "minecraft:diamond_chestplate");
        ctx.item("armor.legs", "minecraft:golden_leggings[minecraft:damage=60]");
        ctx.item("armor.feet", "minecraft:leather_boots[minecraft:damage=10]");
        ctx.effect(MobEffects.MOVEMENT_SPEED, 600, 1);
        ctx.effect(MobEffects.DAMAGE_BOOST, 600, 0);
        ctx.waitTicks(80); // elde yeni eşya adı sönsün

        settingsScreen(ctx);
        layoutEditor(ctx);
        persistence(ctx);
        backgroundOpacity(ctx);

        ctx.run(mc -> EkrandaEnvanter.resetSettings());
    }

    // ---- (a) ayar ekranı ----

    private static void settingsScreen(LegacyContext ctx) {
        ctx.pressKey(InputConstants.KEY_K);
        ctx.waitForScreen(SettingsScreen.class);
        parkCursor(ctx);
        ctx.screenshotNamed("12-ayar-ekrani");

        ctx.clickWidget(SettingsScreen.KEY + "equipment");
        parkCursor(ctx);
        check(ctx.compute(mc -> !EkrandaEnvanter.settings().isEnabled(PanelId.EQUIPMENT_LEFT)
                && !EkrandaEnvanter.settings().isEnabled(PanelId.EQUIPMENT_RIGHT)), "zırh düğmesi iki sütunu da kapatmalı");
        ctx.clickWidget(SettingsScreen.KEY + "equipment");
        parkCursor(ctx);
        check(ctx.compute(mc -> EkrandaEnvanter.settings().isEnabled(PanelId.EQUIPMENT_LEFT)
                && EkrandaEnvanter.settings().isEnabled(PanelId.EQUIPMENT_RIGHT)), "zırh düğmesi iki sütunu da açmalı");
    }

    // ---- (b) yerleşim düzenleyici + (c) taşınmış panel ----

    private static void layoutEditor(LegacyContext ctx) {
        ctx.clickWidget(SettingsScreen.KEY + "layout");
        ctx.waitForScreen(LayoutScreen.class);
        ctx.waitTicks(2);

        int rectCount = ctx.compute(mc -> EkrandaEnvanter.HUD.lastRects().size());
        check(rectCount == PanelId.values().length, "düzenleyicide tüm paneller görünmeli, görünen: " + rectCount);

        // Fare envanter panelinin üstünde → çerçeve sarı, adı görünür
        HudRenderer.Rect inv = ctx.rect(PanelId.INVENTORY);
        ctx.setCursor(inv.x() + inv.width() / 2.0, inv.y() + inv.height() / 2.0);
        ctx.waitTicks(2);
        ctx.screenshotNamed("13-yerlesim-duzenleyici");

        int dx = 120, dy = -70;
        ctx.drag(inv.x() + inv.width() / 2.0, inv.y() + inv.height() / 2.0, dx, dy);
        HudRenderer.Rect moved = ctx.rect(PanelId.INVENTORY);
        check(moved.x() == inv.x() + dx && moved.y() == inv.y() + dy,
                "envanter " + dx + "," + dy + " taşınmalıydı: önce " + inv + ", sonra " + moved);

        // Düğmenin altında kalan panel önceliklidir (bkz. SettingsScreenTest)
        AbstractWidget resetButton = ctx.findWidget(LayoutScreen.KEY + "reset");
        double bx = resetButton.getX() + resetButton.getWidth() / 2.0;
        double by = resetButton.getY() + resetButton.getHeight() / 2.0;
        ctx.drag(moved.x() + moved.width() / 2.0, moved.y() + moved.height() / 2.0,
                (int) (bx - (moved.x() + moved.width() / 2.0)), (int) (by - (moved.y() + moved.height() / 2.0)));
        HudRenderer.Rect underButton = ctx.rect(PanelId.INVENTORY);
        check(underButton.contains(bx, by), "envanter düğmenin altına bırakılmış olmalı: " + underButton);
        ctx.drag(bx, by, 0, 100);
        HudRenderer.Rect pulled = ctx.rect(PanelId.INVENTORY);
        check(pulled.x() == underButton.x() && pulled.y() == underButton.y() + 100,
                "düğmenin altındaki panel tutulabilmeli: önce " + underButton + ", sonra " + pulled);
        check(ctx.compute(mc -> McCompat.screen(mc) instanceof LayoutScreen), "düğmeye basılmamalı, düzenleyici açık kalmalı");
        ctx.drag(pulled.x() + pulled.width() / 2.0, pulled.y() + pulled.height() / 2.0,
                moved.x() - pulled.x(), moved.y() - pulled.y());
        check(ctx.rect(PanelId.INVENTORY).equals(moved), "envanter sağ üste geri konmalı");

        // Ekran dışına çıkamaz: ok sayacı sol alt köşeye yapışır
        HudRenderer.Rect arrows = ctx.rect(PanelId.ARROWS);
        ctx.drag(arrows.x() + 4, arrows.y() + 4, -400, 400);
        HudRenderer.Rect clamped = ctx.rect(PanelId.ARROWS);
        int screenH = ctx.compute(mc -> mc.getWindow().getGuiScaledHeight());
        check(clamped.x() == 0 && clamped.y() == screenH - clamped.height(),
                "ok sayacı sol alt köşeye sıkışmalıydı, bulunan: " + clamped);

        // Esc: kaydet ve ayar ekranına dön; "Bitti": oyuna dön
        ctx.pressKey(InputConstants.KEY_ESCAPE);
        ctx.waitForScreen(SettingsScreen.class);
        ctx.clickWidget("gui.done");
        ctx.waitFor(mc -> McCompat.screen(mc) == null, "oyuna dönüş");
        ctx.waitTicks(2);
        ctx.screenshotNamed("14-panel-tasindi");
    }

    // ---- ayarlar dosyaya yazılıyor mu? ----

    private static void persistence(LegacyContext ctx) {
        boolean same = ctx.compute(mc -> {
            ModSettings disk = new ConfigStore(EkrandaEnvanter.configFile()).load();
            ModSettings live = EkrandaEnvanter.settings();
            for (PanelId id : PanelId.values()) {
                if (!disk.panel(id).position().equals(live.panel(id).position())) return false;
            }
            return !disk.panel(PanelId.INVENTORY).position().equals(PanelId.INVENTORY.defaultPosition);
        });
        check(same, "taşınan panel konumları ayar dosyasına yazılmış olmalı");

        ctx.pressKey(InputConstants.KEY_K);
        ctx.waitForScreen(SettingsScreen.class);
        ctx.clickWidget(SettingsScreen.KEY + "layout");
        ctx.waitForScreen(LayoutScreen.class);
        ctx.clickWidget(LayoutScreen.KEY + "reset");
        boolean reset = ctx.compute(mc -> {
            for (PanelId id : PanelId.values()) {
                PanelPosition p = EkrandaEnvanter.settings().panel(id).position();
                if (!p.equals(id.defaultPosition)) return false;
            }
            return true;
        });
        check(reset, "Varsayılana dön tüm panelleri varsayılan yerine taşımalı");
        ctx.clickWidget("gui.done");
        ctx.waitForScreen(SettingsScreen.class);
    }

    // ---- (d) arka plan koyuluğu %50 ----

    private static void backgroundOpacity(LegacyContext ctx) {
        // Kaydırıcının tam ortasına tıkla → %50 (0–100, 5'er adım)
        ctx.clickWidget(SettingsScreen.KEY + "background");
        int opacity = ctx.compute(mc -> EkrandaEnvanter.settings().backgroundOpacity);
        check(opacity == 50, "arka plan koyuluğu %50 olmalı, bulunan: " + opacity);

        ctx.clickWidget("gui.done");
        ctx.waitFor(mc -> McCompat.screen(mc) == null, "oyuna dönüş");
        int saved = ctx.compute(mc -> new ConfigStore(EkrandaEnvanter.configFile()).load().backgroundOpacity);
        check(saved == 50, "arka plan koyuluğu dosyaya yazılmış olmalı, dosyada: " + saved);
        ctx.waitTicks(2);
        ctx.screenshotNamed("15-arka-plan-50");
    }

    /** Fareyi hiçbir düğmenin ve panelin üstüne gelmeyecek yere koyar (ipucu kutusu çıkmasın). */
    private static void parkCursor(LegacyContext ctx) {
        ctx.setCursor(1, 60);
        ctx.waitTick();
    }
}
