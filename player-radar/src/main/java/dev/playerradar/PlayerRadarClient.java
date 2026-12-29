package dev.playerradar;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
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

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommands.literal("playercoords")
                        .then(ClientCommands.argument("player", StringArgumentType.word())
                                .executes(context -> {
                                    String target = StringArgumentType.getString(context, "player");
                                    Minecraft client = Minecraft.getInstance();

                                    if (client.level != null && client.player != null) {
                                        var live = client.level.players().stream()
                                                .filter(player -> !player.getUUID().equals(client.player.getUUID()))
                                                .filter(player -> player.getName().getString().equalsIgnoreCase(target))
                                                .findFirst();

                                        if (live.isPresent()) {
                                            var player = live.get();
                                            TrackedPlayer observation = new TrackedPlayer(
                                                    player.getUUID(),
                                                    player.getName().getString(),
                                                    player.getX(), player.getY(), player.getZ(),
                                                    client.level.dimension().toString(),
                                                    System.currentTimeMillis()
                                            );
                                            HistoryStore.record(player, client.level.dimension().toString());
                                            context.getSource().sendFeedback(Component.literal(
                                                    "[PLAYER RADAR] " + observation.name() + " — "
                                                            + HistoryStore.formatCoordinates(observation)
                                                            + " — posición actual observada — " + observation.dimension()
                                            ));
                                            return 1;
                                        }
                                    }

                                    Optional<TrackedPlayer> previous = HistoryStore.findByName(target);
                                    if (previous.isPresent()) {
                                        TrackedPlayer player = previous.get();
                                        context.getSource().sendFeedback(Component.literal(
                                                "[PLAYER RADAR] " + player.name() + " — "
                                                        + HistoryStore.formatCoordinates(player)
                                                        + " — última vez observado: "
                                                        + TIME_FORMAT.format(Instant.ofEpochMilli(player.lastSeen()))
                                                        + " — " + player.dimension()
                                        ));
                                        return 1;
                                    }

                                    context.getSource().sendFeedback(Component.literal(
                                            "[PLAYER RADAR] No hay coordenadas disponibles para " + target
                                                    + ". El servidor no ha enviado una posición de ese jugador a este cliente."
                                    ));
                                    return 0;
                                })))
        );
    }
}
