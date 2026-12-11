package com.ikikodstudio.ekrandaenvanter.compat;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
//? if >=1.21.9 {
import net.minecraft.client.input.MouseButtonEvent;
//?}
import net.minecraft.network.chat.Component;

/**
 * Modun ekranları için sürümden bağımsız temel sınıf. Sürüme özel çizim ve fare olayı imzaları burada kalır;
 * alt sınıflar yalnızca {@link Canvas} ve düz koordinatlarla çalışır.
 * - 26.4+: extractRenderState(GuiGraphicsExtractor) (fare konumu graphics içinde)
 * - 26.1+: extractRenderState(GuiGraphicsExtractor, …) (önceden render(GuiGraphics, …))
 * - 1.21.9+: fare olayları MouseButtonEvent nesnesiyle gelir (önceden x, y, button)
 */
public abstract class ModScreen extends Screen {
    protected ModScreen(Component title) {
        super(title);
    }

    /** Ekranın arkası: 0 = hiç karartma (HUD açıkça görünür). Bulanıklaştırma yapılmaz. */
    protected abstract int backgroundColor();

    /** Düğmelerin üstüne çizilenler (başlık, çerçeveler…). */
    protected void draw(Canvas canvas, int mouseX, int mouseY) {}

    /** Düğmelerden ÖNCE sorulan tıklama (ör. düğmenin altında kalan panel tutulabilsin). İşlendiyse true. */
    protected boolean onMouseDownBeforeWidgets(double x, double y, int button) {
        return false;
    }

    /** Düğmelere denk gelmeyen tıklama. İşlendiyse true. */
    protected boolean onMouseDown(double x, double y, int button) {
        return false;
    }

    protected boolean onMouseDrag(double x, double y, int button) {
        return false;
    }

    protected boolean onMouseUp(double x, double y, int button) {
        return false;
    }

    // 26.4: ekran çizim yöntemleri fare/delta parametresi almıyor; fare konumu graphics.mouseX()/mouseY()
    //? if >=26.4 {
    /*@Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        int color = backgroundColor();
        if (color != 0) graphics.fill(0, 0, width, height, color);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        draw(new GuiCanvas(graphics, font), graphics.mouseX(), graphics.mouseY());
    }
    *///?} else if >=26.1 {
    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int color = backgroundColor();
        if (color != 0) graphics.fill(0, 0, width, height, color);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        draw(new GuiCanvas(graphics, font), mouseX, mouseY);
    }
    //?} else {
    /*// 1.21.x: render/renderBackground (26.1'de extract… oldu)
    @Override
    public void renderBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int color = backgroundColor();
        if (color != 0) graphics.fill(0, 0, width, height, color);
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        draw(new GuiCanvas(graphics, font), mouseX, mouseY);
    }
    *///?}

    // 1.21.9: fare olayları MouseButtonEvent nesnesiyle gelir (önceden x, y, button)
    //? if >=1.21.9 {
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (onMouseDownBeforeWidgets(event.x(), event.y(), event.button())) return true;
        if (super.mouseClicked(event, doubleClick)) return true;
        return onMouseDown(event.x(), event.y(), event.button());
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (onMouseDrag(event.x(), event.y(), event.button())) return true;
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        boolean handled = onMouseUp(event.x(), event.y(), event.button());
        return super.mouseReleased(event) || handled;
    }
    //?} else {
    /*@Override
    public boolean mouseClicked(double x, double y, int button) {
        if (onMouseDownBeforeWidgets(x, y, button)) return true;
        if (super.mouseClicked(x, y, button)) return true;
        return onMouseDown(x, y, button);
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        if (onMouseDrag(x, y, button)) return true;
        return super.mouseDragged(x, y, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        boolean handled = onMouseUp(x, y, button);
        return super.mouseReleased(x, y, button) || handled;
    }
    *///?}
}
