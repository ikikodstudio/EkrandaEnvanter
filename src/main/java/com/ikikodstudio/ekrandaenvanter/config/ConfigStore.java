package com.ikikodstudio.ekrandaenvanter.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.ikikodstudio.ekrandaenvanter.core.ModSettings;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Ayarları tek bir JSON dosyasında tutar (o Minecraft örneğinin config/ klasöründe).
 * Okuma hatasında oyunu durdurmaz: bozuk dosyayı .bozuk olarak yedekler ve varsayılanlarla devam eder.
 */
public final class ConfigStore {
    private static final Logger LOGGER = LoggerFactory.getLogger("ekrandaenvanter/config");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final Path file;

    public ConfigStore(Path file) {
        this.file = file;
    }

    public Path file() {
        return file;
    }

    public ModSettings load() {
        if (!Files.exists(file)) {
            return ModSettings.defaults();
        }
        try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            ModSettings s = GSON.fromJson(r, ModSettings.class);
            return s == null ? ModSettings.defaults() : s.sanitize();
        } catch (IOException | JsonParseException e) {
            LOGGER.warn("Ayar dosyası okunamadı, varsayılanlar kullanılıyor: {}", file, e);
            backupBroken();
            return ModSettings.defaults();
        }
    }

    /** Önce geçici dosyaya yazar, sonra yerine taşır (yarım yazılmış dosya kalmaz). */
    public void save(ModSettings settings) {
        try {
            Files.createDirectories(file.getParent());
            Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
            try (Writer w = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
                GSON.toJson(settings, w);
            }
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            LOGGER.error("Ayar dosyası yazılamadı: {}", file, e);
        }
    }

    private void backupBroken() {
        try {
            Files.move(file, file.resolveSibling(file.getFileName() + ".bozuk"), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            LOGGER.warn("Bozuk ayar dosyası yedeklenemedi: {}", file, e);
        }
    }
}
