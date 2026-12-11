package com.ikikodstudio.ekrandaenvanter.compat;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
//? if >=26.4 {
/*import net.minecraft.client.gui.GuiPipeline;
*///?} else {
import net.minecraft.client.renderer.RenderPipelines;
//?}
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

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
        // 26.4: GUI çizim hatları GuiPipeline sınıfına taşındı
        //? if >=26.4 {
        /*g.blitSprite(GuiPipeline.TEXTURED, sprite, x, y, w, h, argb);
        *///?} else {
        g.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, w, h, argb);
        //?}
    }

    @Override
    public void push() {
        g.pose().pushMatrix();
    }

    @Override
    public void translate(float x, float y) {
        g.pose().translate(x, y);
    }

    @Override
    public void scale(float s) {
        g.pose().scale(s, s);
    }

    @Override
    public void pop() {
        g.pose().popMatrix();
    }
}
