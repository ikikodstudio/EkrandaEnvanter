package com.ikikodstudio.ekrandaenvanter.hud;

import com.ikikodstudio.ekrandaenvanter.EkrandaEnvanter;
import com.ikikodstudio.ekrandaenvanter.compat.Canvas;
import com.ikikodstudio.ekrandaenvanter.compat.McCompat;
import com.ikikodstudio.ekrandaenvanter.core.Blink;
import com.ikikodstudio.ekrandaenvanter.core.Durability;
import com.ikikodstudio.ekrandaenvanter.core.ModSettings;
import com.ikikodstudio.ekrandaenvanter.core.PanelId;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Kısayol çubuğunun bir yanındaki 3 ekipman yuvası; her zaman görünür.
 * <ul>
 *   <li>Dayanıklılığı olan eşya: ikon + yüzde (yeşil/sarı/kırmızı), eşik altında ikon arkası kırmızı yanıp söner.</li>
 *   <li>Dayanıklılığı olmayan eşya: ikon + adet.</li>
 *   <li>Boş yuva: oyunun kendi soluk yuva silueti, yazı yok.</li>
 * </ul>
 */
public final class EquipmentPanel implements HudPanel {
    private record Slot(EquipmentSlot slot, Identifier silhouette) {}

    private final PanelId id;
    private final boolean mirrored;
    private final Slot[] slots;
    private final Size size;
    private Player player;

    private EquipmentPanel(PanelId id, boolean mirrored, Slot... slots) {
        this.id = id;
        this.mirrored = mirrored;
        this.slots = slots;
        this.size = new Size(ValueRow.WIDTH, Style.rows(slots.length));
    }

    /** Sol grup (yukarıdan aşağı): ana el, miğfer, göğüslük. */
    public static EquipmentPanel left() {
        return new EquipmentPanel(PanelId.EQUIPMENT_LEFT, true,
                new Slot(EquipmentSlot.MAINHAND, McCompat.vanillaSprite("container/slot/sword")),
                new Slot(EquipmentSlot.HEAD, McCompat.vanillaSprite("container/slot/helmet")),
                new Slot(EquipmentSlot.CHEST, McCompat.vanillaSprite("container/slot/chestplate")));
    }

    /** Sağ grup (yukarıdan aşağı): yan el, pantolon, bot. */
    public static EquipmentPanel right() {
        return new EquipmentPanel(PanelId.EQUIPMENT_RIGHT, false,
                new Slot(EquipmentSlot.OFFHAND, McCompat.vanillaSprite("container/slot/shield")),
                new Slot(EquipmentSlot.LEGS, McCompat.vanillaSprite("container/slot/leggings")),
                new Slot(EquipmentSlot.FEET, McCompat.vanillaSprite("container/slot/boots")));
    }

    @Override
    public PanelId id() {
        return id;
    }

    @Override
    public Size prepare(Minecraft mc, Canvas canvas) {
        player = mc.player;
        return size;
    }

    @Override
    public void render(Minecraft mc, Canvas c) {
        ModSettings settings = EkrandaEnvanter.settings();
        boolean blinkOn = Blink.isOn(McCompat.millis());
        int iconX = ValueRow.iconX(mirrored);
        for (int i = 0; i < slots.length; i++) {
            int y = i * Style.ROW;
            ItemStack stack = player.getItemBySlot(slots[i].slot());
            if (stack.isEmpty()) {
                c.sprite(slots[i].silhouette(), iconX + 1, y + 1, Style.ICON, Style.ICON, Style.SILHOUETTE_SHADOW);
                c.sprite(slots[i].silhouette(), iconX, y, Style.ICON, Style.ICON, Style.SILHOUETTE);
                continue;
            }
            Component value;
            int color;
            if (stack.isDamageableItem()) {
                int damage = stack.getDamageValue();
                int max = stack.getMaxDamage();
                int percent = Durability.percent(damage, max);
                value = Texts.percent(percent);
                color = Style.durabilityColor(percent);
                if (blinkOn && settings.isDurabilityLow(damage, max)) {
                    c.fill(iconX - 1, y - 1, iconX + Style.ICON + 1, y + Style.ICON + 1, Style.WARNING_BG);
                }
            } else {
                value = Texts.number(stack.getCount());
                color = Style.WHITE;
            }
            c.item(stack, iconX, y);
            ValueRow.value(c, y, mirrored, value, color);
        }
    }
}
