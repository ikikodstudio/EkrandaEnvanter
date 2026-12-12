package com.ikikodstudio.ekrandaenvanter.gametest.compat;

import com.mojang.blaze3d.platform.Window;
// Pencere: 26.3'te GLFW yerine SDL (GLFW sınıf yolunda yok)
//? if >=26.3 {
/*import org.lwjgl.sdl.SDLHints;
*///?} else {
import org.lwjgl.glfw.GLFW;
//?}

/**
 * YALNIZCA OYUN TESTİ: test penceresi öne gelip kullanıcının odağını almasın (Ekranda Büyüler v0.2'deki çözüm).
 * Hem Fabric oyun testinde hem 1.21–1.21.3 düzeneğinde derlenir.
 */
public final class WindowCompat {
    private WindowCompat() {}

    /**
     * Ön başlatmada (oyun ve pencere sistemi başlamadan önce). macOS'ta pencere sistemi başlarken süreci normal
     * uygulamaya çevirip öne getirir; bu ipuçları bunu kapatır.
     */
    public static void preLaunchWindowHints() {
        //? if >=26.3 {
        /*// 26.3: SDL; arka plan uygulaması (menü çubuğu/Dock yok, öne gelmez) + gösterilince etkinleşme yok
        SDLHints.SDL_SetHint(SDLHints.SDL_HINT_MAC_BACKGROUND_APP, "1");
        SDLHints.SDL_SetHint(SDLHints.SDL_HINT_WINDOW_ACTIVATE_WHEN_SHOWN, "0");
        *///?} else {
        GLFW.glfwInitHint(GLFW.GLFW_COCOA_MENUBAR, GLFW.GLFW_FALSE);
        //?}
    }

    /**
     * Pencere oluşunca (mixin/WindowFocusMixin). GLFW: pencere gizli oluşturulup sonra gösterilir; FOCUS_ON_SHOW
     * varsayılan açık olduğundan odak alırdı. SDL'de ön başlatmadaki ipucu yeterli.
     */
    public static void windowCreated(Window window) {
        //? if <26.3 {
        GLFW.glfwSetWindowAttrib(windowHandle(window), GLFW.GLFW_FOCUS_ON_SHOW, GLFW.GLFW_FALSE);
        //?}
    }

    //? if <26.3 {
    private static long windowHandle(Window window) {
        // 1.21.9: handle() (önceden getWindow())
        //? if >=1.21.9 {
        return window.handle();
        //?} else {
        /*return window.getWindow();
        *///?}
    }
    //?}
}
