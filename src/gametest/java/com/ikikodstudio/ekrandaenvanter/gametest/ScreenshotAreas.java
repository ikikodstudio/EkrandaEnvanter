package com.ikikodstudio.ekrandaenvanter.gametest;

import com.ikikodstudio.ekrandaenvanter.EkrandaEnvanter;
import com.ikikodstudio.ekrandaenvanter.compat.McCompat;
import com.ikikodstudio.ekrandaenvanter.core.ModSettings;
import com.ikikodstudio.ekrandaenvanter.core.PanelId;
import com.ikikodstudio.ekrandaenvanter.hud.HudRenderer;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/**
 * ./test.sh gorunus için: her ekran görüntüsünün yanına {@code <ad>.alanlar.txt} yazar (git'e girmez, build/ altında).
 * İçerik (GUI pikseli): {@code gui <ölçek>}, EE'nin panel alanları ({@code ee x y w h}), gerçek zamana bağlı öğeler
 * ({@code zaman x y w h}: parıltılı eşya, gerçek saate göre yanıp sönen ekipman satırı) ve EE ekranı açıksa {@code tam}.
 *
 * DİKKAT: bu sınıf v0.2.0 jar'ıyla da çalışır (gorunus); yalnızca v0.2.0'da da bulunan API'leri kullanır.
 */
public final class ScreenshotAreas {
    /**
     * ./test.sh gorunus kipi: her görüntünün yanına aynı karede paneller kapalı bir görüntü ({@code <ad>.kapali.png})
     * de çekilir; karşılaştırma EE'nin görüntüye kattığını (açık ↔ kapalı farkı) iki sürüm arasında karşılaştırır.
     */
    public static final boolean APPEARANCE_RUN = Boolean.getBoolean("ekranda.gorunus");
    /**
     * Görünüş kipinde her görüntüden önce beklenen tik: eldeki eşyanın kalkma animasyonu ve görüş alanı geçişi
     * (Hız etkisi) bitsin, sahne iki çalışmada aynı olsun (tik sayısı aynı → belirlenimli).
     */
    public static final int SETTLE_TICKS = 60;

    private static final EquipmentSlot[] LEFT = {EquipmentSlot.MAINHAND, EquipmentSlot.HEAD, EquipmentSlot.CHEST};
    private static final EquipmentSlot[] RIGHT = {EquipmentSlot.OFFHAND, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private ScreenshotAreas() {}

    public static void write(Path png, String text) {
        String name = png.getFileName().toString().replaceFirst("\\.png$", "");
        try {
            Files.writeString(png.resolveSibling(name + ".alanlar.txt"), text);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * İstemci iş parçacığında, görüntüyle aynı anda çağrılır. {@code blinkControlled}: görüntü yanıp sönmenin bilinen
     * evresinde çekildiyse (yanıp sönen satır zamana bağlı sayılmaz, karşılaştırılır).
     */
    public static String describe(Minecraft mc, boolean blinkControlled) {
        StringBuilder sb = new StringBuilder();
        sb.append("gui ").append((int) Math.round((double) mc.getWindow().getGuiScale())).append('\n');
        Screen screen = McCompat.screen(mc);
        if (screen != null && screen.getClass().getName().startsWith("com.ikikodstudio.ekrandaenvanter.")) {
            sb.append("tam\n");
        }
        ModSettings s = EkrandaEnvanter.settings();
        float scale = (float) s.hudScale;
        for (HudRenderer.Rect r : EkrandaEnvanter.HUD.lastRects()) {
            box(sb, "ee", r.x(), r.y(), r.width(), r.height());
            if (r.placeholder() || mc.player == null) continue;
            if (r.id() == PanelId.INVENTORY) {
                for (int i = 0; i < 27; i++) {
                    ItemStack stack = mc.player.getInventory().getItem(9 + i);
                    if (stack.isEmpty() || !stack.hasFoil()) continue;
                    int col = i % 9, row = i / 9;
                    box(sb, "zaman", r.x() + (int) Math.floor(col * 18 * scale), r.y() + (int) Math.floor(row * 18 * scale),
                            (int) Math.ceil(18 * scale), (int) Math.ceil(18 * scale));
                }
            } else if (r.id() == PanelId.EQUIPMENT_LEFT || r.id() == PanelId.EQUIPMENT_RIGHT) {
                EquipmentSlot[] slots = r.id() == PanelId.EQUIPMENT_LEFT ? LEFT : RIGHT;
                for (int i = 0; i < slots.length; i++) {
                    ItemStack stack = mc.player.getItemBySlot(slots[i]);
                    boolean blinks = !blinkControlled && stack.isDamageableItem()
                            && s.isDurabilityLow(stack.getDamageValue(), stack.getMaxDamage());
                    if (!stack.hasFoil() && !blinks) continue;
                    // Satır: ikon + yanıp sönme karesi (ikonun 1 px dışı) + değer yazısı
                    box(sb, "zaman", r.x(), r.y() + (int) Math.floor((i * 17 - 1) * scale), r.width(),
                            (int) Math.ceil(18 * scale));
                }
            }
        }
        return sb.toString();
    }

    /** Bütün panelleri gizler; önceki açık/kapalı durumlarını döndürür. */
    public static boolean[] hidePanels() {
        PanelId[] ids = PanelId.values();
        boolean[] saved = new boolean[ids.length];
        for (int i = 0; i < ids.length; i++) {
            saved[i] = EkrandaEnvanter.settings().isEnabled(ids[i]);
            EkrandaEnvanter.settings().setEnabled(ids[i], false);
        }
        return saved;
    }

    public static void restorePanels(boolean[] saved) {
        PanelId[] ids = PanelId.values();
        for (int i = 0; i < ids.length; i++) EkrandaEnvanter.settings().setEnabled(ids[i], saved[i]);
    }

    private static void box(StringBuilder sb, String kind, int x, int y, int w, int h) {
        sb.append(kind).append(' ').append(x).append(' ').append(y).append(' ').append(w).append(' ').append(h).append('\n');
    }
}
