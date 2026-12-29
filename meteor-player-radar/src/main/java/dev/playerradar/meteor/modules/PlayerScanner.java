package dev.playerradar.meteor.modules;

import dev.playerradar.meteor.PlayerHistory;
import dev.playerradar.meteor.PlayerRadarAddon;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

public class PlayerScanner extends Module {
    private final SettingGroup general = settings.getDefaultGroup();
    private final Setting<Double> radius = general.add(new DoubleSetting.Builder()
        .name("display-radius").description("Maximum distance shown in the HUD; does not extend server tracking.")
        .defaultValue(128).min(16).max(512).sliderMin(16).sliderMax(256).build());
    private final Setting<Boolean> alerts = general.add(new BoolSetting.Builder()
        .name("join-alerts").description("Notify when a player entity first becomes visible to this client.")
        .defaultValue(true).build());
    private final Setting<Boolean> saveHistory = general.add(new BoolSetting.Builder()
        .name("save-history").description("Persist last positions actually received by this client.")
        .defaultValue(true).build());
    private final Setting<Integer> saveInterval = general.add(new IntSetting.Builder()
        .name("save-interval").description("Save history every N ticks.")
        .defaultValue(100).min(20).max(1200).sliderMin(20).sliderMax(400).build());
    private int ticks;

    public PlayerScanner() {
        super(PlayerRadarAddon.CATEGORY, "player-scanner", "Tracks player entities and positions that the server sends to this client.");
    }

    @Override
    public void onActivate() {
        ticks = 0;
    }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null || client.player == null) return;

        for (Player player : client.level.players()) {
            if (player == client.player) continue;
            if (player.distanceTo(client.player) > radius.get()) continue;

            boolean firstObservation = PlayerHistory.latest(10000).stream()
                .noneMatch(e -> e.uuid().equals(player.getUUID()));
            PlayerHistory.observe(player.getUUID(), player.getGameProfile().getName(),
                (int) Math.floor(player.getX()), (int) Math.floor(player.getY()), (int) Math.floor(player.getZ()),
                client.level.dimension().location().toString());

            if (firstObservation && alerts.get()) {
                info("Observed " + player.getGameProfile().getName() + " at "
                    + (int) Math.floor(player.getX()) + " "
                    + (int) Math.floor(player.getY()) + " "
                    + (int) Math.floor(player.getZ()));
            }
        }

        if (saveHistory.get() && ++ticks >= saveInterval.get()) {
            PlayerHistory.save();
            ticks = 0;
        }
    }

    @Override
    public void onDeactivate() {
        PlayerHistory.save();
    }
}
