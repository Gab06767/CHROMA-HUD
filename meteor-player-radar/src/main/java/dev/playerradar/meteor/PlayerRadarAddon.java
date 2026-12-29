package dev.playerradar.meteor;

import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Modules;
import net.minecraft.world.item.Items;

public class PlayerRadarAddon extends MeteorAddon {
    public static final Category CATEGORY = new Category("Player Radar", Items.SPYGLASS::getDefaultInstance);

    @Override
    public void onInitialize() {
        Modules.get().add(new ActivityScanner());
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
        return "Player Radar";
    }
}
