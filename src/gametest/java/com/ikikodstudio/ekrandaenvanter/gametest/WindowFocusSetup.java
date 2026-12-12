package com.ikikodstudio.ekrandaenvanter.gametest;

import com.ikikodstudio.ekrandaenvanter.gametest.compat.WindowCompat;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

/**
 * YALNIZCA OYUN TESTİ (jar'a girmez): test penceresi açılınca öne gelip kullanıcının odağını almasın.
 * Pencere sistemi başlamadan önce ipucu verilir (WindowCompat); GLFW'de gösterilirken odak almayı
 * mixin/WindowFocusMixin kapatır.
 */
public final class WindowFocusSetup implements PreLaunchEntrypoint {
    @Override
    public void onPreLaunch() {
        WindowCompat.preLaunchWindowHints();
    }
}
