package com.ikikodstudio.ekrandaenvanter.compat;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.ItemStack;
// Doku çizim hattı: 26.4 GuiPipeline, 1.21.6 RenderPipelines, 1.21.2 RenderType işlevi
//? if >=26.4 {
/*import net.minecraft.client.gui.GuiPipeline;
*///?} else if >=1.21.6 {
import net.minecraft.client.renderer.RenderPipelines;
//?} else if >=1.21.2 {
/*import net.minecraft.client.renderer.RenderType;
*///?}
// Efekt simgesi: 26.2 Hud, 1.21.6 Gui (GUI atlası); öncesinde ayrı efekt atlası (Minecraft.getMobEffectTextures)
// 1.21.4 öncesi: boş yuva siluetleri blok atlasında
//? if <1.21.4 {
/*import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.inventory.InventoryMenu;
*///?}

//? if >=26.2 {
import net.minecraft.client.gui.Hud;
//?} else if >=1.21.6 {
/*import net.minecraft.client.gui.Gui;
*///?} else {
/*import net.minecraft.client.Minecraft;
*///?}

/**
 * {@link Canvas} uygulaması: GuiGraphics sürüm farklarının tek yeri.
 * Sınıf adı 26.1'de değişti; stonecutter.gradle.kts'teki dize değişimiyle çevrilir.
 */
public final class GuiCanvas implements Canvas {
    private final GuiGraphicsExtractor g;
    private final Font font;

    public GuiCanvas(GuiGraphicsExtractor g, Font font) {
        this.g = g;
        this.font = font;
    }

    @Override
    public int width() {
        return g.guiWidth();
    }

    @Override
    public int height() {
        return g.guiHeight();
    }

    @Override
    public void fill(int x1, int y1, int x2, int y2, int argb) {
        g.fill(x1, y1, x2, y2, argb);
    }

    // 26.1: GuiGraphicsExtractor yöntem adları kısaldı (renderOutline → outline, drawString → text,
    // renderItem → item, renderItemDecorations → itemDecorations)
    @Override
    public void outline(int x, int y, int w, int h, int argb) {
        //? if >=26.1 {
        g.outline(x, y, w, h, argb);
        //?} else if >=1.21.9 && <1.21.11 {
        /*g.submitOutline(x, y, w, h, argb); // yalnızca 1.21.9–1.21.10'da bu ad
        *///?} else {
        /*g.renderOutline(x, y, w, h, argb);
        *///?}
    }

    @Override
    public void text(Component text, int x, int y, int argb, boolean shadow) {
        //? if >=26.1 {
        g.text(font, text, x, y, argb, shadow);
        //?} else {
        /*g.drawString(font, text, x, y, argb, shadow);
        *///?}
    }

    @Override
    public int textWidth(Component text) {
        return font.width(text);
    }

    @Override
    public int lineHeight() {
        return font.lineHeight;
    }

    @Override
    public void item(ItemStack stack, int x, int y) {
        //? if >=26.1 {
        g.item(stack, x, y);
        //?} else {
        /*g.renderItem(stack, x, y);
        *///?}
    }

    @Override
    public void itemDecorations(ItemStack stack, int x, int y) {
        //? if >=26.1 {
        g.itemDecorations(font, stack, x, y);
        //?} else {
        /*g.renderItemDecorations(font, stack, x, y);
        *///?}
    }

    @Override
    public void sprite(Identifier sprite, int x, int y, int w, int h, int argb) {
        //? if >=26.4 {
        /*g.blitSprite(GuiPipeline.TEXTURED, sprite, x, y, w, h, argb);
        *///?} else if >=1.21.6 {
        g.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, w, h, argb);
        //?} else if >=1.21.2 {
        /*g.blitSprite(RenderType::guiTextured, sprite, x, y, w, h, argb);
        *///?} else {
        /*// 1.21–1.21.1: renk parametresi yok, çizim rengi ayrıca verilir ve geri alınır
        g.setColor((argb >> 16 & 0xFF) / 255f, (argb >> 8 & 0xFF) / 255f, (argb & 0xFF) / 255f, (argb >>> 24) / 255f);
        g.blitSprite(sprite, x, y, w, h);
        g.setColor(1f, 1f, 1f, 1f);
        *///?}
    }

    @Override
    public void slotSilhouette(String name, int x, int y, int size, int argb) {
        // 1.21.4: siluetler GUI atlasına taşındı (container/slot/…); önceden blok atlasında (item/empty_…)
        //? if >=1.21.4 {
        sprite(Identifier.withDefaultNamespace("container/slot/" + name), x, y, size, size, argb);
        //?} else if >=1.21.2 {
        /*g.blitSprite(RenderType::guiTextured, legacySilhouette(name), x, y, size, size, argb);
        *///?} else {
        /*g.setColor((argb >> 16 & 0xFF) / 255f, (argb >> 8 & 0xFF) / 255f, (argb & 0xFF) / 255f, (argb >>> 24) / 255f);
        g.blit(x, y, 0, size, size, legacySilhouette(name));
        g.setColor(1f, 1f, 1f, 1f);
        *///?}
    }

    //? if <1.21.4 {
    /*private static TextureAtlasSprite legacySilhouette(String name) {
        String path = name.equals("sword") ? "item/empty_slot_sword" : "item/empty_armor_slot_" + name;
        return Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(Identifier.withDefaultNamespace(path));
    }
    *///?}

    @Override
    public void effectIcon(Holder<MobEffect> effect, int x, int y, int size) {
        //? if >=26.2 {
        sprite(Hud.getMobEffectSprite(effect), x, y, size, size, 0xFFFFFFFF);
        //?} else if >=1.21.6 {
        /*sprite(Gui.getMobEffectSprite(effect), x, y, size, size, 0xFFFFFFFF);
        *///?} else if >=1.21.2 {
        /*g.blitSprite(RenderType::guiTextured, Minecraft.getInstance().getMobEffectTextures().get(effect), x, y, size, size);
        *///?} else {
        /*g.blit(x, y, 0, size, size, Minecraft.getInstance().getMobEffectTextures().get(effect));
        *///?}
    }

    // 1.21.6: pose() 2B Matrix3x2fStack oldu (önceden 3B PoseStack)
    @Override
    public void push() {
        //? if >=1.21.6 {
        g.pose().pushMatrix();
        //?} else {
        /*g.pose().pushPose();
        *///?}
    }

    @Override
    public void translate(float x, float y) {
        //? if >=1.21.6 {
        g.pose().translate(x, y);
        //?} else {
        /*g.pose().translate(x, y, 0f);
        *///?}
    }

    @Override
    public void scale(float s) {
        //? if >=1.21.6 {
        g.pose().scale(s, s);
        //?} else {
        /*g.pose().scale(s, s, 1f);
        *///?}
    }

    @Override
    public void pop() {
        //? if >=1.21.6 {
        g.pose().popMatrix();
        //?} else {
        /*g.pose().popPose();
        *///?}
    }
}
