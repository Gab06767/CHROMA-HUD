package dev.playerradar;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

public final class PlayerRadarClient implements ClientModInitializer {
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.systemDefault());

    @Override
    public void onInitializeClient() {
        HistoryStore.load();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.level != null && client.player != null) {
                String dimension = client.level.dimension().toString();
                client.level.players().forEach(other -> {
                    if (!other.getUUID().equals(client.player.getUUID())) {
                        HistoryStore.record(other, dimension);
                    }
                });
            }
            HistoryStore.tick();
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> HistoryStore.save());

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommands.literal("playercoords")
                    .then(ClientCommands.argument("player", StringArgumentType.word())
                            .executes(context -> {
                                String target = StringArgumentType.getString(context, "player");
                                Optional<TrackedPlayer> found = findPlayer(target);
                                if (found.isPresent()) {
                                    TrackedPlayer player = found.get();
                                    boolean live = isCurrentlyVisible(player.uuid());
                                    context.getSource().sendFeedback(Component.literal(
                                            "[PLAYER RADAR] " + player.name() + " — "
                                                    + HistoryStore.formatCoordinates(player)
                                                    + (live ? " — posición actual observada" :
                                                    " — última vez observado: " +
                                                            TIME_FORMAT.format(Instant.ofEpochMilli(player.lastSeen())))
                                                    + " — " + player.dimension()
                                    ));
                                    return 1;
                                }
                                context.getSource().sendFeedback(Component.literal(
                                        "[PLAYER RADAR] No hay coordenadas disponibles para " + target
                                                + ". El servidor no ha enviado una posición de ese jugador a este cliente."
                                ));
                                return 0;
                            })));

            dispatcher.register(ClientCommands.literal("playerwaypoint")
                    .then(ClientCommands.argument("player", StringArgumentType.word())
                            .executes(context -> {
                                String target = StringArgumentType.getString(context, "player");
                                Optional<TrackedPlayer> found = findPlayer(target);
                                if (found.isEmpty()) {
                                    context.getSource().sendFeedback(Component.literal(
                                            "[PLAYER RADAR] No hay una posición guardada para " + target + "."
                                    ));
                                    return 0;
                                }

                                TrackedPlayer player = found.get();
                                int x = (int) Math.floor(player.x());
                                int y = (int) Math.floor(player.y());
                                int z = (int) Math.floor(player.z());
                                String jmDimension = journeyMapDimension(player.dimension());

                                // JourneyMap recognises this documented chat waypoint-suggestion format.
                                String journeyMapText = "[name:" + player.name()
                                        + ", x:" + x + ", y:" + y + ", z:" + z
                                        + (jmDimension.isEmpty() ? "" : ", dim:" + jmDimension) + "]";

                                Minecraft client = Minecraft.getInstance();
                                String coords = x + " " + y + " " + z;
                                if (client.keyboardHandler != null) {
                                    client.keyboardHandler.setClipboard(coords);
                                }

                                context.getSource().sendFeedback(Component.literal(
                                        "[PLAYER RADAR] Waypoint de " + player.name()
                                                + " — " + HistoryStore.formatCoordinates(player)
                                                + " — " + player.dimension()
                                ));
                                context.getSource().sendFeedback(Component.literal(
                                        "[JourneyMap] Sugerencia de waypoint: " + journeyMapText
                                ));
                                context.getSource().sendFeedback(Component.literal(
                                        "[Otros mapas] Coordenadas copiadas al portapapeles: " + coords
                                                + ". En Xaero's Minimap pulsa B y crea el waypoint con esas coordenadas."
                                ));
                                context.getSource().sendFeedback(Component.literal(
                                        "[PLAYER RADAR] Es una posición observada/guardada, no necesariamente la posición actual."
                                ));
                                return 1;
                            })));
        });
    }

    private static Optional<TrackedPlayer> findPlayer(String target) {
        Minecraft client = Minecraft.getInstance();
        if (client.level != null && client.player != null) {
            var live = client.level.players().stream()
                    .filter(player -> !player.getUUID().equals(client.player.getUUID()))
                    .filter(player -> player.getName().getString().equalsIgnoreCase(target))
                    .findFirst();
            if (live.isPresent()) {
                var player = live.get();
                HistoryStore.record(player, client.level.dimension().toString());
                return Optional.of(new TrackedPlayer(
                        player.getUUID(), player.getName().getString(),
                        Math.floor(player.getX()), Math.floor(player.getY()), Math.floor(player.getZ()),
                        client.level.dimension().toString(), System.currentTimeMillis()
                ));
            }
        }
        return HistoryStore.findByName(target);
    }

    private static boolean isCurrentlyVisible(java.util.UUID uuid) {
        Minecraft client = Minecraft.getInstance();
        return client.level != null && client.level.players().stream()
                .anyMatch(player -> player.getUUID().equals(uuid));
    }

    private static String journeyMapDimension(String dimension) {
        return switch (dimension) {
            case "ResourceKey[minecraft:dimension / minecraft:overworld]", "minecraft:overworld" -> "0";
            case "ResourceKey[minecraft:dimension / minecraft:the_nether]", "minecraft:the_nether" -> "-1";
            case "ResourceKey[minecraft:dimension / minecraft:the_end]", "minecraft:the_end" -> "1";
            default -> "";
        };
    }
}
