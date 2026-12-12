package com.ikikodstudio.ekrandaenvanter.gametest.legacy;

import com.ikikodstudio.ekrandaenvanter.compat.McCompat;
import com.ikikodstudio.ekrandaenvanter.gametest.DrawnShareChecks;
import com.ikikodstudio.ekrandaenvanter.gametest.compat.LegacyCompat;
import com.ikikodstudio.ekrandaenvanter.screen.LayoutScreen;
import com.ikikodstudio.ekrandaenvanter.screen.SettingsScreen;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.NativeImage;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.world.effect.MobEffects;

/** gametest/DrawnShareTest'in 1.21–1.21.3 karşılığı: aynı senaryolar (DrawnShareChecks) eski düzenekle. */
final class LegacyDrawnShareTest {
    private LegacyDrawnShareTest() {}

    static void run(LegacyContext ctx) {
        DrawnShareChecks.run(new Harness(ctx));
    }

    private record Harness(LegacyContext ctx) implements DrawnShareChecks.Harness {
        @Override
        public void command(String cmd) {
            ctx.command(cmd);
        }

        @Override
        public void waitTicks(int n) {
            ctx.waitTicks(n);
        }

        @Override
        public void waitFrame() {
            ctx.waitFrames(1);
        }

        @Override
        public <T> T compute(Function<Minecraft, T> f) {
            return ctx.compute(f);
        }

        @Override
        public void pressKey(int key) {
            ctx.pressKey(key);
        }

        @Override
        public void giveEffect() {
            // 1.21.5'te SPEED adını aldı; bu düzenek yalnızca daha eski sürümlerde derlenir
            ctx.effect(MobEffects.MOVEMENT_SPEED, 600, 0);
        }

        @Override
        public void freeze(boolean frozen) {
            ctx.command(frozen ? "tick freeze" : "tick unfreeze");
            ctx.waitTicks(5);
        }

        @Override
        public <T> DrawnShareChecks.Shot<T> capture(String name, Function<Minecraft, T> sameFrame) {
            ctx.run(LegacyCompat::clearToastsAndChat);
            ctx.waitFrames(2);
            // Görüntü ve değer aynı karede (görev karenin başında çalışır; bellekte son çizilen kare durur)
            return ctx.compute(mc -> new DrawnShareChecks.Shot<>(name,
                    Screenshot.takeScreenshot(mc.getMainRenderTarget()), sameFrame.apply(mc), null));
        }

        @Override
        public void finish(DrawnShareChecks.Shot<?> shot, boolean keep) {
            if (keep) {
                ctx.save(shot.image(), shot.name()); // kaydeder ve kapatır
            } else {
                shot.image().close();
            }
        }

        @Override
        public int argb(NativeImage image, int x, int y) {
            return LegacyCompat.argb(image, x, y);
        }

        @Override
        public void openLayoutEditor() {
            ctx.pressKey(InputConstants.KEY_K);
            ctx.waitForScreen(SettingsScreen.class);
            ctx.clickWidget(SettingsScreen.KEY + "layout");
            ctx.waitForScreen(LayoutScreen.class);
            ctx.waitTicks(2);
        }

        @Override
        public void drag(double fromX, double fromY, int dx, int dy) {
            ctx.drag(fromX, fromY, dx, dy);
            ctx.setCursor(1, 120); // ipucu kutusu çıkmasın
        }

        @Override
        public void closeLayoutEditor() {
            ctx.pressKey(InputConstants.KEY_ESCAPE);
            ctx.waitForScreen(SettingsScreen.class);
            ctx.clickWidget("gui.done");
            ctx.waitFor(mc -> McCompat.screen(mc) == null, "oyuna dönüş");
            ctx.waitTicks(2);
        }

        @Override
        public void log(String message) {
            LegacyTestRunner.LOG.info(message);
        }
    }
}
