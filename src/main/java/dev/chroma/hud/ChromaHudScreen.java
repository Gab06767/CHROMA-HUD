package dev.chroma.hud;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ChromaHudScreen extends Screen {
    private static final int PANEL = 0xEE171321;
    private static final int MUTED = 0xFFB8AEC8;
    private Button themeButton;
    private Button intensityButton;
    private Button hudButton;

    public ChromaHudScreen() {
        super(Component.literal("CHROMA HUD"));
    }

    @Override
    protected void init() {
        int left = this.width / 2 - 132;
        int top = this.height / 2 - 82;
        themeButton = this.addRenderableWidget(Button.builder(themeLabel(), button -> {
            ChromaConfig.setTheme(ChromaConfig.theme().next());
            button.setMessage(themeLabel());
        }).bounds(left, top, 264, 28).build());

        intensityButton = this.addRenderableWidget(Button.builder(intensityLabel(), button -> {
            ChromaConfig.setSoftColors(!ChromaConfig.softColors());
            button.setMessage(intensityLabel());
        }).bounds(left, top + 38, 264, 28).build());

        hudButton = this.addRenderableWidget(Button.builder(hudLabel(), button -> {
            ChromaConfig.setShowHud(!ChromaConfig.showHud());
            button.setMessage(hudLabel());
        }).bounds(left, top + 76, 264, 28).build());

        this.addRenderableWidget(Button.builder(Component.literal("Cerrar"), button -> this.onClose())
                .bounds(left + 82, top + 124, 100, 24).build());
    }

    private static Component themeLabel() {
        return Component.literal("Tema: " + ChromaConfig.theme().displayName() + "  ›");
    }

    private static Component intensityLabel() {
        return Component.literal("Intensidad: " + (ChromaConfig.softColors() ? "Suave" : "Intensa"));
    }

    private static Component hudLabel() {
        return Component.literal("HUD: " + (ChromaConfig.showHud() ? "Activado" : "Desactivado"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        int left = this.width / 2 - 150;
        int top = this.height / 2 - 112;
        graphics.fill(left, top, left + 300, top + 224, PANEL);
        graphics.fill(left, top, left + 300, top + 4, ChromaConfig.theme().accent());
        graphics.centeredText(this.font, Component.literal("CHROMA HUD"), this.width / 2, top + 17, 0xFFFFFFFF);
        graphics.centeredText(this.font, Component.literal("PERSONALIZA TU INTERFAZ"), this.width / 2, top + 34, MUTED);
        graphics.centeredText(this.font, Component.literal("Right Shift para abrir · ESC para cerrar"), this.width / 2, top + 198, MUTED);
    }
}