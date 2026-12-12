package com.ikikodstudio.ekrandaenvanter.gametest;

import com.ikikodstudio.ekrandaenvanter.compat.McCompat;
import com.ikikodstudio.ekrandaenvanter.gametest.compat.TestCompat;
import com.ikikodstudio.ekrandaenvanter.screen.LayoutScreen;
import com.ikikodstudio.ekrandaenvanter.screen.SettingsScreen;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Function;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** v0.3: ObjectShare "çizilen alanlar" senaryoları (DrawnShareChecks) Fabric istemci oyun testiyle (1.21.4+). */
public final class DrawnShareTest implements FabricClientGameTest {
    private static final Logger LOG = LoggerFactory.getLogger("ekrandaenvanter/cizilen-alanlar");

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            TestServerContext server = world.getServer();
            server.runCommand("time set noon");
            server.runCommand("weather clear");
            server.runCommand("gamemode survival @a");
            TestCompat.waitForChunksRender(world);
            context.waitTicks(20);
            DrawnShareChecks.run(new Harness(context, server));
        }
    }

    private static final class Harness implements DrawnShareChecks.Harness {
        private final ClientGameTestContext context;
        private final TestServerContext server;
        private final double windowScale;

        Harness(ClientGameTestContext context, TestServerContext server) {
            this.context = context;
            this.server = server;
            this.windowScale = context.computeOnClient(mc ->
                    (double) mc.getWindow().getScreenWidth() / mc.getWindow().getGuiScaledWidth());
        }

        @Override
        public void command(String cmd) {
            server.runCommand(cmd);
        }

        @Override
        public void waitTicks(int n) {
            context.waitTicks(n);
        }

        @Override
        public void waitFrame() {
            // Fabric oyun testinde her tikte bir kare çizilir
            context.waitTick();
        }

        @Override
        public <T> T compute(Function<Minecraft, T> f) {
            return context.computeOnClient(f::apply);
        }

        @Override
        public void pressKey(int key) {
            context.getInput().pressKey(key);
        }

        @Override
        public void giveEffect() {
            TestEffects.give(server, TestCompat.SPEED, 600, 0);
        }

        @Override
        public void freeze(boolean frozen) {
            // Görüntüler sabit kısmi tikle çekilir (TestCompat.withFixedPartialTick); ayrıca durdurmaya gerek yok
        }

        @Override
        public <T> DrawnShareChecks.Shot<T> capture(String name, Function<Minecraft, T> sameFrame) {
            context.runOnClient(TestCompat::clearToastsAndChat);
            context.waitTick();
            Path file = context.takeScreenshot(TestCompat.withFixedPartialTick(
                    TestScreenshotOptions.of(name).disableCounterPrefix()));
            T value = context.computeOnClient(sameFrame::apply);
            try (InputStream in = Files.newInputStream(file)) {
                return new DrawnShareChecks.Shot<>(name, NativeImage.read(in), value, file);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }

        @Override
        public void finish(DrawnShareChecks.Shot<?> shot, boolean keep) {
            shot.image().close();
            if (!keep) {
                try {
                    Files.deleteIfExists((Path) shot.handle());
                } catch (IOException ignored) {
                    // test çıktısı; silinemezse önemli değil
                }
            }
        }

        @Override
        public int argb(NativeImage image, int x, int y) {
            return image.getPixel(x, y);
        }

        @Override
        public void openLayoutEditor() {
            context.getInput().pressKey(InputConstants.KEY_K);
            context.waitForScreen(SettingsScreen.class);
            context.clickScreenButton(SettingsScreen.KEY + "layout");
            context.waitForScreen(LayoutScreen.class);
            context.waitTicks(2);
        }

        @Override
        public void drag(double fromX, double fromY, int dx, int dy) {
            // Gerçek fare: bas, adım adım taşı, bırak (SettingsScreenTest ile aynı)
            context.getInput().setCursorPos(fromX * windowScale, fromY * windowScale);
            context.waitTick();
            context.getInput().holdMouse(InputConstants.MOUSE_BUTTON_LEFT);
            context.waitTick();
            int steps = 10;
            for (int i = 1; i <= steps; i++) {
                context.getInput().setCursorPos((fromX + dx * i / (double) steps) * windowScale,
                        (fromY + dy * i / (double) steps) * windowScale);
                context.waitTick();
            }
            context.getInput().releaseMouse(InputConstants.MOUSE_BUTTON_LEFT);
            context.waitTicks(2);
            context.getInput().setCursorPos(2, 120 * windowScale); // ipucu kutusu çıkmasın
        }

        @Override
        public void closeLayoutEditor() {
            context.getInput().pressKey(InputConstants.KEY_ESCAPE);
            context.waitForScreen(SettingsScreen.class);
            context.clickScreenButton("gui.done");
            context.waitFor(mc -> McCompat.screen(mc) == null);
            context.waitTicks(2);
        }

        @Override
        public void log(String message) {
            LOG.info(message);
        }
    }
}
