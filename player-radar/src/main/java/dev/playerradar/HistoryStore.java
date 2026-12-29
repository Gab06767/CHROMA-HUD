package dev.playerradar;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.player.AbstractClientPlayer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Properties;
import java.util.UUID;

final class HistoryStore {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("player-radar-history.properties");
    private static final Properties DATA = new Properties();
    private static boolean dirty;
    private static int ticksSinceSave;

    private HistoryStore() {}

    static void load() {
        if (!Files.exists(FILE)) return;
        try (InputStream input = Files.newInputStream(FILE)) {
            DATA.load(input);
        } catch (IOException exception) {
            System.err.println("[PLAYER RADAR] Could not load history: " + exception.getMessage());
        }
    }

    static void record(AbstractClientPlayer player, String dimension) {
        UUID id = player.getUUID();
        String prefix = "player." + id + ".";
        DATA.setProperty(prefix + "name", player.getName().getString());
        DATA.setProperty(prefix + "x", Integer.toString((int) Math.floor(player.getX())));
        DATA.setProperty(prefix + "y", Integer.toString((int) Math.floor(player.getY())));
        DATA.setProperty(prefix + "z", Integer.toString((int) Math.floor(player.getZ())));
        DATA.setProperty(prefix + "dimension", dimension);
        DATA.setProperty(prefix + "seen", Long.toString(System.currentTimeMillis()));
        dirty = true;
    }

    static Optional<TrackedPlayer> findByName(String name) {
        String wanted = name.toLowerCase(Locale.ROOT);
        List<TrackedPlayer> matches = new ArrayList<>();
        for (String key : DATA.stringPropertyNames()) {
            if (!key.startsWith("player.") || !key.endsWith(".name")) continue;
            String prefix = key.substring(0, key.length() - "name".length());
            String storedName = DATA.getProperty(key, "");
            if (!storedName.toLowerCase(Locale.ROOT).equals(wanted)) continue;
            try {
                UUID uuid = UUID.fromString(prefix.substring("player.".length(), prefix.length() - 1));
                matches.add(new TrackedPlayer(
                        uuid, storedName,
                        Double.parseDouble(DATA.getProperty(prefix + "x")),
                        Double.parseDouble(DATA.getProperty(prefix + "y")),
                        Double.parseDouble(DATA.getProperty(prefix + "z")),
                        DATA.getProperty(prefix + "dimension", "unknown"),
                        Long.parseLong(DATA.getProperty(prefix + "seen", "0"))
                ));
            } catch (RuntimeException ignored) {
                // Ignore incomplete or damaged history entries.
            }
        }
        return matches.stream().max(Comparator.comparingLong(TrackedPlayer::lastSeen));
    }

    static void tick() {
        if (++ticksSinceSave >= 100) {
            ticksSinceSave = 0;
            save();
        }
    }

    static void save() {
        if (!dirty) return;
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream output = Files.newOutputStream(FILE)) {
                DATA.store(output, "PLAYER RADAR local last-seen history. Integer block coordinates are observations, not live server data.");
            }
            dirty = false;
        } catch (IOException exception) {
            System.err.println("[PLAYER RADAR] Could not save history: " + exception.getMessage());
        }
    }

    static String formatCoordinates(TrackedPlayer player) {
        return String.format(Locale.ROOT, "X %d  Y %d  Z %d",
                (int) Math.floor(player.x()), (int) Math.floor(player.y()), (int) Math.floor(player.z()));
    }
}
