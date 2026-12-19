package dev.chroma.hud;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ChromaHudClient implements ClientModInitializer {
    public static final String MOD_ID = "chroma_hud";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static KeyMapping cycleThemeKey;
    private static KeyMapping toggleHudKey;

    @Override
    public void onInitializeClient() {
        ChromaConfig.load();
        cycleThemeKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.chroma_hud.cycle_theme", GLFW.GLFW_KEY_O, KeyMapping.Category.MISC));
        toggleHudKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.chroma_hud.toggle_hud", GLFW.GLFW_KEY_I, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (cycleThemeKey.consumeClick()) {
                ChromaTheme next = ChromaConfig.theme().next();
                ChromaConfig.setTheme(next);
                client.gui.setOverlayMessage(Component.literal("CHROMA HUD: " + next.displayName()), false);
            }
            while (toggleHudKey.consumeClick()) {
                ChromaConfig.setShowHud(!ChromaConfig.showHud());
                client.gui.setOverlayMessage(Component.literal("CHROMA HUD: " +
                        (ChromaConfig.showHud() ? "ON" : "OFF")), false);
            }
        });
        LOGGER.info("CHROMA HUD initialized with theme {}", ChromaConfig.theme().displayName());
    }
}
