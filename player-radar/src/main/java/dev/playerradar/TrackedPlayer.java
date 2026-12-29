package dev.playerradar;

import java.util.UUID;

public record TrackedPlayer(
        UUID uuid,
        String name,
        double x,
        double y,
        double z,
        String dimension,
        long lastSeen
) {
}
