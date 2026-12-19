package dev.chroma.hud;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public final class ChromaConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("chroma-hud.properties");
    private static ChromaTheme theme = ChromaTheme.AMETHYST;
    private static boolean softColors = false;
    private static boolean showHud = true;

    private ChromaConfig() {}

    public static void load() {
        if (!Files.exists(FILE)) { save(); return; }
        Properties p = new Properties();
        try (var in = Files.newInputStream(FILE)) {
            p.load(in);
            try { theme = ChromaTheme.valueOf(p.getProperty("theme", "AMETHYST")); }
            catch (IllegalArgumentException ignored) { theme = ChromaTheme.AMETHYST; }
            softColors = Boolean.parseBoolean(p.getProperty("softColors", "false"));
            showHud = Boolean.parseBoolean(p.getProperty("showHud", "true"));
        } catch (IOException e) {
            ChromaHudClient.LOGGER.error("Could not read CHROMA HUD config", e);
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("theme", theme.name());
        p.setProperty("softColors", Boolean.toString(softColors));
        p.setProperty("showHud", Boolean.toString(showHud));
        try {
            Files.createDirectories(FILE.getParent());
            try (var out = Files.newOutputStream(FILE)) {
                p.store(out, "CHROMA HUD settings");
            }
        } catch (IOException e) {
            ChromaHudClient.LOGGER.error("Could not save CHROMA HUD config", e);
        }
    }

    public static ChromaTheme theme() { return theme; }
    public static void setTheme(ChromaTheme value) { theme = value; save(); }
    public static boolean softColors() { return softColors; }
    public static void setSoftColors(boolean value) { softColors = value; save(); }

    public static int displayColor() {
        int color = theme.accent();
        if (!softColors) return color;
        int a = (color >>> 24) & 255;
        int r = (color >>> 16) & 255;
        int g = (color >>> 8) & 255;
        int b = color & 255;
        r = (r + 255) / 2;
        g = (g + 255) / 2;
        b = (b + 255) / 2;
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static boolean showHud() { return showHud; }
    public static void setShowHud(boolean value) { showHud = value; save(); }
}