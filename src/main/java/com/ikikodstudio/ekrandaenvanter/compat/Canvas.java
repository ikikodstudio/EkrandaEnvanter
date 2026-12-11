package com.ikikodstudio.ekrandaenvanter.compat;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.ItemStack;

/**
 * Panellerin kullandığı ince çizim arayüzü. Sürüme özel GuiGraphics farkları yalnızca
 * uygulamada ({@link GuiCanvas}) bulunur; panel kodu bu farkları görmez.
 * Renkler 0xAARRGGBB biçimindedir.
 */
public interface Canvas {
    /** GUI ölçekli ekran genişliği/yüksekliği. */
    int width();

    int height();

    void fill(int x1, int y1, int x2, int y2, int argb);

    /** 1 piksellik çerçeve. */
    void outline(int x, int y, int w, int h, int argb);

    void text(Component text, int x, int y, int argb, boolean shadow);

    int textWidth(Component text);

    int lineHeight();

    /** 16×16 eşya ikonu. */
    void item(ItemStack stack, int x, int y);

    /** Oyunun kendi adet yazısı ve dayanıklılık çubuğu. */
    void itemDecorations(ItemStack stack, int x, int y);

    /** Oyunun GUI atlasındaki bir sprite (ör. boş zırh yuvası silueti); argb ile renklendirilir/soldurulur. */
    void sprite(Identifier sprite, int x, int y, int w, int h, int argb);

    /** Boş ekipman yuvasının oyundaki silueti (name: sword, helmet, chestplate, leggings, boots, shield). */
    void slotSilhouette(String name, int x, int y, int size, int argb);

    /** Oyunun kendi efekt simgesi ({@code size}×{@code size}; HUD'da 18). */
    void effectIcon(Holder<MobEffect> effect, int x, int y, int size);

    /** Dönüşüm yığını: {@code push} → {@code translate}/{@code scale} → çizim → {@code pop}. */
    void push();

    void translate(float x, float y);

    void scale(float s);

    void pop();
}
