package com.ikikodstudio.ekrandaenvanter.screen;

import com.ikikodstudio.ekrandaenvanter.EkrandaEnvanter;
import com.ikikodstudio.ekrandaenvanter.compat.Canvas;
import com.ikikodstudio.ekrandaenvanter.compat.McCompat;
import com.ikikodstudio.ekrandaenvanter.compat.ModScreen;
import com.ikikodstudio.ekrandaenvanter.compat.Widgets;
import com.ikikodstudio.ekrandaenvanter.core.PanelDrag;
import com.ikikodstudio.ekrandaenvanter.hud.HudRenderer;
import com.ikikodstudio.ekrandaenvanter.hud.Style;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/**
 * Yerleşim düzenleyici: paneller arkadaki HUD'da gerçek yerlerinde ve içerikleriyle çizilir (önizleme kipi);
 * bu ekran üstlerine çerçeve çizer ve fareyle sürüklemeyi yönetir. Kapalı ya da şu an içeriği olmayan
 * paneller (ör. efekt yok) yer tutucu kutu olarak görünür. Esc ya da "Bitti" ile kaydedilip ayar ekranına dönülür.
 */
public final class LayoutScreen extends ModScreen {
    public static final String KEY = "ekrandaenvanter.layout.";
    private static final int BUTTON_W = 100;
    private static final int FRAME = 0xA0FFFFFF;
    private static final int FRAME_HOVER = 0xFFFFFF55;
    private static final int FRAME_DRAG = 0xFF55FF55;
    private static final int FRAME_OFF = 0xFF808080;
    private static final int PLACEHOLDER_FILL = 0x40FFFFFF;
    private static final int LABEL_BG = 0xC0000000;

    private final Screen parent;
    private HudRenderer.Rect dragged;
    private PanelDrag drag;

    public LayoutScreen(Screen parent) {
        super(Component.translatable(KEY + "title"));
        this.parent = parent;
    }

    @Override
    public void added() {
        EkrandaEnvanter.HUD.setPreview(true);
    }

    @Override
    public void removed() {
        EkrandaEnvanter.HUD.setPreview(false);
        EkrandaEnvanter.saveSettings();
    }

    @Override
    protected void init() {
        int y = 18;
        addRenderableWidget(Widgets.button(Component.translatable(KEY + "reset"), Component.translatable(KEY + "reset.tooltip"),
                width / 2 - BUTTON_W - 2, y, BUTTON_W, 20, () -> EkrandaEnvanter.settings().resetLayout()));
        addRenderableWidget(Widgets.button(CommonComponents.GUI_DONE, null, width / 2 + 2, y, BUTTON_W, 20, this::onClose));
    }

    @Override
    protected int backgroundColor() {
        return 0; // HUD olduğu gibi görünsün
    }

    @Override
    protected void draw(Canvas c, int mouseX, int mouseY) {
        Component help = Component.translatable(KEY + "help");
        c.text(help, (width - c.textWidth(help)) / 2, 5, Style.WHITE, true);

        List<HudRenderer.Rect> rects = EkrandaEnvanter.HUD.lastRects();
        HudRenderer.Rect hovered = dragged != null ? null : topmostAt(rects, mouseX, mouseY);
        for (HudRenderer.Rect r : rects) {
            boolean enabled = EkrandaEnvanter.settings().isEnabled(r.id());
            boolean isDragged = dragged != null && dragged.id() == r.id();
            if (r.placeholder()) c.fill(r.x(), r.y(), r.x() + r.width(), r.y() + r.height(), PLACEHOLDER_FILL);
            int color = isDragged ? FRAME_DRAG : r.equals(hovered) ? FRAME_HOVER : enabled ? FRAME : FRAME_OFF;
            c.outline(r.x() - 1, r.y() - 1, r.width() + 2, r.height() + 2, color);
            if (isDragged || r.equals(hovered)) label(c, r, enabled);
        }
    }

    /** Panelin adı, üstünde (yer yoksa altında). */
    private void label(Canvas c, HudRenderer.Rect r, boolean enabled) {
        Component name = Component.translatable("ekrandaenvanter.panel." + r.id().key);
        if (!enabled) name = Component.translatable(KEY + "disabled", name);
        int w = c.textWidth(name);
        int x = Math.max(2, Math.min(width - w - 2, r.x() + (r.width() - w) / 2));
        int y = r.y() - c.lineHeight() - 3;
        if (y < 2) y = r.y() + r.height() + 3;
        c.fill(x - 2, y - 2, x + w + 2, y + c.lineHeight(), LABEL_BG);
        c.text(name, x, y, Style.WHITE, true);
    }

    private static HudRenderer.Rect topmostAt(List<HudRenderer.Rect> rects, double x, double y) {
        for (int i = rects.size() - 1; i >= 0; i--) { // sonra çizilen üstte
            if (rects.get(i).contains(x, y)) return rects.get(i);
        }
        return null;
    }

    /** Panel önceliklidir: üst düğmelerin altında kalan panel de tutulabilir (çıkış için Esc her zaman var). */
    @Override
    protected boolean onMouseDownBeforeWidgets(double x, double y, int button) {
        // Sol tuş: sabit 0 değil (26.4+ SDL'de sol tuş 1)
        if (button != InputConstants.MOUSE_BUTTON_LEFT) return false;
        HudRenderer.Rect r = topmostAt(EkrandaEnvanter.HUD.lastRects(), x, y);
        if (r == null) return false;
        dragged = r;
        drag = PanelDrag.start(x, y, r.x(), r.y());
        return true;
    }

    @Override
    protected boolean onMouseDrag(double x, double y, int button) {
        if (dragged == null) return false;
        EkrandaEnvanter.settings().panel(dragged.id())
                .set(drag.moveTo(x, y, dragged.width(), dragged.height(), width, height));
        return true;
    }

    @Override
    protected boolean onMouseUp(double x, double y, int button) {
        if (dragged == null) return false;
        dragged = null;
        drag = null;
        EkrandaEnvanter.saveSettings();
        return true;
    }

    @Override
    public void onClose() {
        McCompat.setScreen(minecraft, parent);
    }
}
