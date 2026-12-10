package com.ikikodstudio.ekrandaenvanter.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

/**
 * Testlerde efekt verme: simge görünür, parçacık YOK.
 *
 * Oyuncunun kendi efekt parçacıkları (vanilya, LivingEntity.tickEffects) birinci şahısta kameranın hemen önünden
 * geçer ve ekranda dev, tek renkli halkalar olarak görünür; ekran görüntülerini ve sızıntı testini bozar.
 * `/effect give ... true` parçacıkla birlikte simgeyi de gizlediği için (efekt paneli boş kalır) efekt kodla verilir.
 */
final class TestEffects {
    private TestEffects() {}

    /** seconds &lt; 0 → sonsuz. */
    static void give(TestServerContext server, Holder<MobEffect> effect, int seconds, int amplifier) {
        int ticks = seconds < 0 ? MobEffectInstance.INFINITE_DURATION : seconds * 20;
        server.runOnServer(s -> s.getPlayerList().getPlayers().forEach(p ->
                p.addEffect(new MobEffectInstance(effect, ticks, amplifier, false, false, true))));
    }
}
