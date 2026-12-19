package dev.chroma.hud;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ChromaHudClient implements ClientModInitializer {
    public static final String MOD_ID = "chroma_hud";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(MOD_ID, "main"));
    private static KeyMapping openMenuKey;

    @Override
    public void onInitializeClient() {
        ChromaConfig.load();
        openMenuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.chroma_hud.open",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_RIGHT_SHIFT,
                CATEGORY
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.consumeClick()) {
                client.gui.setScreen(new ChromaHudScreen());
            }
        });
        LOGGER.info("CHROMA HUD ready. Open settings with Right Shift.");
    }
}