package dev.playerradar.meteor;

import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class PlayerHistory {
    public record Entry(UUID uuid, String name, int x, int y, int z, String dimension, long seenAt) {}
    private static final ConcurrentHashMap<UUID, Entry> ENTRIES = new ConcurrentHashMap<>();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("player-radar-meteor.properties");

    private PlayerHistory() {}

    public static void observe(UUID uuid, String name, int x, int y, int z, String dimension) {
        ENTRIES.put(uuid, new Entry(uuid, name, x, y, z, dimension, Instant.now().getEpochSecond()));
    }

    public static List<Entry> latest(int limit) {
        return ENTRIES.values().stream()
            .sorted(Comparator.comparingLong(Entry::seenAt).reversed())
            .limit(limit).toList();
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(FILE)) {
            p.load(in);
            for (String key : p.stringPropertyNames()) {
                try {
                    String[] v = p.getProperty(key).split("\\|", -1);
                    if (v.length != 6) continue;
                    UUID uuid = UUID.fromString(key);
                    ENTRIES.put(uuid, new Entry(uuid, v[0], Integer.parseInt(v[1]), Integer.parseInt(v[2]),
                        Integer.parseInt(v[3]), v[4], Long.parseLong(v[5])));
                } catch (RuntimeException ignored) {}
            }
        } catch (IOException ignored) {}
    }

    public static void save() {
        Properties p = new Properties();
        ENTRIES.forEach((id, e) -> p.setProperty(id.toString(),
            e.name() + "|" + e.x() + "|" + e.y() + "|" + e.z() + "|" + e.dimension() + "|" + e.seenAt()));
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream out = Files.newOutputStream(FILE)) {
                p.store(out, "PLAYER RADAR - last positions observed by this client");
            }
        } catch (IOException ignored) {}
    }
}
