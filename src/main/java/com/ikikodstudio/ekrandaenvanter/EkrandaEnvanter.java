package com.ikikodstudio.ekrandaenvanter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Yükleyiciden bağımsız ortak sabitler. */
public final class EkrandaEnvanter {
    public static final String MOD_ID = "ekrandaenvanter";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private EkrandaEnvanter() {}

    /** Yükleyici giriş noktası tarafından bir kez çağrılır. */
    public static void init() {
        LOGGER.info("[{}] yüklendi", MOD_ID);
    }
}
