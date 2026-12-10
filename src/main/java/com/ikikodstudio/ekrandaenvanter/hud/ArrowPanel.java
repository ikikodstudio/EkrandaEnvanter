package com.ikikodstudio.ekrandaenvanter.hud;

import com.ikikodstudio.ekrandaenvanter.compat.Canvas;
import com.ikikodstudio.ekrandaenvanter.core.PanelId;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;

/**
 * Ok sayacı: yalnızca ana elde ya da yan elde yay/arbalet varken görünür.
 * Simge = silahın sıradaki mermisi; sayı = silahın kullanabildiği tüm mermiler. Yaratıcı modda ∞.
 * Kısayol çubuğunun solunda olduğu için aynalı (sayı ikonun solunda).
 */
public final class ArrowPanel implements HudPanel {
    private static final boolean MIRRORED = true;
    private final Size size = new Size(ValueRow.WIDTH, Style.ICON);
    private ItemStack icon = ItemStack.EMPTY;
    private Component value;
    private int color;

    @Override
    public PanelId id() {
        return PanelId.ARROWS;
    }

    @Override
    public Size prepare(Minecraft mc, Canvas c) {
        Player player = mc.player;
        ItemStack weapon = weapon(player);
        if (weapon.isEmpty()) return null;
        ItemStack next = player.getProjectile(weapon);
        icon = next.isEmpty() ? new ItemStack(Items.ARROW) : next;
        if (player.hasInfiniteMaterials()) {
            value = Texts.infinite();
            color = Style.WHITE;
        } else {
            int count = countAmmo(player, weapon);
            value = Texts.number(count);
            color = count == 0 ? Style.RED : Style.WHITE;
        }
        return size;
    }

    @Override
    public void render(Minecraft mc, Canvas c) {
        c.item(icon, ValueRow.iconX(MIRRORED), 0);
        ValueRow.value(c, 0, MIRRORED, value, color);
    }

    /** Elde tutulan yay/arbalet (önce ana el); yoksa boş. */
    public static ItemStack weapon(Player player) {
        if (player.getMainHandItem().getItem() instanceof ProjectileWeaponItem) return player.getMainHandItem();
        if (player.getOffhandItem().getItem() instanceof ProjectileWeaponItem) return player.getOffhandItem();
        return ItemStack.EMPTY;
    }

    /**
     * Envanterdeki (36 yuva) tüm uygun mermiler + elde tutulup yalnızca elden atılabilen mermiler
     * (ör. arbalet için yan eldeki havai fişek).
     */
    public static int countAmmo(Player player, ItemStack weapon) {
        ProjectileWeaponItem item = (ProjectileWeaponItem) weapon.getItem();
        Predicate<ItemStack> anywhere = item.getAllSupportedProjectiles();
        Predicate<ItemStack> held = item.getSupportedHeldProjectiles();
        Inventory inventory = player.getInventory();
        int count = 0;
        for (int i = 0; i < Inventory.INVENTORY_SIZE; i++) {
            ItemStack stack = inventory.getItem(i);
            if (anywhere.test(stack)) count += stack.getCount();
        }
        ItemStack offhand = player.getOffhandItem();
        if (held.test(offhand)) count += offhand.getCount();
        ItemStack mainhand = player.getMainHandItem();
        if (!anywhere.test(mainhand) && held.test(mainhand)) count += mainhand.getCount();
        return count;
    }
}
