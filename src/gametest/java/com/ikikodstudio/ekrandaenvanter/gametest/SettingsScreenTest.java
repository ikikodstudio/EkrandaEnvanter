package com.ikikodstudio.ekrandaenvanter.gametest;

import com.ikikodstudio.ekrandaenvanter.EkrandaEnvanter;
import com.ikikodstudio.ekrandaenvanter.compat.McCompat;
import com.ikikodstudio.ekrandaenvanter.config.ConfigStore;
import com.ikikodstudio.ekrandaenvanter.core.ModSettings;
import com.ikikodstudio.ekrandaenvanter.core.PanelId;
import com.ikikodstudio.ekrandaenvanter.core.PanelPosition;
import com.ikikodstudio.ekrandaenvanter.hud.HudRenderer;
import com.ikikodstudio.ekrandaenvanter.screen.LayoutScreen;
import com.ikikodstudio.ekrandaenvanter.screen.SettingsScreen;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.effect.MobEffects;

/**
 * 7. adım: ayar ekranı (K) ve yerleşim düzenleyici, gerçek tuş ve fare girdisiyle.
 * Sürükleme, ekran dışına çıkamama, "Varsayılana dön", kaydırıcı ve ayarların dosyaya yazılması denetlenir.
 * Görüntüler: 12 ayar ekranı, 13 yerleşim düzenleyici, 14 panel taşındıktan sonra, 15 arka plan %50.
 */
public final class SettingsScreenTest implements FabricClientGameTest {
    /** Ekran (GUI) koordinatını pencere koordinatına çeviren çarpan; test penceresinde GUI ölçeği 2. */
    private double windowScale;

    @Override
    public void runTest(ClientGameTestContext context) {
        switchLanguage(context, "tr_tr");
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            TestServerContext server = world.getServer();
            server.runCommand("time set noon");
            server.runCommand("weather clear");
            server.runCommand("gamemode survival @a");
            world.getConnection().waitForChunksRender();
            setUp(server);
            context.waitTicks(80); // elde yeni eşya adı sönsün
            windowScale = context.computeOnClient(mc ->
                    (double) mc.getWindow().getScreenWidth() / mc.getWindow().getGuiScaledWidth());

            settingsScreen(context);
            layoutEditor(context);
            persistence(context);
            backgroundOpacity(context);

            // Sonraki testler varsayılanlarla başlasın
            context.runOnClient(mc -> EkrandaEnvanter.resetSettings());
        }
    }

    private static void setUp(TestServerContext server) {
        server.runCommand("clear @a");
        String[] inventory = {"minecraft:diamond 64", "minecraft:oak_log 32", "minecraft:arrow 48", "minecraft:torch 64",
                "minecraft:redstone 30", "minecraft:bread 20", "minecraft:emerald 20", "minecraft:glass 64",
                "minecraft:golden_apple 3", "minecraft:cobblestone 64", "minecraft:compass"};
        for (int i = 0; i < inventory.length; i++) {
            server.runCommand("item replace entity @a inventory." + (i * 2 + 1) + " with " + inventory[i]);
        }
        server.runCommand("item replace entity @a hotbar.0 with minecraft:bow[minecraft:damage=120]");
        server.runCommand("item replace entity @a weapon.offhand with minecraft:shield");
        server.runCommand("item replace entity @a armor.head with minecraft:iron_helmet[minecraft:damage=40]");
        server.runCommand("item replace entity @a armor.chest with minecraft:diamond_chestplate");
        server.runCommand("item replace entity @a armor.legs with minecraft:golden_leggings[minecraft:damage=60]");
        server.runCommand("item replace entity @a armor.feet with minecraft:leather_boots[minecraft:damage=10]");
        TestEffects.give(server, MobEffects.SPEED, 600, 1);
        TestEffects.give(server, MobEffects.STRENGTH, 600, 0);
    }

    // ---- (a) ayar ekranı ----

    private void settingsScreen(ClientGameTestContext context) {
        context.getInput().pressKey(InputConstants.KEY_K);
        context.waitForScreen(SettingsScreen.class);
        parkCursor(context);
        screenshot(context, "12-ayar-ekrani");

        // "Zırh ve eldekiler" tek düğme: sol ve sağ sütunu birlikte kapatır/açar
        clickWidget(context, SettingsScreen.KEY + "equipment");
        check(context.computeOnClient(mc -> !EkrandaEnvanter.settings().isEnabled(PanelId.EQUIPMENT_LEFT)
                && !EkrandaEnvanter.settings().isEnabled(PanelId.EQUIPMENT_RIGHT)), "zırh düğmesi iki sütunu da kapatmalı");
        clickWidget(context, SettingsScreen.KEY + "equipment");
        check(context.computeOnClient(mc -> EkrandaEnvanter.settings().isEnabled(PanelId.EQUIPMENT_LEFT)
                && EkrandaEnvanter.settings().isEnabled(PanelId.EQUIPMENT_RIGHT)), "zırh düğmesi iki sütunu da açmalı");
    }

    // ---- (b) yerleşim düzenleyici + (c) taşınmış panel ----

    private void layoutEditor(ClientGameTestContext context) {
        context.clickScreenButton(SettingsScreen.KEY + "layout");
        context.waitForScreen(LayoutScreen.class);
        context.waitTicks(2);

        // Önizleme: efekt ve ok sayacı dahil 7 panelin hepsi yerleşmiş olmalı
        int rectCount = context.computeOnClient(mc -> EkrandaEnvanter.HUD.lastRects().size());
        check(rectCount == PanelId.values().length, "düzenleyicide tüm paneller görünmeli, görünen: " + rectCount);

        // Fare envanter panelinin üstünde → çerçeve sarı, adı görünür
        HudRenderer.Rect inv = rect(context, PanelId.INVENTORY);
        context.getInput().setCursorPos(win(inv.x() + inv.width() / 2.0), win(inv.y() + inv.height() / 2.0));
        context.waitTicks(2);
        screenshot(context, "13-yerlesim-duzenleyici");

        // Envanteri sağ üste sürükle (gerçek fare: bas, adım adım taşı, bırak)
        int dx = 120, dy = -70;
        drag(context, inv.x() + inv.width() / 2.0, inv.y() + inv.height() / 2.0, dx, dy);
        HudRenderer.Rect moved = rect(context, PanelId.INVENTORY);
        check(moved.x() == inv.x() + dx && moved.y() == inv.y() + dy,
                "envanter " + dx + "," + dy + " taşınmalıydı: önce " + inv + ", sonra " + moved);

        // Düğmenin altında kalan panel önceliklidir: envanteri "Varsayılana dön" düğmesinin üstüne bırak,
        // sonra tam o noktadan tutup aşağı çek → panel taşınmalı, düğmeye basılmamalı (konumlar sıfırlanmamalı)
        AbstractWidget resetButton = findWidget(context, LayoutScreen.KEY + "reset");
        double bx = resetButton.getX() + resetButton.getWidth() / 2.0;
        double by = resetButton.getY() + resetButton.getHeight() / 2.0;
        drag(context, moved.x() + moved.width() / 2.0, moved.y() + moved.height() / 2.0,
                (int) (bx - (moved.x() + moved.width() / 2.0)), (int) (by - (moved.y() + moved.height() / 2.0)));
        HudRenderer.Rect underButton = rect(context, PanelId.INVENTORY);
        check(underButton.contains(bx, by), "envanter düğmenin altına bırakılmış olmalı: " + underButton);
        drag(context, bx, by, 0, 100);
        HudRenderer.Rect pulled = rect(context, PanelId.INVENTORY);
        check(pulled.x() == underButton.x() && pulled.y() == underButton.y() + 100,
                "düğmenin altındaki panel tutulabilmeli: önce " + underButton + ", sonra " + pulled);
        check(context.computeOnClient(mc -> McCompat.screen(mc) instanceof LayoutScreen),
                "düğmeye basılmamalı, düzenleyici açık kalmalı");
        // Testin geri kalanı için envanteri yine sağ üste koy
        drag(context, pulled.x() + pulled.width() / 2.0, pulled.y() + pulled.height() / 2.0,
                moved.x() - pulled.x(), moved.y() - pulled.y());
        check(rect(context, PanelId.INVENTORY).equals(moved), "envanter sağ üste geri konmalı");

        // Ekran dışına çıkamaz: ok sayacını ekranın çok dışına (sol alt) sürükle → köşeye yapışır
        HudRenderer.Rect arrows = rect(context, PanelId.ARROWS);
        drag(context, arrows.x() + 4, arrows.y() + 4, -400, 400);
        HudRenderer.Rect clamped = rect(context, PanelId.ARROWS);
        int screenH = context.computeOnClient(mc -> mc.getWindow().getGuiScaledHeight());
        check(clamped.x() == 0 && clamped.y() == screenH - clamped.height(),
                "ok sayacı sol alt köşeye sıkışmalıydı, bulunan: " + clamped);

        // Esc: kaydet ve ayar ekranına dön; "Bitti": oyuna dön
        context.getInput().pressKey(InputConstants.KEY_ESCAPE);
        context.waitForScreen(SettingsScreen.class);
        context.clickScreenButton("gui.done");
        context.waitFor(mc -> McCompat.screen(mc) == null);
        context.waitTicks(2);
        screenshot(context, "14-panel-tasindi");
    }

    // ---- ayarlar dosyaya yazılıyor mu? ----

    private void persistence(ClientGameTestContext context) {
        // Oyunu yeniden açmanın yerine: ayar dosyasını diskten yeniden oku ve bellektekiyle karşılaştır
        boolean same = context.computeOnClient(mc -> {
            ModSettings disk = new ConfigStore(EkrandaEnvanter.configFile()).load();
            ModSettings live = EkrandaEnvanter.settings();
            for (PanelId id : PanelId.values()) {
                if (!disk.panel(id).position().equals(live.panel(id).position())) return false;
            }
            return !disk.panel(PanelId.INVENTORY).position().equals(PanelId.INVENTORY.defaultPosition);
        });
        check(same, "taşınan panel konumları ayar dosyasına yazılmış olmalı");

        // Düzenleyicide "Varsayılana dön": konumlar sıfırlanır, açık/kapalı durumu korunur
        context.getInput().pressKey(InputConstants.KEY_K);
        context.waitForScreen(SettingsScreen.class);
        context.clickScreenButton(SettingsScreen.KEY + "layout");
        context.waitForScreen(LayoutScreen.class);
        context.clickScreenButton(LayoutScreen.KEY + "reset");
        context.waitTicks(1);
        boolean reset = context.computeOnClient(mc -> {
            for (PanelId id : PanelId.values()) {
                PanelPosition p = EkrandaEnvanter.settings().panel(id).position();
                if (!p.equals(id.defaultPosition)) return false;
            }
            return true;
        });
        check(reset, "Varsayılana dön tüm panelleri varsayılan yerine taşımalı");
        context.clickScreenButton("gui.done");
        context.waitForScreen(SettingsScreen.class);
    }

    // ---- (d) arka plan koyuluğu %50 ----

    private void backgroundOpacity(ClientGameTestContext context) {
        // Kaydırıcının tam ortasına tıkla → %50 (0–100, 5'er adım)
        AbstractWidget slider = findWidget(context, SettingsScreen.KEY + "background");
        context.getInput().setCursorPos(win(slider.getX() + slider.getWidth() / 2.0), win(slider.getY() + slider.getHeight() / 2.0));
        context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
        context.waitTicks(1);
        int opacity = context.computeOnClient(mc -> EkrandaEnvanter.settings().backgroundOpacity);
        check(opacity == 50, "arka plan koyuluğu %50 olmalı, bulunan: " + opacity);

        context.clickScreenButton("gui.done");
        context.waitFor(mc -> McCompat.screen(mc) == null);
        int saved = context.computeOnClient(mc -> new ConfigStore(EkrandaEnvanter.configFile()).load().backgroundOpacity);
        check(saved == 50, "arka plan koyuluğu dosyaya yazılmış olmalı, dosyada: " + saved);
        context.waitTicks(2);
        screenshot(context, "15-arka-plan-50");
    }

    // ---- yardımcılar ----

    /** Basılı tutup (dx, dy) GUI pikseli kadar adım adım sürükler. */
    private void drag(ClientGameTestContext context, double fromX, double fromY, int dx, int dy) {
        context.getInput().setCursorPos(win(fromX), win(fromY));
        context.waitTick();
        context.getInput().holdMouse(InputConstants.MOUSE_BUTTON_LEFT);
        context.waitTick();
        int steps = 10;
        for (int i = 1; i <= steps; i++) {
            context.getInput().setCursorPos(win(fromX + dx * i / (double) steps), win(fromY + dy * i / (double) steps));
            context.waitTick();
        }
        context.getInput().releaseMouse(InputConstants.MOUSE_BUTTON_LEFT);
        context.waitTicks(2);
    }

    private double win(double gui) {
        return gui * windowScale;
    }

    /** İmleci hiçbir düğmenin ve panelin üstüne gelmeyecek bir yere koyar (ipucu kutusu çıkmasın). */
    private void parkCursor(ClientGameTestContext context) {
        context.getInput().setCursorPos(2, win(120));
        context.waitTick();
    }

    private static HudRenderer.Rect rect(ClientGameTestContext context, PanelId id) {
        return context.computeOnClient(mc -> EkrandaEnvanter.HUD.lastRects().stream()
                .filter(r -> r.id() == id).findFirst()
                .orElseThrow(() -> new AssertionError(id + " paneli ekranda yok")));
    }

    /** Açık ekranda, yazısı verilen çeviri anahtarını içeren düğme (ör. "Ad: Açık" düğmesinde ad anahtarı). */
    private static AbstractWidget findWidget(ClientGameTestContext context, String key) {
        return context.computeOnClient(mc -> {
            for (GuiEventListener child : McCompat.screen(mc).children()) {
                if (child instanceof AbstractWidget w && mentions(w.getMessage(), key)) return w;
            }
            throw new AssertionError("düğme bulunamadı: " + key);
        });
    }

    private void clickWidget(ClientGameTestContext context, String key) {
        AbstractWidget w = findWidget(context, key);
        context.getInput().setCursorPos(win(w.getX() + w.getWidth() / 2.0), win(w.getY() + w.getHeight() / 2.0));
        context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
        context.waitTicks(1);
        parkCursor(context);
    }

    private static boolean mentions(Component c, String key) {
        if (c.getContents() instanceof TranslatableContents t) {
            if (t.getKey().equals(key)) return true;
            for (Object arg : t.getArgs()) {
                if (arg instanceof Component inner && mentions(inner, key)) return true;
            }
        }
        for (Component sibling : c.getSiblings()) {
            if (mentions(sibling, key)) return true;
        }
        return false;
    }

    private static void switchLanguage(ClientGameTestContext context, String code) {
        if (context.computeOnClient(mc -> code.equals(mc.options.languageCode))) return;
        CompletableFuture<Void> reload = context.computeOnClient(mc -> {
            mc.options.languageCode = code;
            mc.getLanguageManager().setSelected(code);
            return mc.reloadResourcePacks();
        });
        context.waitFor(mc -> reload.isDone());
    }

    private static void screenshot(ClientGameTestContext context, String name) {
        context.runOnClient(mc -> {
            mc.gui.toastManager().clear();
            mc.gui.hud.getChat().clearMessages(false);
        });
        context.waitTick();
        context.takeScreenshot(TestScreenshotOptions.of(name).disableCounterPrefix());
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
