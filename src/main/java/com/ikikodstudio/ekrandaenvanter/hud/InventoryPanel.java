package com.ikikodstudio.ekrandaenvanter.hud;

import com.ikikodstudio.ekrandaenvanter.compat.Canvas;
import com.ikikodstudio.ekrandaenvanter.core.PanelId;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** Ana envanterin 27 yuvası (9×3, kısayol çubuğu hariç). */
public final class InventoryPanel implements HudPanel {
    static final int COLUMNS = 9;
    static final int ROWS = 3;
    /** Kısayol çubuğundan sonraki ilk ana envanter yuvası. */
    static final int FIRST_SLOT = Inventory.SELECTION_SIZE;

    private final Size size = new Size(Style.PAD * 2 + COLUMNS * Style.SLOT, Style.PAD * 2 + ROWS * Style.SLOT);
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

    @Override
    public void render(Minecraft mc, Canvas c) {
        Style.panelBackground(c, size.width(), size.height());
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                int x = Style.PAD + col * Style.SLOT;
                int y = Style.PAD + row * Style.SLOT;
                Style.slotBackground(c, x, y);
                ItemStack stack = inventory.getItem(FIRST_SLOT + row * COLUMNS + col);
                if (!stack.isEmpty()) {
                    c.item(stack, x + 1, y + 1);
                    c.itemDecorations(stack, x + 1, y + 1);
                }
            }
        }
    }
}
