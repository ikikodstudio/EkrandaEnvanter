package com.ikikodstudio.ekrandaenvanter.hud;

import com.ikikodstudio.ekrandaenvanter.compat.Canvas;
import com.ikikodstudio.ekrandaenvanter.core.DrawnAreas;
import com.ikikodstudio.ekrandaenvanter.core.PanelId;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/**
 * Ana envanterin 27 yuvası (9×3, kısayol çubuğu hariç). Arka plan ve yuva kutusu yok;
 * yalnızca dolu yuvaların ikonu, adedi ve dayanıklılık çubuğu çizilir.
 * Boyut 160×52: ortadaki yuvanın merkezi panelin merkezine denk gelir (nişangâh hizası).
 */
public final class InventoryPanel implements HudPanel {
    static final int COLUMNS = 9;
    static final int ROWS = 3;
    /** Kısayol çubuğundan sonraki ilk ana envanter yuvası (kısayol çubuğu 9 yuva; Inventory.SELECTION_SIZE 1.21.5 öncesi gizli). */
    static final int FIRST_SLOT = 9;

    private final Size size = new Size(Style.span(COLUMNS), Style.span(ROWS));
    private Inventory inventory;

    @Override
    public PanelId id() {
        return PanelId.INVENTORY;
    }

    @Override
    public Size prepare(Minecraft mc, Canvas canvas) {
        inventory = mc.player.getInventory();
        return size;
    }

    /** Yalnızca dolu yuvalar (simge + adet yazısı ve gölgesi: yuva başına 18×18). */
    @Override
    public void reportDrawn(DrawnAreas.Frame frame, int x, int y, double scale, int width, int height) {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                int slot = FIRST_SLOT + row * COLUMNS + col;
                if (inventory.getItem(slot).isEmpty()) continue;
                frame.slot(id().key, slot, x, y, scale, col * Style.SLOT, row * Style.SLOT, Style.SLOT);
            }
        }
    }

    @Override
    public void render(Minecraft mc, Canvas c) {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                ItemStack stack = inventory.getItem(FIRST_SLOT + row * COLUMNS + col);
                if (stack.isEmpty()) continue;
                int x = col * Style.SLOT;
                int y = row * Style.SLOT;
                c.item(stack, x, y);
                c.itemDecorations(stack, x, y);
            }
        }
    }
}
