package dev.chroma.hud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class ChromaHudScreen extends Screen {
    private static final int PANEL = 0xEE171321;
    private static final int PANEL_LIGHT = 0xFF292238;
    private static final int WHITE = 0xFFF4F0FA;
    private static final int MUTED = 0xFFB8AEC8;

    public ChromaHudScreen() { super(Text.literal("CHROMA HUD")); }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        int left = this.width / 2 - 150, top = this.height / 2 - 112;
        int right = left + 300, bottom = top + 224;
        int accent = ChromaConfig.theme().accent();
        context.fill(left, top, right, bottom, PANEL);
        context.fill(left, top, right, top + 3, accent);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("CHROMA HUD"), this.width / 2, top + 15, WHITE);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("PERSONALIZA TU INTERFAZ"), this.width / 2, top + 31, MUTED);
        drawOption(context, left + 18, top + 58, right - 18, top + 88, "TEMA: " + ChromaConfig.theme().displayName(), accent, mouseX, mouseY);
        drawOption(context, left + 18, top + 96, right - 18, top + 126, "INTENSIDAD: " + (ChromaConfig.softColors() ? "SUAVE" : "INTENSA"), accent, mouseX, mouseY);
        drawOption(context, left + 18, top + 134, right - 18, top + 164, "HUD: " + (ChromaConfig.showHud() ? "ACTIVADO" : "DESACTIVADO"), accent, mouseX, mouseY);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("Pulsa ESC para cerrar · Haz clic para cambiar"), this.width / 2, bottom - 25, MUTED);
        super.render(context, mouseX, mouseY, delta);
    }

    private void drawOption(DrawContext context, int x1, int y1, int x2, int y2, String label, int accent, int mouseX, int mouseY) {
        boolean hovered = mouseX >= x1 && mouseX <= x2 && mouseY >= y1 && mouseY <= y2;
        context.fill(x1, y1, x2, y2, hovered ? 0xFF39304B : PANEL_LIGHT);
        context.fill(x1, y1, x1 + 3, y2, accent);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(label), (x1 + x2) / 2, y1 + 10, WHITE);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int left = this.width / 2 - 150, top = this.height / 2 - 112;
            if (inside(mouseX, mouseY, left + 18, top + 58, left + 282, top + 88)) {
                ChromaConfig.setTheme(ChromaConfig.theme().next()); return true;
            }
            if (inside(mouseX, mouseY, left + 18, top + 96, left + 282, top + 126)) {
                ChromaConfig.setSoftColors(!ChromaConfig.softColors()); return true;
            }
            if (inside(mouseX, mouseY, left + 18, top + 134, left + 282, top + 164)) {
                ChromaConfig.setShowHud(!ChromaConfig.showHud()); return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private static boolean inside(double x, double y, int x1, int y1, int x2, int y2) {
        return x >= x1 && x <= x2 && y >= y1 && y <= y2;
    }
}