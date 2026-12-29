package dev.spotifyintegration.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.spotifyintegration.ui.CardLayout;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("spotify-integration.json");
    public boolean enabled = true;
    public boolean hideWhenPaused = false;
    public boolean spotifyOnly = true;
    public boolean menuButton = true;
    public double x = 0.02;
    public double y = 0.90;
    public double scale = 1.0;

    public void sanitize() {
        x = finiteClamp(x, 0, 1, 0.02);
        y = finiteClamp(y, 0, 1, 0.90);
        scale = finiteClamp(scale, CardLayout.MIN_SCALE, CardLayout.MAX_SCALE, 1);
    }

    private static double finiteClamp(double value, double min, double max, double fallback) {
        return Double.isFinite(value) ? Math.clamp(value, min, max) : fallback;
    }

    public static ModConfig load(Logger logger) {
        try {
            if (Files.exists(FILE)) {
                ModConfig config = GSON.fromJson(Files.readString(FILE), ModConfig.class);
                if (config != null) { config.sanitize(); return config; }
            }
        } catch (IOException | RuntimeException e) {
            logger.warn("Could not read Spotify Integration config; using defaults", e);
        }
        return new ModConfig();
    }

    public void save(Logger logger) {
        sanitize();
        try {
            Files.createDirectories(FILE.getParent());
            Path temp = FILE.resolveSibling(FILE.getFileName() + ".tmp");
            Files.writeString(temp, GSON.toJson(this));
            Files.move(temp, FILE, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            logger.warn("Could not save Spotify Integration config", e);
        }
    }
}
