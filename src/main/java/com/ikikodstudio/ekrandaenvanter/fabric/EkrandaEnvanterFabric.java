package com.ikikodstudio.ekrandaenvanter.fabric;

import com.ikikodstudio.ekrandaenvanter.EkrandaEnvanter;
import net.fabricmc.api.ClientModInitializer;

/** Fabric istemci giriş noktası. Yükleyiciye özel kod yalnızca bu pakette bulunur. */
public final class EkrandaEnvanterFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EkrandaEnvanter.init();
    }
}
