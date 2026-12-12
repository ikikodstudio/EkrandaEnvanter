package com.ikikodstudio.ekrandaenvanter.gametest.legacy;

import com.ikikodstudio.ekrandaenvanter.EkrandaEnvanter;
import com.ikikodstudio.ekrandaenvanter.compat.McCompat;
import com.ikikodstudio.ekrandaenvanter.core.PanelId;
import com.ikikodstudio.ekrandaenvanter.gametest.ScreenshotAreas;
import com.ikikodstudio.ekrandaenvanter.gametest.compat.LegacyCompat;
import com.ikikodstudio.ekrandaenvanter.hud.HudRenderer;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.Window;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

/**
 * Fabric oyun testi API'sinin (1.21.4+) küçük karşılığı. Test ayrı bir iş parçacığında çalışır;
 * oyunla ilgili her şey istemci (ya da sunucu) iş parçacığına gönderilip sonucu beklenir.
 *
 * Ekran görüntüsü oyunun kendi çizim belleğinden (ana çizim hedefi) alınır; ekran izni gerekmez.
 * Görev her karenin başında çalışır, o anda bellekte bir önceki kare durur: bu yüzden önce kare beklenir.
 */
final class LegacyContext {
    private static final long TIMEOUT_MS = 120_000;

    final Minecraft mc = Minecraft.getInstance();
    private final AtomicLong ticks;
    private final AtomicLong frames;
    private final Path screenshots;
    private int counter;

    LegacyContext(AtomicLong ticks, AtomicLong frames, Path screenshots) {
        this.ticks = ticks;
        this.frames = frames;
        this.screenshots = screenshots;
    }

    // ---- istemci / sunucu iş parçacığı ----

    <T> T compute(Function<Minecraft, T> f) {
        return await(CompletableFuture.supplyAsync(() -> f.apply(mc), mc));
    }

    void run(Consumer<Minecraft> c) {
        compute(m -> {
            c.accept(m);
            return null;
        });
    }

    /** Sunucu iş parçacığında komut çalıştırır (tam yetkili sunucu kaynağıyla). */
    void command(String cmd) {
        onServer(s -> s.getCommands().performPrefixedCommand(s.createCommandSourceStack(), cmd));
    }

    void onServer(Consumer<MinecraftServer> c) {
        MinecraftServer server = compute(Minecraft::getSingleplayerServer);
        check(server != null, "tek oyunculu sunucu yok");
        await(CompletableFuture.runAsync(() -> c.accept(server), server));
    }

    private static <T> T await(CompletableFuture<T> future) {
        try {
            return future.get(TIMEOUT_MS, TimeUnit.MILLISECONDS);
        } catch (ExecutionException e) {
            Throwable cause = e.getCause() instanceof java.util.concurrent.CompletionException ce ? ce.getCause() : e.getCause();
            if (cause instanceof Error err) throw err;
            if (cause instanceof RuntimeException re) throw re;
            throw new RuntimeException(cause);
        } catch (InterruptedException | TimeoutException e) {
            dumpRenderThread();
            throw new AssertionError("oyun " + TIMEOUT_MS / 1000 + " sn içinde yanıt vermedi", e);
        }
    }

    /** Takılmada nerede beklediği görünsün diye çizim iş parçacığının yığınını günlüğe yazar. */
    private static void dumpRenderThread() {
        Thread.getAllStackTraces().forEach((thread, stack) -> {
            if (!thread.getName().equals("Render thread") && !thread.getName().equals("Server thread")) return;
            StringBuilder sb = new StringBuilder(thread.getName()).append(" (").append(thread.getState()).append(')');
            for (StackTraceElement e : stack) sb.append("\n    at ").append(e);
            LegacyTestRunner.LOG.error(sb.toString());
        });
    }

    // ---- bekleme ----

    void waitTicks(int n) {
        long target = ticks.get() + n;
        waitUntil(() -> ticks.get() >= target, n + " tik");
    }

    void waitTick() {
        waitTicks(1);
    }

    void waitFrames(int n) {
        long target = frames.get() + n;
        waitUntil(() -> frames.get() >= target, n + " kare");
    }

    void waitFor(Predicate<Minecraft> condition, String what) {
        waitUntil(() -> compute(condition::test), what);
    }

    void waitForScreen(Class<? extends Screen> type) {
        waitFor(m -> type.isInstance(McCompat.screen(m)), type.getSimpleName() + " ekranı");
    }

    private static void waitUntil(BooleanSupplier condition, String what) {
        long end = System.currentTimeMillis() + TIMEOUT_MS;
        while (!condition.getAsBoolean()) {
            if (System.currentTimeMillis() > end) throw new AssertionError("beklenen olmadı: " + what);
            try {
                Thread.sleep(5);
            } catch (InterruptedException e) {
                throw new AssertionError("kesildi", e);
            }
        }
    }

    // ---- ekran görüntüsü ----

    /** Bildirim ve sohbeti temizler, sonra numaralı görüntü kaydeder (ör. 01-envanter-dolu.png). */
    Path screenshot(String name) {
        return screenshot(name, false);
    }

    /** {@code blinkControlled}: yanıp sönmenin bilinen evresinde çekiliyor (bkz. ScreenshotAreas). */
    Path screenshot(String name, boolean blinkControlled) {
        return screenshotNamed(String.format("%02d-%s", ++counter, name), blinkControlled);
    }

    Path screenshotNamed(String name) {
        return screenshotNamed(name, false);
    }

    Path screenshotNamed(String name, boolean blinkControlled) {
        if (ScreenshotAreas.APPEARANCE_RUN && !blinkControlled) waitTicks(ScreenshotAreas.SETTLE_TICKS);
        run(LegacyCompat::clearToastsAndChat);
        waitFrames(2);
        // Görüntü ve alanlar aynı karede (./test.sh gorunus)
        record Shot(NativeImage image, String areas) {}
        Shot shot = compute(m -> new Shot(Screenshot.takeScreenshot(m.getMainRenderTarget()),
                ScreenshotAreas.describe(m, blinkControlled)));
        Path png = save(shot.image(), name);
        ScreenshotAreas.write(png, shot.areas());
        if (ScreenshotAreas.APPEARANCE_RUN) {
            // ./test.sh gorunus: paneller kapalı eş görüntü (bkz. ScreenshotAreas)
            boolean[] saved = compute(m -> ScreenshotAreas.hidePanels());
            waitFrames(2);
            save(grab(), name + ".kapali");
            run(m -> ScreenshotAreas.restorePanels(saved));
            waitFrames(2);
        }
        return png;
    }

    /** Son çizilen karenin kopyası (çağıran kapatır). */
    NativeImage grab() {
        return compute(m -> Screenshot.takeScreenshot(m.getMainRenderTarget()));
    }

    Path save(NativeImage image, String name) {
        try (image) {
            Files.createDirectories(screenshots);
            Path file = screenshots.resolve(name + ".png");
            image.writeToFile(file);
            return file;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    // ---- girdi ----

    /** Gerçek tuş girişi yolu: oyunun klavye işleyicisine bas + bırak. */
    void pressKey(int key) {
        run(m -> {
            long window = m.getWindow().getWindow();
            m.keyboardHandler.keyPress(window, key, 0, InputConstants.PRESS, 0);
            m.keyboardHandler.keyPress(window, key, 0, InputConstants.RELEASE, 0);
        });
    }

    /**
     * Fare konumu (GUI pikseli). Gerçek imleç taşınmaz (kullanıcının faresi oynamasın); oyunun okuduğu konum yazılır,
     * böylece ekranlar fareyi o noktada sanıp çizer (ör. üstüne gelinen panelin çerçevesi).
     */
    void setCursor(double guiX, double guiY) {
        run(m -> {
            Window w = m.getWindow();
            setMouseField(m, "xpos", guiX * w.getScreenWidth() / w.getGuiScaledWidth());
            setMouseField(m, "ypos", guiY * w.getScreenHeight() / w.getGuiScaledHeight());
        });
    }

    private static void setMouseField(Minecraft m, String name, double value) {
        try {
            // Geliştirme ortamında oyun Mojang adlarıyla çalışır; alan adı sabittir
            Field f = m.mouseHandler.getClass().getDeclaredField(name);
            f.setAccessible(true);
            f.setDouble(m.mouseHandler, value);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Açık ekranda sol tık (bas + bırak), ekranın kendi fare yöntemleriyle. */
    void click(double x, double y) {
        setCursor(x, y);
        run(m -> {
            Screen s = McCompat.screen(m);
            s.mouseClicked(x, y, InputConstants.MOUSE_BUTTON_LEFT);
            s.mouseReleased(x, y, InputConstants.MOUSE_BUTTON_LEFT);
        });
        waitTick();
    }

    /** Basılı tutup (dx, dy) GUI pikseli kadar adım adım sürükler. */
    void drag(double fromX, double fromY, int dx, int dy) {
        setCursor(fromX, fromY);
        run(m -> McCompat.screen(m).mouseClicked(fromX, fromY, InputConstants.MOUSE_BUTTON_LEFT));
        waitTick();
        int steps = 10;
        double stepX = dx / (double) steps, stepY = dy / (double) steps;
        for (int i = 1; i <= steps; i++) {
            double x = fromX + stepX * i, y = fromY + stepY * i;
            setCursor(x, y);
            run(m -> McCompat.screen(m).mouseDragged(x, y, InputConstants.MOUSE_BUTTON_LEFT, stepX, stepY));
            waitTick();
        }
        run(m -> McCompat.screen(m).mouseReleased(fromX + dx, fromY + dy, InputConstants.MOUSE_BUTTON_LEFT));
        waitTicks(2);
    }

    /** Açık ekranda, yazısı verilen çeviri anahtarını içeren düğme. */
    AbstractWidget findWidget(String key) {
        return compute(m -> {
            for (GuiEventListener child : McCompat.screen(m).children()) {
                if (child instanceof AbstractWidget w && mentions(w.getMessage(), key)) return w;
            }
            throw new AssertionError("düğme bulunamadı: " + key);
        });
    }

    void clickWidget(String key) {
        AbstractWidget w = findWidget(key);
        click(w.getX() + w.getWidth() / 2.0, w.getY() + w.getHeight() / 2.0);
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

    // ---- oyun durumu ----

    void item(String slot, String item) {
        command("item replace entity @a " + slot + " with " + item);
    }

    /** Parçacıksız efekt (bkz. gametest/TestEffects); seconds &lt; 0 → sonsuz. */
    void effect(Holder<MobEffect> effect, int seconds, int amplifier) {
        int ticks = seconds < 0 ? MobEffectInstance.INFINITE_DURATION : seconds * 20;
        onServer(s -> s.getPlayerList().getPlayers().forEach(p ->
                p.addEffect(new MobEffectInstance(effect, ticks, amplifier, false, false, true))));
    }

    void setPanels(Set<PanelId> enabled) {
        run(m -> {
            for (PanelId id : PanelId.values()) EkrandaEnvanter.settings().setEnabled(id, enabled.contains(id));
        });
    }

    HudRenderer.Rect rect(PanelId id) {
        return compute(m -> EkrandaEnvanter.HUD.lastRects().stream()
                .filter(r -> r.id() == id).findFirst()
                .orElseThrow(() -> new AssertionError(id + " paneli ekranda yok")));
    }

    static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
