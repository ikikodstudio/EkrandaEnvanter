package com.ikikodstudio.ekrandaenvanter.hud;

import com.ikikodstudio.ekrandaenvanter.compat.Canvas;
import com.ikikodstudio.ekrandaenvanter.core.PanelId;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;

/**
 * Boş yuva sayacı: ana envanter + kısayol çubuğundaki (36 yuva) boş yuva sayısı; envanter doluysa kırmızı 0.
 * İkon: kendi çizdiğimiz küçük envanter yuvası. Kısayol çubuğunun sağında (ikon solda, sayı sağda).
 */
public final class EmptySlotsPanel implements HudPanel {
    private static final boolean MIRRORED = false;
    // Oyunun envanter yuvası renklerine benzer kabartma: gölge üst/sol, ışık alt/sağ
    private static final int SLOT_FILL = 0xC08B8B8B;
    private static final int SLOT_DARK = 0xFF373737;
    private static final int SLOT_LIGHT = 0xFFFFFFFF;

    private final Size size = new Size(ValueRow.WIDTH, Style.ICON);
    private int empty;

    @Override
    public PanelId id() {
        return PanelId.EMPTY_SLOTS;
    }

    @Override
    public Size prepare(Minecraft mc, Canvas c) {
        empty = countEmpty(mc.player);
        return size;
    }

    @Override
    public void render(Minecraft mc, Canvas c) {
        int x = ValueRow.iconX(MIRRORED);
        // 14×14 yuva, 16×16 ikon alanının ortasında
        c.fill(x + 1, 1, x + 15, 15, SLOT_FILL);
        c.fill(x + 1, 1, x + 15, 2, SLOT_DARK);
        c.fill(x + 1, 1, x + 2, 15, SLOT_DARK);
        c.fill(x + 1, 14, x + 15, 15, SLOT_LIGHT);
        c.fill(x + 14, 1, x + 15, 15, SLOT_LIGHT);
        ValueRow.value(c, 0, MIRRORED, Texts.number(empty), empty == 0 ? Style.RED : Style.WHITE);
    }

    public static int countEmpty(Player player) {
        Inventory inventory = player.getInventory();
        int empty = 0;
        for (int i = 0; i < Inventory.INVENTORY_SIZE; i++) {
            if (inventory.getItem(i).isEmpty()) empty++;
        }
        return empty;
    }
}
