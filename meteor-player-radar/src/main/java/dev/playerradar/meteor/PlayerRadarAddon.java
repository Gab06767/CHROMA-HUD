package dev.playerradar.meteor;

import dev.playerradar.meteor.hud.PlayerRadarHud;
import dev.playerradar.meteor.modules.PlayerScanner;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.hud.Hud;
import meteordevelopment.meteorclient.systems.hud.HudGroup;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Modules;

public class PlayerRadarAddon extends MeteorAddon {
    public static final Category CATEGORY = new Category("Player Radar");
    public static final HudGroup HUD_GROUP = new HudGroup("Player Radar");

    @Override
    public void onInitialize() {
        PlayerHistory.load();
        Modules.get().add(new PlayerScanner());
        Hud.get().register(PlayerRadarHud.INFO);
    }

    @Override
    public void onRegisterCategories() {
        Modules.registerCategory(CATEGORY);
    }

    @Override
    public String getPackage() {
        return "dev.playerradar.meteor";
    }

    @Override
    public String getName() {
        return "PLAYER RADAR";
    }
}
