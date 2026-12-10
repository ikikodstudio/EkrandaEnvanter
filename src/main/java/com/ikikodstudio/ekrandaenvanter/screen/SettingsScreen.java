package com.ikikodstudio.ekrandaenvanter.screen;

import com.ikikodstudio.ekrandaenvanter.EkrandaEnvanter;
import com.ikikodstudio.ekrandaenvanter.compat.Canvas;
import com.ikikodstudio.ekrandaenvanter.compat.McCompat;
import com.ikikodstudio.ekrandaenvanter.compat.ModScreen;
import com.ikikodstudio.ekrandaenvanter.compat.Widgets;
import com.ikikodstudio.ekrandaenvanter.core.ModSettings;
import com.ikikodstudio.ekrandaenvanter.core.PanelId;
import com.ikikodstudio.ekrandaenvanter.hud.Style;
import com.ikikodstudio.ekrandaenvanter.hud.Texts;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/**
 * Ayar ekranı (K tuşu). Değişiklikler hemen uygulanır (arkadaki HUD'da görünür), ekran kapanınca dosyaya yazılır.
 * İki sütunlu sade düzen; altta "Panelleri taşı", "Varsayılana dön", "Bitti".
 */
public final class SettingsScreen extends ModScreen {
    public static final String KEY = "ekrandaenvanter.settings.";
    private static final int COLUMN_W = 160;
    private static final int GAP = 8;
    private static final int ROW_H = 24;
    private static final int BUTTON_H = 20;
    private static final int FOOTER_W = 110;

    private final Screen parent;

    public SettingsScreen(Screen parent) {
        super(Component.translatable(KEY + "title"));
        this.parent = parent;
    }

    private static ModSettings settings() {
        return EkrandaEnvanter.settings();
    }

    @Override
    protected void init() {
        ModSettings s = settings();
        int left = width / 2 - COLUMN_W - GAP / 2;
        int right = width / 2 + GAP / 2;
        int y = 36;

        addRenderableWidget(panelToggle("inventory", left, y, PanelId.INVENTORY));
        addRenderableWidget(Widgets.toggle(text("equipment"), s.isEnabled(PanelId.EQUIPMENT_LEFT), right, y, COLUMN_W, BUTTON_H,
                on -> {
                    // Sol ve sağ sütun tek ayar: ikisi birlikte açılıp kapanır
                    s.setEnabled(PanelId.EQUIPMENT_LEFT, on);
                    s.setEnabled(PanelId.EQUIPMENT_RIGHT, on);
                }));
        y += ROW_H;
        addRenderableWidget(panelToggle("effects", left, y, PanelId.EFFECTS));
        addRenderableWidget(panelToggle("arrows", right, y, PanelId.ARROWS));
        y += ROW_H;
        addRenderableWidget(panelToggle("empty_slots", left, y, PanelId.EMPTY_SLOTS));
        addRenderableWidget(Widgets.slider(right, y, COLUMN_W, BUTTON_H,
                ModSettings.WARNING_MIN, ModSettings.WARNING_MAX, 1, s.durabilityWarningPercent,
                v -> Component.translatable(KEY + "warning", Texts.percent(v)),
                v -> s.durabilityWarningPercent = v));
        y += ROW_H;
        addRenderableWidget(Widgets.slider(left, y, COLUMN_W, BUTTON_H,
                (int) Math.round(ModSettings.SCALE_MIN * 100), (int) Math.round(ModSettings.SCALE_MAX * 100),
                (int) Math.round(ModSettings.SCALE_STEP * 100), (int) Math.round(s.hudScale * 100),
                v -> Component.translatable(KEY + "hud_scale", Texts.percent(v)),
                v -> s.hudScale = v / 100.0));
        addRenderableWidget(Widgets.slider(right, y, COLUMN_W, BUTTON_H,
                ModSettings.BACKGROUND_MIN, ModSettings.BACKGROUND_MAX, 5, s.backgroundOpacity,
                v -> Component.translatable(KEY + "background", Texts.percent(v)),
                v -> s.backgroundOpacity = v));
        y += ROW_H;
        addRenderableWidget(Widgets.toggle(text("hide_vanilla_effects"), s.hideVanillaEffects,
                left, y, 2 * COLUMN_W + GAP, BUTTON_H, on -> s.hideVanillaEffects = on));

        int footerY = height - 28;
        int footerX = width / 2 - (3 * FOOTER_W + 2 * GAP) / 2;
        addRenderableWidget(Widgets.button(text("layout"), null, footerX, footerY, FOOTER_W, BUTTON_H,
                () -> McCompat.setScreen(minecraft, new LayoutScreen(this))));
        addRenderableWidget(Widgets.button(text("reset"), text("reset.tooltip"), footerX + FOOTER_W + GAP, footerY,
                FOOTER_W, BUTTON_H, () -> {
                    EkrandaEnvanter.resetSettings();
                    rebuildWidgets();
                }));
        addRenderableWidget(Widgets.button(CommonComponents.GUI_DONE, null, footerX + 2 * (FOOTER_W + GAP), footerY,
                FOOTER_W, BUTTON_H, this::onClose));
    }

    private AbstractWidget panelToggle(String key, int x, int y, PanelId id) {
        return Widgets.toggle(text(key), settings().isEnabled(id), x, y, COLUMN_W, BUTTON_H,
                on -> settings().setEnabled(id, on));
    }

    private static Component text(String key) {
        return Component.translatable(KEY + key);
    }

    @Override
    protected int backgroundColor() {
        return 0xB0101010; // arkadaki HUD soluk görünür, yazılar okunur
    }

    @Override
    protected void draw(Canvas c, int mouseX, int mouseY) {
        c.text(title, (width - c.textWidth(title)) / 2, 14, Style.WHITE, true);
    }

    @Override
    public void removed() {
        EkrandaEnvanter.saveSettings();
    }

    @Override
    public void onClose() {
        McCompat.setScreen(minecraft, parent);
    }
}
