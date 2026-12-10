package com.ikikodstudio.ekrandaenvanter.hud;

import com.ikikodstudio.ekrandaenvanter.compat.Canvas;
import com.ikikodstudio.ekrandaenvanter.compat.McCompat;
import com.ikikodstudio.ekrandaenvanter.core.PanelId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;

/**
 * Aktif iksir etkileri: oyunun efekt simgesi + ad/seviye (oyunun çevirisi) + kalan süre.
 * Efekt yoksa panel çizilmez. Sıralama oyunun kendi sıralaması (en önemlisi üstte).
 */
public final class EffectsPanel implements HudPanel {
    /** Oyunun efekt simgesi boyutu. */
    static final int ICON = 18;
    static final int ROW = ICON + 2;
    static final int TEXT_X = ICON + 3;
    /** Son 10 saniye (200 tik) kırmızı yazılır. */
    static final int ENDING_TICKS = 200;

    private record Line(MobEffectInstance effect, Component name, Component time, int timeColor) {}

    private final List<Line> lines = new ArrayList<>();

    @Override
    public PanelId id() {
        return PanelId.EFFECTS;
    }

    @Override
    public Size prepare(Minecraft mc, Canvas c) {
        lines.clear();
        List<MobEffectInstance> active = new ArrayList<>();
        for (MobEffectInstance e : mc.player.getActiveEffects()) {
            if (e.showIcon()) active.add(e);
        }
        if (active.isEmpty()) return null;
        active.sort(Collections.reverseOrder());

        int textWidth = 0;
        for (MobEffectInstance e : active) {
            Component name = name(e);
            Component time = McCompat.effectDuration(e, mc);
            boolean ending = !e.isInfiniteDuration() && e.endsWithin(ENDING_TICKS);
            lines.add(new Line(e, name, time, ending ? Style.RED : Style.GRAY));
            textWidth = Math.max(textWidth, Math.max(c.textWidth(name), c.textWidth(time)));
        }
        return new Size(TEXT_X + textWidth, lines.size() * ROW - (ROW - ICON));
    }

    @Override
    public Size placeholderSize() {
        return new Size(TEXT_X + 50, 2 * ROW - (ROW - ICON)); // iki satırlık örnek
    }

    @Override
    public void render(Minecraft mc, Canvas c) {
        for (int i = 0; i < lines.size(); i++) {
            Line line = lines.get(i);
            int y = i * ROW;
            c.sprite(McCompat.effectSprite(line.effect().getEffect()), 0, y, ICON, ICON, Style.WHITE);
            c.text(line.name(), TEXT_X, y, Style.WHITE, true);
            c.text(line.time(), TEXT_X, y + 10, line.timeColor(), true);
        }
    }

    /** "Hız" ya da "Hız II": oyunun kendi çeviri anahtarları (potion.withAmplifier, potion.potency.N). */
    private static Component name(MobEffectInstance e) {
        Component base = e.getEffect().value().getDisplayName();
        int amplifier = e.getAmplifier();
        if (amplifier >= 1 && amplifier <= 5) {
            return Component.translatable("potion.withAmplifier", base, Component.translatable("potion.potency." + amplifier));
        }
        return base;
    }
}
