package dev.chroma.hud;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ChromaHudClient implements ClientModInitializer {
    public static final String MOD_ID = "chroma_hud";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        ChromaConfig.load();
        LOGGER.info("CHROMA HUD loaded. Active theme: {}", ChromaConfig.theme().displayName());
    }
}
